package test.vega;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import test.utils.ImageTestUtils;

class TimingConstraintPngTest {

	@TestFactory
	Stream<DynamicTest> reversedShortConstraintsRenderTheSamePng() {
		return Stream.of(
				new PlayerCase("robust", "robust \"Signal\" as S", "low", "high"),
				new PlayerCase("concise", "concise \"Signal\" as S", "low", "high"),
				new PlayerCase("rectangle", "rectangle \"Signal\" as S", "low", "high"),
				new PlayerCase("binary", "binary \"Signal\" as S", "low", "high"),
				new PlayerCase("digital", "digital \"Signal\" as S", "0", "1"),
				new PlayerCase("analog", "analog \"Signal\" as S between 0 and 5", "0", "1"))
				.map(player -> DynamicTest.dynamicTest(player.name,
						() -> ImageTestUtils.assertImagesEqual(renderPng(player, false), renderPng(player, true))));
	}

	private static BufferedImage renderPng(PlayerCase player, boolean reverse) throws Exception {
		final String constraint = reverse ? "S@20 <-> @0 : duration" : "S@0 <-> @20 : duration";
		final String source = "@startuml\n" + player.declaration + "\n" + "@0\nS is " + player.initialState + "\n"
				+ "@200\nS is " + player.finalState + "\n" + constraint + "\n@enduml\n";
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(output, 0, new FileFormatOption(FileFormat.PNG));
		final BufferedImage image = ImageIO.read(new ByteArrayInputStream(output.toByteArray()));
		assertNotNull(image, "PNG rendering failed for " + player.name);
		return image;
	}

	private static final class PlayerCase {
		private final String name;
		private final String declaration;
		private final String initialState;
		private final String finalState;

		private PlayerCase(String name, String declaration, String initialState, String finalState) {
			this.name = name;
			this.declaration = declaration;
			this.initialState = initialState;
			this.finalState = finalState;
		}
	}
}