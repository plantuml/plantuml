/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 */
package net.sourceforge.plantuml.error.messages;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.klimt.awt.PortableImage;
import net.sourceforge.plantuml.security.SImageIO;
import net.sourceforge.plantuml.text.StringLocated;

class MessagesLoaderTest {

	// Wednesday 2026-12-02
	private static MessageMoment at(int minute) {
		return new MessageMoment(2026, 12, 2, 10, minute, 3);
	}

	private static MessageMoment day(int year, int month, int dayOfMonth) {
		return new MessageMoment(year, month, dayOfMonth, 10, 0, 3);
	}

	private static UmlSource source(String... lines) {
		final List<StringLocated> list = new ArrayList<>();
		for (String line : lines)
			list.add(new StringLocated(line, null));
		return UmlSource.create(list, false);
	}

	private static MessagesConfig load(String... lines) {
		return MessagesLoader.load(Arrays.asList(lines));
	}

	/** A file with one rule "r" made of the given lines, and one valid message "m". */
	private static MessagesConfig rule(String... ruleLines) {
		final List<String> lines = new ArrayList<>();
		lines.add("rules:");
		lines.add("  - id: r");
		for (String line : ruleLines)
			lines.add("    " + line);
		lines.add("messages:");
		lines.add("  m:");
		lines.add("    text: hello");
		return MessagesLoader.load(lines);
	}

	/** A file with one message "m" made of the given lines, and one rule "r" that uses it. */
	private static MessagesConfig message(String... messageLines) {
		final List<String> lines = new ArrayList<>();
		lines.add("rules:");
		lines.add("  - id: r");
		lines.add("    message: m");
		lines.add("messages:");
		lines.add("  m:");
		for (String line : messageLines)
			lines.add("    " + line);
		return MessagesLoader.load(lines);
	}

	private static void assertProblem(MessagesConfig config, String fragment) {
		for (String problem : config.getProblems())
			if (problem.contains(fragment))
				return;
		throw new AssertionError("No problem containing '" + fragment + "' in " + config.getProblems());
	}

	private static void assertRuleIgnored(MessagesConfig config, String fragment) {
		assertNull(config.getRule("r"), "the rule should be ignored");
		assertProblem(config, fragment);
	}

	private static void assertMessageIgnored(MessagesConfig config, String fragment) {
		assertNull(config.getMessages().get("m"), "the message should be ignored");
		assertNull(config.getRule("r"), "the rule using the message should be ignored");
		assertProblem(config, "message 'm' ignored: " + fragment);
		assertProblem(config, "message 'm' is invalid");
	}

	private static String firstMatch(MessagesConfig config, MessageMoment now, UmlSource source) {
		for (MessageRule rule : config.getRules())
			if (rule.matches(now, source))
				return rule.getId();
		return null;
	}

	private static byte[] resource(String name) throws IOException {
		try (InputStream is = MessagesLoaderTest.class.getResourceAsStream(MessagesLoader.RESOURCE_DIRECTORY + name)) {
			assertNotNull(is, name);
			final ByteArrayOutputStream baos = new ByteArrayOutputStream();
			final byte[] buffer = new byte[4096];
			int read;
			while ((read = is.read(buffer)) != -1)
				baos.write(buffer, 0, read);
			return baos.toByteArray();
		}
	}

	// ----- The real file

	@Test
	void realFileHasNoProblem() {
		final MessagesConfig config = MessagesLoader.loadDefault();
		assertEquals(new ArrayList<String>(), config.getProblems());
		final List<String> ids = new ArrayList<>();
		for (MessageRule rule : config.getRules())
			ids.add(rule.getId());
		assertEquals(Arrays.asList("github-sponsors", "patreon", "liberapay", "arecibo"), ids);
	}

