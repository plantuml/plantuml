/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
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
 *
 */
package net.sourceforge.plantuml;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.cli.CliFlag;
import net.sourceforge.plantuml.cli.CliOptions;
import net.sourceforge.plantuml.cli.ExitStatus;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.core.DiagramDescription;
import net.sourceforge.plantuml.error.PSystemError;
import net.sourceforge.plantuml.error.PSystemUnsupported;
import net.sourceforge.plantuml.preproc.Defines;
import net.sourceforge.plantuml.security.SFile;

public class Pipe {

	private final CliOptions option;
	private final BufferedReader br;
	private final PrintStream ps;
	private final PrintStream err;
	private final Stdrpt stdrpt;
	// Number of lines read so far from the input, and 0-based line of the input that
	// corresponds to line 0 of the diagram being processed (see errorLine())
	private int linesRead;
	private int diagramOffset;

	public Pipe(CliOptions option, PrintStream ps, InputStream is, String charset) {
		this(option, ps, System.err, is, charset);
	}

	/**
	 * @param err where the diagnostics of an erroneous diagram go (the C build
	 *            gives its own stream: its {@code System.err} stays empty)
	 */
	public Pipe(CliOptions option, PrintStream ps, PrintStream err, InputStream is, String charset) {
		this.option = option;
		this.err = err;
		try {
			this.br = new BufferedReader(
					new InputStreamReader(is, (charset != null) ? charset : Charset.defaultCharset().name()));
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException("Invalid charset provided", e);
		}
		this.ps = ps;
		this.stdrpt = option.getStdrpt();
	}

	public void managePipe(ExitStatus exitStatus) throws IOException {
		final boolean noStdErr = option.isTrue(CliFlag.PIPENOSTDERR);
		// https://github.com/plantuml/plantuml/issues/2820
		// --no-error-image (alias -noerror) was only ever wired to the file-based
		// rendering path (see Run.java / SourceFileReaderAbstract): it never suppressed
		// the error image in -pipe mode, making it a silent no-op there. -pipeNoStderr
		// already implies suppressing the error image, so fold both into one flag.
		final boolean noErrorImage = noStdErr || option.isTrue(CliFlag.NO_ERROR_IMAGE);

		for (String source = readFirstDiagram(); source != null; source = readSubsequentDiagram()) {
			final Defines defines = option.getDefaultDefines();
			final SFile newCurrentDir = option.getFileDir() == null ? null : new SFile(option.getFileDir());
			final SourceStringReader sourceStringReader = new SourceStringReader(defines, source, UTF_8,
					option.getConfig(), newCurrentDir);

			sourceStringReader.updateStatus(exitStatus);
			exitStatus.goesHasFiles();

			if (option.isTrue(CliFlag.COMPUTE_URL))
				computeUrlForDiagram(sourceStringReader);
			else if (option.isTrue(CliFlag.SYNTAX))
				syntaxCheckDiagram(sourceStringReader, exitStatus);
			else if (option.isTrue(CliFlag.PIPEMAP))
				createPipeMapForDiagram(sourceStringReader, exitStatus);
			else
				generateDiagram(sourceStringReader, exitStatus, noStdErr, noErrorImage);

			ps.flush();
		}
	}

	private void generateDiagram(SourceStringReader sourceStringReader, ExitStatus exitStatus, boolean noStdErr,
			boolean noErrorImage) throws IOException {
		// Either flag requires buffering the image first, so that it can be dropped
		// instead of streamed straight to stdout once we know the diagram is an error.
		final boolean buffer = noStdErr || noErrorImage;
		final OutputStream os = buffer ? new ByteArrayOutputStream() : ps;
		final DiagramDescription result = sourceStringReader.outputImage(os, option.getImageIndex(),
				option.getFileFormatOption());

		// A diagram can parse fine and still fail to render (GraphViz/dot crashing,
		// timing out, or returning something PlantUML cannot use): that failure is
		// caught in UgDiagram.exportDiagram(), which writes a "crash" image instead of
		// the real diagram and tags it with a non-OK status. -pipe is the exact use case
		// from the original report (PlantUML driven from another process), so it must
		// not exit 0 just because *something* got written to stdout.
		if (result != null && result.getImageData() != null
				&& ExitStatus.isErrorStatus(result.getImageData().getStatus()))
			exitStatus.goesHasErrors();

		// Only -pipeNoStderr reroutes the per-diagram info line away from stderr: that
		// is specifically what its name promises, and --no-error-image alone makes no
		// claim about stderr, so it must not change where this goes.
		printInfo(noStdErr ? ps : err, sourceStringReader);
		if (noStdErr == false)
			errorLine(sourceStringReader);
		if (result == null || "(error)".equalsIgnoreCase(result.getDescription()) == false) {
			if (buffer) {
				final ByteArrayOutputStream baos = (ByteArrayOutputStream) os;
				baos.close();
				ps.write(baos.toByteArray());
			}
		}
		if (option.getString(CliFlag.PIPEDELIMITOR) != null)
			ps.println(option.getString(CliFlag.PIPEDELIMITOR));

	}

