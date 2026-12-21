/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2025, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 *
 * If you like this project or if you find it useful, you can support us at:
 *
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 *
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 */
package net.sourceforge.plantuml.teavm.emf;

import java.util.ArrayList;
import java.util.List;

import org.teavm.model.BasicBlock;
import org.teavm.model.ClassHierarchy;
import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.ClassReader;
import org.teavm.model.Instruction;
import org.teavm.model.MethodHolder;
import org.teavm.model.MethodReference;
import org.teavm.model.Program;
import org.teavm.model.TryCatchBlock;
import org.teavm.model.ValueType;
import org.teavm.model.Variable;
import org.teavm.model.instructions.CastInstruction;
import org.teavm.model.instructions.ClassConstantInstruction;
import org.teavm.model.instructions.ConstructArrayInstruction;
import org.teavm.model.instructions.ConstructInstruction;
import org.teavm.model.instructions.ConstructMultiArrayInstruction;
import org.teavm.model.instructions.GetFieldInstruction;
import org.teavm.model.instructions.InitClassInstruction;
import org.teavm.model.instructions.InvocationType;
import org.teavm.model.instructions.InvokeInstruction;
import org.teavm.model.instructions.IsInstanceInstruction;
import org.teavm.model.instructions.PutFieldInstruction;
import org.teavm.model.instructions.StringConstantInstruction;

/**
 * Lets the EMF classes compile on TeaVM by doing what the JVM does with a
 * missing class.
 *
 * ELK's graph (ElkNode, ElkEdge...) is an EMF model, and EMF carries its
 * Eclipse integration (org.eclipse.core, OSGi), its XML Schema types
 * (javax.xml.datatype), Java serialization and URL access. None of it is on
 * TeaVM, and an ELK layout does not need it: EMF already runs on a JVM
 * without Eclipse, where using one of these classes throws a
 * NoClassDefFoundError that EMF catches or never triggers. TeaVM, however,
 * refuses to compile a program that refers to a class it does not have.
 *
 * In the org.eclipse.emf classes, each instruction that uses a class missing
 * on TeaVM (or a JDK method that TeaVM does not have) is replaced by a call
 * to {@link Missing}, which throws the same error as the JVM. Reading a URL
 * and waiting on a ReferenceQueue compile on TeaVM but block, which the
 * JavaScript target refuses: they are replaced the same way.
 * A catch of an exception class missing on TeaVM catches an exception that
 * nothing throws instead, and a class extending a missing class extends
 * Object instead. Nothing is listed by name: a new EMF version needs
 * no change here.
 */
public class EmfClassTransformer implements ClassHolderTransformer {

	private static final String EMF_PACKAGE = "org.eclipse.emf.";
	private static final String MISSING = Missing.class.getName();
	private static final String NEVER_THROWN = Missing.NeverThrown.class.getName();

	@Override
	public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
		if (cls.getName().startsWith(EMF_PACKAGE) == false)
			return;

		final ClassHierarchy hierarchy = context.getHierarchy();
		final Checker classChecker = new Checker(cls.getName(), hierarchy);
		// A class extending a missing class (EMFPlugin.EclipsePlugin extends the
		// Eclipse Plugin) extends Object instead, and loses its missing interfaces:
		// the methods it inherited from them become missing methods, replaced below.
		if (cls.getParent() != null && classChecker.missingClass(cls.getParent()) != null)
			cls.setParent("java.lang.Object");
		cls.getInterfaces().removeIf(itf -> classChecker.missingClass(itf) != null);

