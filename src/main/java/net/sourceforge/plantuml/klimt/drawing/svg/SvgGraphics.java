/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2025, Arnaud Roques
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
package net.sourceforge.plantuml.klimt.drawing.svg;

import static net.sourceforge.plantuml.klimt.color.HColor.TransparentFillBehavior.WITH_FILL_NONE;

import java.awt.geom.PathIterator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.atmp.SvgOption;
import net.sourceforge.plantuml.FileUtils;
import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.code.TranscoderUtil;
import net.sourceforge.plantuml.klimt.UGroupType;
import net.sourceforge.plantuml.klimt.UPath;
import net.sourceforge.plantuml.klimt.awt.PortableImage;
import net.sourceforge.plantuml.klimt.awt.XColor;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColor.TransparentFillBehavior;
import net.sourceforge.plantuml.klimt.color.HColorGradient;
import net.sourceforge.plantuml.klimt.color.HColorLinearGradient;
import net.sourceforge.plantuml.klimt.geom.USegment;
import net.sourceforge.plantuml.klimt.geom.USegmentType;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.UImageSvg;
import net.sourceforge.plantuml.log.Logme;
import net.sourceforge.plantuml.security.SImageIO;
import net.sourceforge.plantuml.security.SecurityProfile;
import net.sourceforge.plantuml.security.SecurityUtils;
import net.sourceforge.plantuml.style.LengthAdjust;
import net.sourceforge.plantuml.teavm.TeaVM;
// ::comment when JAVA8
import net.sourceforge.plantuml.teavm.c.EmbeddedFiles;
// ::done
import net.sourceforge.plantuml.utils.Base64Coder;
import net.sourceforge.plantuml.utils.Log;
import net.sourceforge.plantuml.version.Version;

public class SvgGraphics {

	// http://tutorials.jenkov.com/svg/index.html
	// http://www.svgbasics.com/
	// http://apike.ca/prog_svg_text.html
	// http://www.w3.org/TR/SVG11/shapes.html
	// http://en.wikipedia.org/wiki/Scalable_Vector_Graphics

	// Animation:
	// http://srufaculty.sru.edu/david.dailey/svg/
	// Shadow:
	// http://www.svgbasics.com/filters3.html
	// http://www.w3schools.com/svg/svg_feoffset.asp
	// http://www.adobe.com/svg/demos/samples.html

	private static final String DEFAULT_FONT_FAMILY = "sans-serif";
	private static final String DEFAULT_LENGTH_ADJUST = "spacing";

	private static final String XLINK_TITLE1 = "title";
	private static final String XLINK_TITLE2 = "xlink:title";
	private static final String XLINK_HREF1 = "href";
	private static final String XLINK_HREF2 = "xlink:href";

	final private XmlDocument document;
	final private XmlNode root;
	final private XmlNode defs;
	final private XmlNode gRoot;

	private String fill = "black";
	private String stroke = "black";

	private String strokeWidth;
	private String strokeDasharray = null;
	private final String backcolorString;

	private int maxX = 10;
	private int maxY = 10;

	private final String filterUid;
	private final String shadowId;
	private final String gradientId;
	// null when ids are not prefixed, otherwise the prefix with its trailing '-'
	private final String idPrefix;

	private final SvgOption option;

	private XmlNode pendingBackground;
	private boolean robotoAdded = false;

	final protected void ensureVisible(double x, double y) {
		if (x > maxX)
			maxX = (int) (x + 1);

		if (y > maxY)
			maxY = (int) (y + 1);

	}

	public SvgGraphics(long seed, SvgOption option) {
		this.document = new XmlDocument();

		this.option = option;
		final XDimension2D minDim = option.getMinDim();
		ensureVisible(minDim.getWidth(), minDim.getHeight());

		this.root = getRootNode();

		for (Map.Entry<String, String> ent : option.getRootAttributes().entrySet())
			root.setAttribute(ent.getKey(), ent.getValue());

		// Create a node named defs, which will be the parent
		// for a pair of linear gradient definitions.
		defs = simpleElement("defs");
		gRoot = simpleElement("g");
		gRoot.setAttribute("font-family", DEFAULT_FONT_FAMILY);
		if (option.getLengthAdjust() == LengthAdjust.SPACING)
			gRoot.setAttribute("lengthAdjust", DEFAULT_LENGTH_ADJUST);
		else if (option.getLengthAdjust() == LengthAdjust.SPACING_AND_GLYPHS)
			gRoot.setAttribute("lengthAdjust", "spacingAndGlyphs");
		strokeWidth = format(1);
		this.idPrefix = computeIdPrefix(option.getIdPrefix(), seed);
		this.filterUid = prefixId("b" + getSeed(seed));
		this.shadowId = prefixId("f" + getSeed(seed));
		this.gradientId = prefixId("g" + getSeed(seed));
		if (option.getHover() != null)
			defs.appendChild(getPathHover(option.getHover()));

		if (option.isInteractive()) {
			final XmlNode styles = getStylesForInteractiveMode();
			if (styles != null)
				defs.appendChild(styles);

			final XmlNode script = getScriptForInteractiveMode();
			if (script != null)
				defs.appendChild(script);
		}

		final HColor backcolor = option.getBackcolor();

		if (backcolor instanceof HColorGradient) {
			this.backcolorString = null;
			HColorGradient gr = (HColorGradient) backcolor;
			final String id = this.createSvgGradient(gr.getColor1().toRGB(option.getColorMapper()),
					gr.getColor2().toRGB(option.getColorMapper()), gr.getPolicy());
			this.paintBackcolor("url(#" + id + ")");
		} else if (backcolor == null) {
			this.backcolorString = null;
		} else {
			this.backcolorString = backcolor.toSvg(option.getColorMapper());
			final String color = backcolor.toSvg(option.getColorMapper());
			if (color.equals("#00000000") == false && color.equals("#000000") == false
					&& color.equals("#FFFFFF") == false)
				this.paintBackcolor(color);
		}
	}

