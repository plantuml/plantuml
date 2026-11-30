package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Stream;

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
		return ImageIO.read(new ByteArrayInputStream(output.toByteArray()));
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