	@Test
	void realFileContent() throws IOException {
		final MessagesConfig config = MessagesLoader.loadDefault();

		final MessageRule patreon = config.getRule("patreon");
		assertEquals(MessagePosition.TOP_BOTTOM, patreon.getPosition());
		assertEquals("#F2F2F2", patreon.getMessage().getBackground());
		assertEquals(ImagePosition.LEFT, patreon.getMessage().getImagePosition());
		assertEquals("https://plantuml.com/patreon", patreon.getMessage().getQrcode());
		assertTrue(patreon.getMessage().getText().contains("[[https://plantuml.com/patreon]]"));
		assertImage(patreon.getMessage(), 40, 40);

		final MessageRule liberapay = config.getRule("liberapay");
		assertEquals(MessagePosition.TOP_BOTTOM, liberapay.getPosition());
		assertEquals("#F6C915", liberapay.getMessage().getBackground());
		assertEquals("https://plantuml.com/lp", liberapay.getMessage().getQrcode());
		assertTrue(liberapay.getMessage().getText().contains("[[https://plantuml.com/lp]]"));
		assertNull(liberapay.getMessage().getImage());

		final MessageRule github = config.getRule("github-sponsors");
		assertEquals(MessagePosition.TOP, github.getPosition());
		assertEquals("#F6F8FA", github.getMessage().getBackground());
		assertEquals(ImagePosition.LEFT, github.getMessage().getImagePosition());
		assertEquals("https://github.com/sponsors/plantuml", github.getMessage().getQrcode());
		assertTrue(github.getMessage().getText().contains("[[https://github.com/sponsors/plantuml]]"));
		assertImage(github.getMessage(), 56, 56);

		final MessageRule arecibo = config.getRule("arecibo");
		assertEquals(MessagePosition.RIGHT, arecibo.getPosition());
		assertImage(arecibo.getMessage(), 69, 219);
	}

	@Test
	void realFileLinksUseHttps() {
		for (MessageRule rule : MessagesLoader.loadDefault().getRules()) {
			final MessageDefinition message = rule.getMessage();
			if (message.getQrcode() != null)
				assertTrue(message.getQrcode().startsWith("https://"), rule.getId());
			if (message.getText() != null)
				assertFalse(message.getText().contains("http://"), rule.getId());
		}
	}

	@Test
	void everyRealRuleCanBeShown() {
		// No rule is hidden by the ones before it: each one wins at some minute
		final MessagesConfig config = MessagesLoader.loadDefault();
		for (MessageRule rule : config.getRules()) {
			boolean shown = false;
			for (int min = 0; min < 60; min++)
				if (rule.getId().equals(firstMatch(config, at(min), source("arecibo"))))
					shown = true;
			assertTrue(shown, rule.getId());
		}
	}

	@Test
	void githubSponsorsEveryTenMinutes() {
		final MessageRule rule = MessagesLoader.loadDefault().getRule("github-sponsors");
		for (int dayOfWeek = 0; dayOfWeek < 7; dayOfWeek++)
			for (int hour = 0; hour < 24; hour++)
				for (int min = 0; min < 60; min++)
					assertEquals(min % 10 == 0,
							rule.matches(new MessageMoment(2027, 3, 1 + dayOfWeek, hour, min, dayOfWeek), null),
							hour + ":" + min);
	}

	private static void assertImage(MessageDefinition message, int width, int height) throws IOException {
		final PortableImage image = SImageIO.read(message.getImage());
		assertNotNull(image, message.getId());
		assertEquals(width, image.getWidth(), message.getId());
		assertEquals(height, image.getHeight(), message.getId());
	}

	@Test
	void realFileMinuteByMinute() {
		// The if/else removed in 20f1ebbef4f2, without the dedication (minutes 30, 39 and 48),
		// plus GitHub Sponsors every ten minutes
		final MessagesConfig config = MessagesLoader.loadDefault();
		for (int min = 0; min < 60; min++) {
			final String expected;
			if (min == 1 || min == 8 || min == 13 || min == 55)
				expected = "patreon";
			else if (min == 15)
				expected = "liberapay";
			else if (min % 10 == 0)
				expected = "github-sponsors";
			else
				expected = null;
			assertEquals(expected, firstMatch(config, at(min), source("@startuml", "foo", "@enduml")), "minute " + min);

			final String withArecibo = expected == null ? "arecibo" : expected;
			assertEquals(withArecibo, firstMatch(config, at(min), source("@startuml", "ARECIBO", "@enduml")),
					"minute " + min);
		}
	}

	// ----- A complete valid file

