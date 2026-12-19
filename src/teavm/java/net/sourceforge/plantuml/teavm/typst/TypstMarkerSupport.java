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
package net.sourceforge.plantuml.teavm.typst;

import org.teavm.model.BasicBlock;
import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.Instruction;
import org.teavm.model.MethodHolder;
import org.teavm.model.MethodReference;
import org.teavm.model.Program;
import org.teavm.model.ValueType;
import org.teavm.model.instructions.IntegerConstantInstruction;
import org.teavm.model.instructions.InvokeInstruction;
import org.teavm.model.optimization.ConstantConditionElimination;
import org.teavm.model.optimization.GlobalValueNumbering;
import org.teavm.model.optimization.UnreachableBasicBlockEliminator;

/**
 * Replaces every call to {@code TeaVM.isTypst()} with a constant, then prunes
 * the branch it cuts: the profile switch of the Typst plugin build, which the
 * TeaVM platform markers cannot express (they only know the target, and the
 * plugin is a C build like the CLI).
 *
 * This is what TeaVM's own {@code PlatformMarkerSupport} does for
 * {@code @PlatformMarker}: the constant replaces the call before the
 * dependency analysis, and the same pass folds the condition and removes the
 * unreachable blocks, so the classes only used by the cut branch (JLaTeXMath,
 * OpenPDF, ELK...) are never reached, and their exception handlers do not end
 * up in the generated C. As with the platform markers, the call must appear in
 * the condition itself, not behind a helper method.
 */
public class TypstMarkerSupport implements ClassHolderTransformer {

	private static final MethodReference IS_TYPST = new MethodReference("net.sourceforge.plantuml.teavm.TeaVM",
			"isTypst", ValueType.BOOLEAN);

	private final boolean typst;

	public TypstMarkerSupport(boolean typst) {
		this.typst = typst;
	}

	@Override
	public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
		for (MethodHolder method : cls.getMethods()) {
			final Program program = method.getProgram();
			if (program != null && replaceCalls(program))
				prune(method.getReference(), program);
		}
	}

	private boolean replaceCalls(Program program) {
		boolean changed = false;
		for (BasicBlock block : program.getBasicBlocks())
			for (Instruction insn : block) {
				if (insn instanceof InvokeInstruction == false)
					continue;
				final InvokeInstruction call = (InvokeInstruction) insn;
				if (call.getMethod().equals(IS_TYPST) == false)
					continue;

				changed = true;
				if (call.getReceiver() == null) {
					call.delete();
				} else {
					final IntegerConstantInstruction constant = new IntegerConstantInstruction();
					constant.setConstant(typst ? 1 : 0);
					constant.setReceiver(call.getReceiver());
					constant.setLocation(call.getLocation());
					call.replace(constant);
				}
			}
		return changed;
	}

	// Same loop as TeaVM's PlatformMarkerSupport: fold the constant conditions until
	// nothing changes, removing the blocks they made unreachable
	private void prune(MethodReference method, Program program) {
		boolean changed;
		do {
			changed = new GlobalValueNumbering(true).optimize(program)
					| new ConstantConditionElimination().optimize(method.getDescriptor(), program);
			new UnreachableBasicBlockEliminator().optimize(program, method.parameterCount());
		} while (changed);
	}

}
