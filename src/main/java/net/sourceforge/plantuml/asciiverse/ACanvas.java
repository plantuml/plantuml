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
package net.sourceforge.plantuml.asciiverse;

import java.util.Map;
import java.util.TreeMap;

/**
 * A sparse grid of characters for the diagrams drawn as boxes joined by lines
 * (WBS, MindMap). The drawing may start anywhere, negative coordinates included:
 * its size is known once everything is drawn, before it is copied to the
 * {@link InfinitePlan}.
 * <p>
 * A line is not stored as a character but as the directions it leaves each cell
 * in, so that where lines and box borders meet the cell gets the right junction
 * ({@code ┬}, {@code ├}, {@code ┼}...), whatever the drawing order. Text is
 * opaque: it hides the lines under it. The characters are Unicode box drawing for
 * UTXT, plain ASCII for ATXT; the callers never write a drawing character
 * themselves.
 * <p>
 * The ASCII is the one of the sequence diagrams: {@code , . ` '} for every
 * corner, of a box as of a line, and {@code +} wherever a line meets another one
 * or a border.
 */
public final class ACanvas implements AsciiBlock {

	private static final int UP = 1;
	private static final int DOWN = 2;
	private static final int LEFT = 4;
	private static final int RIGHT = 8;
	private static final int DIRECTIONS = UP | DOWN | LEFT | RIGHT;

	// The cell is the corner of a box, possibly rounded: in Unicode, a corner of a
	// line (an elbow) is rounded or not for the whole canvas
	private static final int BOX_CORNER = 16;
	private static final int ROUNDED = 32;

	private static final class Cell {
		private int lines;
		private char text;
		private boolean hasText;
	}

	private final boolean unicode;
	private final boolean roundedElbows;
	private final TreeMap<Integer, TreeMap<Integer, Cell>> rows = new TreeMap<>();

	/**
	 * @param unicode       box drawing characters (UTXT) rather than ASCII (ATXT)
	 * @param roundedElbows in Unicode, the corners of the lines are rounded
	 *                      ({@code ╭}) rather than square ({@code ┌})
	 */
	public ACanvas(boolean unicode, boolean roundedElbows) {
		this.unicode = unicode;
		this.roundedElbows = roundedElbows;
	}

	private Cell cell(int x, int y) {
		TreeMap<Integer, Cell> row = rows.get(y);
		if (row == null) {
			row = new TreeMap<>();
			rows.put(y, row);
		}
		Cell result = row.get(x);
		if (result == null) {
			result = new Cell();
			row.put(x, result);
		}
		return result;
	}

	/**
	 * A horizontal line from x1 to x2, both included: each end only leaves its
	 * cell towards the other one. Nothing is drawn when both ends are the same.
	 */
	public void hline(int x1, int x2, int y) {
		final int from = Math.min(x1, x2);
		final int to = Math.max(x1, x2);
		for (int x = from; x <= to && from < to; x++) {
			if (x > from)
				cell(x, y).lines |= LEFT;
			if (x < to)
				cell(x, y).lines |= RIGHT;
		}
	}

	/**
	 * A vertical line from y1 to y2, both included, as {@link #hline}.
	 */
	public void vline(int x, int y1, int y2) {
		final int from = Math.min(y1, y2);
		final int to = Math.max(y1, y2);
		for (int y = from; y <= to && from < to; y++) {
			if (y > from)
				cell(x, y).lines |= UP;
			if (y < to)
				cell(x, y).lines |= DOWN;
		}
	}

	/**
	 * Text, written over whatever was there: the lines under it are hidden.
	 */
	public void text(int x, int y, String s) {
		for (int i = 0; i < s.length(); i++) {
			final Cell cell = cell(x + i, y);
			cell.text = s.charAt(i);
			cell.hasText = true;
		}
	}

	/**
	 * The border of a box, its top left corner at (x, y); the inside is blanked, so
	 * that it hides the lines behind it. A line ending on the border makes a
	 * junction with it.
	 */
	public void box(int x, int y, int width, int height, boolean rounded) {
		if (width < 2 || height < 2)
			throw new IllegalArgumentException();
		final int x2 = x + width - 1;
		final int y2 = y + height - 1;
		hline(x, x2, y);
		hline(x, x2, y2);
		vline(x, y, y2);
		vline(x2, y, y2);
		final int corner = BOX_CORNER | (rounded ? ROUNDED : 0);
		cell(x, y).lines |= corner;
		cell(x2, y).lines |= corner;
		cell(x2, y2).lines |= corner;
		cell(x, y2).lines |= corner;
		final StringBuilder blank = new StringBuilder();
		for (int i = 0; i < width - 2; i++)
			blank.append(' ');
		for (int j = y + 1; j < y2; j++)
			text(x + 1, j, blank.toString());
	}

	private char charOf(Cell cell) {
		if (cell.hasText)
			return cell.text;
		final int lines = cell.lines & DIRECTIONS;
		if (lines == 0)
			return ' ';
		if ((lines & (LEFT | RIGHT)) == 0)
			return unicode ? '│' : '|';
		if ((lines & (UP | DOWN)) == 0)
			return unicode ? '─' : '-';
		final int corner = cornerIndex(lines);
		if (corner >= 0) {
			if (unicode == false)
				return ",.'`".charAt(corner);
			final boolean rounded;
			if ((cell.lines & BOX_CORNER) != 0)
				rounded = (cell.lines & ROUNDED) != 0;
			else
				rounded = roundedElbows;
			return (rounded ? "╭╮╯╰" : "┌┐┘└").charAt(corner);
		}
		if (unicode == false)
			return '+';
		if (lines == DIRECTIONS)
			return '┼';
		if ((lines & LEFT) == 0)
			return '├';
		if ((lines & RIGHT) == 0)
			return '┤';
		if ((lines & UP) == 0)
			return '┬';
		return '┴';
	}

	// The corners, clockwise from the top left one; -1 when the lines are not a
	// corner
	private static int cornerIndex(int lines) {
		if (lines == (DOWN | RIGHT))
			return 0;
		if (lines == (DOWN | LEFT))
			return 1;
		if (lines == (UP | LEFT))
			return 2;
		if (lines == (UP | RIGHT))
			return 3;
		return -1;
	}

	private int minX() {
		int result = Integer.MAX_VALUE;
		for (TreeMap<Integer, Cell> row : rows.values())
			result = Math.min(result, row.firstKey());
		return result;
	}

	private int maxX() {
		int result = Integer.MIN_VALUE;
		for (TreeMap<Integer, Cell> row : rows.values())
			result = Math.max(result, row.lastKey());
		return result;
	}

	@Override
	public ADimension2D asciiDimension() {
		if (rows.isEmpty())
			return new ADimension2D(0, 0);
		return new ADimension2D(maxX() - minX() + 1, rows.lastKey() - rows.firstKey() + 1);
	}

	/**
	 * Copies the drawing to the plan, its top left corner on the current position
	 * of the plan. The spaces are not copied: nothing is under them.
	 */
	@Override
	public void asciiDraw(InfinitePlan plan) {
		if (rows.isEmpty())
			return;
		final int x0 = minX();
		final int y0 = rows.firstKey();
		for (Map.Entry<Integer, TreeMap<Integer, Cell>> row : rows.entrySet())
			for (Map.Entry<Integer, Cell> cell : row.getValue().entrySet()) {
				final char c = charOf(cell.getValue());
				if (c != ' ')
					plan.move(cell.getKey() - x0, row.getKey() - y0).drawChar(c);
			}
	}

}
