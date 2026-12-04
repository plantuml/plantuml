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
 * Issue #259: two composite states next to each other inside one parent overlap as
 * soon as the frame of the left one is refitted onto its content — 28.6 x 152.4 px
 * on graphviz 2.43, which is the version plantuml.com runs. graphviz 16.1.2 lays the
 * same source out with a 16px gap, so the assertion is neutral there and only the
 * old graphviz can fail it.
 *
 * <p>
 * The check is the defect itself: the two sibling frames must not overlap in both
 * directions at once. Coordinates are read from the SVG, nothing is hard-coded —
 * the two engines put the states in a different order, and only their overlap
 * matters.
 */
class ClusterSiblingOverlapTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"state A {", //
			"    state a {", //
			"        state \"local\" as l2 <<outputPin>>", //
			"    }", //
			"", //
			"    state b {", //
			"    }", //
			"", //
			"    state \"Very Long Name Here\" as c {", //
			"        state \"local\" as l1 <<outputPin>>", //
			"        state cc", //
			"    }", //
			"}", //
			"", //
			"state B {", //
			"    state x", //
			"}", //
			"c --> x", //
			"@enduml");

	private static final Pattern CLUSTER = Pattern
			.compile("<g class=\"cluster\"[^>]*data-qualified-name=\"([^\"]+)\"[^>]*>([\\s\\S]*?)</g>");

	private static final Pattern RECT = Pattern.compile("<rect([^>]*)/?>");

	@Test
	void siblingFramesDoNotOverlap() throws IOException {
		final String svg = render(SOURCE);
		final double[] left = cluster(svg, "A.a");
		final double[] right = cluster(svg, "A.c");

		final double overlapX = Math.min(left[2], right[2]) - Math.max(left[0], right[0]);
		final double overlapY = Math.min(left[3], right[3]) - Math.max(left[1], right[1]);

		assertTrue(overlapX <= 0 || overlapY <= 0,
				"the sibling frames A.a " + box(left) + " and A.c " + box(right) + " overlap by " + overlapX
						+ " x " + overlapY + " px — the frame of one of them grew past the box the layout engine made");
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	/** Bounds of the cluster frame: left, top, right, bottom. */
	private static double[] cluster(String svg, String qualifiedName) {
		final Matcher m = CLUSTER.matcher(svg);
		while (m.find())
			if (qualifiedName.equals(m.group(1))) {
				final Matcher r = RECT.matcher(m.group(2));
				assertTrue(r.find(), "no frame drawn for the cluster " + qualifiedName);
				final double x = attr(r.group(1), "x");
				final double y = attr(r.group(1), "y");
				return new double[] { x, y, x + attr(r.group(1), "width"), y + attr(r.group(1), "height") };
			}
		assertTrue(false, "cluster " + qualifiedName + " not found in the SVG");
		return null;
	}

	private static String box(double[] b) {
		return "(" + b[0] + ".." + b[2] + ", " + b[1] + ".." + b[3] + ")";
	}

	/** Attribute order differs between a CLI render and a stored reference. */
	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([-0-9.]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}