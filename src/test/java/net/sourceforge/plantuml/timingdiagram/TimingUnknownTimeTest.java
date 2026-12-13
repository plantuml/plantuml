package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

/**
 * An unknown time label (:code) or clock (clk*2) is an error on its own line
 * that names it, never a crash and never a silently dropped element.
 */
class TimingUnknownTimeTest {

	private static final String HEAD = "@startuml\nclock clk with period 10\nbinary \"B\" as B\n@0\nB is low\n@50\nB is high\n";

	static Stream<Arguments> unknownTimes() {
		return Stream.of( //
				Arguments.of("break :nope+5 to 40", "Unknown time label :nope"), //
				Arguments.of("break 10 to :nope-5", "Unknown time label :nope"), //
				Arguments.of("@:nope+5", "Unknown time label :nope"), //
				Arguments.of("@nope*2", "Unknown clock nope"), //
				Arguments.of("highlight :nope to 40", "Unknown time label :nope"), //
				Arguments.of("highlight 10 to nope*2", "Unknown clock nope"), //
				Arguments.of("B@:nope <-> @40 : c", "Unknown time label :nope"), //
				Arguments.of("B@10 <-> @:nope+5 : c", "Unknown time label :nope"), //
				Arguments.of("B@:nope+1 -> B@40 : m", "Unknown time label :nope"), //
				Arguments.of("B@10 -> B@:nope : m", "Unknown time label :nope"), //
				Arguments.of("B@nope*2 -> B@40 : m", "Unknown clock nope"), //
				Arguments.of("@B\n:nope is low", "Unknown time label :nope"), //
				Arguments.of("@B\n:nope+5 is low", "Unknown time label :nope"), //
				Arguments.of("@B\nnope*2 is low", "Unknown clock nope"));
	}

	@ParameterizedTest
	@MethodSource("unknownTimes")
	void unknownTimeIsAnErrorThatNamesIt(String lines, String expectedMessage) throws IOException {
		final String source = HEAD + lines + "\n@enduml\n";
		final SourceStringReader reader = new SourceStringReader(source);
		final Diagram diagram = reader.getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final String errors = ((PSystemError) diagram).getErrorsUml().toString();
		assertFalse(errors.contains("Exception"), errors);
		assertTrue(errors.contains(expectedMessage), errors);
		// The last line before @enduml is the culprit
		assertEquals(source.split("\n").length - 2, ((PSystemError) diagram).getLineLocation().getPosition(), errors);

		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		reader.outputImage(os, new FileFormatOption(FileFormat.SVG));
		assertFalse(os.toString(StandardCharsets.UTF_8.name()).contains("Exception"));
	}

	@ParameterizedTest
	@ValueSource(strings = { //
			"B -> B : no time at all", //
			"B@10 -> B@40 : numbers", //
			"B@clk*2 -> B@clk*4 : known clock", //
			"@20 as :mid\nB@:mid+1 -> B@40 : known label", //
			"@20 as :mid\n@B\n:mid+5 is low" })
	void knownOrMissingTimeIsStillAccepted(String lines) {
		final Diagram diagram = new SourceStringReader(HEAD + lines + "\n@enduml\n").getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof TimingDiagram, "expected a timing diagram, got " + diagram);
	}

}
