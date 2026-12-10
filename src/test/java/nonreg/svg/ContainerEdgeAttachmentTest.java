package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #2644: an arrow to a container met its border wherever the graphviz anchor of
 * that container happened to sit — on the issue repro, 182px away from the middle of the
 * top edge, right over the nested children. The path is clipped at the border, so the
 * contact has to be slid along that same side to its middle.
 *
 * <p>
 * The test measures both links against the frame they attach to, and the frame comes
 * from the same render, so no coordinate is hard-coded. The head of an arrow stops
 * {@link #HEAD_LENGTH} pixels short of the border to leave room for the arrowhead, the
 * tail sits on it.
 *
 * <p>
 * A second case pins the companion rule: two arrows meeting the same side are stepped
 * aside instead of piling up on the middle — master keeps them 24.5px apart, a naive
 * centering collapsed them to 2.7px.
 *
 * <p>
 * It extends {@link SvekSvgTest}: the fix lives in the graphviz path, and {@link SvgTest}
 * forces smetana, which would measure a different layout and fail on both sides.
 */
class ContainerEdgeAttachmentTest extends SvekSvgTest {

	/** Distance from the middle of the side the arrow has to reach. */
	private static final double TOLERANCE = 2.0;

	/** Length of the arrowhead: the path stops that far before the border. */
	private static final double HEAD_LENGTH = 8.0;

	/** Two arrows on one side have to stay clearly apart. */
	private static final double MIN_GAP = 10.0;

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"cloud \"Kafka Cluster\" as KAFKA", //
			"rectangle \"Flink Jobs\" as FLINK {", //
			"  rectangle \"Session Windowing\"", //
			"  rectangle \"Fraud Detection\"", //
			"}", //
			"rectangle \"Output\" as OUT", //
			"", //
			"KAFKA --> FLINK : events", //
			"FLINK --> OUT : results", //
			"@enduml");

	private static final String SOURCE_TWO_ON_ONE_SIDE = String.join("\n", //
			"@startuml", //
			"left to right direction", //
			"component A", //
			"component B", //
			"rectangle C {", //
			"  rectangle X", //
			"  rectangle Y", //
			"}", //
			"A --> C : one", //
			"B --> C : two", //
			"@enduml");

	private static final Pattern GROUP = Pattern
			.compile("<g ([^>]*class=\"(?:cluster|entity)\"[^>]*)>([\\s\\S]*?)</g>");

	private static final Pattern RECT = Pattern.compile("<rect([^>]*)>");

	private static final Pattern PATH = Pattern.compile("<path[^>]*\\sd=\"([^\"]+)\"");

	private static final Pattern POINT = Pattern.compile("(-?\\d+\\.?\\d*),(-?\\d+\\.?\\d*)");

	@Test
	void arrowsMeetTheContainerInTheMiddleOfTheSide() throws IOException {
		final String svg = render(SOURCE);
		final double[] frame = frame(svg, "FLINK");
		final double middle = (frame[0] + frame[2]) / 2;

		double headX = Double.NaN;
		double tailX = Double.NaN;
		final Matcher m = PATH.matcher(svg);
		while (m.find()) {
			final double[] ends = ends(m.group(1));
			if (Math.abs(ends[3] - frame[1]) <= HEAD_LENGTH && ends[2] >= frame[0] && ends[2] <= frame[2])
				headX = ends[2];
			if (Math.abs(ends[1] - frame[3]) <= TOLERANCE && ends[0] >= frame[0] && ends[0] <= frame[2])
				tailX = ends[0];
		}

		assertTrue(Double.isNaN(headX) == false, "no arrow reaches the top edge of `FLINK`");
		assertTrue(Math.abs(headX - middle) <= TOLERANCE,
				"the arrow into `FLINK` reaches the top edge at x=" + headX + " while the middle of that edge is at x="
						+ middle + " — it aims at the nested children instead of the container");

		assertTrue(Double.isNaN(tailX) == false, "no arrow leaves the bottom edge of `FLINK`");
		assertTrue(Math.abs(tailX - middle) <= TOLERANCE,
				"the arrow leaving `FLINK` starts on the bottom edge at x=" + tailX + " while the middle of that edge "
						+ "is at x=" + middle);
	}

	@Test
	void twoArrowsOnOneSideStayApart() throws IOException {
		final String svg = render(SOURCE_TWO_ON_ONE_SIDE);
		final double[] frame = frame(svg, "C");
		final double left = frame[0];

		final List<Double> contacts = new ArrayList<>();
		final Matcher m = PATH.matcher(svg);
		while (m.find()) {
			final double[] ends = ends(m.group(1));
			if (Math.abs(ends[2] - left) <= HEAD_LENGTH && ends[3] >= frame[1] && ends[3] <= frame[3])
				contacts.add(ends[3]);
		}
		Collections.sort(contacts);
		assertTrue(contacts.size() >= 2, "expected two arrows on the left side of `C`, got " + contacts.size());
		final double gap = contacts.get(contacts.size() - 1) - contacts.get(0);
		assertTrue(gap >= MIN_GAP,
				"the arrows into the same side of `C` land at y=" + contacts.get(0) + " and y="
						+ contacts.get(contacts.size() - 1) + " — they pile up on a single point (" + gap + "px apart)");
	}

	/** First point and last point of a path: {x1, y1, x2, y2}. */
	private static double[] ends(String d) {
		double[] first = null;
		double[] last = null;
		final Matcher m = POINT.matcher(d);
		while (m.find()) {
			final double[] p = { Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)) };
			if (first == null)
				first = p;
			last = p;
		}
		assertTrue(first != null && last != null, "empty path " + d);
		return new double[] { first[0], first[1], last[0], last[1] };
	}

	/** Left, top, right, bottom of the frame of that qualified name. */
	private static double[] frame(String svg, String qualifiedName) {
		final Matcher m = GROUP.matcher(svg);
		final Pattern name = Pattern.compile("data-qualified-name=\"([^\"]+)\"");
		while (m.find()) {
			final Matcher n = name.matcher(m.group(1));
			if (n.find() && qualifiedName.equals(n.group(1))) {
				final Matcher r = RECT.matcher(m.group(2));
				assertTrue(r.find(), "no frame for " + qualifiedName);
				final double x = attr(r.group(1), "x");
				final double y = attr(r.group(1), "y");
				return new double[] { x, y, x + attr(r.group(1), "width"), y + attr(r.group(1), "height") };
			}
		}
		assertTrue(false, qualifiedName + " not found in the SVG");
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