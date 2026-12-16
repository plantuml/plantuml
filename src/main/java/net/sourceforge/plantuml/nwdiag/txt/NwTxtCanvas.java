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
package net.sourceforge.plantuml.nwdiag.txt;

import java.util.Map;
import java.util.TreeMap;

import net.sourceforge.plantuml.asciiverse.ADimension2D;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;

/**
 * The characters drawn so far, in a sparse grid: the drawing may start anywhere,
 * and its size is known once everything is drawn, before it is copied to the
 * {@link InfinitePlan}.
 */
final class NwTxtCanvas {

	private final TreeMap<Integer, Map<Integer, Character>> rows = new TreeMap<>();

	void put(int x, int y, char c) {
		Map<Integer, Character> row = rows.get(y);
		if (row == null) {
			row = new TreeMap<>();
			rows.put(y, row);
		}
		row.put(x, c);
	}

	void text(int x, int y, String s) {
		for (int i = 0; i < s.length(); i++)
			put(x + i, y, s.charAt(i));
	}

	char get(int x, int y) {
		final Map<Integer, Character> row = rows.get(y);
		if (row == null)
			return ' ';
		final Character c = row.get(x);
		return c == null ? ' ' : c;
	}

	private int minX() {
		int result = Integer.MAX_VALUE;
		for (Map<Integer, Character> row : rows.values())
			for (Integer x : row.keySet())
				result = Math.min(result, x);
		return result;
	}

	private int maxX() {
		int result = Integer.MIN_VALUE;
		for (Map<Integer, Character> row : rows.values())
			for (Integer x : row.keySet())
				result = Math.max(result, x);
		return result;
	}

	private int minY() {
		return rows.firstKey();
	}

	private int maxY() {
		return rows.lastKey();
	}

	ADimension2D getDimension() {
		if (rows.isEmpty())
			return new ADimension2D(0, 0);
		return new ADimension2D(maxX() - minX() + 1, maxY() - minY() + 1);
	}

	/**
	 * Copies the drawing to the plan, its top left corner on the current position of
	 * the plan. The spaces are not copied: nothing is under them.
	 */
	void drawOn(InfinitePlan plan) {
		if (rows.isEmpty())
			return;
		final int x0 = minX();
		final int y0 = minY();
		for (Map.Entry<Integer, Map<Integer, Character>> row : rows.entrySet())
			for (Map.Entry<Integer, Character> cell : row.getValue().entrySet())
				if (cell.getValue() != ' ')
					plan.move(cell.getKey() - x0, row.getKey() - y0).drawChar(cell.getValue());
	}

}
