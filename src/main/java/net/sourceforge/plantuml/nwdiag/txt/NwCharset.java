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

/**
 * The characters of a network diagram drawn as text: Unicode box drawing for UTXT,
 * plain ASCII for ATXT (NWDIAG.md, 4.4). The renderer never writes a drawing
 * character itself.
 */
final class NwCharset {

	private final boolean unicode;

	NwCharset(boolean unicode) {
		this.unicode = unicode;
	}

	char bus() {
		return unicode ? '═' : '=';
	}

	// A line leaving the bus downwards, arriving from above, or both
	char busDown() {
		return unicode ? '╤' : '+';
	}

	char busUp() {
		return unicode ? '╧' : '+';
	}

	char busBoth() {
		return unicode ? '╪' : '+';
	}

	boolean isBus(char c) {
		return c == bus() || c == busDown() || c == busUp() || c == busBoth();
	}

	// The vertical line of a node
	char line() {
		return unicode ? '│' : '|';
	}

	// The horizontal part of the elbow of a peer link
	char elbow() {
		return unicode ? '─' : '-';
	}

	// The corner of the elbow of a peer link: where the line goes, up or down, and
	// to the left or to the right
	char elbowCorner(boolean up, boolean toTheRight) {
		if (unicode == false)
			return '+';
		if (up)
			return toTheRight ? '└' : '┘';
		return toTheRight ? '┌' : '┐';
	}

	char boxH() {
		return unicode ? '─' : '-';
	}

	char boxV() {
		return unicode ? '│' : '|';
	}

	// The corners of a box, clockwise from the top left one; rounded for the round
	// shapes
	char boxCorner(int corner, boolean rounded) {
		if (unicode)
			return (rounded ? "╭╮╯╰" : "┌┐┘└").charAt(corner);
		return (rounded ? "())(" : ",.'`").charAt(corner);
	}

	// Where a line meets the top or the bottom border of a box
	char boxTop() {
		return unicode ? '┴' : '+';
	}

	char boxBottom() {
		return unicode ? '┬' : '+';
	}

	char groupH() {
		return unicode ? '┄' : '.';
	}

	char groupV() {
		return unicode ? '┆' : ':';
	}

	// The corners of a group, clockwise from the top left one
	char groupCorner(int corner) {
		if (unicode)
			return "┌┐┘└".charAt(corner);
		return "..''".charAt(corner);
	}

}
