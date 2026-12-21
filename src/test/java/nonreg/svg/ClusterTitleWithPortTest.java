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
 * Issue #1441: a nested element must not be laid out over its parent's title.
 * <p>
 * PlantUML draws the cluster title itself at the top of the cluster box, so the
 * room for it has to be reserved by graphviz at the very same place. When the
 * cluster holds ports the title travelled on the za node instead, and printRanks
 * links that node to the portouts — reserving the band at the bottom while the
 * title is drawn at the top (31.5 x 12.6px of overlap on the issue repro).
 */
class ClusterTitleWithPortTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"node node{", //
			"    component comp12{", //
			"        component comp123{", //
			"            portout compPort", //
			"            component comp1234{", //
			"            }", //
			"        }", //
			"    }", //
			"}", //
			"@enduml");

	@Test
	void nestedElementDoesNotCoverTheParentTitle() throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(SOURCE).outputImage(os, new FileFormatOption(FileFormat.SVG));
		final String svg = new String(os.toByteArray(), UTF_8);

		final double[] title = textBox(svg, "comp123");
		final double[] child = groupRect(svg, "node.comp12.comp123.comp1234");
		final double w = Math.min(title[2], child[2]) - Math.max(title[0], child[0]);
		final double h = Math.min(title[3], child[3]) - Math.max(title[1], child[1]);
		assertTrue(w <= 0 || h <= 0,
				"the nested element must not cover the parent title: title=" + Arrays.toString(title) + " child="
						+ Arrays.toString(child) + " overlap=" + String.format("%.1fx%.1f", Math.max(w, 0),
								Math.max(h, 0)));
	}

	// Attribute order differs between the reference files and a raw CLI render,
	// so every lookup parses the tag instead of matching a fixed order.
	private static double[] textBox(String svg, String text) {
		final Matcher m = Pattern.compile("<text([^>]*)>" + Pattern.quote(text) + "</text>").matcher(svg);
		assertTrue(m.find(), "title text " + text + " not found");
		final double x = attr(m.group(1), "x");
		final double y = attr(m.group(1), "y");
		final double len = attr(m.group(1), "textLength");
		final double fs = attr(m.group(1), "font-size");
		return new double[] { x, y - fs * 0.85, x + len, y + fs * 0.15 };
	}

	private static double[] groupRect(String svg, String name) {
		final Matcher g = Pattern
				.compile("<g class=\"[^\"]*\"[^>]*data-qualified-name=\"" + Pattern.quote(name) + "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(g.find(), "group " + name + " not found");
		double best = -1;
		double[] result = null;
		final Matcher r = Pattern.compile("<rect([^>]*)/?>").matcher(g.group(1));
		while (r.find()) {
			final double[] box = rectBox(r.group(1));
			final double area = (box[2] - box[0]) * (box[3] - box[1]);
			if (area > best) {
				best = area;
				result = box;
			}
		}
		assertTrue(result != null, "no rect inside " + name);
		return result;
	}

	private static double[] rectBox(String attrs) {
		return new double[] { attr(attrs, "x"), attr(attrs, "y"), attr(attrs, "x") + attr(attrs, "width"),
				attr(attrs, "y") + attr(attrs, "height") };
	}

	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([0-9.-]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}
