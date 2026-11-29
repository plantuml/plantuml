package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #1825: {@code -right->} must keep the target on the right of the source,
 * with or without a container around them.
 * <p>
 * The direction hint used to do nothing but invert the arrow, so where the two
 * ends landed was left to graphviz — and a container changed that answer: the
 * actor came out on the right of the usecase. Both ends now share a rank, which
 * lets the flat edge order them left to right. The uncontained variant is
 * asserted too: it was already correct and must not move.
 */
class DirectionHintInContainerTest extends SvekSvgTest {

	private static final String WITH_CONTAINER = String.join("\n", //
			"@startuml", //
			"rectangle R {", //
			"actor A", //
			"package P {", //
			"usecase U", //
			"}", //
			"}", //
			"A -right-> U", //
			"@enduml");

	private static final String WITHOUT_CONTAINER = String.join("\n", //
			"@startuml", //
			"actor A", //
			"package P {", //
			"usecase U", //
			"}", //
			"A -right-> U", //
			"@enduml");

	@Test
	void targetStaysOnTheRightInsideAContainer() throws IOException {
		assertTrue(centerX(render(WITH_CONTAINER), "A") < centerX(render(WITH_CONTAINER), "U"),
				"inside a container the usecase must stay to the right of the actor");
	}

	@Test
	void targetStaysOnTheRightWithoutAContainer() throws IOException {
		assertTrue(centerX(render(WITHOUT_CONTAINER), "A") < centerX(render(WITHOUT_CONTAINER), "U"),
				"without a container the usecase must stay to the right of the actor");
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	// The qualified name changes with the container ("A" becomes "R.A"), so the
	// lookup goes by the label text, which is what identifies the element in both
	// variants.
	private static double centerX(String svg, String label) {
		final Matcher t = Pattern.compile("<text([^>]*)>" + Pattern.quote(label) + "</text>").matcher(svg);
		assertTrue(t.find(), "label " + label + " not found");
		final Matcher x = Pattern.compile("x=\"([0-9.-]+)\"").matcher(t.group(1));
		assertTrue(x.find(), "no x in the label " + label);
		return Double.parseDouble(x.group(1));
	}
}