	@Test
	void completeFile() {
		final MessagesConfig config = load( //
				"# comment", //
				"rules:", //
				"  - id: campaign-v2", //
				"    cron: [\"0-5 9-18 * * 1-5\", \"*/10 * * * 6,0\"]", //
				"    from: 2027-01-15", //
				"    until: 2027-02-15", //
				"    probability: 0.3", //
				"    position: bottom", //
				"    message:", //
				"      background: \"#FFF3E0\"", //
				"      font-size: 20", //
				"      text: |", //
				"        <b>Hello</b>", //
				"", //
				"        world", //
				"      qrcode: https://plantuml.com", //
				"      qrcode-scale: 4", //
				"      image-position: left", //
				"  - id: christmas", //
				"    cron:", //
				"      - \"* * 24-26 12 *\"", //
				"    message: shared", //
				"messages:", //
				"  shared:", //
				"    text: Merry Christmas");

		assertEquals(new ArrayList<String>(), config.getProblems());
		assertEquals(2, config.getRules().size());

		final MessageRule v2 = config.getRule("campaign-v2");
		assertEquals(2, v2.getCrons().size());
		assertEquals(0.3, v2.getProbability(), 0.0);
		assertEquals(MessagePosition.BOTTOM, v2.getPosition());
		final MessageDefinition inline = v2.getMessage();
		assertEquals("#FFF3E0", inline.getBackground());
		assertEquals(20, inline.getFontSize());
		assertEquals("<b>Hello</b>\n\nworld", inline.getText());
		assertEquals("https://plantuml.com", inline.getQrcode());
		assertEquals(4, inline.getQrcodeScale());
		assertEquals(ImagePosition.LEFT, inline.getImagePosition());
		assertNull(inline.getImage());

		final MessageRule christmas = config.getRule("christmas");
		assertEquals(1.0, christmas.getProbability(), 0.0);
		assertEquals(MessagePosition.TOP, christmas.getPosition());
		assertEquals("Merry Christmas", christmas.getMessage().getText());
		assertEquals(MessageDefinition.DEFAULT_FONT_SIZE, christmas.getMessage().getFontSize());
		assertEquals(MessageDefinition.DEFAULT_QRCODE_SCALE, christmas.getMessage().getQrcodeScale());
		assertEquals(ImagePosition.RIGHT, christmas.getMessage().getImagePosition());
		assertTrue(config.getMessages().containsKey("shared"));
	}

	@Test
	void sharedMessageIsTheSameObject() {
		final MessagesConfig config = load("rules:", "  - id: a", "    message: m", "  - id: b",
				"    message: m", "messages:", "  m:", "    text: hi");
		assertTrue(config.getRule("a").getMessage() == config.getRule("b").getMessage());
	}

	@Test
	void unsignedBytesAreNotLoaded() {
		// See MessagesSignatureTest for signed contents
		final byte[] data = "rules:\n  - id: r\n    message: m\nmessages:\n  m:\n    text: hi\n"
				.getBytes(StandardCharsets.UTF_8);
		final MessagesConfig config = MessagesLoader.fromBytes(data);
		assertTrue(config.getRules().isEmpty());
		assertProblem(config, "missing or invalid signature");
	}

	// ----- Conditions

	@Test
	void noConditionMatchesAlways() {
		final MessageRule rule = rule("message: m").getRule("r");
		assertTrue(rule.matches(at(0), null));
		assertTrue(rule.matches(new MessageMoment(1999, 1, 1, 0, 0, 5), null));
	}

	@Test
	void cronListIsAnOr() {
		final MessageRule rule = rule("cron: [\"5 * * * *\", \"10 * * * *\"]", "message: m").getRule("r");
		assertTrue(rule.matches(at(5), null));
		assertTrue(rule.matches(at(10), null));
		assertFalse(rule.matches(at(7), null));
	}

	@Test
	void cronUsesEveryField() {
		// 2026-12-02 at 10:00 is a Wednesday
		assertTrue(rule("cron: \"0 10 2 12 3\"", "message: m").getRule("r").matches(at(0), null));
		assertFalse(rule("cron: \"0 11 * * *\"", "message: m").getRule("r").matches(at(0), null));
		assertFalse(rule("cron: \"0 10 3 * *\"", "message: m").getRule("r").matches(at(0), null));
		assertFalse(rule("cron: \"0 10 * 11 *\"", "message: m").getRule("r").matches(at(0), null));
		assertFalse(rule("cron: \"0 10 * * 4\"", "message: m").getRule("r").matches(at(0), null));
	}

	@Test
	void fromAndUntilAreInclusive() {
		final MessageRule rule = rule("from: 2027-01-15", "until: 2027-02-15", "message: m").getRule("r");
		assertFalse(rule.matches(day(2027, 1, 14), null));
		assertTrue(rule.matches(day(2027, 1, 15), null));
		assertTrue(rule.matches(day(2027, 2, 15), null));
		assertFalse(rule.matches(day(2027, 2, 16), null));
		assertFalse(rule.matches(day(2026, 1, 20), null));
		assertFalse(rule.matches(day(2028, 1, 20), null));
	}

