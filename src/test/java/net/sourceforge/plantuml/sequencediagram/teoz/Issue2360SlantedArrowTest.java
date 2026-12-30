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

// https://github.com/plantuml/plantuml/issues/2360
class Issue2360SlantedArrowTest {

	private static final String SOURCE_SLANTED = "@startuml\n!pragma teoz true\nparticipant Alice\nparticipant Bob\n"
			+ "Alice ->(20) Bob : request\nactivate Bob\nBob ->(20) Alice : response\ndeactivate Bob\n@enduml\n";

	private static final String SOURCE_PLAIN = "@startuml\nparticipant Alice\nparticipant Bob\n"
			+ "Alice -> Bob : request\nactivate Bob\nBob -> Alice : response\ndeactivate Bob\n@enduml\n";

	private static final Pattern ACTIVATION_BOX = Pattern
			.compile("<rect x=\"([0-9.]+)\" y=\"([0-9.]+)\" width=\"10\" height=\"([0-9.]+)\" fill=\"#FFF\"");
	private static final Pattern ARROW_LINE = Pattern.compile(
			"<line x1=\"[0-9.]+\" y1=\"([0-9.]+)\" x2=\"[0-9.]+\" y2=\"([0-9.]+)\" style=\"stroke:#181818;stroke-width:1;\"/>");

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, new FileFormatOption(FileFormat.SVG));
		return output.toString(StandardCharsets.UTF_8);
	}

	// The activation box of Bob (the emitting side of the slanted response) must
	// not extend past the point where the response leaves Bob's lifeline.
	@Test
	void activationBoxEndsWhereSlantedResponseLeavesTheEmitter() throws IOException {
		final String svg = render(SOURCE_SLANTED);
		final double[] box = activationBox(svg);
		final double responseYOnBob = minArrowY(lastArrowYs(svg));
		final double responseYOnAlice = maxArrowY(lastArrowYs(svg));
		assertTrue(responseYOnAlice - responseYOnBob > 10,
				"the response should be slanted, got " + responseYOnBob + " -> " + responseYOnAlice);
		assertEquals(responseYOnBob, box[1] + box[2], 2.0,
				"activation box bottom should be at the response departure y on Bob's side");
	}

	// Control: without a slant the box already ends at the response height.
	@Test
	void activationBoxEndsAtResponseHeightWithoutSlant() throws IOException {
		final String svg = render(SOURCE_PLAIN);
		final double[] box = activationBox(svg);
		final double[] response = lastArrowYs(svg);
		assertEquals(minArrowY(response), box[1] + box[2], 2.0,
				"activation box bottom should be at the response y");
		assertEquals(maxArrowY(response), box[1] + box[2], 2.0,
				"without slant both arrow ends are at the response y");
	}

	// Control: after a slanted arrival, the box still starts where the request
	// reaches Bob (the receiving side of the slanted request).
	@Test
	void activationBoxStartsWhereSlantedRequestReachesTheReceiver() throws IOException {
		final String svg = render(SOURCE_SLANTED);
		final double[] box = activationBox(svg);
		final double[] request = firstArrowYs(svg);
		assertTrue(maxArrowY(request) - minArrowY(request) > 10, "the request should be slanted");
		assertEquals(maxArrowY(request), box[1], 2.0,
				"activation box top should be at the request arrival y on Bob's side");
	}

	// The white activation box of the only activated participant.
	private double[] activationBox(String svg) {
		final Matcher m = ACTIVATION_BOX.matcher(svg);
		assertTrue(m.find(), "no activation box found in the SVG");
		return new double[] { Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)),
				Double.parseDouble(m.group(3)) };
	}

	private double[] firstArrowYs(String svg) {
		final Matcher m = ARROW_LINE.matcher(svg);
		assertTrue(m.find(), "no arrow line found in the SVG");
		return new double[] { Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)) };
	}

	private double[] lastArrowYs(String svg) {
		final Matcher m = ARROW_LINE.matcher(svg);
		double[] ys = null;
		while (m.find())
			ys = new double[] { Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)) };
		assertTrue(ys != null, "no arrow line found in the SVG");
		return ys;
	}

	private double minArrowY(double[] ys) {
		return Math.min(ys[0], ys[1]);
	}

	private double maxArrowY(double[] ys) {
		return Math.max(ys[0], ys[1]);
	}

}
