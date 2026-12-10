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
 * Issue #1636: with {@code !pragma useVerticalIf on} and a {@code kill} on the first
 * branch, the route to whatever follows the if/elseif is broken — the else arm stops in
 * mid-air instead of joining the gutter that leads to the rest of the diagram.
 *
 * <p>
 * The check is the defect itself, stated without a single coordinate: every connector
 * endpoint must land on another drawn shape (a connector, a box, the decision diamond)
 * within {@link #SUPPORT} pixels. Arrowheads do not count as a support — otherwise the
 * broken end would be held up by the arrow of its own segment — and neither does the
 * segment the endpoint belongs to.
 *
 * <p>
 * Coordinates are deliberately not asserted: the route moves with the coordinate
 * compressor, but a segment hanging in the air does not depend on where it hangs.
 */
class ActivityRouteTest extends SvgTest {

	/** Tolerance for the endpoint landing on its target. Measured: broken = 12px and 68px. */
	private static final double SUPPORT = 2.0;

	/** An arrowhead is at most this size in both directions; bigger polygons are boxes. */
	private static final double ARROW = 14.0;

	private static final Pattern LINE = Pattern.compile(
			"<line x1=\"([-0-9.]+)\" y1=\"([-0-9.]+)\" x2=\"([-0-9.]+)\" y2=\"([-0-9.]+)\"");

	private static final Pattern POLYGON = Pattern.compile("<polygon points=\"([^\"]+)\"");

	private static final Pattern RECT = Pattern.compile("<rect([^>]*)>");

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"!pragma useVerticalIf on", //
			":\"\"incorrect render. useVerticalIf on\"\";", //
			"if (try once) then (Yes)", //
			"    #chartreuse:success 1;", //
			"    kill", //
			"(No) elseif (try twice) then (No)", //
			"    if (try one last time) then (Yes)", //
			"        #chartreuse:success 2;", //
			"        kill", //
			"    else (No)", //
			"        #pink:failed;", //
			"    endif", //
			"else", //
			"endif", //
			":Go Home;", //
			"@enduml");

	/** The same defect reported in the issue thread, with a while loop and a break. */
	private static final String SOURCE_WHILE = String.join("\n", //
			"@startuml", //
			"!pragma useVerticalIf on", //
			"while (While loop)", //
			":\"\"incorrect render. useVerticalIf on\"\";", //
			"if (try once) then (Yes)", //
			"    #palegreen:success 1;", //
			"    kill", //
			"(No) elseif (try twice) then (No)", //
			"    if (try one last time) then (Yes)", //
			"        #palegreen:success 2;", //
			"        kill", //
			"    else (No)", //
			"        #pink:failed;", //
			"        -[#red]->", //
			"    endif", //
			"else", //
			"break", //
			"endif", //
			"-[#red]->", //
			"endwhile", //
			":Go Home;", //
			"@enduml");

	@Test
	void killOnTheFirstBranchKeepsTheRoute() throws IOException {
		assertNoRouteEndsInMidAir(SOURCE);
	}

	@Test
	void killInsideAWhileLoopKeepsTheRoute() throws IOException {
		assertNoRouteEndsInMidAir(SOURCE_WHILE);
	}

	private static void assertNoRouteEndsInMidAir(String source) throws IOException {
		final String svg = render(source);
		final List<Segment> lines = parseLines(svg);
		assertTrue(lines.size() > 1, "no connector drawn at all");
		for (int i = 0; i < lines.size(); i++)
			lines.get(i).owner = i;

		final List<Segment> shapes = new ArrayList<>(lines);
		shapes.addAll(parseRects(svg));
		shapes.addAll(parseBoxes(svg));

		for (final Segment line : lines) {
			land(line.x1, line.y1, line, shapes);
			land(line.x2, line.y2, line, shapes);
		}
	}

	private static void land(double x, double y, Segment own, List<Segment> shapes) {
		double best = Double.MAX_VALUE;
		String found = "";
		for (final Segment shape : shapes) {
			if (shape.owner == own.owner)
				continue;
			final double distance = shape.distanceTo(x, y);
			if (distance < best) {
				best = distance;
				found = shape.name;
			}
		}
		assertTrue(best <= SUPPORT, "the route ends in mid-air: the segment " + own.name + " stops at (" + x
				+ ", " + y + ") and the nearest drawn shape (" + found + ") is " + best + "px away");
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	private static List<Segment> parseLines(String svg) {
		final List<Segment> result = new ArrayList<>();
		final Matcher m = LINE.matcher(svg);
		while (m.find())
			result.add(new Segment("line " + m.group(1) + "," + m.group(2) + " -> " + m.group(3) + "," + m.group(4),
					value(m, 1), value(m, 2), value(m, 3), value(m, 4)));
		return result;
	}

	private static List<Segment> parseRects(String svg) {
		final List<Segment> result = new ArrayList<>();
		final Matcher m = RECT.matcher(svg);
		while (m.find()) {
			final String attrs = m.group(1);
			final double x = attr(attrs, "x");
			final double y = attr(attrs, "y");
			final double w = attr(attrs, "width");
			final double h = attr(attrs, "height");
			if (w <= 0 || h <= 0)
				continue;
			addBox(result, "box", x, y, x + w, y + h);
		}
		return result;
	}

	private static List<Segment> parseBoxes(String svg) {
		final List<Segment> result = new ArrayList<>();
		final Matcher m = POLYGON.matcher(svg);
		while (m.find()) {
			final List<Double> numbers = numbers(m.group(1));
			final List<double[]> points = new ArrayList<>();
			for (int i = 0; i + 1 < numbers.size(); i += 2)
				points.add(new double[] { numbers.get(i), numbers.get(i + 1) });
			if (points.size() < 3)
				continue;
			double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
			double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
			for (final double[] p : points) {
				minX = Math.min(minX, p[0]);
				maxX = Math.max(maxX, p[0]);
				minY = Math.min(minY, p[1]);
				maxY = Math.max(maxY, p[1]);
			}
			if (maxX - minX <= ARROW && maxY - minY <= ARROW)
				continue;
			for (int i = 0; i < points.size(); i++) {
				final double[] p = points.get(i);
				final double[] q = points.get((i + 1) % points.size());
				result.add(new Segment("box", p[0], p[1], q[0], q[1]));
			}
		}
		return result;
	}

	private static void addBox(List<Segment> out, String name, double x1, double y1, double x2, double y2) {
		out.add(new Segment(name, x1, y1, x2, y1));
		out.add(new Segment(name, x2, y1, x2, y2));
		out.add(new Segment(name, x2, y2, x1, y2));
		out.add(new Segment(name, x1, y2, x1, y1));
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

	private static List<Double> numbers(String points) {
		final List<Double> result = new ArrayList<>();
		for (final String token : points.split("[,\\s]+"))
			if (token.length() > 0)
				result.add(Double.parseDouble(token));
		return result;
	}

	private static class Segment {
		private final String name;
		private final double x1, y1, x2, y2;
		private int owner = -1;

		Segment(String name, double x1, double y1, double x2, double y2) {
			this.name = name;
			this.x1 = x1;
			this.y1 = y1;
			this.x2 = x2;
			this.y2 = y2;
		}

		double distanceTo(double px, double py) {
			final double dx = x2 - x1;
			final double dy = y2 - y1;
			if (dx == 0 && dy == 0)
				return Math.hypot(px - x1, py - y1);
			double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
			if (t < 0)
				t = 0;
			if (t > 1)
				t = 1;
			return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
		}
	}
}