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
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.klimt.font.StringBounder;

class TimingCompactModeTest {

	private static final String GLOBAL_COMPACT = "mode compact\n";

	private static final double DEFAULT_THICKNESS = 2.0;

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
		assertSamePixels(source("", "compact " + declaration, GLOBAL_COMPACT), source(GLOBAL_COMPACT, declaration));
		final String longTitle = declaration.replace("Signal", "A long signal title\\nwith a second line");
		assertSamePixels(source("", "compact " + longTitle, GLOBAL_COMPACT), source(GLOBAL_COMPACT, longTitle));
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void localCompactLeavesOtherSignalsInNormalMode(String declaration) {
		final TimingDiagram diagram = diagram(source("", "compact " + declaration, "binary \"Neighbour\" as N"));
		assertTrue(diagram.getPlayer("S").isCompact());
		assertFalse(diagram.getPlayer("N").isCompact());
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void normalAndGlobalModesRemainDistinct(String declaration) {
		assertFalse(diagram(source("", declaration)).getPlayer("S").isCompact());
		assertTrue(diagram(source(GLOBAL_COMPACT, declaration)).getPlayer("S").isCompact());
		assertTrue(diagram(source(GLOBAL_COMPACT, "compact " + declaration)).getPlayer("S").isCompact());
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void thicknessDefaultsAndOverridesReachRenderedWaveforms(String declaration) throws IOException {
		final String type = declaration.substring(0, declaration.indexOf(' '));
		final String[][] modes = { { "", declaration }, { "", "compact " + declaration },
				{ GLOBAL_COMPACT, declaration } };
		for (String[] mode : modes) {
			// The color only marks the strokes of this participant type in the SVG.
			final String byDefault = source(waveformStyle(type, null) + mode[0], mode[1]);
			assertWaveformThickness(byDefault, DEFAULT_THICKNESS);
			final String overridden = source(waveformStyle(type, "3.5") + mode[0], mode[1]);
			assertWaveformThickness(overridden, 3.5);
		}
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void mixedNeighboursKeepNormalFramesInEitherOrder(String declaration) throws IOException {
		final String compactRow = "compact " + declaration;
		final String normalRow = declaration.replace("\"Signal\" as S", "\"Neighbour\" as N");
		final StringBounder bounder = FileFormat.PNG.getDefaultStringBounder();
		final Player alone = diagram(source("", normalRow)).getPlayer("N");

		for (boolean normalFirst : new boolean[] { false, true }) {
			final String input = normalFirst ? source("", normalRow, compactRow) : source("", compactRow, normalRow);
			final TimingDiagram mixed = diagram(input);
			assertTrue(mixed.getPlayer("S").isCompact());
			final Player neighbour = mixed.getPlayer("N");
			assertFalse(neighbour.isCompact());
			assertEquals(alone.getFrameHeight(bounder), neighbour.getFrameHeight(bounder));
			assertEquals(DEFAULT_THICKNESS, neighbour.getStyle().getStroke().getThickness());
			// The mixed layout must render too, not only parse.
			render(input);
		}
	}

	@ParameterizedTest
	@MethodSource("declarations")
	void localCompactKeepsTheDiagramBorderButDropsTheSeparator(String declaration) throws Exception {
		final List<Line> normal = lines(svg(source("", declaration)));
		final double left = minX(normal);
		final double right = maxX(normal);
		// A normal player draws a separator across the whole frame...
		assertTrue(hasHorizontal(normal, left, right), "normal mode must draw the separator");

		// ...a locally compact one does not, but the diagram border stays.
		final List<Line> local = lines(svg(source("", "compact " + declaration)));
		assertFalse(hasHorizontal(local, left, right), "local compact must not draw the separator");
		assertTrue(hasVertical(local, left), "local compact must keep the left border");
		assertTrue(hasVertical(local, right), "local compact must keep the right border");

		// Only the global mode hides the border.
		final List<Line> global = lines(svg(source(GLOBAL_COMPACT, declaration)));
		assertFalse(hasVertical(global, left), "global compact must hide the left border");
		assertFalse(hasVertical(global, right), "global compact must hide the right border");
	}

	/**
	 * Builds a diagram with the given header and declarations. Every participant
	 * other than a clock (which generates its own states) gets the same three
	 * state changes.
	 */
	private static String source(String header, String... declarations) {
		final StringBuilder sb = new StringBuilder("@startuml\n").append(header);
		final List<String> codes = new ArrayList<>();
		for (String declaration : declarations) {
			sb.append(declaration).append('\n');
			final Matcher code = Pattern.compile(" as (\\w+)").matcher(declaration);
			if (isClock(declaration) == false && declaration.startsWith("mode ") == false && code.find())
				codes.add(code.group(1));
		}
		final String[] values = { "0", "1", "0" };
		final String[] times = { "@0", "@100", "@300" };
		for (int i = 0; i < times.length; i++) {
			sb.append(times[i]).append('\n');
			for (String code : codes)
				sb.append(code).append(" is ").append(values[i]).append('\n');
		}
		return sb.append("@enduml\n").toString();
	}

	private static boolean isClock(String declaration) {
		return declaration.startsWith("clock ") || declaration.startsWith("compact clock ");
	}

	private static String waveformStyle(String type, String thickness) {
		return "<style>\ntimingDiagram {\n" + type + " {\nLineColor #123456\n"
				+ (thickness == null ? "" : "LineThickness " + thickness + "\n") + "}\n}\n</style>\n";
	}

	private static TimingDiagram diagram(String source) {
		final SourceStringReader reader = new SourceStringReader(source);
		assertEquals(1, reader.getBlocks().size());
		assertTrue(reader.getBlocks().get(0).getDiagram() instanceof TimingDiagram);
		return (TimingDiagram) reader.getBlocks().get(0).getDiagram();
	}

	private static void assertWaveformThickness(String source, double thickness) throws IOException {
		assertEquals(thickness, diagram(source).getPlayer("S").getStyle().getStroke().getThickness());
		final Matcher strokes = Pattern.compile("stroke:#123456;stroke-width:([0-9.]+)").matcher(svg(source));
		int count = 0;
		while (strokes.find()) {
			assertEquals(thickness, Double.parseDouble(strokes.group(1)));
			count++;
		}
		assertTrue(count > 0, "No rendered waveform stroke found");
	}

	private static String svg(String source) throws IOException {
		diagram(source);
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, new FileFormatOption(FileFormat.SVG));
		return output.toString("UTF-8").toLowerCase();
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

	// Solid segments of the SVG: dashed ones are the time grid.
	private static List<Line> lines(String svg) throws Exception {
		final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(false);
		final NodeList nodes = factory.newDocumentBuilder().parse(new ByteArrayInputStream(svg.getBytes("UTF-8")))
				.getElementsByTagName("line");
		final List<Line> result = new ArrayList<>();
		for (int i = 0; i < nodes.getLength(); i++) {
			final Element line = (Element) nodes.item(i);
			if (line.getAttribute("style").contains("stroke-dasharray") == false)
				result.add(new Line(line));
		}
		return result;
	}

	private static double minX(List<Line> lines) {
		double result = Double.MAX_VALUE;
		for (Line line : lines)
			result = Math.min(result, Math.min(line.x1, line.x2));
		return result;
	}

	private static double maxX(List<Line> lines) {
		double result = -Double.MAX_VALUE;
		for (Line line : lines)
			result = Math.max(result, Math.max(line.x1, line.x2));
		return result;
	}

	private static boolean hasVertical(List<Line> lines, double x) {
		for (Line line : lines)
			if (line.x1 == x && line.x2 == x && line.y1 != line.y2)
				return true;
		return false;
	}

	private static boolean hasHorizontal(List<Line> lines, double from, double to) {
		for (Line line : lines)
			if (line.y1 == line.y2 && Math.min(line.x1, line.x2) == from && Math.max(line.x1, line.x2) == to)
				return true;
		return false;
	}

	private static final class Line {
		private final double x1;
		private final double y1;
		private final double x2;
		private final double y2;

		private Line(Element element) {
			this.x1 = Double.parseDouble(element.getAttribute("x1"));
			this.y1 = Double.parseDouble(element.getAttribute("y1"));
			this.x2 = Double.parseDouble(element.getAttribute("x2"));
			this.y2 = Double.parseDouble(element.getAttribute("y2"));
		}
	}

}
