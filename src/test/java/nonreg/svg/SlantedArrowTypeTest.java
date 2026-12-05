package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #1300: a slanted arrow combined with an arrow type. The grammar of
 * {@code ARROW_DRESSING2} allowed the slanted value {@code (nn)} only after a {@code >}
 * head and only instead of the {@code o}/{@code x} decoration, so {@code ->(50)} worked
 * while `->o(50)`, `-\(50)` or `x<->x(50)` were a syntax error — 13 of
 * the 18 combinations listed in the issue.
 *
 * <p>
 * The first test renders every combination from the issue and requires the diagram to
 * come out clean; on master 13 of them are rejected. The second one pins the point of
 * the value: it has to change the drawing, otherwise the decoration would be accepted
 * and silently dropped.
 */
class SlantedArrowTypeTest extends SvgTest {

	/** Every arrow type of the issue, slanted by 50 — the list is the issue's. */
	/** The whole tag: the dasharray lives in the style attribute, so only the tag
	 * itself tells a lifeline from a message. */
	private static final Pattern LINE = Pattern.compile("<line[^>]*>");

	private static final String[] VARIANTS = { //
			"->(50)", "->>(50)", "o->(50)", //
			"x->(50)", "<->(50)", //
			"-\\(50)", "-\\\\(50)", "-/(50)", "-//(50)", //
			"->x(50)", "->o(50)", "o->o(50)", "o<->o(50)", "x<->x(50)", //
			"->>o(50)", "-\\o(50)", "-/o(50)", "x->o(50)" };

	@Test
	void everyCombinationFromTheIssueRenders() throws IOException {
		for (final String variant : VARIANTS) {
			final String svg = render(source(variant));
			// "contains error" is the parse failure, "Assumed diagram type" is a rejected
			// line such as "Illegal sequence arrow" — the second one used to slip through.
			assertTrue(svg.contains("contains error") == false && svg.contains("Assumed diagram type") == false,
					"the slanted arrow `" + variant + "` is rejected — the diagram does not render");
		}
	}

	@Test
	void everyArrowheadSitsOnItsLine() throws IOException {
		// A circle at one end shifts the arrowhead aside to make room; on a slant that
		// shift has to follow the line, otherwise the tip ends up under it (1-13px on
		// "->o(50)" and "o<->o(50)" before the fix).
		for (final String arrow : new String[] { "->o(50)", "o->(50)", "o<->o(50)", "->(50)" }) {
			final String svg = render(source(arrow));
			// The message, not a cross or a lifeline: take the longest line of the render.
			final Matcher line = LINE.matcher(svg);
			double x1 = 0, y1 = 0, x2 = 0, y2 = 0;
			double best = 25;
			while (line.find()) {
				if (line.group().contains("dasharray"))
					continue;
				final double a = attr(line.group(), "x1");
				final double b = attr(line.group(), "y1");
				final double c = attr(line.group(), "x2");
				final double d = attr(line.group(), "y2");
				final double len = Math.sqrt((c - a) * (c - a) + (d - b) * (d - b));
				if (len > best) {
					best = len;
					x1 = a;
					y1 = b;
					x2 = c;
					y2 = d;
				}
			}
			assertTrue(best > 25, "no message line drawn for " + arrow);
			final Matcher poly = Pattern.compile("<polygon[^>]*points=\"([^\"]+)\"").matcher(svg);
			while (poly.find()) {
				final String[] nums = poly.group(1).trim().split("[,\\s]+");
				final List<double[]> pts = new ArrayList<>();
				for (int i = 0; i + 1 < nums.length; i += 2)
					pts.add(new double[] { Double.parseDouble(nums[i]), Double.parseDouble(nums[i + 1]) });
				double cx = 0, cy = 0;
				for (final double[] q : pts) {
					cx += q[0];
					cy += q[1];
				}
				cx /= pts.size();
				cy /= pts.size();
				double[] tip = pts.get(0);
				for (final double[] q : pts)
					if ((q[0] - cx) * (q[0] - cx) + (q[1] - cy) * (q[1] - cy) > (tip[0] - cx) * (tip[0] - cx)
							+ (tip[1] - cy) * (tip[1] - cy))
						tip = q;
				if (Math.abs(tip[0] - x1) > 40 && Math.abs(tip[0] - x2) > 40)
					continue;
				final double onLine = y1 + (tip[0] - x1) * (y2 - y1) / (x2 - x1);
				assertTrue(Math.abs(tip[1] - onLine) <= 0.5,
						"the arrowhead of `" + arrow + "` sits " + Math.abs(tip[1] - onLine)
								+ "px away from its line at x=" + tip[0]);
			}
		}
	}

	@Test
	void theSlantedArrowsPointFromTheSourceToTheTarget() throws IOException {
		// A crossed head at the far end used to make the slanted line run backwards:
		// getInclination1() then reported a value for a message that is not reversed.
		for (final String arrow : new String[] { "->(50)", "->o(50)", "o->(50)", "->x(50)", "x<->x(50)" }) {
			final String svg = render(source(arrow));
			double length = 0;
			double dx = 0;
			final Matcher m = LINE.matcher(svg);
			while (m.find()) {
				if (m.group().contains("dasharray"))
					continue;
				final double x1 = attr(m.group(), "x1");
				final double y1 = attr(m.group(), "y1");
				final double x2 = attr(m.group(), "x2");
				final double y2 = attr(m.group(), "y2");
				if (Math.abs(x2 - x1) < 0.5)
					continue; // a lifeline, not a message
				final double len = Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
				if (len > length) {
					length = len;
					dx = x2 - x1;
				}
			}
			assertTrue(length > 0, "no line drawn for " + arrow);
			assertTrue(dx > 0,
					"the arrow `" + arrow + "` is drawn backwards: the line runs from x=" + (dx) + " instead of towards the target");
		}
	}

	@Test
	void theSlantedValueChangesTheDrawing() throws IOException {
		assertTrue(render(source("->(50)")).equals(render(source("->"))) == false,
				"the slanted value (50) is accepted but ignored: ->(50) draws exactly like ->");

		assertTrue(render(source("->o(50)")).equals(render(source("->o"))) == false,
				"the slanted value (50) after a circle decoration is accepted but ignored: ->o(50) draws like ->o");
	}

	private static String source(String arrow) {
		return String.join("\n", //
				"@startuml", //
				"participant Alice as a", //
				"participant Bob as b", //
				"a " + arrow + " b : test", //
				"@enduml");
	}

	/** Attribute order differs between a CLI render and a stored reference. */
	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([-0-9.]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}
}