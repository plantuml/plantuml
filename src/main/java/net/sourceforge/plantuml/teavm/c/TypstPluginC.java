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
package net.sourceforge.plantuml.teavm.c;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.core.Diagram;

/**
 * Experimental entry point of the C build for a future Typst plugin: the
 * PlantUML source on the standard input, the SVG on the standard output, and
 * nothing else.
 * <p>
 * A Typst plugin is a WebAssembly module run by wasmi, which has no exception
 * handling: the {@code setjmp}/{@code longjmp} that TeaVM C generates for each
 * exception handler cannot run there. Unlike {@code net.sourceforge.plantuml.Run},
 * this entry point does not reach the command line, the file outputs or the GUI,
 * so the generated C shows which handlers the rendering itself still needs.
 * This class deliberately contains no {@code try}.
 * <p>
 * Generate it with {@code gradlew :plantuml-typst:generateC}: TeaVM then compiles
 * with the property {@code plantuml.typst=true}, so {@link net.sourceforge.plantuml.teavm.TeaVM#isTypst()}
 * is {@code true} and cuts ELK, the PDF and PNG outputs, JLaTeXMath and the
 * license and version diagrams (see {@code plantuml-typst/build.gradle.kts}).
 * {@code gradlew :generateC -PteavmCMainClass=TypstPluginC} compiles it without
 * the property, so with all of them.
 */
public class TypstPluginC {
	// ::remove file when JAVA8

	public static void main(String[] args) throws IOException {
		final String source = new String(readAll(new StdinStream()), StandardCharsets.UTF_8);
		final String[] lines = source.split("\r\n|\r|\n");

		final Diagram diagram = PSystemBuilderC.getInstance().createDiagram(lines);

		final ByteArrayOutputStream svg = new ByteArrayOutputStream();
		diagram.exportDiagram(svg, 0, new FileFormatOption(FileFormat.SVG_DETERMINISTIC));

		final OutputStream out = new StdoutStream();
		out.write(svg.toByteArray());
		out.flush();
	}

	private static byte[] readAll(InputStream in) throws IOException {
		final ByteArrayOutputStream result = new ByteArrayOutputStream();
		final byte[] buffer = new byte[8192];
		int count;
		while ((count = in.read(buffer, 0, buffer.length)) != -1)
			result.write(buffer, 0, count);
		return result.toByteArray();
	}

}