	@Test
	void fromAlone() {
		final MessageRule rule = rule("from: 2027-01-15", "message: m").getRule("r");
		assertFalse(rule.matches(day(2027, 1, 14), null));
		assertTrue(rule.matches(day(2099, 12, 31), null));
	}

	@Test
	void untilAlone() {
		final MessageRule rule = rule("until: 2027-01-15", "message: m").getRule("r");
		assertTrue(rule.matches(day(2000, 1, 1), null));
		assertFalse(rule.matches(day(2027, 1, 16), null));
	}

	@Test
	void leapDay() {
		assertNotNull(rule("from: 2024-02-29", "message: m").getRule("r"));
		assertNotNull(rule("from: 2000-02-29", "message: m").getRule("r"));
		assertRuleIgnored(rule("from: 2023-02-29", "message: m"), "invalid from");
		assertRuleIgnored(rule("from: 1900-02-29", "message: m"), "invalid from");
	}

	@Test
	void sourceContainsIgnoresCase() {
		final MessageRule rule = rule("source-contains: AreCibo", "message: m").getRule("r");
		assertTrue(rule.matches(at(0), source("@startuml", "Bob -> arecibo", "@enduml")));
		assertTrue(rule.matches(at(0), source("@startuml", "ARECIBO", "@enduml")));
		assertFalse(rule.matches(at(0), source("@startuml", "Bob -> Alice", "@enduml")));
		assertFalse(rule.matches(at(0), null));
	}

	@Test
	void conditionsAreCombinedWithAnd() {
		final MessageRule rule = rule("cron: \"0 * * * *\"", "source-contains: x", "message: m").getRule("r");
		assertTrue(rule.matches(at(0), source("x")));
		assertFalse(rule.matches(at(1), source("x")));
		assertFalse(rule.matches(at(0), source("y")));
	}

	@Test
	void probabilityValues() {
		assertEquals(0.0, rule("probability: 0", "message: m").getRule("r").getProbability(), 0.0);
		assertEquals(1.0, rule("probability: 1", "message: m").getRule("r").getProbability(), 0.0);
		assertEquals(1.0, rule("probability: 1.0", "message: m").getRule("r").getProbability(), 0.0);
		assertEquals(0.25, rule("probability: 0.25", "message: m").getRule("r").getProbability(), 0.0);
	}

	@Test
	void rulesMayComeBeforeOrAfterMessages() {
		final MessagesConfig config = load("messages:", "  m:", "    text: hi", "rules:", "  - id: r",
				"    message: m");
		assertEquals(new ArrayList<String>(), config.getProblems());
		assertNotNull(config.getRule("r"));
	}

	// ----- Invalid rules

	@Test
	void invalidCron() {
		assertRuleIgnored(rule("cron: \"60 * * * *\"", "message: m"), "out of range");
		assertRuleIgnored(rule("cron: \"* * *\"", "message: m"), "Expected 5 fields");
		assertRuleIgnored(rule("cron: [\"* * * * *\", \"L * * * *\"]", "message: m"), "Invalid value");
		assertRuleIgnored(rule("cron: []", "message: m"), "empty cron");
		assertRuleIgnored(rule("cron: \"\"", "message: m"), "empty cron");
		assertRuleIgnored(rule("cron:", "  a: b", "message: m"), "cron must be");
	}

	@Test
	void invalidDates() {
		assertRuleIgnored(rule("from: 2027-13-01", "message: m"), "invalid from");
		assertRuleIgnored(rule("from: 2027-04-31", "message: m"), "invalid from");
		assertRuleIgnored(rule("from: 2027-1-5", "message: m"), "invalid from");
		assertRuleIgnored(rule("from: 27-01-05", "message: m"), "invalid from");
		assertRuleIgnored(rule("until: 2027/01/05", "message: m"), "invalid until");
		assertRuleIgnored(rule("until: tomorrow", "message: m"), "invalid until");
		assertRuleIgnored(rule("from: 2027-02-01", "until: 2027-01-31", "message: m"), "'from' is after 'until'");
	}

