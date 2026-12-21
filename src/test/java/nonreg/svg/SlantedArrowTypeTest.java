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
 * head and only instead of the o/x decoration, so `->(50)` worked while
 * `->o(50)`, `-\(50)` or `x<->x(50)` were a syntax error — 13 of the
 * 18 combinations listed in the issue.
 *
 * <p>
 * Four checks, each of them positive rather than "no error text": a rejected line
 * renders an image without a single {@code <line>}, so "it drew a real message" says
 * more than "the error string is missing".
 *
 * <p>
 * It extends {@link SvgTest}: sequence diagrams never ask graphviz for a layout, so
 * the test runs everywhere, CI included.
 */
class SlantedArrowTypeTest extends SvgTest {

	/** Every arrow type of the issue, slanted by 50 — the list is the issue's. */
	private static final String[] VARIANTS = { //
			"->(50)", "->>(50)", "o->(50)", //
			"x->(50)", "<->(50)", //
			"-\\(50)", "-\\\\(50)", "-/(50)", "-//(50)", //
			"->x(50)", "->o(50)", "o->o(50)", "o<->o(50)", "x<->x(50)", //
			"->>o(50)", "-\\o(50)", "-/o(50)", "x->o(50)" };

	/**
	 * The variants whose head is a plain arrowhead, drawn as a polygon. The others
	 * draw a cross, an async bar or nothing at all, and checking them would be
	 * checking that they are absent.
	 */
	private static final String[] WITH_ARROWHEAD = { //
			"->(50)", "o->(50)", "<->(50)", "-\\(50)", "-/(50)", //
			"->o(50)", "o->o(50)", "o<->o(50)", "x->o(50)" };


	private static final Pattern POLYGON = Pattern.compile("<polygon[^>]*points=\"([^\"]+)\"");

	/** The whole tag: the dasharray lives in the style attribute, so only the tag
	 * itself tells a lifeline from a message. */
	private static final Pattern LINE = Pattern.compile("<line[^>]*>");

	@Test
	void everyCombinationFromTheIssueDrawsARealMessage() throws IOException {
		for (final String variant : VARIANTS) {
			final String svg = render(source(variant));

			// A rejected line renders an image with the source listed and no drawing at
			// all — zero <line> elements (checked: an "Illegal sequence arrow" image has
			// none, and it carries neither of the two error strings either).
			final double[] message = longestLine(svg);
			assertTrue(message != null, "the slanted arrow `" + variant + "` draws no message at all");

			// Belt and braces for the parse failures, which do draw text.
			assertTrue(svg.contains("contains error") == false && svg.contains("Assumed diagram type") == false,
					"the slanted arrow `" + variant + "` is rejected — the diagram does not render");
		}
	}

	@Test
	void theSlantedValueChangesTheDrawing() throws IOException {
		assertTrue(render(source("->(50)")).equals(render(source("->"))) == false,
				"the slanted value (50) is accepted but ignored: ->(50) draws exactly like ->");

		assertTrue(render(source("->o(50)")).equals(render(source("->o"))) == false,
				"the slanted value (50) after a circle decoration is accepted but ignored");
	}

	@Test
	void theArrowReachesItsTarget() throws IOException {
		for (final String arrow : new String[] { "->(50)", "->o(50)", "x->(50)", "o->o(50)" }) {
			final String svg = render(source(arrow));
			final double[] message = longestLine(svg);
			assertTrue(message != null, "no message line for " + arrow);

			// left to right, and it has to arrive at the lifeline of Bob: without the
			// direction check "->x(50)" used to be drawn from Bob back to Alice.
			assertTrue(message[2] > message[0],
					"the arrow `" + arrow + "` is drawn backwards: (" + message[0] + "," + message[1] + ")->("
							+ message[2] + "," + message[3] + ")");
			final double target = rightmostLifeline(svg);
			assertTrue(Math.abs(message[2] - target) <= 15,
					"the arrow `" + arrow + "` stops at x=" + message[2] + " while the target lifeline is at x="
							+ target);
		}
	}

