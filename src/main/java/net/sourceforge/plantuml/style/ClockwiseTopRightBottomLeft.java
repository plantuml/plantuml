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
 *
 */
package net.sourceforge.plantuml.style;

import java.util.regex.Pattern;

import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.utils.NumberParser;

public class ClockwiseTopRightBottomLeft {

	private static final ClockwiseTopRightBottomLeft NONE = new ClockwiseTopRightBottomLeft(0, 0, 0, 0);

	private final double top;
	private final double right;
	private final double bottom;
	private final double left;

	public static ClockwiseTopRightBottomLeft same(double value) {
		return new ClockwiseTopRightBottomLeft(value, value, value, value);
	}

	public static ClockwiseTopRightBottomLeft none() {
		return NONE;
	}

	private static final Pattern SPACES = Pattern.compile(" +");
	private static final Pattern NUMBERS_ONLY = Pattern.compile("[0-9 ]+");

	private static boolean isOnlyNumbersAndSpaces(String value) {
		return NUMBERS_ONLY.matcher(value).matches();
	}

	public static ClockwiseTopRightBottomLeft read(String value) {
		if (isOnlyNumbersAndSpaces(value) == false)
			return none();

		final String[] split = SPACES.split(value.trim());

		if (split.length > 4)
			return none();

		// An empty or overflowing number makes the whole value invalid
		final double[] v = new double[split.length];
		for (int i = 0; i < split.length; i++) {
			final Integer n = NumberParser.parseIntOrNull(split[i]);
			if (n == null)
				return none();
			v[i] = n;
		}

		switch (v.length) {
		case 1:
			return new ClockwiseTopRightBottomLeft(v[0], v[0], v[0], v[0]);
		case 2:
			return new ClockwiseTopRightBottomLeft(v[0], v[1], v[0], v[1]);
		case 3:
			return new ClockwiseTopRightBottomLeft(v[0], v[1], v[2], v[1]);
		default:
			return new ClockwiseTopRightBottomLeft(v[0], v[1], v[2], v[3]);
		}
	}

	public static ClockwiseTopRightBottomLeft margin1margin2(double margin1, double margin2) {
		return topRightBottomLeft(margin1, margin2, margin1, margin2);
	}

	public static ClockwiseTopRightBottomLeft topRightBottomLeft(double top, double right, double bottom, double left) {
		return new ClockwiseTopRightBottomLeft(top, right, bottom, left);
	}

	private ClockwiseTopRightBottomLeft(double top, double right, double bottom, double left) {
		this.top = top;
		this.right = right;
		this.bottom = bottom;
		this.left = left;
	}

	public ClockwiseTopRightBottomLeft incTop(double delta) {
		return new ClockwiseTopRightBottomLeft(top + delta, right, bottom, left);
	}

	@Override
	public String toString() {
		return "" + top + ":" + right + ":" + bottom + ":" + left;
	}

	public final double getTop() {
		return top;
	}

	public final double getRight() {
		return right;
	}

	public final double getBottom() {
		return bottom;
	}

	public final double getLeft() {
		return left;
	}

	public static ClockwiseTopRightBottomLeft marginForDocument(StyleBuilder styleBuilder) {
		final Style style = styleBuilder.getMergedStyle(StyleQueries.DOCUMENT);
		return style.getMargin();
	}

	public UTranslate getTranslate() {
		return new UTranslate(left, top);
	}

	public XDimension2D apply(XDimension2D dim) {
		return new XDimension2D(left + dim.getWidth() + right, top + dim.getHeight() + bottom);
	}

	public boolean isZero() {
		return left == 0 && right == 0 && top == 0 && bottom == 0;
	}

}