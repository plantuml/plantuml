package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * QA-18662: an {@code <<outputPin>>} must sit on the bottom edge of its
 * container state, also when the container holds a nested state (the pin used
 * to float above the padding that forms the bottom edge, on graphviz 16, 2.43
 * and Smetana alike).
 * <p>
 * Runs through Svek (skipped when dot is not installed) and, like
 * {@link PortoutInnerLinkTest}, again under {@code !pragma layout smetana}.
 */
class OutputPinBottomEdgeTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"state A {", //
			"  state o1 <<outputPin>> #red", //
			"  state o2 <<outputPin>> #red", //
			"  state X {", //
			"       state i1 <<inputPin>>", //
			"  }", //
			"}", //
			"@enduml");

	private static final double PIN_SIZE = 12;
	private static final double TOLERANCE = 1;

	@Test
	void outputPinStaysOnBottomEdge() throws IOException {
		assertPinsOnBottomEdge(render(SOURCE), "A", "o1", "o2");
	}

	@Test
	void smetanaOutputPinStaysOnBottomEdge() throws IOException {
		assertPinsOnBottomEdge(render(SOURCE.replace("@startuml", "@startuml\n!pragma layout smetana")), "A", "o1",
				"o2");
	}

	private static void assertPinsOnBottomEdge(String svg, String cluster, String... pins) {
		final double bottom = clusterBottom(svg, cluster);
		for (String pin : pins) {
			final double center = pinTop(svg, pin) + PIN_SIZE / 2;
			assertEquals(bottom, center, TOLERANCE, pin + " must be centered on the bottom edge of " + cluster);
		}
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	private static double clusterBottom(String svg, String name) {
		// State clusters open with a <path> body before the border <rect>, so skip
		// lazily to the first rect after the marker.
		final Matcher m = Pattern.compile("data-qualified-name=\"" + Pattern.quote(name)
				+ "\"[\\s\\S]*?<rect x=\"[0-9.]+\" y=\"([0-9.]+)\" width=\"[0-9.]+\" height=\"([0-9.]+)\"")
				.matcher(svg);
		assertTrue(m.find(), "cluster " + name + " not found");
		return Double.parseDouble(m.group(1)) + Double.parseDouble(m.group(2));
	}

	private static double pinTop(String svg, String name) {
		final Matcher m = Pattern.compile(">" + Pattern.quote(name)
				+ "</text><rect x=\"[0-9.]+\" y=\"([0-9.]+)\" width=\"[0-9.]+\" height=\"[0-9.]+\"").matcher(svg);
		assertTrue(m.find(), "pin " + name + " not found");
		return Double.parseDouble(m.group(1));
	}
}