		for (MethodHolder method : cls.getMethods()) {
			final Program program = method.getProgram();
			if (program != null)
				transformProgram(cls.getName(), program, hierarchy);
		}
	}

	private void transformProgram(String currentClass, Program program, ClassHierarchy hierarchy) {
		final Checker checker = new Checker(currentClass, hierarchy);
		for (int i = 0; i < program.basicBlockCount(); i++) {
			final BasicBlock block = program.basicBlockAt(i);
			final List<Instruction> instructions = new ArrayList<>();
			for (Instruction insn : block)
				instructions.add(insn);

			for (Instruction insn : instructions) {
				final String missing = checker.missingIn(insn);
				if (missing != null)
					replace(program, insn, missing, checker);
			}

			// An exception of a missing class is never thrown: its handler stays,
			// but catches an exception that nothing throws.
			for (TryCatchBlock tryCatch : block.getTryCatchBlocks())
				if (tryCatch.getExceptionType() != null && checker.missingClass(tryCatch.getExceptionType()) != null)
					tryCatch.setExceptionType(NEVER_THROWN);
		}
	}

	private void replace(Program program, Instruction insn, String missing, Checker checker) {
		final Variable receiver = receiverOf(insn);
		final ValueType resultType = receiver == null ? ValueType.VOID : resultTypeOf(insn);
		// The helper returns an Object: Wasm GC checks the types, so the value is cast
		// back to the type the instruction produced, when TeaVM has that type.
		final boolean castBack = isReference(resultType) && checker.missingType(resultType) == null
				&& resultType.isObject("java.lang.Object") == false;

		final StringConstantInstruction message = new StringConstantInstruction();
		message.setConstant(missing);
		message.setReceiver(program.createVariable());
		message.setLocation(insn.getLocation());
		insn.insertPrevious(message);

		final InvokeInstruction call = new InvokeInstruction();
		call.setType(InvocationType.SPECIAL);
		call.setMethod(new MethodReference(MISSING, helperName(resultType), ValueType.object("java.lang.String"),
				helperType(resultType)));
		call.setArguments(message.getReceiver());
		call.setReceiver(castBack ? program.createVariable() : receiver);
		call.setLocation(insn.getLocation());
		insn.replace(call);

		if (castBack) {
			final CastInstruction cast = new CastInstruction();
			cast.setValue(call.getReceiver());
			cast.setTargetType(resultType);
			cast.setReceiver(receiver);
			cast.setLocation(insn.getLocation());
			call.insertNext(cast);
		}
	}

	private static boolean isReference(ValueType type) {
		return type instanceof ValueType.Object || type instanceof ValueType.Array;
	}

	private static Variable receiverOf(Instruction insn) {
		if (insn instanceof InvokeInstruction)
			return ((InvokeInstruction) insn).getReceiver();
		if (insn instanceof ConstructInstruction)
			return ((ConstructInstruction) insn).getReceiver();
		if (insn instanceof GetFieldInstruction)
			return ((GetFieldInstruction) insn).getReceiver();
		if (insn instanceof ClassConstantInstruction)
			return ((ClassConstantInstruction) insn).getReceiver();
		if (insn instanceof CastInstruction)
			return ((CastInstruction) insn).getReceiver();
		if (insn instanceof IsInstanceInstruction)
			return ((IsInstanceInstruction) insn).getReceiver();
		if (insn instanceof ConstructArrayInstruction)
			return ((ConstructArrayInstruction) insn).getReceiver();
		if (insn instanceof ConstructMultiArrayInstruction)
			return ((ConstructMultiArrayInstruction) insn).getReceiver();
		return null;
	}

	private static ValueType resultTypeOf(Instruction insn) {
		if (insn instanceof InvokeInstruction)
			return ((InvokeInstruction) insn).getMethod().getReturnType();
		if (insn instanceof GetFieldInstruction)
			return ((GetFieldInstruction) insn).getFieldType();
		if (insn instanceof IsInstanceInstruction)
			return ValueType.BOOLEAN;
		if (insn instanceof ConstructInstruction)
			return ValueType.object(((ConstructInstruction) insn).getType());
		if (insn instanceof ClassConstantInstruction)
			return ValueType.object("java.lang.Class");
		if (insn instanceof CastInstruction)
			return ((CastInstruction) insn).getTargetType();
		if (insn instanceof ConstructArrayInstruction)
			return ValueType.arrayOf(((ConstructArrayInstruction) insn).getItemType());
		return ValueType.object("java.lang.Object");
	}

	private static String helperName(ValueType type) {
		if (type == ValueType.VOID)
			return "none";
		if (type == ValueType.LONG)
			return "longValue";
		if (type == ValueType.FLOAT)
			return "floatValue";
		if (type == ValueType.DOUBLE)
			return "doubleValue";
		if (type instanceof ValueType.Primitive)
			return "intValue";
		return "object";
	}

	private static ValueType helperType(ValueType type) {
		if (type == ValueType.VOID || type == ValueType.LONG || type == ValueType.FLOAT
				|| type == ValueType.DOUBLE)
			return type;
		if (type instanceof ValueType.Primitive)
			return ValueType.INTEGER;
		return ValueType.object("java.lang.Object");
	}

	/**
	 * Finds what an instruction uses that TeaVM cannot provide.
	 */
	private static class Checker {

		private final String currentClass;
		private final ClassHierarchy hierarchy;

		Checker(String currentClass, ClassHierarchy hierarchy) {
			this.currentClass = currentClass;
			this.hierarchy = hierarchy;
		}

		String missingIn(Instruction insn) {
			if (insn instanceof InvokeInstruction) {
				final MethodReference method = ((InvokeInstruction) insn).getMethod();
				if (isBlocking(method))
					return "method " + method;
				final String missing = missingClass(method.getClassName());
				if (missing != null)
					return missing;
				if (method.getClassName().equals(currentClass) == false && hierarchy.resolve(method) == null)
					return "method " + method;
				return null;
			}
			if (insn instanceof ConstructInstruction)
				return missingClass(((ConstructInstruction) insn).getType());
			if (insn instanceof GetFieldInstruction)
				return missingClass(((GetFieldInstruction) insn).getField().getClassName());
			if (insn instanceof PutFieldInstruction)
				return missingClass(((PutFieldInstruction) insn).getField().getClassName());
			if (insn instanceof ClassConstantInstruction)
				return missingType(((ClassConstantInstruction) insn).getConstant());
			if (insn instanceof CastInstruction)
				return missingType(((CastInstruction) insn).getTargetType());
			if (insn instanceof IsInstanceInstruction)
				return missingType(((IsInstanceInstruction) insn).getType());
			if (insn instanceof ConstructArrayInstruction)
				return missingType(((ConstructArrayInstruction) insn).getItemType());
			if (insn instanceof ConstructMultiArrayInstruction)
				return missingType(((ConstructMultiArrayInstruction) insn).getItemType());
			if (insn instanceof InitClassInstruction)
				return missingClass(((InitClassInstruction) insn).getClassName());
			return null;
		}

		/**
		 * Reading a URL, or waiting on a ReferenceQueue (EMF's optional cleaner
		 * thread), compiles on TeaVM but blocks: the JavaScript target refuses it.
		 */
		private static boolean isBlocking(MethodReference method) {
			final String className = method.getClassName();
			final String name = method.getName();
			if (className.equals("java.net.URL"))
				return name.equals("openStream") || name.equals("openConnection") || name.equals("getContent");
			if (className.endsWith("URLConnection") && className.startsWith("java.net."))
				return name.equals("connect") || name.equals("getInputStream") || name.equals("getOutputStream")
						|| name.equals("getContent");
			return className.equals("java.lang.ref.ReferenceQueue") && name.equals("remove");
		}

		String missingType(ValueType type) {
			while (type instanceof ValueType.Array)
				type = ((ValueType.Array) type).getItemType();
			if (type instanceof ValueType.Object)
				return missingClass(((ValueType.Object) type).getClassName());
			return null;
		}

		/**
		 * The class itself, or the first of its ancestors, that TeaVM does not have.
		 */
		String missingClass(String className) {
			// The class being transformed is not in the class source yet
			String current = className;
			while (current != null && current.equals(currentClass) == false) {
				final ClassReader reader = hierarchy.getClassSource().get(current);
				if (reader == null)
					return current;
				for (String itf : reader.getInterfaces())
					if (hierarchy.getClassSource().get(itf) == null)
						return itf;
				current = reader.getParent();
			}
			return null;
		}

	}

}
