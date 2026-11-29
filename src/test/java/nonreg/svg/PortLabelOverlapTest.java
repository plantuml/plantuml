package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #1068: the labels of neighbouring ports must not overlap.
 * <p>
 * The dot pipeline reserves room for a port label with a label table, but
 * Smetana sized the node from the 12x12 marker alone, so six ports of one
 * container were laid out 34px apart while their labels are 53px wide — every
 * neighbouring pair overlapped (up to 37.5px). Widening the Smetana node up to
 * the measured label width pushes the neighbours apart.
 * <p>
 * Only Smetana is asserted here: dot and kermor were already clean on the issue
 * repro.
 */
class PortLabelOverlapTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"!pragma layout smetana", //
			"[thing1Comp]", //
			"[thing2Comp]", //
			"[thing3Comp]", //
			"node core {", //
			"  portin thing1Port", //
			"  portin thing2Port", //
			"  portin thing3Port", //
			"  portout thing41", //
			"  portout thing52", //
			"  portout thing63", //
			"}", //
			"[thing4Comp]", //
			"[thing5Comp]", //
			"[thing6Comp]", //
			"[thing1Comp] --> thing1Port", //
			"[thing2Comp] --> thing2Port", //
			"[thing3Comp] --> thing3Port", //
			"thing41 --> [thing4Comp]", //
			"thing52 --> [thing5Comp]", //
			"thing63 --> [thing6Comp]", //
			"@enduml");

	@Test
	void portLabelsDoNotOverlap() throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(SOURCE).outputImage(os, new FileFormatOption(FileFormat.SVG));
		final String svg = new String(os.toByteArray(), UTF_8);

		final List<String> ports = new ArrayList<>();
		final Matcher m = Pattern
				.compile("<g class=\"entity\"[^>]*data-qualified-name=\"(core\\.[^\"]+)\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		while (m.find())
			ports.add(m.group(1));

		assertTrue(ports.size() >= 6, "expected the six ports of core, found " + ports);
		for (int i = 0; i < ports.size(); i++)
			for (int j = i + 1; j < ports.size(); j++) {
				final double[] a = labelBox(svg, ports.get(i));
				final double[] b = labelBox(svg, ports.get(j));
				final double w = Math.min(a[2], b[2]) - Math.max(a[0], b[0]);
				final double h = Math.min(a[3], b[3]) - Math.max(a[1], b[1]);
				assertTrue(w <= 0 || h <= 0,
						"labels of " + ports.get(i) + " and " + ports.get(j) + " overlap: " + String.format("%.1fx%.1f",
								Math.max(w, 0), Math.max(h, 0))
								+ " " + Arrays.toString(a) + " " + Arrays.toString(b));
			}
	}

	// Attribute order differs between the reference files and a raw CLI render,
	// so every lookup parses the tag instead of matching a fixed order.
	private static double[] labelBox(String svg, String name) {
		final Matcher m = Pattern
				.compile("<g class=\"entity\"[^>]*data-qualified-name=\"" + Pattern.quote(name)
						+ "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(m.find(), "entity " + name + " not found");
		final Matcher t = Pattern.compile("<text([^>]*)>([^<]*)</text>").matcher(m.group(1));
		assertTrue(t.find(), "no label inside " + name);
		final double x = attr(t.group(1), "x");
		final double y = attr(t.group(1), "y");
		final double fs = attr(t.group(1), "font-size");
		final double len = attrOr(t.group(1), "textLength", t.group(2).length() * fs * 0.6);
		return new double[] { x, y - fs * 0.85, x + len, y + fs * 0.15 };
	}

	private static double attrOr(String attrs, String name, double def) {
		final Matcher m = Pattern.compile(name + "=\"([0-9.-]+)\"").matcher(attrs);
		return m.find() ? Double.parseDouble(m.group(1)) : def;
	}

	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([0-9.-]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}
