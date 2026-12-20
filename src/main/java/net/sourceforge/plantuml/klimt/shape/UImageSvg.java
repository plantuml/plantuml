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
package net.sourceforge.plantuml.klimt.shape;

import net.sourceforge.plantuml.klimt.UShapeKind;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.klimt.UShape;
import net.sourceforge.plantuml.utils.NumberParser;
import net.sourceforge.plantuml.utils.SignatureUtils;

public class UImageSvg implements UShape {

	private final String svg;
	private final double scale;
	private int cachedWidth = -1;
	private int cachedHeight = -1;

	public UImageSvg(String svg, double scale) {
		this.svg = Objects.requireNonNull(svg);
		this.scale = scale;
	}

	public String getMD5Hex() {
		return SignatureUtils.getMD5Hex(svg);
	}

	public boolean containsXlink() {
		return svg.contains("xmlns:xlink=\"http://www.w3.org/1999/xlink\"");
	}

	public String getSvg(boolean raw) {
		String result = svg;
		if (raw)
			return result;

		if (result.startsWith("<?xml")) {
			final int idx = result.indexOf("<svg");
			result = result.substring(idx);
		}
		if (result.startsWith("<svg")) {
			final int idx = result.indexOf(">");
			result = "<svg>" + result.substring(idx + 1);
		}
		final String style = extractSvgStyle();
		if (style != null) {
			final String background = extractBackground(style);
			if (background != null) {
				final int width = getData("width");
				final int height = getData("height");
				result = result.replaceFirst("<g>", "<g><rect fill=\"" + background + "\" style=\"" + style
						+ "\" width=\"" + width + "\" height=\"" + height + "\"/> ");
			}

		}
		if (result.startsWith("<svg>") == false)
			throw new IllegalArgumentException();

		return result;
	}

	private static final Pattern BACKGROUND = Pattern.compile("background:([^;]+)");

	private String extractBackground(String style) {
		final Matcher m = BACKGROUND.matcher(style);
		if (m.find())
			return m.group(1);

		return null;
	}

	private static final Pattern STYLE = Pattern.compile("(?i)\\<svg[^>]+style=\"([^\">]+)\"");

	private String extractSvgStyle() {
		final Matcher m = STYLE.matcher(svg);
		if (m.find())
			return m.group(1);

		return null;
	}

	private static final Pattern VIEWBOX = Pattern
			.compile("viewBox[= \"\']+([0-9.]+)[\\s,]+([0-9.]+)[\\s,]+([0-9.]+)[\\s,]+([0-9.]+)");

	public int getData(String name) {
		final Matcher m2 = VIEWBOX.matcher(svg);
		if (m2.find()) {
			if ("width".equals(name)) {
				final String s = m2.group(3);
				// "1.2.3" matches [0-9.]+ but is not a number: the viewBox is then
				// ignored, as if it were missing.
				// Round up (not down): a floor here understates the declared box, and
				// that undersized box is later reused as a hard viewport when this
				// embedded SVG is re-wrapped without its own viewBox, clipping up to
				// 1 unit of real content (see issue #2735, embedded-diagram overflow).
				final double width = NumberParser.parseDouble(s, Double.NaN);
				if (Double.isNaN(width) == false)
					return (int) Math.ceil(width);
			}
			if ("height".equals(name)) {
				final String s = m2.group(4);
				final double height = NumberParser.parseDouble(s, Double.NaN);
				if (Double.isNaN(height) == false)
					return (int) Math.ceil(height);
			}
		}
		final Pattern p = Pattern.compile("(?i)<svg[^>]+" + name + "\\W+(\\d+)");
		final Matcher m = p.matcher(svg);
		if (m.find()) {
			final String s = m.group(1);
			// Too large for an int: handled like a missing attribute
			final Integer result = NumberParser.parseIntOrNull(s);
			if (result != null)
				return result;
		}

		throw new IllegalStateException("Cannot find " + name);
	}

	public double getHeight() {
		if (cachedHeight == -1)
			cachedHeight = getData("height");
		return cachedHeight * scale;
	}

	public double getWidth() {
		if (cachedWidth == -1)
			cachedWidth = getData("width");
		return cachedWidth * scale;
	}

	public double getScale() {
		return scale;
	}

	@Override
	public UShapeKind getShapeKind() {
		return UShapeKind.IMAGE_SVG;
	}

}
