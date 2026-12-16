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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;

/**
 * The label of a node drawn on an {@link ACanvas}: its lines of text, in a box or
 * without one.
 * <p>
 * A box is its text plus a border all around, with a padding between the two on
 * each side (ATXT keeps the text off the border, UTXT does not). A label without
 * a box has no padding: it keeps a cell on each side of its text, where a line
 * arriving from the side ends, but no row above nor below: a line arriving from above or below stops right against the
 * text. Either way {@link #getMiddle()} is the row where a line arriving from the
 * side meets the label, and {@code getWidth() / 2} the column where a line
 * arriving from above or below does.
 * <p>
 * Sprites ({@code <$sprite>}) and OpenIconic ({@code <&icon>}) have no text: they
 * are left out.
 */
public final class ALabelBox {

	private final List<String> lines;
	private final boolean framed;
	private final boolean rounded;
	private final HorizontalAlignment alignment;
	private final int padding;
	private final int width;

	private ALabelBox(List<String> lines, boolean framed, boolean rounded, HorizontalAlignment alignment,
			int padding, int width) {
		this.lines = lines;
		this.framed = framed;
		this.rounded = rounded;
		this.alignment = alignment;
		this.padding = padding;
		this.width = width;
	}

	/**
	 * @param display   the label
	 * @param framed    in a box, or only the text
	 * @param rounded   the box has rounded corners (UTXT only)
	 * @param alignment of the lines in the box, when they are not as wide as it
	 * @param padding   the columns between the text and each side of the box (none
	 *                  without a box)
	 */
	public static ALabelBox create(Display display, boolean framed, boolean rounded,
			HorizontalAlignment alignment, int padding) {
		final List<String> lines = getLines(display);
		int textWidth = 1;
		for (String line : lines)
			textWidth = Math.max(textWidth, line.length());
		final int pad = framed ? padding : 0;
		return new ALabelBox(lines, framed, rounded, alignment, pad, textWidth + 2 + 2 * pad);
	}

	/**
	 * The lines of the label, without the sprites and the icons (and the blanks
	 * before them), the {@code <U+221E>} written as the character they stand for;
	 * at least one line, maybe empty.
	 */
	public static List<String> getLines(Display display) {
		final List<String> result = new ArrayList<>();
		if (display != null)
			for (CharSequence line : display)
				result.add(decodeUnicode(line.toString().replaceAll("[ \\t]*<[$&][^>]*>", "")).trim());
		while (result.size() > 0 && result.get(result.size() - 1).length() == 0)
			result.remove(result.size() - 1);
		while (result.size() > 0 && result.get(0).length() == 0)
			result.remove(0);
		if (result.isEmpty())
			return Collections.singletonList("");
		return Collections.unmodifiableList(result);
	}

	private static final Pattern UNICODE = Pattern.compile("<U\\+([0-9A-Fa-f]{4,6})>");

	private static String decodeUnicode(String s) {
		if (s.indexOf("<U+") == -1)
			return s;
		final Matcher m = UNICODE.matcher(s);
		final StringBuffer sb = new StringBuffer();
		while (m.find()) {
			final int codePoint = Integer.parseInt(m.group(1), 16);
			final String replacement = Character.isValidCodePoint(codePoint)
					? new String(Character.toChars(codePoint))
					: m.group();
			m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
		}
		m.appendTail(sb);
		return sb.toString();
	}

	/**
	 * The same label, at least this wide (the WBS {@code width auto} style).
	 */
	public ALabelBox withMinWidth(int minWidth) {
		if (minWidth <= width)
			return this;
		return new ALabelBox(lines, framed, rounded, alignment, padding, minWidth);
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return framed ? lines.size() + 2 : lines.size();
	}

	public int getMiddle() {
		return getHeight() / 2;
	}

	public boolean isFramed() {
		return framed;
	}

	/**
	 * Draws the label, its top left corner at (x, y).
	 */
	public void draw(ACanvas canvas, int x, int y) {
		if (framed)
			canvas.box(x, y, width, getHeight(), rounded);
		final int top = framed ? y + 1 : y;
		final int inner = width - 2 - 2 * padding;
		for (int k = 0; k < lines.size(); k++) {
			final String line = lines.get(k);
			final int room = inner - line.length();
			final int left;
			if (alignment == HorizontalAlignment.RIGHT)
				left = room;
			else if (alignment == HorizontalAlignment.CENTER)
				left = room / 2;
			else
				left = 0;
			// Padded with spaces: the whole text area is opaque
			final StringBuilder sb = new StringBuilder();
			for (int i = 0; i < left; i++)
				sb.append(' ');
			sb.append(line);
			while (sb.length() < inner)
				sb.append(' ');
			canvas.text(x + 1 + padding, top + k, sb.toString());
		}
	}

}