	/**
	 * The message of the render: the longest line that is not a lifeline. Returns null
	 * when the diagram was rejected — those images carry no line at all.
	 */
	@Test
	void everyArrowheadSitsOnItsLine() throws IOException {
		// A circle at the same end as the arrowhead shifts the head aside to make room;
		// on a slant that shift has to follow the line, otherwise the tip ends up under
		// it (8.9px on "->o(50)" and 13.5px on "o<->o(50)" before the fix).
		for (final String arrow : WITH_ARROWHEAD) {
			final String svg = render(source(arrow));
			final double[] message = longestLine(svg);
			assertTrue(message != null, "no message line for " + arrow);

			int found = 0;
			final Matcher poly = POLYGON.matcher(svg);
			while (poly.find()) {
				final double[] tip = tipOf(poly.group(1));
				if (tip == null)
					continue;
				if (Math.abs(tip[0] - message[0]) > 40 && Math.abs(tip[0] - message[2]) > 40)
					continue;
				found++;
				final double onLine = message[1] + (tip[0] - message[0]) * (message[3] - message[1])
						/ (message[2] - message[0]);
				assertTrue(Math.abs(tip[1] - onLine) <= 0.5,
						"the arrowhead of `" + arrow + "` sits " + Math.abs(tip[1] - onLine) + "px away from its "
								+ "line at x=" + tip[0]);
			}
			assertTrue(found > 0, "no arrowhead drawn for `" + arrow + "` — the check would be vacuous");
		}
	}

	private static double[] longestLine(String svg) {
		final Matcher m = LINE.matcher(svg);
		double[] best = null;
		double bestLength = 25;
		while (m.find()) {
			final String tag = m.group();
			if (tag.contains("dasharray"))
				continue;
			final double x1 = attr(tag, "x1");
			final double y1 = attr(tag, "y1");
			final double x2 = attr(tag, "x2");
			final double y2 = attr(tag, "y2");
			final double length = Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
			if (length > bestLength) {
				bestLength = length;
				best = new double[] { x1, y1, x2, y2 };
			}
		}
		return best;
	}

	/** x of the rightmost lifeline: Bob sits there. */
	private static double rightmostLifeline(String svg) {
		double result = -Double.MAX_VALUE;
		final Matcher m = LINE.matcher(svg);
		while (m.find()) {
			final String tag = m.group();
			if (tag.contains("dasharray") == false)
				continue;
			result = Math.max(result, attr(tag, "x1"));
		}
		assertTrue(result > -Double.MAX_VALUE, "no lifeline in the SVG");
		return result;
	}

	/** The tip of an arrowhead polygon: its vertex farthest from the centroid. */
	private static double[] tipOf(String points) {
		final String[] numbers = points.trim().split("[,\\s]+");
		final List<double[]> pts = new ArrayList<>();
		for (int i = 0; i + 1 < numbers.length; i += 2)
			pts.add(new double[] { Double.parseDouble(numbers[i]), Double.parseDouble(numbers[i + 1]) });
		if (pts.size() < 3)
			return null;
		double cx = 0;
		double cy = 0;
		for (final double[] p : pts) {
			cx += p[0];
			cy += p[1];
		}
		cx /= pts.size();
		cy /= pts.size();
		double[] tip = pts.get(0);
		double best = -1;
		for (final double[] p : pts) {
			final double d = (p[0] - cx) * (p[0] - cx) + (p[1] - cy) * (p[1] - cy);
			if (d > best) {
				best = d;
				tip = p;
			}
		}
		return tip;
	}

	private static String source(String arrow) {
		return String.join("\n", //
				"@startuml", //
				"participant Alice as a", //
				"participant Bob as b", //
				"a " + arrow + " b : test", //
				"@enduml");
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	/** Attribute order differs between a CLI render and a stored reference. */
	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([-0-9.]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}