package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.klimt.font.StringBounder;

import javax.imageio.ImageIO;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

class TimingCompactModeTest {

	static Stream<String> declarations() {
		return Stream.of(
				"clock \"Signal\" as S with period 50",
				"clock \"Signal\" as S with period 50 pulse 15 offset 10",
				"binary \"Signal\" as S",
				"concise \"Signal\" as S",
				"rectangle \"Signal\" as S",
				"robust \"Signal\" as S",
				"analog \"Signal\" as S",
				"digital \"Signal\" as S");
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void localCompactRendersLikeGlobalCompact(String declaration) throws IOException {
		// Global mode also hides the outer diagram border. Set it after the local
		// declaration so both images have the same border without changing that player.
		assertSamePixels(source("compact " + declaration + "\nmode compact", ""), source(declaration, "mode compact\n"));
		final String longTitle = declaration.replace("Signal", "A long signal title\\nwith a second line");
		assertSamePixels(source("compact " + longTitle + "\nmode compact", ""), source(longTitle, "mode compact\n"));
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void localCompactLeavesOtherSignalsInNormalMode(String declaration) {
		final TimingDiagram diagram = diagram(source("compact " + declaration + "\nbinary \"Neighbour\" as N", ""));
		assertTrue(diagram.getPlayer("S").isCompact());
		assertFalse(diagram.getPlayer("N").isCompact());
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void normalAndGlobalModesRemainDistinct(String declaration) {
		assertFalse(diagram(source(declaration, "")).getPlayer("S").isCompact());
		assertTrue(diagram(source(declaration, "mode compact\n")).getPlayer("S").isCompact());
		assertTrue(diagram(source("compact " + declaration, "mode compact\n")).getPlayer("S").isCompact());
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void thicknessDefaultsAndOverridesReachRenderedWaveforms(String declaration) throws IOException {
		final String type = declaration.substring(0, declaration.indexOf(' '));
		for (String mode : new String[] { "normal", "local", "global" }) {
			final String declared = mode.equals("local") ? "compact " + declaration : declaration;
			final String global = mode.equals("global") ? "mode compact\n" : "";
			for (double thickness : new double[] { 2, 3.5 }) {
				final String style = "<style>\ntimingDiagram {\n" + type
						+ " {\nLineColor #123456\n"
						+ (thickness == 2 ? "" : "LineThickness 3.5\n") + "}\n}\n</style>\n";
				final String input = source(declared, style + global);
				assertEquals(thickness, diagram(input).getPlayer("S").getStyle().getStroke().getThickness());
				assertStroke(svg(input), "#123456", thickness);
			}
		}
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void mixedNeighboursKeepNormalFramesInEitherOrder(String declaration) throws IOException {
		final String neighbour = declaration.replace("Signal", "Neighbour").replace("as S", "as N");
		for (boolean normalFirst : new boolean[] { false, true }) {
			final String rows = normalFirst ? neighbour + "\ncompact " + declaration
					: "compact " + declaration + "\n" + neighbour;
			final String input = source(rows, "").replace("@100", "N is 0\n@100")
					.replace("@300", "N is 1\n@300");
			// Clocks generate their own states.
			final String valid = declaration.startsWith("clock ")
					? input.replace("N is 0\n", "").replace("N is 1\n", "") : input;
			final TimingDiagram mixed = diagram(valid);
			final StringBounder bounder = FileFormat.PNG.getDefaultStringBounder();
			assertTrue(mixed.getPlayer("S").isCompact());
			assertFalse(mixed.getPlayer("N").isCompact());
			assertEquals(diagram(source(declaration.replace("Signal", "Neighbour"), ""))
					.getPlayer("S").getFrameHeight(bounder), mixed.getPlayer("N").getFrameHeight(bounder));
			assertEquals(2, mixed.getPlayer("N").getStyle().getStroke().getThickness());
			svg(valid);
		}
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void localCompactPreservesBorderWhileGlobalCompactHidesIt(String declaration) throws IOException {
		final String style = "<style>\ntimingDiagram {\nLineColor #654321\n}\n</style>\n";
		final String local = svg(source("compact " + declaration, style));
		assertTrue(solidVerticalFrameLines(local) >= 2);
		final String global = svg(source(declaration, style + "mode compact\n"));
		assertEquals(solidVerticalFrameLines(global) + 2, solidVerticalFrameLines(local));
	}

	private static int solidVerticalFrameLines(String svg) {
		final Matcher lines = Pattern.compile("<line[^>]*>").matcher(svg.toLowerCase());
		int count = 0;
		while (lines.find()) {
			final String line = lines.group();
			if (!line.contains("stroke:#654321;stroke-width:0.5;") || line.contains("stroke-dasharray"))
				continue;
			final Matcher x1 = Pattern.compile("x1=\"([^\"]+)\"").matcher(line);
			final Matcher x2 = Pattern.compile("x2=\"([^\"]+)\"").matcher(line);
			if (x1.find() && x2.find() && x1.group(1).equals(x2.group(1)))
				count++;
		}
		return count;
	}

	private static String svg(String source) throws IOException {
		diagram(source);
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, new FileFormatOption(FileFormat.SVG));
		return output.toString("UTF-8");
	}

	private static void assertStroke(String svg, String color, double thickness) {
		final Matcher strokes = Pattern.compile("stroke:" + color + ";stroke-width:([0-9.]+)")
				.matcher(svg.toLowerCase());
		int count = 0;
		while (strokes.find()) {
			assertEquals(thickness, Double.parseDouble(strokes.group(1)));
			count++;
		}
		assertTrue(count > 0, "No rendered strokes found for " + color);
	}

	private static String source(String declaration, String mode) {
		final boolean clock = declaration.startsWith("clock ") || declaration.startsWith("compact clock ");
		return "@startuml\n" + mode + declaration + "\n@0\n" + (clock ? "" : "S is 0\n")
				+ "@100\n" + (clock ? "" : "S is 1\n") + "@300\n" + (clock ? "" : "S is 0\n") + "@enduml\n";
	}

	private static TimingDiagram diagram(String source) {
		final SourceStringReader reader = new SourceStringReader(source);
		assertEquals(1, reader.getBlocks().size());
		assertTrue(reader.getBlocks().get(0).getDiagram() instanceof TimingDiagram);
		return (TimingDiagram) reader.getBlocks().get(0).getDiagram();
	}

	private static BufferedImage render(String source) throws IOException {
		diagram(source);
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, new FileFormatOption(FileFormat.PNG));
		final BufferedImage image = ImageIO.read(new ByteArrayInputStream(output.toByteArray()));
		assertNotNull(image, "PNG output must decode successfully");
		return image;
	}

	private static void assertSamePixels(String local, String global) throws IOException {
		final BufferedImage actual = render(local);
		final BufferedImage expected = render(global);
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
		assertArrayEquals(expected.getRGB(0, 0, expected.getWidth(), expected.getHeight(), null, 0, expected.getWidth()),
				actual.getRGB(0, 0, actual.getWidth(), actual.getHeight(), null, 0, actual.getWidth()));
	}

}
