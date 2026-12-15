package test.vega;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Checks the deterministic EPS ({@code FileFormat.EPS_DETERMINISTIC}). The
 * {@code %%Creator} line holds the PlantUML version, so it is left out of both
 * the reference file and the comparison, as {@link SvgCleaner} does for the
 * version of the SVG.
 */
public class VegaCheckerEps extends VegaChecker {

	@Override
	public Path checkOutput(VegaInputFile data, ByteArrayOutputStream baos, String suffix, int nbImages, int imageIndex)
			throws IOException {
		final String actual = withoutCreator(normalizeLineEndings(new String(baos.toByteArray(), UTF_8)));
		final Path expectedFile = getExpectedFile(data.getPath(), suffix, ".eps");

		if (Files.exists(expectedFile) == false || data.forceWrite()) {
			Files.write(expectedFile, actual.getBytes(UTF_8));
			return expectedFile;
		}

		final String expected = withoutCreator(
				normalizeLineEndings(new String(Files.readAllBytes(expectedFile), UTF_8)));
		assertEquals(expected, actual, "EPS output mismatch for " + data.getDisplayPath());
		return null;
	}

	private static String withoutCreator(String s) {
		return s.replaceAll("(?m)^%%Creator:.*\n", "");
	}

}