	@Test
	void sameDayForFromAndUntil() {
		final MessageRule rule = rule("from: 2027-01-31", "until: 2027-01-31", "message: m").getRule("r");
		assertTrue(rule.matches(day(2027, 1, 31), null));
		assertFalse(rule.matches(day(2027, 2, 1), null));
	}

	@Test
	void invalidProbability() {
		for (String value : new String[] { "1.5", "-0.1", "abc", ".5", "NaN", "Infinity", "0,5", "1e-1", "2",
				"0.1234567" })
			assertRuleIgnored(rule("probability: " + value, "message: m"), "invalid probability");
	}

	@Test
	void invalidPosition() {
		assertRuleIgnored(rule("position: middle", "message: m"), "unknown position 'middle'");
	}

	@Test
	void unknownKeyInRule() {
		assertRuleIgnored(rule("crom: \"* * * * *\"", "message: m"), "unknown key 'crom'");
	}

	@Test
	void emptySourceContains() {
		assertRuleIgnored(rule("source-contains: \"\"", "message: m"), "empty source-contains");
	}

	@Test
	void missingOrUnknownMessage() {
		assertRuleIgnored(rule("cron: \"* * * * *\""), "missing message");
		assertRuleIgnored(rule("message: nope"), "unknown message 'nope'");
	}

	@Test
	void missingId() {
		final MessagesConfig config = load("rules:", "  - message: m", "messages:", "  m:",
				"    text: hi");
		assertTrue(config.getRules().isEmpty());
		assertProblem(config, "rule #1 ignored: missing id");
	}

	@Test
	void invalidId() {
		final MessagesConfig config = load("rules:", "  - id: a b", "    message: m", "messages:",
				"  m:", "    text: hi");
		assertTrue(config.getRules().isEmpty());
		assertProblem(config, "invalid id 'a b'");
	}

	@Test
	void duplicateIdKeepsTheFirst() {
		final MessagesConfig config = load("rules:", "  - id: r", "    message: m", "  - id: r",
				"    message: n", "messages:", "  m:", "    text: first", "  n:", "    text: second");
		assertEquals(1, config.getRules().size());
		assertEquals("first", config.getRule("r").getMessage().getText());
		assertProblem(config, "rule #2 'r' ignored: duplicate id");
	}

	@Test
	void oneInvalidRuleDoesNotHideTheOthers() {
		final MessagesConfig config = load("rules:", "  - id: a", "    message: m", "  - id: b",
				"    cron: \"bad\"", "    message: m", "  - id: c", "    message: m", "messages:", "  m:",
				"    text: hi");
		assertNotNull(config.getRule("a"));
		assertNull(config.getRule("b"));
		assertNotNull(config.getRule("c"));
		assertEquals(1, config.getProblems().size());
	}

	// ----- Invalid messages

	@Test
	void unquotedColorIsAComment() {
		// "#eae2c9" without quotes is a YAML comment: the value is empty
		assertMessageIgnored(message("background: #eae2c9", "text: hi"), "invalid background");
	}

	@Test
	void invalidBackground() {
		assertMessageIgnored(message("background: \"notacolor\"", "text: hi"), "invalid background");
	}

	@Test
	void validBackgrounds() {
		assertNotNull(message("background: \"#eae2c9\"", "text: hi").getRule("r"));
		assertNotNull(message("background: \"#FFF\"", "text: hi").getRule("r"));
		assertNotNull(message("background: white", "text: hi").getRule("r"));
	}

	@Test
	void invalidFontSize() {
		assertMessageIgnored(message("font-size: 5", "text: hi"), "invalid font-size");
		assertMessageIgnored(message("font-size: 73", "text: hi"), "invalid font-size");
		assertMessageIgnored(message("font-size: big", "text: hi"), "invalid font-size");
	}

	@Test
	void invalidQrcode() {
		assertMessageIgnored(message("qrcode: https://plantuml.com", "qrcode-scale: 0"), "invalid qrcode-scale");
		assertMessageIgnored(message("qrcode: https://plantuml.com", "qrcode-scale: 11"), "invalid qrcode-scale");
		final StringBuilder longUrl = new StringBuilder("https://plantuml.com/");
		while (longUrl.length() <= MessagesLoader.MAX_QRCODE_LENGTH)
			longUrl.append('x');
		assertMessageIgnored(message("qrcode: " + longUrl), "qrcode longer than");
	}

	@Test
	void invalidImagePosition() {
		assertMessageIgnored(message("text: hi", "image-position: middle"), "unknown image-position 'middle'");
	}

