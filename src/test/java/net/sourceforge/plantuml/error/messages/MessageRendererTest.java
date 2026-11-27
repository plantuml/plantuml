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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.Isolated;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.log.Logme;

@Isolated
@Execution(ExecutionMode.SAME_THREAD)
class MessageRendererTest {

	private static final StringBounder BOUNDER = FileFormat.PNG.getDefaultStringBounder();

	private static XDimension2D dim(TextBlock block) {
		return block.calculateDimension(BOUNDER);
	}

	private static MessagesConfig config(String position, String... messageLines) {
		final List<String> lines = new ArrayList<>(Arrays.asList("rules:", "  - id: r",
				"    message: m", "    position: " + position, "messages:", "  m:"));
		for (String line : messageLines)
			lines.add("    " + line);
		final MessagesConfig result = MessagesLoader.load(lines);
		assertEquals(new ArrayList<String>(), result.getProblems());
		return result;
	}

	// ----- Each message of the real file

	@Test
	void everyRealMessageIsDrawn() {
		for (MessageRule rule : MessagesLoader.loadDefault().getRules()) {
			final TextBlock message = MessageRenderer.render(rule.getMessage());
			assertNotNull(message, rule.getId());
			assertTrue(dim(message).getWidth() > 20, rule.getId());
			assertTrue(dim(message).getHeight() > 20, rule.getId());
		}
	}

	@Test
	void realMessagesLayout() {
		final MessagesConfig config = MessagesLoader.loadDefault();
		// Text and QR code only
		final XDimension2D liberapay = dim(MessageRenderer.render(config.getRule("liberapay").getMessage()));
		// The same kind of text, with a 56x56 image on its left
		final XDimension2D github = dim(MessageRenderer.render(config.getRule("github-sponsors").getMessage()));
		assertTrue(liberapay.getHeight() >= 58, "four lines of text in font size 16");
		assertTrue(github.getHeight() >= 58);
		assertTrue(github.getWidth() > 400);
	}

	// ----- Placement around the diagram

	@Test
	void positions() {
		final TextBlock diagram = TextBlockUtils.empty(300, 200);
		final MessagesConfig top = config("top", "text: hello");
		final XDimension2D msg = dim(MessageRenderer.render(top.getRule("r").getMessage()));

		final XDimension2D t = dim(MessageRenderer.decorate(diagram, top.getRule("r")));
		assertEquals(200 + msg.getHeight(), t.getHeight(), 0.001);
		assertEquals(Math.max(300, msg.getWidth()), t.getWidth(), 0.001);

		final XDimension2D b = dim(MessageRenderer.decorate(diagram, config("bottom", "text: hello").getRule("r")));
		assertEquals(200 + msg.getHeight(), b.getHeight(), 0.001);

		final XDimension2D tb = dim(
				MessageRenderer.decorate(diagram, config("top-bottom", "text: hello").getRule("r")));
		assertEquals(200 + 2 * msg.getHeight(), tb.getHeight(), 0.001);

		final XDimension2D r = dim(MessageRenderer.decorate(diagram, config("right", "text: hello").getRule("r")));
		assertEquals(300 + msg.getWidth(), r.getWidth(), 0.001);
		assertEquals(Math.max(200, msg.getHeight()), r.getHeight(), 0.001);
	}

	// ----- Layout of a message

	@Test
	void qrcodeIsOnTheRight() {
		final XDimension2D text = dim(MessageRenderer.render(config("top", "text: hello").getRule("r").getMessage()));
		final XDimension2D both = dim(MessageRenderer
				.render(config("top", "text: hello", "qrcode: https://plantuml.com").getRule("r").getMessage()));
		assertTrue(both.getWidth() > text.getWidth() + 20);
	}

	private static double qrcodeWidth(int scale) {
		return dim(MessageRenderer.render(config("top", "qrcode: https://plantuml.com", "qrcode-scale: " + scale)
				.getRule("r").getMessage())).getWidth();
	}

	@Test
	void qrcodeScale() {
		// The margin around the message is not scaled: compare the differences only
		final double w1 = qrcodeWidth(1);
		final double w2 = qrcodeWidth(2);
		final double w3 = qrcodeWidth(3);
		assertTrue(w2 - w1 > 10);
		assertEquals(2 * (w2 - w1), w3 - w1, 0.001);
	}

