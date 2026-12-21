package net.sourceforge.plantuml.math;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

/**
 * Guards targets/plantuml-js/generated/jlatexmath.js and jlatexmath-greek.js
 * (committed, like themes.js) against drift: they must be what
 * {@link JlatexmathJsGenerator} makes from the resources of the library. Gradle
 * runs the tests from the project directory.
 */
class JlatexmathJsTest {

	@Test
	void jlatexmath_js_matches_the_resources_of_the_library() throws IOException {
		assertGenerated(JlatexmathJsGenerator.OUTPUT, false);
		assertGenerated(JlatexmathJsGenerator.OUTPUT_GREEK, true);
	}

	private static void assertGenerated(String path, boolean greek) throws IOException {
		final String expected = JlatexmathJsGenerator.generate(new File(JlatexmathJsGenerator.RESOURCES_DIR), greek);
		// The generator writes LF; a CRLF checkout (git autocrlf on Windows) gives the file CRLF
		final String actual = read(path).replace("\r\n", "\n");
		assertEquals(expected, actual, path + " is stale: re-run JlatexmathJsGenerator");
	}

	@Test
	void jlatexmath_js_has_the_glyphs_and_the_metrics() throws IOException {
		final String actual = read(JlatexmathJsGenerator.OUTPUT);
		assertTrue(actual.contains("PLANTUML_JLATEXMATH[\"fonts/glyphs.bin\"]"));
		assertTrue(actual.contains("PLANTUML_JLATEXMATH[\"TeXSymbols.xml\"]"));
		assertPureAscii(actual);
	}

	@Test
	void the_greek_alphabet_is_only_in_jlatexmath_greek_js() throws IOException {
		// The Greek fonts are GPL v2 only: jlatexmath.js is in every license variant
		final String main = read(JlatexmathJsGenerator.OUTPUT);
		assertFalse(main.contains("PLANTUML_JLATEXMATH[\"greek/"));

		final String greek = read(JlatexmathJsGenerator.OUTPUT_GREEK);
		assertTrue(greek.contains("PLANTUML_JLATEXMATH[\"greek/fonts/glyphs.bin\"]"));
		assertTrue(greek.contains("PLANTUML_JLATEXMATH[\"greek/fonts/language_greek.xml\"]"));
		assertFalse(greek.contains("PLANTUML_JLATEXMATH[\"fonts/"));
		assertPureAscii(greek);
	}

	private static String read(String path) throws IOException {
		return new String(Files.readAllBytes(Paths.get(path)), UTF_8);
	}

	private static void assertPureAscii(String content) {
		for (int i = 0; i < content.length(); i++)
			assertTrue(content.charAt(i) < 0x80, "jlatexmath.js must stay pure ASCII");
	}

}
