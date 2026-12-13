package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

class TimingUnknownTimeTest {

	private static final String HEAD = "@startuml\nclock clk with period 10\nbinary \"B\" as B\n@0\nB is low\n@50\nB is high\n";

	@ParameterizedTest
	@ValueSource(strings = { //
			"break :nope+5 to 40", //
			"break 10 to :nope-5", //
			"@:nope+5", //
			"highlight :nope to 40", //
			"highlight 10 to nope*2" })
	void unknownTimeIsASyntaxErrorNotACrash(String line) throws IOException {
		final SourceStringReader reader = new SourceStringReader(HEAD + line + "\n@enduml\n");
		final Diagram diagram = reader.getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final String errors = ((PSystemError) diagram).getErrorsUml().toString();
		assertFalse(errors.contains("NullPointerException"), errors);
		assertEquals(7, ((PSystemError) diagram).getLineLocation().getPosition(), errors);

		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		reader.outputImage(os, new FileFormatOption(FileFormat.SVG));
		assertFalse(os.toString(StandardCharsets.UTF_8.name()).contains("NullPointerException"));
	}

}
