package net.sourceforge.plantuml.asciiverse;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;

class ACanvasTest {

	private static String render(ACanvas canvas, boolean unicode) throws IOException {
		final InfinitePlan plan = new InfinitePlan(unicode ? FileFormat.UTXT : FileFormat.ATXT);
		canvas.asciiDraw(plan);
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		plan.exportTxt(baos);
		return new String(baos.toByteArray(), UTF_8).replace(System.lineSeparator(), "\n");
	}

	// A box, a line leaving its bottom border, a bus with two lines down: every
	// junction comes from the directions, whatever the drawing order
	private static ACanvas tree(boolean unicode, boolean rounded) {
		final ACanvas canvas = new ACanvas(unicode, false);
		canvas.vline(2, 2, 4);
		canvas.hline(0, 4, 4);
		canvas.vline(0, 4, 5);
		canvas.vline(4, 4, 5);
		canvas.box(0, 0, 5, 3, rounded);
		canvas.text(1, 1, "abc");
		return canvas;
	}

	@Test
	void junctionsInUnicode() throws IOException {
		assertEquals("┌───┐\n" //
				+ "│abc│\n" //
				+ "└─┬─┘\n" //
				+ "  │\n" //
				+ "┌─┴─┐\n" //
				+ "│   │\n", render(tree(true, false), true));
	}

	@Test
	void junctionsInAscii() throws IOException {
		assertEquals(",---.\n" //
				+ "|abc|\n" //
				+ "`-+-'\n" //
				+ "  |\n" //
				+ ",-+-.\n" //
				+ "|   |\n", render(tree(false, false), false));
	}

	// ASCII has the corners of the sequence diagrams, for a rounded box as for the
	// elbows of the lines, and '+' wherever a line meets a border or another line
	@Test
	void cornersInAscii() throws IOException {
		final ACanvas canvas = new ACanvas(false, true);
		canvas.box(0, 0, 5, 3, true);
		canvas.text(1, 1, "abc");
		canvas.hline(4, 6, 1);
		canvas.vline(6, 0, 2);
		canvas.hline(6, 8, 0);
		canvas.hline(6, 8, 2);
		assertEquals(",---. ,--\n" //
				+ "|abc+-+\n" //
				+ "`---' `--\n", render(canvas, false));
	}

	@Test
	void roundedBox() throws IOException {
		assertEquals("╭───╮\n" //
				+ "│abc│\n" //
				+ "╰─┬─╯\n" //
				+ "  │\n" //
				+ "┌─┴─┐\n" //
				+ "│   │\n", render(tree(true, true), true));
	}

	@Test
	void roundedElbowsAndCrossing() throws IOException {
		final ACanvas canvas = new ACanvas(true, true);
		canvas.hline(0, 2, 1);
		canvas.vline(1, 0, 2);
		canvas.hline(1, 2, 0);
		canvas.hline(1, 2, 2);
		assertEquals(" ╭─\n" //
				+ "─┼─\n" //
				+ " ╰─\n", render(canvas, true));
	}

	@Test
	void textHidesTheLines() throws IOException {
		final ACanvas canvas = new ACanvas(true, false);
		canvas.hline(0, 6, 0);
		canvas.text(2, 0, "ab");
		assertEquals("──ab───\n", render(canvas, true));
	}

	// The padding of ATXT keeps the text off the border of its box, also when the
	// box is wider than the text
	@Test
	void paddedBox() throws IOException {
		final ALabelBox label = ALabelBox.create(Display.create("ab"), true, true, HorizontalAlignment.LEFT, 1);
		assertEquals(6, label.getWidth());
		final ACanvas canvas = new ACanvas(false, true);
		label.withMinWidth(8).draw(canvas, 0, 0);
		assertEquals(",------.\n" //
				+ "| ab   |\n" //
				+ "`------'\n", render(canvas, false));
	}

	// Without a box, no padding: only the side cell where a line ends
	@Test
	void labelWithoutBoxKeepsASideCell() throws IOException {
		final ALabelBox label = ALabelBox.create(Display.create("a <&flag> b<U+221E>"), false, false,
				HorizontalAlignment.LEFT, 1);
		assertEquals(1, label.getHeight());
		assertEquals(6, label.getWidth());
		final ACanvas canvas = new ACanvas(true, false);
		label.draw(canvas, 3, 0);
		canvas.hline(0, 3, 0);
		assertEquals("────a b∞\n", render(canvas, true));
	}

}