	private void addRoboto() {
		if (robotoAdded)
			return;
		// https://stackoverflow.com/questions/36253961/using-google-fonts-with-svg-object
		final XmlNode style = document.createElement("style");
		style.setAttribute("type", "text/css");
		style.setTextContent(
				"@import url('https://fonts.googleapis.com/css?family=Roboto:400,100,100italic,300,300italic,400italic,500,500italic,700,700italic,900,900italic');");
		defs.appendChild(style);
		robotoAdded = true;
	}

	private void paintBackcolor(String back) {
		setFillColor(back);
		setStrokeColor(null);
		pendingBackground = createRectangleInternal(0, 0, 0, 0);
		getG().appendChild(pendingBackground);
	}

	private XmlNode getStylesForInteractiveMode() {
		// Prefer the minified asset to keep interactive SVGs smaller (see issue #2023).
		final String text = getData(option.getInteractiveBaseFilename() + ".min.css");
		if (text == null)
			return null;

		final XmlNode style = document.createElement("style");
		style.setAttribute("type", "text/css");
		style.appendCData(text);
		return style;
	}

//	private Element getStylesForDarkness() {
//		final Element style = simpleElement("style");
//		final StringBuilder text1 = new StringBuilder();
//		final StringBuilder text2 = new StringBuilder("@media (prefers-color-scheme:dark) {");
//		final Pattern p = Pattern.compile("^(\\w)_(\\w+)_(\\w+)$");
//		for (String s : this.classesForDarkness) {
//			final Matcher m = p.matcher(s);
//			if (m.matches() == false)
//				throw new IllegalStateException();
//			final String color1 = m.group(2);
//			final String color2 = m.group(3);
//			final String type = m.group(1);
//			if ("f".equals(type)) {
//				text1.append("*." + s + " {fill:#" + color1 + ";}");
//				text2.append("*." + s + " {fill:#" + color2 + ";}");
//			} else if ("s".equals(type)) {
//				text1.append("*." + s + " {stroke:#" + color1 + ";}");
//				text2.append("*." + s + " {stroke:#" + color2 + ";}");
//			} else
//				throw new IllegalStateException();
//		}
//		text2.append("}");
//		final CDATASection cdata = document.createCDATASection(text1.toString() + text2.toString());
//		style.setAttribute("type", "text/css");
//		style.appendChild(cdata);
//		return style;
//	}

	private XmlNode getScriptForInteractiveMode() {
		// Prefer the minified asset to keep interactive SVGs smaller (see issue #2023).
		final String text = getData(option.getInteractiveBaseFilename() + ".min.js");
		if (text == null)
			return null;

		final XmlNode script = document.createElement("script");
		script.setTextContent(text);
		return script;
	}

	private static String getData(final String name) {
		// ::comment when JAVA8
		if (TeaVM.isC()) {
			// No classpath in the C build: the files are embedded in the executable
			final byte[] data = EmbeddedFiles.read("svg/" + name);
			if (data == null) {
				Log.error("Cannot retrieve " + name);
				return null;
			}
			return new String(data, java.nio.charset.StandardCharsets.UTF_8);
		}
		// ::done
		try {
			final InputStream is = SvgGraphics.class.getResourceAsStream("/svg/" + name);
			if (is == null)
				Log.error("Cannot retrieve " + name);
			else
				return FileUtils.readText(is);
		} catch (IOException e) {
			Logme.error(e);
		}
		return null;
	}

	private XmlNode getPathHover(String hover) {
		final XmlNode style = document.createElement("style");
		style.setAttribute("type", "text/css");
		style.appendCData("path:hover { stroke: " + hover + " !important;}");
		return style;
	}

	/**
	 * Ids like <code>ent0002</code>, <code>lnk3</code> or <code>part1-head</code>
	 * restart in every diagram, so two SVGs inlined in the same HTML page share
	 * ids (issue #3046). <code>!option svgIdPrefix fig1</code> turns them into
	 * <code>fig1-ent0002</code>; the value is an ordinary preprocessor
	 * expression, so <code>%filename_no_extension()</code> or a variable work too.
	 * Without a value, the prefix is derived from the diagram seed, which is
	 * what the shadow and gradient ids already rely on.
	 * <p>
	 * Not prefixed: the targets of user links (<code>[[#anchor]]</code>), which
	 * usually point into the HTML page around the diagram, and the ids inside an
	 * embedded SVG image.
	 * <p>
	 * Also used by the browser engine ({@code SvgGraphicsJs}), so that both write
	 * the same ids.
	 *
	 * @return <code>null</code> when the option is not set, otherwise the prefix
	 *         followed by its <code>-</code> separator
	 */
	public static String computeIdPrefix(String optionValue, long seed) {
		if (optionValue == null)
			return null;

		String prefix = optionValue.trim();
		if (prefix.length() == 0)
			prefix = "d" + getSeed(seed);

		return toXmlName(prefix) + "-";
	}

