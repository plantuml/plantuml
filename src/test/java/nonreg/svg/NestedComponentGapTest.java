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
 * Issue #1614: a component that holds an input port with a link coming into it grew
 * a band of empty ranks under its title — 253px from the top of the container to its
 * first nested component, against 62px for the very same container without the port
 * and the link.
 *
 * <p>
 * The repro carries both containers, so the diagram carries its own control: the gap
 * of {@code one} (port + link) is compared with the gap of {@code one2} (neither).
 * A link into a nested input port must not stretch the title band, so the two gaps
 * have to stay together. Measured: 253.0 against 62.0 on master, 78.0 against 75.8
 * with the fix.
 *
 * <p>
 * The 12x12 port markers are skipped — they sit half outside the border on purpose
 * and would report a negative gap.
 */
class NestedComponentGapTest extends SvekSvgTest {

	/** How far apart the two gaps may drift. Master differs by 191px, the fix by 2.2px. */
	private static final double TOLERANCE = 20.0;

	private static final Pattern GROUP = Pattern
			.compile("<g ([^>]*class=\"(?:cluster|entity)\"[^>]*)>([\\s\\S]*?)</g>");

	private static final Pattern NAME = Pattern.compile("data-qualified-name=\"([^\"]+)\"");

	private static final Pattern RECT = Pattern.compile("<rect([^>]*)/?>");

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"", //
			"component one {", //
			"\tportin one.in", //
			"\tportout one.out", //
			"\tcomponent two {", //
			"\t\tportin two.in", //
			"\t\tportout two.out", //
			"\t}", //
			"\t[four] --> two.in", //
			"\tcomponent three {", //
			"\t\tportin three.in1", //
			"\t\tportin three.in2", //
			"\t\tportout three.out", //
			"\t}", //
			"\tone.in --> three.in1", //
			"\ttwo.out --> three.in2", //
			"\tthree.out --> one.out", //
			"}", //
			"", //
			"component one2 {", //
			"\tportin one2.in", //
			"\tportout one2.out", //
			"\tcomponent two2 {", //
			"\t\t' portin two2.in", //
			"\t\tportout two2.out", //
			"\t}", //
			"\t' [four2] --> two2.in", //
			"\tcomponent three2 {", //
			"\t\tportin three2.in1", //
			"\t\tportin three2.in2", //
			"\t\tportout three2.out", //
			"\t}", //
			"\tone2.in --> three2.in1", //
			"\ttwo2.out --> three2.in2", //
			"\tthree2.out --> one2.out", //
			"}", //
			"@enduml");

	@Test
	void portAndLinkDoNotStretchTheTitleBand() throws IOException {
		final String svg = render(SOURCE);
		final double withPortAndLink = gap(svg, "one");
		final double without = gap(svg, "one2");

		assertTrue(Math.abs(withPortAndLink - without) <= TOLERANCE,
				"the container `one` (port + link) leaves " + withPortAndLink
						+ "px between its top and its first nested component, while the same container without them"
						+ " (`one2`) leaves only " + without + "px — the input link stretched the title band by "
						+ (withPortAndLink - without) + "px");
	}

	/** Distance from the top of the container to the top of its first nested component. */
	private static double gap(String svg, String container) {
		final double top = bounds(svg, container)[1];
		double first = Double.MAX_VALUE;
		final Matcher m = GROUP.matcher(svg);
		while (m.find()) {
			final String qualified = name(m.group(1));
			if (qualified == null || qualified.startsWith(container + ".") == false)
				continue;
			final double[] b = frame(m.group(2));
			if (b == null || isMarker(b))
				continue;
			first = Math.min(first, b[1]);
		}
		assertTrue(first < Double.MAX_VALUE, "no nested component found inside " + container);
		return first - top;
	}

	private static double[] bounds(String svg, String qualifiedName) {
		final Matcher m = GROUP.matcher(svg);
		while (m.find())
			if (qualifiedName.equals(name(m.group(1)))) {
				final double[] b = frame(m.group(2));
				assertTrue(b != null, "no frame drawn for " + qualifiedName);
				return b;
			}
		assertTrue(false, "no element named " + qualifiedName + " in the SVG");
		return null;
	}

	/** Left, top, right, bottom of the frame of the group, or null if it has none. */
	private static double[] frame(String content) {
		final Matcher r = RECT.matcher(content);
		if (r.find() == false)
			return null;
		final double x = attr(r.group(1), "x");
		final double y = attr(r.group(1), "y");
		return new double[] { x, y, x + attr(r.group(1), "width"), y + attr(r.group(1), "height") };
	}

	/** Port markers are 12x12 and sit on the border; they are not nested content. */
	private static boolean isMarker(double[] b) {
		return Math.abs(b[2] - b[0] - 12) < 0.01 && Math.abs(b[3] - b[1] - 12) < 0.01;
	}

	private static String name(String attrs) {
		final Matcher m = NAME.matcher(attrs);
		if (m.find())
			return m.group(1);
		return null;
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