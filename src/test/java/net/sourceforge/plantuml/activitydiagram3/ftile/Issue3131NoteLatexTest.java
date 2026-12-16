package net.sourceforge.plantuml.activitydiagram3.ftile;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

// https://github.com/plantuml/plantuml/issues/3131
class Issue3131NoteLatexTest {

	private static final String SOURCE = "@startuml\nstart\nif (c?) then (yes)\n  :Display error message;\n"
			+ "  note\n    Prevents that a subscriber\n  end note\n  stop\nendif\n:x;\nstop\n@enduml\n";

	@Test
	void latexOutputOfNoteInsideIfBranchDoesNotCrash() throws IOException {
		final SourceStringReader reader = new SourceStringReader(SOURCE);
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		reader.outputImage(output, new FileFormatOption(FileFormat.LATEX));
		assertTrue(output.size() > 0);
	}

}
