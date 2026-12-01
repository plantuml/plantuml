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
 * Issue #1443: the outer ports of a Smetana component must sit on the border of
 * their container, not float inside it.
 * <p>
 * {@code port} parses as PORTIN, and the Smetana pipeline only ever ranked
 * PORTOUT — an input port had no rank constraint at all and landed wherever the
 * ordering phase put it. Both ports of the issue repro sat 60px below the top
 * border, one of them halfway to the right edge.
 * <p>
 * The dot pipeline is unaffected: it already groups the inputs with a
 * {@code {rank=source}} rank.
 */
class PortinTopEdgeTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"!pragma layout smetana", //
			"component X {", //
			"   port a", //
			"   port b", //
			"   component Y {", //
			"   }", //
			"}", //
			"@enduml");

	@Test
	void outerPortinsSitOnTheTopBorder() throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(SOURCE).outputImage(os, new FileFormatOption(FileFormat.SVG));
		final String svg = new String(os.toByteArray(), UTF_8);

		final double[] container = groupRect(svg, "X");
		final double[] a = markerCenter(svg, "X.a");
		final double[] b = markerCenter(svg, "X.b");
		assertTrue(Math.abs(a[1] - container[1]) <= 1,
				"port a must be on the top border of X: a=" + Arrays.toString(a) + " X="
						+ Arrays.toString(container));
		assertTrue(Math.abs(b[1] - container[1]) <= 1,
				"port b must be on the top border of X: b=" + Arrays.toString(b) + " X="
						+ Arrays.toString(container));
	}

	private static double[] markerCenter(String svg, String name) {
		final Matcher m = Pattern
				.compile("<g class=\"entity\"[^>]*data-qualified-name=\"" + Pattern.quote(name) + "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(m.find(), "entity " + name + " not found");
		final Matcher r = Pattern.compile("<rect([^>]*)/?>").matcher(m.group(1));
		assertTrue(r.find(), "no marker rect inside " + name);
		final double x = attr(r.group(1), "x");
		final double y = attr(r.group(1), "y");
		return new double[] { x + attr(r.group(1), "width") / 2, y + attr(r.group(1), "height") / 2 };
	}

	// Attribute order differs between the reference files and a raw CLI render,
	// so every lookup parses the tag instead of matching a fixed order.
	private static double[] groupRect(String svg, String name) {
		final Matcher g = Pattern
				.compile("<g class=\"cluster\"[^>]*data-qualified-name=\"" + Pattern.quote(name) + "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(g.find(), "cluster " + name + " not found");
		double best = -1;
		double[] result = null;
		final Matcher r = Pattern.compile("<rect([^>]*)/?>").matcher(g.group(1));
		while (r.find()) {
			final double x = attr(r.group(1), "x");
			final double y = attr(r.group(1), "y");
			final double[] box = new double[] { x, y, x + attr(r.group(1), "width"), y + attr(r.group(1), "height") };
			final double area = (box[2] - box[0]) * (box[3] - box[1]);
			if (area > best) {
				best = area;
				result = box;
			}
		}
		assertTrue(result != null, "no rect inside " + name);
		return result;
	}

	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([0-9.-]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}