	// An id must be an XML name: letters, digits, '_', '-' and '.', not starting
	// with a digit, '-' or '.'.
	private static String toXmlName(String s) {
		final StringBuilder sb = new StringBuilder(s.length() + 1);
		for (int i = 0; i < s.length(); i++) {
			final char c = s.charAt(i);
			if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '-'
					|| c == '.')
				sb.append(c);
			else
				sb.append('_');
		}
		final char first = sb.charAt(0);
		if ((first >= 'a' && first <= 'z') == false && (first >= 'A' && first <= 'Z') == false && first != '_')
			sb.insert(0, '_');
		return sb.toString();
	}

	private String prefixId(String id) {
		if (idPrefix == null)
			return id;
		return idPrefix + id;
	}

	private static String getSeed(final long seed) {
		return Long.toString(Math.abs(seed), 36);
	}

	// This method returns a reference to a simple XML
	// element node that has no attributes.
	private XmlNode simpleElement(String type) {
		final XmlNode theElement = document.createElement(type);
		root.appendChild(theElement);
		return theElement;
	}

	// This method returns a reference to a root node that
	// has already been set as the document root.
	private XmlNode getRootNode() {
		// Create the root node named svg and set it as the document root.
		final XmlNode svg = document.createElement("svg");
		document.setRoot(svg);

		// Add PlantUML version as processing instruction inside svg element
		// (placed as first child of <svg> for Confluence compatibility)
		// https://github.com/plantuml/plantuml/issues/2583
		svg.appendProcessingInstruction("plantuml", Version.versionString());

		// Set some attributes on the root node that are
		// required for proper rendering. Note that the
		// approach used here is somewhat different from the
		// approach used in the earlier program named Svg01,
		// particularly with regard to the style.
		svg.setAttribute("xmlns", "http://www.w3.org/2000/svg");
		svg.setAttribute("xmlns:xlink", "http://www.w3.org/1999/xlink");
		svg.setAttribute("version", "1.1");

		if (option.getTitle() != null) {
			// Create a title element and set its text
			final XmlNode title = document.createElement("title");
			title.setTextContent(option.getTitle());
			svg.appendChild(title);
		}

		final String desc = option.getDesc();
		if (desc != null) {
			// Create a desc element and set its text
			final XmlNode descElement = document.createElement("desc");
			descElement.setTextContent(desc);
			svg.appendChild(descElement);
		}
		return svg;
	}

	public void svgEllipse(double x, double y, double xRadius, double yRadius, double deltaShadow) {
		manageShadow(deltaShadow);
		if (hidden == false) {
			final XmlNode elt = document.createElement("ellipse");
			elt.setAttribute("cx", format(x));
			elt.setAttribute("cy", format(y));
			elt.setAttribute("rx", format(xRadius));
			elt.setAttribute("ry", format(yRadius));
			fillMe(elt);
			styleMe(elt, null);
			addFilterShadowId(elt, deltaShadow);
			getG().appendChild(elt);
		}
		ensureVisible(x + xRadius + deltaShadow * 2, y + yRadius + deltaShadow * 2);
	}

	public void svgArcEllipse(double rx, double ry, double x1, double y1, double x2, double y2) {
		if (hidden == false) {
			final String path = "M" + format(x1) + "," + format(y1) + " A" + format(rx) + "," + format(ry) + " 0 0 0 "
					+ format(x2) + " " + format(y2);
			final XmlNode elt = document.createElement("path");
			elt.setAttribute("d", path);
			fillMe(elt);
			styleMe(elt, null);
			getG().appendChild(elt);
		}
		ensureVisible(x1, y1);
		ensureVisible(x2, y2);
	}

	private Map<List<Object>, String> gradients = new HashMap<List<Object>, String>();

	public String createSvgGradient(String color1, String color2, char policy) {
		final List<Object> key = Arrays.asList((Object) color1, color2, policy);
		String id = gradients.get(key);
		if (id == null) {
			final XmlNode elt = document.createElement("linearGradient");
			if (policy == '|') {
				elt.setAttribute("x1", "0%");
				elt.setAttribute("y1", "50%");
				elt.setAttribute("x2", "100%");
				elt.setAttribute("y2", "50%");
			} else if (policy == '\\') {
				elt.setAttribute("x1", "0%");
				elt.setAttribute("y1", "100%");
				elt.setAttribute("x2", "100%");
				elt.setAttribute("y2", "0%");
			} else if (policy == '-') {
				elt.setAttribute("x1", "50%");
				elt.setAttribute("y1", "0%");
				elt.setAttribute("x2", "50%");
				elt.setAttribute("y2", "100%");
			} else {
				elt.setAttribute("x1", "0%");
				elt.setAttribute("y1", "0%");
				elt.setAttribute("x2", "100%");
				elt.setAttribute("y2", "100%");
			}
			id = gradientId + gradients.size();
			gradients.put(key, id);
			elt.setAttribute("id", id);

			final XmlNode stop1 = document.createElement("stop");
			stop1.setAttribute("stop-color", shortenColor(color1));
			stop1.setAttribute("offset", "0%");
			final XmlNode stop2 = document.createElement("stop");
			stop2.setAttribute("stop-color", shortenColor(color2));
			stop2.setAttribute("offset", "100%");

			elt.appendChild(stop1);
			elt.appendChild(stop2);
			defs.appendChild(elt);
		}
		return id;
	}

	public String createSvgGradient(HColorLinearGradient gr, ColorMapper mapper) {
		final List<Object> key = buildLinearGradientKey(gr, mapper);
		String id = gradients.get(key);
		if (id == null) {
			final XmlNode elt = document.createElement("linearGradient");
			if (gr.isUserSpaceOnUse()) {
				elt.setAttribute("gradientUnits", "userSpaceOnUse");
				elt.setAttribute("x1", format(gr.getX1()));
				elt.setAttribute("y1", format(gr.getY1()));
				elt.setAttribute("x2", format(gr.getX2()));
				elt.setAttribute("y2", format(gr.getY2()));
			} else {
				elt.setAttribute("x1", formatPercent(gr.getX1()));
				elt.setAttribute("y1", formatPercent(gr.getY1()));
				elt.setAttribute("x2", formatPercent(gr.getX2()));
				elt.setAttribute("y2", formatPercent(gr.getY2()));
			}
			if (gr.getSpreadMethod() != HColorLinearGradient.SpreadMethod.PAD) {
				elt.setAttribute("spreadMethod", gr.getSpreadMethod().name().toLowerCase(Locale.ENGLISH));
			}
			id = gradientId + gradients.size();
			gradients.put(key, id);
			elt.setAttribute("id", id);

			for (HColorLinearGradient.Stop stop : gr.getStops()) {
				final XmlNode stopElt = document.createElement("stop");
				stopElt.setAttribute("offset", formatPercent(stop.getOffset()));
				final XColor color = stop.getColor().toColor(mapper);
				stopElt.setAttribute("stop-color", shortenColor(XColor.toHexRGBColor(color.getRGB())));
				final double opacity = (color.getAlpha() / 255.0) * stop.getOpacity();
				if (opacity < 0.9999)
					stopElt.setAttribute("stop-opacity", formatOpacity(opacity));
				elt.appendChild(stopElt);
			}
			defs.appendChild(elt);
		}
		return id;
	}

	private List<Object> buildLinearGradientKey(HColorLinearGradient gr, ColorMapper mapper) {
		final List<Object> key = new ArrayList<Object>();
		key.add("linear");
		key.add(Boolean.valueOf(gr.isUserSpaceOnUse()));
		key.add(gr.getSpreadMethod().name());
		key.add(Double.valueOf(gr.getX1()));
		key.add(Double.valueOf(gr.getY1()));
		key.add(Double.valueOf(gr.getX2()));
		key.add(Double.valueOf(gr.getY2()));
		for (HColorLinearGradient.Stop stop : gr.getStops()) {
			final XColor color = stop.getColor().toColor(mapper);
			key.add(Double.valueOf(stop.getOffset()));
			key.add(XColor.toHexRGBColor(color.getRGB()));
			key.add(Double.valueOf(stop.getOpacity()));
		}
		return key;
	}

	private String format(double xx) {
		return StringUtils.formatDecimal(xx * option.getScale(), option.getDecimal());
	}

	private String formatBoolean(double x) {
		return x == 0 ? "0" : "1";
	}

	private String formatPercent(double value) {
		final int decimal = Math.max(option.getDecimal(), 2);
		return StringUtils.formatDecimal(value * 100.0, decimal) + "%";
	}

	private String formatOpacity(double value) {
		if (value <= 0.0)
			return "0";
		if (value >= 1.0)
			return "1";
		final int decimal = Math.max(option.getDecimal(), 2);
		return StringUtils.formatDecimal(value, decimal);
	}

	public final void setFillColor(String fill) {
		setFillColor(fill, WITH_FILL_NONE);
	}

	public final void setFillColor(String fill, TransparentFillBehavior transparentFillBehaviour) {
		switch (transparentFillBehaviour) {
		case WITH_FILL_NONE:
			this.fill = fixColor(fill);
			break;
		case WITH_FILL_OPACITY:
			this.fill = fill;
			break;
		}
	}

	public final void setStrokeColor(String stroke) {
		this.stroke = fixColor(stroke);
	}

	// https://forum.plantuml.net/12469/package-background-transparent-package-default-background?show=12479#c12479
	// https://github.com/plantuml/plantuml-server/issues/348#issuecomment-2581253011
	// https://github.com/plantuml/plantuml/issues/2071
	private String fixColor(String color) {
		return color == null || "#00000000".equals(color) ? "none" : color;
	}

	// Shortens #RRGGBB into #RGB when each pair has two identical digits.
	// Longer forms (#RRGGBBAA) and named/url colors are returned unchanged.
	private String shortenColor(String color) {
		if (color == null || color.length() != 7 || color.charAt(0) != '#')
			return color;

		if (color.charAt(1) == color.charAt(2) && color.charAt(3) == color.charAt(4)
				&& color.charAt(5) == color.charAt(6))
			return "#" + color.charAt(1) + color.charAt(3) + color.charAt(5);

		return color;
	}

	public final void setStrokeWidth(double strokeWidth, double[] strokeDasharray) {
		this.strokeWidth = format(strokeWidth);
		if (strokeDasharray == null)
			this.strokeDasharray = null;
		else
			this.strokeDasharray = "" + format(strokeDasharray[0]) + "," + format(strokeDasharray[1]);
	}

	public final XmlNode getG() {
		if (pendingElements.size() == 0)
			return gRoot;

		return pendingElements.get(0);
	}

	public void svgRectangle(double x, double y, double width, double height, double rx, double ry, double deltaShadow
	/* , String id, String codeLine */) {
		if (height <= 0 || width <= 0) {
			return;
			// To be restored when Teoz will be finished
			// throw new IllegalArgumentException();
		}
		manageShadow(deltaShadow);
		if (hidden == false) {
			final XmlNode elt = createRectangleInternal(x, y, width, height);
			addFilterShadowId(elt, deltaShadow);
			if (rx > 0 && ry > 0) {
				elt.setAttribute("rx", format(rx));
				elt.setAttribute("ry", format(ry));
			}
//			if (id != null)
//				elt.setAttribute("id", id);
//
//			if (codeLine != null)
//				elt.setAttribute("codeLine", codeLine);

			getG().appendChild(elt);
		}
		ensureVisible(x + width + 2 * deltaShadow, y + height + 2 * deltaShadow);
	}

	private XmlNode createRectangleInternal(double x, double y, double width, double height) {
		final XmlNode elt = document.createElement("rect");
		elt.setAttribute("x", format(x));
		elt.setAttribute("y", format(y));
		elt.setAttribute("width", format(width));
		elt.setAttribute("height", format(height));
		fillMe(elt);
		styleMe(elt, null);
		return elt;
	}

	public void svgLine(double x1, double y1, double x2, double y2, double deltaShadow) {
		manageShadow(deltaShadow);
		if (hidden == false) {
			final XmlNode elt = document.createElement("line");
			elt.setAttribute("x1", format(x1));
			elt.setAttribute("y1", format(y1));
			elt.setAttribute("x2", format(x2));
			elt.setAttribute("y2", format(y2));
			styleMe(elt, null);
			addFilterShadowId(elt, deltaShadow);
			getG().appendChild(elt);
		}
		ensureVisible(x1 + 2 * deltaShadow, y1 + 2 * deltaShadow);
		ensureVisible(x2 + 2 * deltaShadow, y2 + 2 * deltaShadow);
	}

	private void styleMe(XmlNode elt, String suppStyle) {
		if (strokeWidth.equals("0"))
			return;

		final StringBuilder style = new StringBuilder();

		style.append("stroke:" + shortenColor(stroke) + ";");
		// When there is no stroke, stroke-width and stroke-dasharray are useless
		if ("none".equals(stroke) == false) {
			style.append("stroke-width:" + strokeWidth + ";");

			if (strokeDasharray != null)
				style.append("stroke-dasharray:" + strokeDasharray + ";");
		}

		if (suppStyle != null)
			style.append(suppStyle);

		elt.setAttribute("style", style.toString());
	}

	public void svgPolygon(double deltaShadow, double... points) {
		if (TeaVM.a())
			assert points.length % 2 == 0;
		manageShadow(deltaShadow);
		if (hidden == false) {
			final XmlNode elt = document.createElement("polygon");
			final StringBuilder sb = new StringBuilder();
			for (double coord : points) {
				if (sb.length() > 0)
					sb.append(",");

				sb.append(format(coord));
			}
			elt.setAttribute("points", sb.toString());
			fillMe(elt);
			styleMe(elt, "stroke-linejoin:miter;stroke-miterlimit:10;");
			addFilterShadowId(elt, deltaShadow);
			getG().appendChild(elt);
		}

		for (int i = 0; i < points.length; i += 2) {
			ensureVisible(points[i] + 2 * deltaShadow, points[i + 1] + 2 * deltaShadow);
		}

	}

	public void text(String text, double x, double y, String fontFamily, int fontSize, String fontWeight,
			String fontStyle, String textDecoration, double textLength, Map<String, String> attributes,
			String textBackColor) {
		text(text, x, y, fontFamily, fontSize, fontWeight, fontStyle, textDecoration, textLength, attributes,
				textBackColor, 0);
	}

	public void text(String text, double x, double y, String fontFamily, int fontSize, String fontWeight,
			String fontStyle, String textDecoration, double textLength, Map<String, String> attributes,
			String textBackColor, int orientation) {
		if (hidden == false) {
			final XmlNode elt = document.createElement("text");
			// required for web-kit based browsers
			// elt.setAttribute("text-rendering", "geometricPrecision");
			elt.setAttribute("x", format(x));
			elt.setAttribute("y", format(y));
			fillMe(elt);

			// Add rotation if needed
			if (orientation == 90) {
				elt.setAttribute("transform", "rotate(-90 " + format(x) + " " + format(y) + ")");
			} else if (orientation == 270) {
				elt.setAttribute("transform", "rotate(90 " + format(x) + " " + format(y) + ")");
			}
			elt.setAttribute("font-size", format(fontSize));
			// elt.setAttribute("text-anchor", "middle");

//			if (option.getFont() == null) {
			// lengthAdjust is set once on the root <g> element (inherited here).
			// Only textLength must be emitted per <text> since it is not inheritable.
			// A single glyph has no inter-character spacing to adjust, so textLength
			// would have no visible effect: skip it to reduce output size.
			if (text.length() > 1 && (option.getLengthAdjust() == LengthAdjust.SPACING
					|| option.getLengthAdjust() == LengthAdjust.SPACING_AND_GLYPHS))
				elt.setAttribute("textLength", format(textLength));
//			}

			if (fontWeight != null)
				elt.setAttribute("font-weight", fontWeight);

			if (fontStyle != null)
				elt.setAttribute("font-style", fontStyle);

			if (textDecoration != null)
				elt.setAttribute("text-decoration", textDecoration);

			if (fontFamily != null) {

				if ("roboto".equalsIgnoreCase(fontFamily))
					addRoboto();

				// http://plantuml.sourceforge.net/qa/?qa=5432/svg-monospace-output-has-wrong-font-family
				if ("monospaced".equalsIgnoreCase(fontFamily))
					fontFamily = "monospace";

				if (fontFamily.equalsIgnoreCase(DEFAULT_FONT_FAMILY) == false)
					elt.setAttribute("font-family", fontFamily);

				if (fontFamily.equalsIgnoreCase("monospace") || fontFamily.equalsIgnoreCase("courier"))
					text = text.replace(' ', (char) 160);

			}
			if (textBackColor != null) {
				final String backFilterId = getFilterBackColor(textBackColor);
				elt.setAttribute("filter", "url(#" + backFilterId + ")");
			}
			for (Map.Entry<String, String> ent : attributes.entrySet())
				elt.setAttribute(ent.getKey(), ent.getValue());

			elt.setTextContent(text);
			// elt.appendChild(document.createCDATASection(text));
			getG().appendChild(elt);

			// http://forum.plantuml.net/9158/hyperlink-without-underline
			// if (textDecoration != null && textDecoration.contains("underline")) {
			// final double delta = 2;
			// final Element elt2 = document.createElement("line");
			// elt2.setAttribute("x1", format(x));
			// elt2.setAttribute("y1", format(y + delta));
			// elt2.setAttribute("x2", format(x + textLength));
			// elt2.setAttribute("y2", format(y + delta));
			// elt2.setAttribute("style", getStyleInternal(fill, "1.0", null));
			// getG().appendChild(elt2);
			// }

		}
		ensureVisible(x, y);
		ensureVisible(x + textLength, y);
	}

	private final Map<String, String> filterBackColor = new HashMap<String, String>();

	private String getIdFilterBackColor(String color) {
		String result = filterBackColor.get(color);
		if (result == null) {
			result = filterUid + filterBackColor.size();
			filterBackColor.put(color, result);
		}
		return result;
	}

	private String getFilterBackColor(String color) {
		String id = filterBackColor.get(color);
		if (id != null)
			return id;

		id = getIdFilterBackColor(color);
		final XmlNode filter = document.createElement("filter");
		filter.setAttribute("id", id);
		filter.setAttribute("x", "0");
		filter.setAttribute("y", "0");
		filter.setAttribute("width", "1");
		filter.setAttribute("height", "1");
		addFilter(filter, "feFlood", "flood-color", color, "result", "flood");
		addFilter(filter, "feComposite", "in", "SourceGraphic", "in2", "flood", "operator", "over");
		defs.appendChild(filter);
		return id;
	}

	public void createXml(OutputStream os) throws IOException {
		finalizeRootAttributes();
		String s = document.toXml(0);
		for (Map.Entry<String, String> ent : images.entrySet()) {
			final String k = "<" + ent.getKey() + "/>";
			s = s.replace(k, ent.getValue());
		}
		os.write(s.getBytes(StandardCharsets.UTF_8));
	}

	private void finalizeRootAttributes() {
		final int maxXscaled = (int) (maxX * option.getScale());
		final int maxYscaled = (int) (maxY * option.getScale());
		String style = "width:" + maxXscaled + "px;height:" + maxYscaled + "px;";

		if (backcolorString != null && "#00000000".equals(backcolorString) == false)
			style += "background:" + backcolorString + ";";

		if (option.getSvgDimensionStyle()) {
			root.setAttribute("style", style);
			root.setAttribute("width", format(maxX) + "px");
			root.setAttribute("height", format(maxY) + "px");
		}
		root.setAttribute("viewBox", "0 0 " + maxXscaled + " " + maxYscaled);
		root.setAttribute("zoomAndPan", "magnify");
		root.setAttribute("preserveAspectRatio", option.getPreserveAspectRatio());
		// root.setAttribute("contentScriptType", "application/ecmascript");
		root.setAttribute("contentStyleType", "text/css");

		if (pendingBackground != null) {
			pendingBackground.setAttribute("width", format(maxX));
			pendingBackground.setAttribute("height", format(maxY));
		}
	}

	public void svgPath(double x, double y, UPath path, double deltaShadow) {
		manageShadow(deltaShadow);
		ensureVisible(x, y);
		final StringBuilder sb = new StringBuilder(path.size() * 12);
		for (USegment seg : path) {
			final USegmentType type = seg.getSegmentType();
			final double coord[] = seg.getCoord();
			if (type == USegmentType.SEG_MOVETO) {
				sb.append("M" + format(coord[0] + x) + "," + format(coord[1] + y) + " ");
				ensureVisible(coord[0] + x + 2 * deltaShadow, coord[1] + y + 2 * deltaShadow);
			} else if (type == USegmentType.SEG_LINETO) {
				sb.append("L" + format(coord[0] + x) + "," + format(coord[1] + y) + " ");
				ensureVisible(coord[0] + x + 2 * deltaShadow, coord[1] + y + 2 * deltaShadow);
			} else if (type == USegmentType.SEG_QUADTO) {
				sb.append("Q" + format(coord[0] + x) + "," + format(coord[1] + y) + " " + format(coord[2] + x) + ","
						+ format(coord[3] + y) + " ");
				ensureVisible(coord[0] + x + 2 * deltaShadow, coord[1] + y + 2 * deltaShadow);
				ensureVisible(coord[2] + x + 2 * deltaShadow, coord[3] + y + 2 * deltaShadow);
			} else if (type == USegmentType.SEG_CUBICTO) {
				sb.append("C" + format(coord[0] + x) + "," + format(coord[1] + y) + " " + format(coord[2] + x) + ","
						+ format(coord[3] + y) + " " + format(coord[4] + x) + "," + format(coord[5] + y) + " ");
				ensureVisible(coord[0] + x + 2 * deltaShadow, coord[1] + y + 2 * deltaShadow);
				ensureVisible(coord[2] + x + 2 * deltaShadow, coord[3] + y + 2 * deltaShadow);
				ensureVisible(coord[4] + x + 2 * deltaShadow, coord[5] + y + 2 * deltaShadow);
			} else if (type == USegmentType.SEG_ARCTO) {
				// A25,25 0,0 5,395,40
				sb.append("A" + format(coord[0]) + "," + format(coord[1]) + " " + format(coord[2]) + " "
						+ formatBoolean(coord[3]) + " " + formatBoolean(coord[4]) + " " + format(coord[5] + x) + ","
						+ format(coord[6] + y) + " ");
				ensureVisible(coord[5] + coord[0] + x + 2 * deltaShadow, coord[6] + coord[1] + y + 2 * deltaShadow);
			} else if (type == USegmentType.SEG_CLOSE) {
				// Nothing
			} else {
				Log.println("unknown3 " + seg);
			}

		}
		if (hidden == false) {
			final XmlNode elt = document.createElement("path");
			elt.setAttribute("d", sb.toString().trim());
			styleMe(elt, null);
			fillMe(elt);
			final String id = path.getComment();
			if (id != null)
				elt.setAttribute("id", prefixId(id));

			final String codeLine = path.getCodeLine();
			if (codeLine != null)
				elt.setAttribute("codeLine", codeLine);

			addFilterShadowId(elt, deltaShadow);
			getG().appendChild(elt);
		}
	}

	// Same as fill.matches("#[0-9A-Fa-f]{8}"), without compiling a regex at each call.
	private static boolean isHexColorWithAlpha(String color) {
		if (color.length() != 9 || color.charAt(0) != '#')
			return false;

		for (int i = 1; i < 9; i++) {
			final char c = color.charAt(i);
			if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))
				continue;

			return false;
		}
		return true;
	}

	private void fillMe(XmlNode elt) {
		if (isHexColorWithAlpha(fill)) {
			elt.setAttribute("fill", shortenColor(fill.substring(0, 7)));
			final double opacity = Integer.parseInt(fill.substring(7), 16) / 255.0;
			elt.setAttribute("fill-opacity", formatOpacity(opacity));
		} else {
			elt.setAttribute("fill", shortenColor(fill));
		}
	}

	private void addFilterShadowId(final XmlNode elt, double deltaShadow) {
		if (deltaShadow > 0)
			elt.setAttribute("filter", "url(#" + shadowId + ")");

	}

	private StringBuilder currentPath = null;

	public void newpath() {
		currentPath = new StringBuilder();

	}

	public void moveto(double x, double y) {
		currentPath.append("M" + format(x) + "," + format(y) + " ");
		ensureVisible(x, y);
	}

	public void lineto(double x, double y) {
		currentPath.append("L" + format(x) + "," + format(y) + " ");
		ensureVisible(x, y);
	}

	public void closepath() {
		currentPath.append("Z ");

	}

	public void curveto(double x1, double y1, double x2, double y2, double x3, double y3) {
		currentPath.append("C" + format(x1) + "," + format(y1) + " " + format(x2) + "," + format(y2) + " " + format(x3)
				+ "," + format(y3) + " ");
		ensureVisible(x1, y1);
		ensureVisible(x2, y2);
		ensureVisible(x3, y3);

	}

	public void quadto(double x1, double y1, double x2, double y2) {
		currentPath.append("Q" + format(x1) + "," + format(y1) + " " + format(x2) + "," + format(y2) + " ");
		ensureVisible(x1, y1);
		ensureVisible(x2, y2);
	}

	public void fill(int windingRule) {
		if (hidden == false) {
			final XmlNode elt = document.createElement("path");
			elt.setAttribute("d", currentPath.toString());
			fillMe(elt);
			getG().appendChild(elt);
		}
		currentPath = null;

	}

	public void drawPathIterator(double x, double y, PathIterator path) {

		this.newpath();
		final double coord[] = new double[6];
		while (path.isDone() == false) {
			final int code = path.currentSegment(coord);
			if (code == PathIterator.SEG_MOVETO)
				this.moveto(coord[0] + x, coord[1] + y);
			else if (code == PathIterator.SEG_LINETO)
				this.lineto(coord[0] + x, coord[1] + y);
			else if (code == PathIterator.SEG_CLOSE)
				this.closepath();
			else if (code == PathIterator.SEG_CUBICTO)
				this.curveto(coord[0] + x, coord[1] + y, coord[2] + x, coord[3] + y, coord[4] + x, coord[5] + y);
			else if (code == PathIterator.SEG_QUADTO)
				this.quadto(coord[0] + x, coord[1] + y, coord[2] + x, coord[3] + y);
			else
				throw new UnsupportedOperationException("code=" + code);

			path.next();
		}

		this.fill(path.getWindingRule());

	}

	public void svgImage(PortableImage image, double x, double y) throws IOException {
		if (hidden == false) {
			final XmlNode elt = document.createElement("image");
			elt.setAttribute("width", format(image.getWidth()));
			elt.setAttribute("height", format(image.getHeight()));
			elt.setAttribute("x", format(x));
			elt.setAttribute("y", format(y));
			final String s = toBase64(image);
			elt.setAttribute("xlink:href", "data:image/png;base64," + s);
			getG().appendChild(elt);
		}
		ensureVisible(x, y);
		ensureVisible(x + image.getWidth(), y + image.getHeight());
	}

	private final Map<String, String> images = new HashMap<String, String>();

	private void svgImageUnsecure(UImageSvg image, double x, double y) {
		if (hidden == false) {
			String svg = manageScale(image);
			final String pos = "<svg x=\"" + format(x) + "\" y=\"" + format(y) + "\">";
			svg = pos + svg.substring(5);
			final String key = "imagesvginlined" + image.getMD5Hex() + images.size();
			final XmlNode elt = document.createElement(key);
			getG().appendChild(elt);
			images.put(key, svg);
		}
		ensureVisible(x, y);
		ensureVisible(x + image.getData("width"), y + image.getData("height"));
	}

	public void svgImage(UImageSvg image, double x, double y) {
		if (SecurityUtils.getSecurityProfile() == SecurityProfile.INSECURE) {
			svgImageUnsecure(image, x, y);
			return;
		}

		// https://developer.mozilla.org/fr/docs/Web/SVG/Element/image
		if (hidden == false) {
			final XmlNode elt = document.createElement("image");
			elt.setAttribute("width", format(image.getWidth()));
			elt.setAttribute("height", format(image.getHeight()));
			elt.setAttribute("x", format(x));
			elt.setAttribute("y", format(y));

			String svg = manageScale(image);

			final String svgHeader;
			if (image.containsXlink())
				svgHeader = "<svg height=\"" + (int) (image.getHeight() * option.getScale()) + "\" width=\""
						+ (int) (image.getWidth() * option.getScale())
						+ "\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" xmlns=\"http://www.w3.org/2000/svg\" >";
			else
				svgHeader = "<svg height=\"" + (int) (image.getHeight() * option.getScale()) + "\" width=\""
						+ (int) (image.getWidth() * option.getScale()) + "\" xmlns=\"http://www.w3.org/2000/svg\" >";

			svg = svgHeader + svg.substring(5);

			final String s = toBase64(svg);
			elt.setAttribute("xlink:href", "data:image/svg+xml;base64," + s);

			getG().appendChild(elt);
		}
		ensureVisible(x, y);
		ensureVisible(x + image.getData("width"), y + image.getData("height"));
	}

	private String manageScale(UImageSvg svgImage) {
		final double svgScale = svgImage.getScale();
		String svg = svgImage.getSvg(false);
		if (svgScale * option.getScale() == 1)
			return svg;

		final String svg2 = svg.replace('\n', ' ').replace('\r', ' ');
		if (svg2.contains("<g ") == false && svg2.contains("<g>") == false) {
			svg = svg.replaceFirst("\\<svg\\>", "<svg><g>");
			svg = svg.replaceFirst("\\</svg\\>", "</g></svg>");
		}
		final String factor = format(svgScale);
		final String s1 = "\\<g\\b";
		final String s2 = "<g transform=\"scale(" + factor + "," + factor + ")\" ";
		svg = svg.replaceFirst(s1, s2);
		return svg;
	}

	private String toBase64(PortableImage image) throws IOException {
		if (TeaVM.isTeaVM()) {
			// No javax.imageio in a TeaVM build: the image is encoded in C, or in plain Java
			// in the browser (PngEncoderLossless), never through a canvas, which loses colors
			final String url = image.toPngDataUrlLossless();
			return url.substring(url.indexOf(',') + 1);
		}
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		SImageIO.write(image, "png", baos);
		final byte data[] = baos.toByteArray();
		return new String(Base64Coder.encode(data));
	}

	private String toBase64(String s) {
		final byte data[] = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
		return new String(Base64Coder.encode(data));
	}

	// Shadow

	private boolean withShadow = false;

	private void manageShadow(double deltaShadow) {
		if (deltaShadow != 0) {
			if (withShadow == false) {
				// <filter id="f1" x="0" y="0" width="120%" height="120%">
				final XmlNode filter = document.createElement("filter");
				filter.setAttribute("id", shadowId);
				filter.setAttribute("x", "-1");
				filter.setAttribute("y", "-1");
				filter.setAttribute("width", "300%");
				filter.setAttribute("height", "300%");
				addFilter(filter, "feGaussianBlur", "result", "blurOut", "stdDeviation", format(2));
				addFilter(filter, "feColorMatrix", "type", "matrix", "in", "blurOut", "result", "blurOut2", "values",
						"0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 .4 0");
				addFilter(filter, "feOffset", "result", "blurOut3", "in", "blurOut2", "dx", format(4), "dy", format(4));
				addFilter(filter, "feBlend", "in", "SourceGraphic", "in2", "blurOut3", "mode", "normal");
				defs.appendChild(filter);

			}
			withShadow = true;
		}
	}

	private void addFilter(XmlNode filter, String name, String... data) {
		if (TeaVM.a())
			assert data.length % 2 == 0;
		final XmlNode elt = document.createElement(name);
		for (int i = 0; i < data.length; i += 2)
			elt.setAttribute(data[i], data[i + 1]);

		filter.appendChild(elt);
	}

	private boolean hidden;

	public void setHidden(boolean hidden) {
		this.hidden = hidden;
	}

	public static final String META_HEADER = "<!--SRC=[";

	public static String getMetadataHex(String comment) {
		try {
			final String encoded = TranscoderUtil.getDefaultTranscoderProtected().encode(comment);
			return encoded;
		} catch (IOException e) {
			return "ERROR42";
		}
	}

	public void addCommentMetadata(String metadata) {
		// https://github.com/plantuml/plantuml/issues/2306
		final String signature = getMetadataHex(metadata);
		getG().appendProcessingInstruction("plantuml-src", signature);
	}

	public void addComment(String comment) {
		getG().appendComment(comment);
	}

	private static class LinkData {
		private final String url;
		private final String title;
		private final String target;

		public LinkData(String url, String title, String target) {
			// javascript: security issue
			if (SecurityUtils.ignoreThisLink(Objects.requireNonNull(url)))
				this.url = "";
			else
				this.url = url;
			this.title = title;
			this.target = target;
		}

		private static final Pattern p = Pattern.compile("\\<U\\+([0-9A-Fa-f]+)\\>");

		String getXlinkTitle() {
			if (title == null)
				return url;

			// Line breaks first: a decoded backslash followed by "n" is not a line break
			final Matcher m = p.matcher(title.replaceAll("\\\\n", "\n"));
			final StringBuffer sb = new StringBuffer(); // Can't be switched to StringBuilder in order to support Java 8
			while (m.find()) {
				final String num = m.group(1);
				final char c = (char) Integer.parseInt(num, 16);
				m.appendReplacement(sb, Matcher.quoteReplacement("" + c));
			}
			m.appendTail(sb);

			return sb.toString();
		}

		public void updateAttributesOf(XmlNode element) {
			element.setAttribute("target", target);
			element.setAttribute(XLINK_HREF1, url);
			element.setAttribute(XLINK_HREF2, url);
			element.setAttribute("xlink:type", "simple");
			element.setAttribute("xlink:actuate", "onRequest");
			element.setAttribute("xlink:show", "new");
			final String title = getXlinkTitle();
			element.setAttribute(XLINK_TITLE1, title);
			element.setAttribute(XLINK_TITLE2, title);

		}
	}

	private final List<XmlNode> pendingElements = new ArrayList<>();

	/*
	 * Note: SVG does not support nested links (<a> within <a>). Thus, we manage
	 * link openings carefully to ensure only the topmost link remains active at any
	 * given time.
	 */
	private final List<LinkData> activeLinks = new ArrayList<>();

	/**
	 * Moves the first pending element (typically a link or group) to the document's
	 * SVG group.
	 */
	private void closeTopPendingElement() {
		final XmlNode element = pendingElements.get(0);
		pendingElements.remove(0);
		if (element.getFirstChild() != null)
			getG().appendChild(element);
	}

	/**
	 * Closes the most recently opened link if necessary.
	 *
	 * Validates state to ensure no nested or invalid link closures occur.
	 */
	private void closeTopActiveLinkIfNeeded() {
		if (activeLinks.size() > 0) {
			if (pendingElements.get(0).getTagName().equals("a") == false)
				throw new IllegalStateException("Expected top pending element to be a link.");
			// Move active link element to document since it's being closed
			closeTopPendingElement();
		}

		// Check for invalid state: no links should remain pending
		for (XmlNode elt : pendingElements)
			if (elt.getTagName().equals("a"))
				throw new IllegalStateException();

	}

	private void addTopOpenedLinkIfNeeded() {
		if (activeLinks.size() > 0) {
			final LinkData link = activeLinks.get(0);
			pendingElements.add(0, document.createElement("a"));
			link.updateAttributesOf(pendingElements.get(0));
		}
	}

	/**
	 * Opens a new link and adds it to the list of active links.
	 */
	public void openLink(String url, String title, String target) {
		// References for related issue fixes:
		// https://github.com/plantuml/plantuml/issues/1951
		// https://github.com/plantuml/plantuml/issues/2069
		// https://github.com/plantuml/plantuml/issues/2148

		// Ensure previous active link is closed before opening a new one
		closeTopActiveLinkIfNeeded();
		activeLinks.add(0, new LinkData(url, title, target));

		// Create a new pending link element based on provided details
		addTopOpenedLinkIfNeeded();
	}

	/**
	 * Closes the currently active link and updates the pending elements
	 * accordingly.
	 */
	public void closeLink() {
		if (pendingElements.size() == 0 || activeLinks.size() == 0
				|| pendingElements.get(0).getTagName().equals("a") == false)
			throw new IllegalStateException("Attempting to close a link in an invalid state.");

		// Close active link properly
		closeTopActiveLinkIfNeeded();
		activeLinks.remove(0);

		// Re-create pending link element if necessary
		addTopOpenedLinkIfNeeded();

	}

	/**
	 * Closes the current SVG group element.
	 */
	public void closeGroup() {
		if (pendingElements.size() == 0)
			throw new IllegalStateException();

		// Ensure any active links are closed first
		closeTopActiveLinkIfNeeded();

		closeTopPendingElement();

		// Restore link state after closing group if needed
		addTopOpenedLinkIfNeeded();
	}

	public void startGroup(Map<UGroupType, String> typeIdents) {
		if (typeIdents.isEmpty())
			throw new IllegalArgumentException();

		// Close any active link before starting a new group
		closeTopActiveLinkIfNeeded();

		pendingElements.add(0, document.createElement("g"));
		for (Map.Entry<UGroupType, String> entry : typeIdents.entrySet())
			document.applyGroupAttribute(pendingElements.get(0), entry.getKey(), entry.getValue(), idPrefix);

		// Restore link state after group creation if needed
		addTopOpenedLinkIfNeeded();

	}

}
