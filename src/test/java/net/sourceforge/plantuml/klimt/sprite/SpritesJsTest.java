package net.sourceforge.plantuml.klimt.sprite;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayNameGenerator.ReplaceUnderscores;
import org.junit.jupiter.api.IndicativeSentencesGeneration;
import org.junit.jupiter.api.Test;

/**
 * Guards targets/plantuml-js/generated/sprites.js against drift.
 * <p>
 * The browser build has no classpath: it reads the internal SVG sprites (the
 * ArchiMate icons) from sprites.js, written by {@link SpritesJsGenerator}. A
 * sprite added or edited without re-running the generator would silently be
 * missing, or stale, in the browser. These tests fail in that case.
 */
@IndicativeSentencesGeneration(separator = ": ", generator = ReplaceUnderscores.class)
class SpritesJsTest {

	/**
	 * sprites.js is not on the classpath (targets/plantuml-js is outside
	 * src/main/resources), so it is read from the working tree. Gradle runs the
	 * tests from the project directory.
	 */
	private static final Path SPRITES_JS = Paths.get("targets/plantuml-js/generated/sprites.js");

	private static final Pattern ENTRY = Pattern.compile("^g\\.PLANTUML_SPRITES\\[\"(.*?)\"\\]=\"(.*)\";$",
			Pattern.MULTILINE);

	@Test
	void sprites_js_matches_the_svg_sprite_files() throws IOException {
		final File dir = new File(SpritesJsGenerator.SPRITES_DIR);
		final List<String> expected = SpritesJsGenerator.listSpriteNames(dir);
		final Map<String, String> fromJs = parseSpritesJs();

		assertTrue(expected.contains("archimate/business-actor"));
		assertEquals(expected.size(), fromJs.size(), "sprites.js has " + fromJs.size() + " sprites but "
				+ expected.size() + " SVG files exist: re-run SpritesJsGenerator");

		for (String name : expected) {
			final String js = fromJs.get(name);
			assertNotNull(js, "sprites.js has no entry for '" + name + "': re-run SpritesJsGenerator");
			assertEquals(SpritesJsGenerator.readSvg(new File(dir, name + ".svg")), js,
					"sprites.js is stale for '" + name + "': re-run SpritesJsGenerator");
		}
	}

	@Test
	void sprites_js_is_pure_ascii() throws IOException {
		final String content = readSpritesJs();
		for (int i = 0; i < content.length(); i++)
			assertTrue(content.charAt(i) < 0x80,
					"sprites.js must stay pure ASCII, found a non-ASCII char at offset " + i);
	}

	private Map<String, String> parseSpritesJs() throws IOException {
		final Map<String, String> result = new LinkedHashMap<>();
		final Matcher m = ENTRY.matcher(readSpritesJs());
		while (m.find())
			result.put(unescape(m.group(1)), unescape(m.group(2)));

		return result;
	}

	private String readSpritesJs() throws IOException {
		assertTrue(Files.isRegularFile(SPRITES_JS), "Missing file " + SPRITES_JS.toAbsolutePath());
		return new String(Files.readAllBytes(SPRITES_JS), UTF_8);
	}

	/** Reverses the JS string escaping done by SpritesJsGenerator. */
	private String unescape(String value) {
		final StringBuilder sb = new StringBuilder();
		for (int i = 0; i < value.length(); i++) {
			final char c = value.charAt(i);
			if (c != '\\') {
				sb.append(c);
				continue;
			}
			final char next = value.charAt(++i);
			switch (next) {
			case 'n':
				sb.append('\n');
				break;
			case 'r':
				sb.append('\r');
				break;
			case 't':
				sb.append('\t');
				break;
			case 'u':
				sb.append((char) Integer.parseInt(value.substring(i + 1, i + 5), 16));
				i += 4;
				break;
			default:
				sb.append(next);
			}
		}
		return sb.toString();
	}

}