	private void createPipeMapForDiagram(SourceStringReader sourceStringReader, ExitStatus exitStatus)
			throws IOException {
		// An error diagram has no map: the links it may carry belong to the message
		// that messages.yaml adds at some moments of the hour, not to the diagram.
		final DiagramDescription description = sourceStringReader
				.generateDiagramDescription(option.getImageIndex());
		final boolean isError = description != null && "(error)".equalsIgnoreCase(description.getDescription());
		final String result = isError ? null
				: sourceStringReader.getCMapData(option.getImageIndex(), new FileFormatOption(FileFormat.PNG));
		// https://forum.plantuml.net/10049/2019-pipemap-diagrams-containing-links-give-zero-exit-code
		// We don't check errors
		if (result == null) {
//			final CMapData empty = new CMapData();
//			ps.println(empty.asString("plantuml"));
			ps.println();
		} else
			ps.println(result);

	}

	private void computeUrlForDiagram(SourceStringReader sourceStringReader) throws IOException {
		for (BlockUml s : sourceStringReader.getBlocks())
			ps.println(s.getEncodedUrl());

	}

	private void syntaxCheckDiagram(SourceStringReader sourceStringReader, ExitStatus exitStatus) {
		final Diagram system = sourceStringReader.getBlocks().get(0).getDiagram();
		if (system instanceof TitledDiagram) {
			ps.println(((TitledDiagram) system).getDiagramType().name());
			ps.println(system.getDescription());
		} else if (system instanceof PSystemError || system instanceof PSystemUnsupported) {
			exitStatus.goesHasErrors();
			stdrpt.printInfo(ps, system);
		} else {
			ps.println("OTHER");
			ps.println(system.getDescription());
		}
	}

	/**
	 * Human readable "Error line N" after the machine oriented block of printInfo(),
	 * as in file mode. The block above is left untouched (relative to the diagram and
	 * 0-based) because other tools parse it, whereas this line counts from the start of
	 * the input, as in file mode.
	 */
	private void errorLine(final SourceStringReader sourceStringReader) {
		final List<BlockUml> blocks = sourceStringReader.getBlocks();
		if (blocks.size() == 0)
			return;

		final Diagram diagram = blocks.get(0).getDiagram();
		if (diagram instanceof PSystemError)
			stdrpt.errorLine(diagramOffset + ((PSystemError) diagram).getLineLocation().getPosition(), null);
	}

	private void printInfo(final PrintStream output, final SourceStringReader sourceStringReader) {
		final List<BlockUml> blocks = sourceStringReader.getBlocks();
		if (blocks.size() == 0)
			stdrpt.printInfo(output, null);
		else
			stdrpt.printInfo(output, blocks.get(0).getDiagram());

	}

	String readFirstDiagram() throws IOException {
		return readSingleDiagram(true);
	}

	String readSubsequentDiagram() throws IOException {
		return readSingleDiagram(false);
	}

	String readSingleDiagram(boolean unmarkedAllowed) throws IOException {
		State state = State.NO_CONTENT;
		String expectedEnd = null;
		final StringBuilder sb = new StringBuilder();

		int firstLine = -1;
		String line;
		while (state != State.COMPLETE && (line = br.readLine()) != null) {
			linesRead++;

			if (line.startsWith("@@@format ")) {
				manageFormat(line);
			} else {
				if (state == State.NO_CONTENT && line.trim().length() > 0) {
					state = State.START_MARK_NOT_FOUND;
					firstLine = linesRead - 1;
				}

				if (state == State.START_MARK_NOT_FOUND && line.startsWith("@start")) {
					sb.setLength(0); // discard any previous input
					firstLine = linesRead - 1;
					state = State.START_MARK_FOUND;
					final Matcher m = Pattern.compile("@start([A-Za-z]*)").matcher(line);
					if (m.matches())
						expectedEnd = "@end" + m.group(1);
					else
						expectedEnd = "@end";

				} else if (state == State.START_MARK_FOUND && line.startsWith(expectedEnd)) {
					state = State.COMPLETE;
				}

				if (state != State.NO_CONTENT)
					sb.append(line).append("\n");

			}
		}

		switch (state) {
		case NO_CONTENT:
			return null;
		case START_MARK_NOT_FOUND:
			// The "@startuml" added here is line 0 of the diagram
			diagramOffset = firstLine - 1;
			return (unmarkedAllowed) ? "@startuml\n" + sb.toString() + "@enduml\n" : null;
		case START_MARK_FOUND:
			diagramOffset = firstLine;
			return sb.toString() + expectedEnd;
		case COMPLETE:
			diagramOffset = firstLine;
			return sb.toString();
		default:
			throw new IllegalStateException("Unexpected value: " + state);
		}
	}

	void manageFormat(String s) {
		s = s.toLowerCase(Locale.ENGLISH);
		if (s.contains("png"))
			option.setFileFormatOption(new FileFormatOption(FileFormat.PNG));
		else if (s.contains("svg"))
			option.setFileFormatOption(new FileFormatOption(FileFormat.SVG));
		else if (s.contains("atxt"))
			option.setFileFormatOption(new FileFormatOption(FileFormat.ATXT));
		else if (s.contains("utxt"))
			option.setFileFormatOption(new FileFormatOption(FileFormat.UTXT));
	}

	enum State {
		NO_CONTENT, START_MARK_NOT_FOUND, START_MARK_FOUND, COMPLETE
	}
}