	@Test
	void unknownKeyInMessage() {
		assertMessageIgnored(message("txt: hi"), "unknown key 'txt'");
	}

	@Test
	void emptyMessage() {
		assertMessageIgnored(message("background: white"), "a message needs text, image or qrcode");
		assertMessageIgnored(message("text: |", "", "other: x"), "unknown key 'other'");
	}

	@Test
	void emptyText() {
		assertMessageIgnored(message("text: \"   \""), "empty text");
	}

	@Test
	void base64Image() throws IOException {
		final byte[] png = resource("test-image.png");
		final String base64 = Base64.getEncoder().encodeToString(png);
		final List<String> lines = new ArrayList<>();
		lines.add("image: |");
		for (int i = 0; i < base64.length(); i += 76)
			lines.add("  " + base64.substring(i, Math.min(base64.length(), i + 76)));
		final MessagesConfig config = message(lines.toArray(new String[0]));
		assertEquals(new ArrayList<String>(), config.getProblems());
		assertArrayEquals(png, config.getRule("r").getMessage().getImage());
	}

	@Test
	void resourceImage() throws IOException {
		// src/test/resources/net/sourceforge/plantuml/error/test-image.png
		final MessagesConfig config = message("image: resource:test-image.png");
		assertEquals(new ArrayList<String>(), config.getProblems());
		assertArrayEquals(resource("test-image.png"), config.getRule("r").getMessage().getImage());
	}

	@Test
	void invalidBase64Image() {
		assertMessageIgnored(message("image: not*base64!"), "invalid base64 image");
	}

	@Test
	void imageThatIsNotAPng() {
		// "hello" in base64
		assertMessageIgnored(message("image: aGVsbG8="), "the image is not a PNG");
	}

	@Test
	void imageTooLarge() {
		final StringBuilder sb = new StringBuilder();
		while (sb.length() < MessagesLoader.MAX_IMAGE_SIZE * 2)
			sb.append("AAAA");
		assertMessageIgnored(message("image: " + sb), "image larger than");
	}

	@Test
	void invalidResourceImages() {
		assertMessageIgnored(message("image: resource:../version/x.png"), "invalid resource name");
		assertMessageIgnored(message("image: resource:/x.png"), "invalid resource name");
		assertMessageIgnored(message("image: resource:messages.yaml"), "invalid resource name");
		assertMessageIgnored(message("image: resource:.png"), "invalid resource name");
		assertMessageIgnored(message("image: resource:missing.png"), "resource 'missing.png' not found");
	}

	@Test
	void messageThatIsNotAMap() {
		assertMessageIgnored(message("- a", "- b"), "a message must be a map");
	}

	// ----- Invalid files

	@Test
	void invalidYaml() {
		final MessagesConfig config = load("rules:", "  - - a");
		assertTrue(config.getRules().isEmpty());
		assertProblem(config, "invalid YAML");
	}

	@Test
	void emptyFile() {
		final MessagesConfig config = load("");
		assertTrue(config.getRules().isEmpty());
		assertEquals(1, config.getProblems().size());
	}

	@Test
	void versionIsAnUnknownKey() {
		// There is no version: an old file that has one still loads, with a problem
		final MessagesConfig config = load("version: 1", "rules:", "  - id: r", "    message: m", "messages:", "  m:",
				"    text: hi");
		assertNotNull(config.getRule("r"));
		assertProblem(config, "unknown key 'version' at the root");
	}

	@Test
	void unknownRootKey() {
		final MessagesConfig config = load("selection: all", "rules:", "  - id: r", "    message: m",
				"messages:", "  m:", "    text: hi");
		assertNotNull(config.getRule("r"));
		assertProblem(config, "unknown key 'selection' at the root");
	}

	@Test
	void rulesMustBeAList() {
		final MessagesConfig config = load("rules:", "  r: x");
		assertTrue(config.getRules().isEmpty());
		assertProblem(config, "'rules' must be a list");
	}

	@Test
	void messagesMustBeAMap() {
		final MessagesConfig config = load("messages:", "  - a");
		assertProblem(config, "'messages' must be a map");
	}

	@Test
	void noRule() {
		final MessagesConfig config = load("rules:", "messages:");
		assertTrue(config.getRules().isEmpty());
		assertEquals(new ArrayList<String>(), config.getProblems());
	}

}
