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
package net.sourceforge.plantuml.teavm;

// ::comment when JAVA8
// import org.teavm.interop.PlatformMarker;
// ::done

public class TeaVM {

	/**
	 * Platform marker method used to distinguish TeaVM compilation from standard
	 * JVM execution.
	 *
	 * When compiling with TeaVM, whatever the target (JavaScript or C), this
	 * method is resolved statically to {@code true}. Use {@link #isJavaScript()}
	 * or {@link #isC()} for code that only works on one target. As a result,
	 * conditional branches like:
	 *
	 * <pre>
	 * if (TeaVM.isTeaVM()) {
	 * 	// TeaVM-specific code
	 * } else {
	 * 	// JVM-specific code
	 * }
	 * </pre>
	 * 
	 * are evaluated at compile time, and the unreachable branch is completely
	 * removed from the generated JavaScript output (dead code elimination).
	 * 
	 * When running on the JVM, this method simply returns {@code false} and no code
	 * elimination occurs: both branches remain present in the bytecode.
	 * 
	 * This mechanism is intended purely as a compile-time optimization hint for
	 * TeaVM, not as a runtime platform check.
	 */
	// ::comment when JAVA8
	@org.teavm.interop.PlatformMarker
	// ::done
	public static boolean isTeaVM() {
		return false;
	}

	/**
	 * Platform marker resolved to {@code true} only when TeaVM compiles to
	 * JavaScript, and {@code false} for the Wasm GC build. To guard code that needs
	 * a browser or a JavaScript host ({@code @JSBody}, DOM, canvas, viz.js...) and
	 * must also work in the Wasm GC build, write
	 * {@code TeaVM.isTeaVM() && TeaVM.isC() == false} directly in the condition:
	 * TeaVM only prunes the unreachable branch (and its classes, e.g.
	 * {@code java.security.MessageDigest}) when the markers appear in the method
	 * itself, not behind a helper method.
	 *
	 * Note: TeaVM requires platform markers to be static methods returning
	 * {@code boolean}; this is why there is one method per target rather than a
	 * single method returning an enum (an enum comparison would not be folded at
	 * compile time, so no dead code elimination would happen).
	 *
	 * @see #isTeaVM()
	 */
	// ::comment when JAVA8
	@org.teavm.interop.PlatformMarker(org.teavm.interop.Platforms.JAVASCRIPT)
	// ::done
	public static boolean isJavaScript() {
		return false;
	}

	/**
	 * Platform marker resolved to {@code true} only when TeaVM compiles to C
	 * (native executable, experimental).
	 *
	 * @see #isTeaVM()
	 * @see #isJavaScript()
	 */
	// ::comment when JAVA8
	@org.teavm.interop.PlatformMarker(org.teavm.interop.Platforms.C)
	// ::done
	public static boolean isC() {
		return false;
	}

	/**
	 * Profile marker of the Typst plugin build (experimental, see
	 * {@code plantuml-typst/README.md}): {@code true} only when TeaVM compiles with
	 * the property {@code plantuml.typst=true}, as {@code gradlew
	 * :plantuml-typst:generateC} does.
	 * <p>
	 * It is not a TeaVM platform marker (those only know the target, and the plugin
	 * is a C build like the CLI): the TeaVM compiler plugin {@code TypstMarkerSupport}
	 * (in {@code src/teavm/java}) replaces every call with a constant, in every
	 * TeaVM build, and then prunes the unreachable branch, exactly as TeaVM does for
	 * its platform markers. The same rule applies: write {@code TeaVM.isTypst()}
	 * directly in the condition, not behind a helper method, or the classes of the
	 * cut branch stay in the output.
	 * <p>
	 * On the JVM it simply returns {@code false}.
	 *
	 * @see #isC()
	 */
	public static boolean isTypst() {
		return false;
	}

	/**
	 * Guard method for assertions, ensuring they are removed from the
	 * generated JavaScript output.
	 *
	 * Returns {@code true} on the JVM (allowing the assertion to execute)
	 * and {@code false} under TeaVM (skipping it entirely via dead code
	 * elimination).
	 *
	 * <pre>
	 * if (TeaVM.a()) assert ...
	 * </pre>
	 */
	public static boolean a() {
		return !isTeaVM();
	}

}
