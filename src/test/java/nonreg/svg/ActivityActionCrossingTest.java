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
 * Issue #893: with {@code !pragma useVerticalIf on} and an empty first branch, the
 * line joining the elseif branches was collapsed onto the column of the actions and
 * drawn through Text 2, Text 3 and Text 4 instead of passing beside them.
 *
 * <p>
 * The check is the defect itself, stated without a coordinate: no connector may run
 * through the inside of an action box. Each box is shrunk by one pixel, so a line
 * running along its border or an arrow landing on it does not count — only a line
 * that genuinely crosses the content does.
 *
 * <p>
 * Measured on the issue repro: 3 crossings of 109.7px each on master, none with the
 * fix. The long line has to dodge the actions, and the simplified tail of the worm
 * is what used to drag it back onto them.
 */
class ActivityActionCrossingTest extends SvgTest {

	/** The box is shrunk by this much, so a line on the border is not a crossing. */
	private static final double MARGIN = 1.0;

	/** A crossing shorter than this is rounding noise, not a line through the content. */
	private static final double TOLERANCE = 0.5;

	private static final Pattern LINE = Pattern.compile(
			"<line x1=\"([-0-9.]+)\" y1=\"([-0-9.]+)\" x2=\"([-0-9.]+)\" y2=\"([-0-9.]+)\"");

	private static final Pattern RECT = Pattern.compile("<rect([^>]*)>");

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"!pragma useVerticalIf on", //
			"start", //
			"if (condition A) then (yes)", //
			"", //
			"elseif (condition B) then (yes)", //
			"  :Text 2;", //
			"  stop", //
			"elseif (condition C) then (yes)", //
			"  :Text 3;", //
			"elseif (condition D) then (yes)", //
			"  :Text 4;", //
			"else (nothing)", //
			"  :Text else;", //
			"endif", //
			"stop", //
			"@enduml");

	@Test
	void connectorPassesBesideTheActions() throws IOException {
		final String svg = render(SOURCE);
		final List<double[]> lines = parseLines(svg);
		final List<double[]> boxes = parseBoxes(svg);
		assertTrue(lines.size() > 1, "no connector drawn at all");
		assertTrue(boxes.size() > 1, "the action boxes were not drawn");

		for (final double[] line : lines)
			for (final double[] box : boxes) {
				final double inside = lengthInside(line, box);
				assertTrue(inside <= TOLERANCE, "the connector (" + line[0] + ", " + line[1] + ")->(" + line[2]
						+ ", " + line[3] + ") runs " + inside + "px through the action box at (" + box[0] + ", "
						+ box[1] + ", " + box[2] + "x" + box[3] + ") — it must pass beside it");
			}
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	private static List<double[]> parseLines(String svg) {
		final List<double[]> result = new ArrayList<>();
		final Matcher m = LINE.matcher(svg);
		while (m.find())
			result.add(new double[] { value(m, 1), value(m, 2), value(m, 3), value(m, 4) });
		return result;
	}

	private static List<double[]> parseBoxes(String svg) {
		final List<double[]> result = new ArrayList<>();
		final Matcher m = RECT.matcher(svg);
		while (m.find()) {
			final String attrs = m.group(1);
			final double x = attr(attrs, "x");
			final double y = attr(attrs, "y");
			final double w = attr(attrs, "width");
			final double h = attr(attrs, "height");
			if (w > 0 && h > 0)
				result.add(new double[] { x, y, w, h });
		}
		return result;
	}

	/** Length of the segment lying inside the box, shrunk by {@link #MARGIN} on every side. */
	private static double lengthInside(double[] line, double[] box) {
		final double left = box[0] + MARGIN;
		final double top = box[1] + MARGIN;
		final double right = box[0] + box[2] - MARGIN;
		final double bottom = box[1] + box[3] - MARGIN;
		final double dx = line[2] - line[0];
		final double dy = line[3] - line[1];
		double t0 = 0;
		double t1 = 1;
		final double[] p = { -dx, dx, -dy, dy };
		final double[] q = { line[0] - left, right - line[0], line[1] - top, bottom - line[1] };
		for (int i = 0; i < 4; i++) {
			if (p[i] == 0) {
				if (q[i] < 0)
					return 0;
				continue;
			}
			final double r = q[i] / p[i];
			if (p[i] < 0) {
				if (r > t1)
					return 0;
				if (r > t0)
					t0 = r;
			} else {
				if (r < t0)
					return 0;
				if (r < t1)
					t1 = r;
			}
		}
		if (t1 <= t0)
			return 0;
		return Math.sqrt((t1 - t0) * (t1 - t0) * (dx * dx + dy * dy));
	}

	/** Attribute order differs between a CLI render and a stored reference. */
	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([-0-9.]+)\"").matcher(attrs);
		if (m.find())
			return Double.parseDouble(m.group(1));
		return 0;
	}

	private static double value(Matcher m, int group) {
		return Double.parseDouble(m.group(group));
	}
}