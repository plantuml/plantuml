package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #2032 (row half), left-to-right mode: two link-free sibling clusters
 * must sit in disjoint columns as aligned rows, not as a vertical staircase.
 * graphviz has no same-row constraint, so the layout is forced by an invisible
 * declaration-ordered minlen chain between the siblings (0px top offset with
 * full band overlap after the fix, against 63px/0% before it on the dot path and
 * 130px/0% on Smetana, where the two boxes shared their whole width).
 * <p>
 * The portout-on-edge half of #2032 is covered by the content-ranking fix
 * (#3066) and is not asserted here: this branch only carries the sibling
 * chain. The first test runs through Svek (skipped when dot is not installed),
 * the second through the Smetana layout engine.
 */
class LeftRightSiblingAlignmentTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"left to right direction", //
			"component A {", //
			"  component B {", //
			"    portout \"OUT B0\"", //
			"  }", //
			"  component C {", //
			"    portin \"IN C0\"", //
			"    portout \"OUT C0\"", //
			"  }", //
			"  portin \"IN A0\"", //
			"  portout \"OUT A0\"", //
			"  portout \"OUT A1\"", //
			"}", //
			"@enduml");

	// The pragma has to follow @startuml: everything before it is not
	// preprocessed, so a leading "!pragma layout smetana" would silently fall
	// back to the dot pipeline and the test would pass without the fix.
	private static final String SMETANA_SOURCE = SOURCE.replace("@startuml\n", "@startuml\n!pragma layout smetana\n");

	@Test
	void siblingClustersUseDisjointAlignedRows() throws IOException {
		assertDisjointAlignedRows(render(SOURCE));
	}

	@Test
	void siblingClustersUseDisjointAlignedRowsOnSmetana() throws IOException {
		assertDisjointAlignedRows(render(SMETANA_SOURCE));
	}

	private static void assertDisjointAlignedRows(String svg) {
		final double[] b = clusterRect(svg, "A.B");
		final double[] c = clusterRect(svg, "A.C");
		// Disjoint columns: one box fully left (or right) of the other.
		assertTrue(b[2] <= c[0] + 1 || c[2] <= b[0] + 1,
				"B and C must not share a rank column: B=" + Arrays.toString(b) + " C=" + Arrays.toString(c));
		// Aligned rows: the vertical bands must overlap by at least 40% of the
		// shorter one (100% after the fix; 0% before it).
		final double overlap = Math.min(b[3], c[3]) - Math.max(b[1], c[1]);
		final double minHeight = Math.min(b[3] - b[1], c[3] - c[1]);
		assertTrue(overlap >= minHeight * 0.4,
				"B and C must be aligned rows: B=" + Arrays.toString(b) + " C=" + Arrays.toString(c));
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	private static double[] clusterRect(String svg, String name) {
		final Matcher m = Pattern.compile("data-qualified-name=\"" + Pattern.quote(name)
				+ "\"[^>]*><rect x=\"([0-9.]+)\" y=\"([0-9.]+)\" width=\"([0-9.]+)\" height=\"([0-9.]+)\"")
				.matcher(svg);
		assertTrue(m.find(), "cluster " + name + " not found");
		final double x = Double.parseDouble(m.group(1));
		final double y = Double.parseDouble(m.group(2));
		return new double[] { x, y, x + Double.parseDouble(m.group(3)), y + Double.parseDouble(m.group(4)) };
	}
}