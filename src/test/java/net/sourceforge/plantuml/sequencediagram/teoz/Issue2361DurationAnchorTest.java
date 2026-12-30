package net.sourceforge.plantuml.sequencediagram.teoz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

// https://github.com/plantuml/plantuml/issues/2361
class Issue2361DurationAnchorTest {

	private static final String SOURCE_SLANTED = "@startuml\n!pragma teoz true\nparticipant Alice\nparticipant Bob\n"
			+ "{start} Alice ->(20) Bob : request\n{end} Bob ->(20) Alice : response\n{start} <-> {end} : some time\n@enduml\n";

	private static final String SOURCE_PLAIN = "@startuml\n!pragma teoz true\nparticipant Alice\nparticipant Bob\n"
			+ "{start} Alice -> Bob : request\n{end} Bob -> Alice : response\n{start} <-> {end} : some time\n@enduml\n";

	private static final Pattern ARROW_LINE = Pattern.compile(
			"<line x1=\"([0-9.]+)\" y1=\"([0-9.]+)\" x2=\"([0-9.]+)\" y2=\"([0-9.]+)\" style=\"stroke:#181818;stroke-width:1;\"/>");

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, new FileFormatOption(FileFormat.SVG));
		return output.toString(StandardCharsets.UTF_8);
	}

	// The duration arrow must not cross the slanted request and must reach the
	// response: its top sits at the request's lowest drawn point (the slanted
	// receiving end) and its bottom at the response's departure height.
	@Test
	void durationClearsTheSlantedRequestAndReachesTheResponse() throws IOException {
		final String svg = render(SOURCE_SLANTED);
		final double[] duration = verticalLine(svg);
		final double requestMaxY = requestMaxY(svg);
		final double responseMin = responseMinY(svg);
		assertTrue(duration[0] >= requestMaxY - 0.5,
				"the duration top (" + duration[0] + ") must not sit above the request's lowest point (" + requestMaxY
						+ ")");
		assertEquals(responseMin - 2, duration[1], 1.0,
				"the duration bottom must reach the response's departure height");
	}

	// Control: without a slant the duration already spans request+2 .. response-2.
	@Test
	void durationSpansTheMessagesWithoutSlant() throws IOException {
		final String svg = render(SOURCE_PLAIN);
		final double[] duration = verticalLine(svg);
		final double requestY = minArrowY(svg);
		final double responseY = responseMinY(svg);
		assertEquals(requestY + 2, duration[0], 1.0, "the duration top should sit 2px below the request");
		assertEquals(responseY - 2, duration[1], 1.0, "the duration bottom should sit 2px above the response");
	}

	// The only strictly vertical plain arrow line: the duration arrow.
	private double[] verticalLine(String svg) {
		final Matcher m = ARROW_LINE.matcher(svg);
		double[] line = null;
		while (m.find()) {
			final double x1 = Double.parseDouble(m.group(1));
			final double x2 = Double.parseDouble(m.group(3));
			if (Math.abs(x1 - x2) < 0.01) {
				final double y1 = Double.parseDouble(m.group(2));
				final double y2 = Double.parseDouble(m.group(4));
				if (line == null || Math.abs(y2 - y1) > line[1] - line[0])
					line = new double[] { Math.min(y1, y2), Math.max(y1, y2) };
			}
		}
		assertTrue(line != null, "no vertical duration line found in the SVG");
		return line;
	}

	private double minArrowY(String svg) {
		final Matcher m = ARROW_LINE.matcher(svg);
		double min = Double.MAX_VALUE;
		while (m.find())
			min = Math.min(min, Math.min(Double.parseDouble(m.group(2)), Double.parseDouble(m.group(4))));
		assertTrue(min < Double.MAX_VALUE, "no arrow line found in the SVG");
		return min;
	}

	// The request is the message starting at the diagram's first height: its
	// lowest drawn point is the slanted receiving end.
	private double requestMaxY(String svg) {
		final double firstY = minArrowY(svg);
		final Matcher m = ARROW_LINE.matcher(svg);
		double max = -Double.MAX_VALUE;
		while (m.find()) {
			final double y1 = Double.parseDouble(m.group(2));
			final double y2 = Double.parseDouble(m.group(4));
			if (Math.abs(Math.min(y1, y2) - firstY) < 0.5)
				max = Math.max(max, Math.max(y1, y2));
		}
		assertTrue(max > -Double.MAX_VALUE, "no request line found in the SVG");
		return max;
	}

	// The response is the other message: its smallest drawn y is its departure.
	private double responseMinY(String svg) {
		final double firstY = minArrowY(svg);
		final Matcher m = ARROW_LINE.matcher(svg);
		double min = Double.MAX_VALUE;
		boolean found = false;
		while (m.find()) {
			final double x1 = Double.parseDouble(m.group(1));
			final double x2 = Double.parseDouble(m.group(3));
			final double y1 = Double.parseDouble(m.group(2));
			final double y2 = Double.parseDouble(m.group(4));
			if (Math.abs(x1 - x2) < 0.01)
				continue; // the vertical duration line
			if (Math.abs(Math.min(y1, y2) - firstY) < 0.5)
				continue; // the request
			min = Math.min(min, Math.min(y1, y2));
			found = true;
		}
		assertTrue(found, "no response line found in the SVG");
		return min;
	}

}
