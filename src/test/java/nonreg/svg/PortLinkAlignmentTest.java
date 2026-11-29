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
 * Issue #1236: in left-to-right mode the lines between two components must come
 * out horizontal.
 * <p>
 * A port whose label is short was emitted as a plain {@code shape=rect} node
 * while a port with a long label became a {@code shape=plaintext} label table.
 * The two node kinds have different heights inside graphviz (12px against about
 * 36px), so the vertical step between the ports of one container differed from
 * the step of the other — 47px against 71px on the issue repro — and two of the
 * three connecting lines came out slanted by 12px. Emitting the label table for
 * every port gives both containers the same step.
 */
class PortLinkAlignmentTest extends SvekSvgTest {

	private static final String SOURCE = String.join("\n", //
			"@startuml", //
			"left to right direction", //
			"component A {", //
			"  portout \"name\"", //
			"  portout \"longerName\"", //
			"  portout \"longestFooBarName\"", //
			"}", //
			"component B {", //
			"  portin \"destName\"", //
			"  portin \"longerDestName\"", //
			"  portin \"longestFooBarDestName\"", //
			"}", //
			"name --> destName", //
			"longerName --> longerDestName", //
			"longestFooBarName --> longestFooBarDestName", //
			"@enduml");

	private static final String[][] LINKS = { //
			{ "A.name", "B.destName" }, //
			{ "A.longerName", "B.longerDestName" }, //
			{ "A.longestFooBarName", "B.longestFooBarDestName" } };

	@Test
	void connectingLinesAreHorizontal() throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(SOURCE).outputImage(os, new FileFormatOption(FileFormat.SVG));
		final String svg = new String(os.toByteArray(), UTF_8);

		for (String[] link : LINKS) {
			final double dy = centerY(svg, link[1]) - centerY(svg, link[0]);
			assertTrue(Math.abs(dy) <= 1,
					"the line " + Arrays.toString(link) + " must be horizontal, dy=" + dy);
		}
	}

	private static double centerY(String svg, String name) {
		final Matcher m = Pattern
				.compile("<g class=\"entity\"[^>]*data-qualified-name=\"" + Pattern.quote(name) + "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(m.find(), "entity " + name + " not found");
		final Matcher r = Pattern.compile("<rect([^>]*)/?>").matcher(m.group(1));
		assertTrue(r.find(), "no marker rect inside " + name);
		final double y = attr(r.group(1), "y");
		return y + attr(r.group(1), "height") / 2;
	}

	// Attribute order differs between the reference files and a raw CLI render,
	// so every lookup parses the tag instead of matching a fixed order.
	private static double attr(String attrs, String name) {
		final Matcher m = Pattern.compile(name + "=\"([0-9.-]+)\"").matcher(attrs);
		assertTrue(m.find(), "attribute " + name + " not found in " + attrs);
		return Double.parseDouble(m.group(1));
	}
}