	@Test
	void imagePosition() {
		final String image = "image: resource:test-image.png";
		final XDimension2D right = dim(
				MessageRenderer.render(config("top", "text: hello", image).getRule("r").getMessage()));
		final XDimension2D left = dim(MessageRenderer
				.render(config("top", "text: hello", image, "image-position: left").getRule("r").getMessage()));
		final XDimension2D below = dim(MessageRenderer
				.render(config("top", "text: hello", image, "image-position: bottom").getRule("r").getMessage()));
		assertEquals(right.getWidth(), left.getWidth(), 0.001);
		assertTrue(below.getHeight() > right.getHeight());
		assertTrue(below.getWidth() < right.getWidth());
	}

	@Test
	void fontSize() {
		final XDimension2D small = dim(
				MessageRenderer.render(config("top", "text: hello", "font-size: 10").getRule("r").getMessage()));
		final XDimension2D big = dim(
				MessageRenderer.render(config("top", "text: hello", "font-size: 40").getRule("r").getMessage()));
		assertTrue(big.getHeight() > small.getHeight() * 2);
	}

	@Test
	void blankLinesAreKept() {
		final XDimension2D one = dim(MessageRenderer
				.render(config("top", "text: |", "  a", "  b").getRule("r").getMessage()));
		final XDimension2D blank = dim(MessageRenderer
				.render(config("top", "text: |", "  a", "", "  b").getRule("r").getMessage()));
		assertTrue(blank.getHeight() > one.getHeight());
	}

	@Test
	void unreadableImageIsSkipped() {
		// A PNG signature followed by garbage: accepted by the loader, not by the decoder
		final MessagesConfig onlyImage = config("top", "image: iVBORw0KGgoAAAAAAAAAAA==");
		assertNull(MessageRenderer.render(onlyImage.getRule("r").getMessage()));
		final TextBlock diagram = TextBlockUtils.empty(300, 200);
		final TextBlock same = MessageRenderer.decorate(diagram, onlyImage.getRule("r"));
		assertTrue(same == diagram);

		final MessagesConfig withText = config("top", "text: hello", "image: iVBORw0KGgoAAAAAAAAAAA==");
		assertNotNull(MessageRenderer.render(withText.getRule("r").getMessage()));
	}

	// ----- The error diagram itself

	private static int count(String text, String searched) {
		int result = 0;
		for (int i = text.indexOf(searched); i != -1; i = text.indexOf(searched, i + 1))
			result++;
		return result;
	}

	private static String errorSvgInVegaMode(String clock, String line) throws IOException {
		final boolean old = Logme.MODE_VEGA;
		Logme.MODE_VEGA = true;
		try {
			if (clock != null)
				MessageSelector.setVegaClock(clock);
			final SourceStringReader reader = new SourceStringReader("@startuml\n" + line + "\n@enduml\n");
			final ByteArrayOutputStream baos = new ByteArrayOutputStream();
			reader.outputImage(baos, new FileFormatOption(FileFormat.SVG));
			return new String(baos.toByteArray(), StandardCharsets.UTF_8);
		} finally {
			MessageSelector.clearVegaClock();
			Logme.MODE_VEGA = old;
		}
	}

	@Test
	void errorDiagramShowsTheMessageOfTheClock() throws IOException {
		// Vega mode has no welcome text: every image is part of the message
		final String patreon = errorSvgInVegaMode("2026-12-02 10:01", "foo");
		assertTrue(patreon.contains("Syntax Error?"));
		assertTrue(patreon.contains("Syntax errors happen"));
		assertEquals(4, count(patreon, "<image"), "symbol and QR code, above and below");

		final String liberapay = errorSvgInVegaMode("2026-12-02 10:15", "foo");
		assertTrue(liberapay.contains("Liberapay"));
		assertEquals(2, count(liberapay, "<image"), "QR code, above and below");

		final String github = errorSvgInVegaMode("2026-12-02 10:20", "foo");
		assertTrue(github.contains("sponsor on GitHub"));
		assertEquals(2, count(github, "<image"), "drawing and QR code, above only");

		final String arecibo = errorSvgInVegaMode("2026-12-02 10:02", "arecibo");
		assertEquals(1, count(arecibo, "<image"));
	}

	@Test
	void noMessageWithoutClockOrRule() throws IOException {
		final String noClock = errorSvgInVegaMode(null, "arecibo");
		assertTrue(noClock.contains("Syntax Error?"));
		assertEquals(0, count(noClock, "<image"));

		final String noRule = errorSvgInVegaMode("2026-12-02 10:02", "foo");
		assertTrue(noRule.contains("Syntax Error?"));
		assertEquals(0, count(noRule, "<image"));
	}

}
