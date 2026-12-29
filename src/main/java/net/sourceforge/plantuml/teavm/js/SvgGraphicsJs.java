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
 */
package net.sourceforge.plantuml.teavm.js;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.xml.Document;
import org.teavm.jso.dom.xml.Element;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.klimt.UGroupType;
import net.sourceforge.plantuml.klimt.drawing.svg.PortableSvgDocument;
import net.sourceforge.plantuml.klimt.drawing.svg.SvgGraphics;
import net.sourceforge.plantuml.security.SecurityUtils;

/**
 * SVG Graphics implementation for TeaVM. Uses browser's native DOM API instead
 * of javax.xml.
 */
public class SvgGraphicsJs {
	// ::remove file when JAVA8

	private static final String SVG_NS = "http://www.w3.org/2000/svg";

	private final Element svgRoot;
	private final Element defs;
	private final Element mainGroup;
	private final Document document;

	private final List<Element> groupStack = new ArrayList<Element>();

	private String fillColor = "#000000";
	private String strokeColor = "#000000";
	private double strokeWidth = 1.0;
	private double[] strokeDasharray = null;

	/**
	 * Background rectangle covering the whole viewBox. Created in the constructor
	 * when a non-trivial background color is provided, and resized to the final
	 * diagram dimensions in {@link #updateSvgSize(double, double, double)}.
	 */
	private Element pendingBackground = null;

	/**
	 * Prefix of the element ids and of the references to them
	 * (<code>!option svgIdPrefix</code>), with its trailing <code>-</code>, or
	 * <code>null</code> when ids are not prefixed. Computed by
	 * {@link SvgGraphics#computeIdPrefix(String, long)}, as for the Java backend.
	 */
	private String idPrefix = null;

	
	public SvgGraphicsJs() {
		this(null);
	}

	/**
	 * Creates a new SVG graphics context for TeaVM rendering.
	 *
	 * <p>
	 * The SVG root element is created without explicit {@code width},
	 * {@code height}, or {@code viewBox} attributes. These are set later by
	 * {@link #updateSvgSize(double, double, double)} once the actual diagram
	 * dimensions and scale factor are known.
	 */
	public SvgGraphicsJs(String defaultBackgroundcolor) {
		this.document = HTMLDocument.current();

		// Create SVG root element
		this.svgRoot = createSvgElement("svg");
		svgRoot.setAttribute("xmlns", SVG_NS);
		svgRoot.setAttribute("version", "1.1");

		// Create defs for gradients, filters, etc.
		this.defs = createSvgElement("defs");
		svgRoot.appendChild(defs);

		// Paint background (must be added before mainGroup so it sits behind
		// every drawing). The rect dimensions are filled in by updateSvgSize().
		// Aligned with SvgGraphics.paintBackcolor(): skip null, transparent, pure
		// black and pure white to avoid emitting a useless rectangle.
		if (defaultBackgroundcolor != null && defaultBackgroundcolor.equals("#00000000") == false
				&& defaultBackgroundcolor.equals("#000000") == false
				&& defaultBackgroundcolor.equals("#FFFFFF") == false) {
			pendingBackground = createSvgElement("rect");
			pendingBackground.setAttribute("x", "0");
			pendingBackground.setAttribute("y", "0");
			pendingBackground.setAttribute("width", "0");
			pendingBackground.setAttribute("height", "0");
			pendingBackground.setAttribute("fill", defaultBackgroundcolor);
			pendingBackground.setAttribute("stroke", "none");
			svgRoot.appendChild(pendingBackground);
			svgRoot.setAttribute("style", "background-color:" + defaultBackgroundcolor + ";");
		}

		// Create main group for all drawings
		this.mainGroup = createSvgElement("g");
		svgRoot.appendChild(mainGroup);
		groupStack.add(mainGroup);
	}

	/**
	 * Sets the prefix of the element ids (see {@link #idPrefix}). Must be called
	 * before anything is drawn.
	 */
	public void setIdPrefix(String idPrefix) {
		this.idPrefix = idPrefix;
	}

	private Element currentGroup() {
		return groupStack.get(groupStack.size() - 1);
	}

	public void startGroup(Map<UGroupType, String> attrs) {
		// Close any active link before starting a new group (same as SvgGraphics)
		closeTopActiveLinkIfNeeded();

		final Element element = createSvgElement("g");
		final ElementAdapterJs ielement = new ElementAdapterJs(element);
		final PortableSvgDocument idocument = new SvgDocumentJs();
		for (Map.Entry<UGroupType, String> entry : attrs.entrySet())
			idocument.applyGroupAttribute(ielement, entry.getKey(), entry.getValue(), idPrefix);

		currentGroup().appendChild(element);
		groupStack.add(element);

		// Restore link state inside the new group if needed
		addTopOpenedLinkIfNeeded();
	}

	public void closeGroup() {
		// Ensure any active link is closed first, so that it ends up inside this group
		closeTopActiveLinkIfNeeded();

		if (groupStack.size() > 1)
			groupStack.remove(groupStack.size() - 1);

		// Restore link state after closing the group if needed
		addTopOpenedLinkIfNeeded();
	}

	// ========================================================================
	// Hyperlinks
	// ========================================================================

	/**
	 * Data of one opened link. Mirrors the private {@code LinkData} of
	 * {@link SvgGraphics}, so that both backends emit the same {@code <a>} markup.
	 */
	private static class LinkData {
		private final String url;
		private final String title;
		private final String target;

		LinkData(String url, String title, String target) {
			// javascript: security issue, same filter as the Java backend
			if (url == null || SecurityUtils.ignoreThisLink(url))
				this.url = "";
			else
				this.url = url;
			this.title = title;
			this.target = target;
		}

		private static final Pattern UNICODE_ESCAPE = Pattern.compile("\\<U\\+([0-9A-Fa-f]+)\\>");

		private String getXlinkTitle() {
			if (title == null)
				return url;

			// Line breaks first: a decoded backslash followed by "n" is not a line break
			final Matcher m = UNICODE_ESCAPE.matcher(title.replaceAll("\\\\n", "\n"));
			final StringBuffer sb = new StringBuffer(); // StringBuilder is not accepted by Matcher in Java 8
			while (m.find()) {
				final char c = (char) Integer.parseInt(m.group(1), 16);
				m.appendReplacement(sb, Matcher.quoteReplacement("" + c));
			}
			m.appendTail(sb);

			return sb.toString();
		}

		void updateAttributesOf(Element element) {
			final String xlinkTitle = getXlinkTitle();
			element.setAttribute("target", target);
			element.setAttribute("href", url);
			setXlinkAttribute(element, "href", url);
			setXlinkAttribute(element, "type", "simple");
			setXlinkAttribute(element, "actuate", "onRequest");
			setXlinkAttribute(element, "show", "new");
			element.setAttribute("title", xlinkTitle);
			setXlinkAttribute(element, "title", xlinkTitle);
		}
	}

	/**
	 * Links that are currently open, the innermost one first. SVG does not support
	 * nested links ({@code <a>} within {@code <a>}), so only the innermost one is
	 * materialized as an element, on top of {@link #groupStack}.
	 */
	private final List<LinkData> activeLinks = new ArrayList<LinkData>();

	/**
	 * Opens a link. The {@code <a>} element is put on {@link #groupStack}, and is
	 * attached to its parent only when closed, and only if it received a child.
	 *
	 * @see SvgGraphics#openLink(String, String, String)
	 */
	public void openLink(String url, String title, String target) {
		// See https://github.com/plantuml/plantuml/issues/1951
		// https://github.com/plantuml/plantuml/issues/2069
		// https://github.com/plantuml/plantuml/issues/2148
		closeTopActiveLinkIfNeeded();
		activeLinks.add(0, new LinkData(url, title, target));
		addTopOpenedLinkIfNeeded();
	}

	public void closeLink() {
		if (activeLinks.size() == 0 || isLinkOnTop() == false)
			throw new IllegalStateException("Attempting to close a link in an invalid state.");

		closeTopActiveLinkIfNeeded();
		activeLinks.remove(0);

		// Re-create the element of the enclosing link, if any
		addTopOpenedLinkIfNeeded();
	}

	/**
	 * The {@code <a>} element of the innermost active link while it is on top of
	 * {@link #groupStack}, {@code null} otherwise. Invariant: it is non-null if and
	 * only if {@link #activeLinks} is not empty.
	 */
	private Element openedLink = null;

	private boolean isLinkOnTop() {
		return openedLink != null && currentGroup() == openedLink;
	}

	private void closeTopActiveLinkIfNeeded() {
		if (activeLinks.size() == 0)
			return;
		if (isLinkOnTop() == false)
			throw new IllegalStateException("Expected top element to be a link.");

		final Element link = openedLink;
		openedLink = null;
		groupStack.remove(groupStack.size() - 1);
		// An empty <a> is useless: skip it, as SvgGraphics does
		if (hasChildNodes(link))
			currentGroup().appendChild(link);
	}

	private void addTopOpenedLinkIfNeeded() {
		if (activeLinks.size() == 0)
			return;
		openedLink = createSvgElement("a");
		activeLinks.get(0).updateAttributesOf(openedLink);
		groupStack.add(openedLink);
	}

	@JSBody(params = { "element" }, script = "return element.firstChild != null;")
	private static native boolean hasChildNodes(Element element);

	@JSBody(params = { "element", "name",
			"value" }, script = "element.setAttributeNS('http://www.w3.org/1999/xlink', 'xlink:' + name, value);")
	private static native void setXlinkAttribute(Element element, String name, String value);

	/**
	 * Embeds the PlantUML source into the SVG as a {@code plantuml-src} processing
	 * instruction, mirroring {@link net.sourceforge.plantuml.klimt.drawing.svg.SvgGraphics#addCommentMetadata(String)}.
	 *
	 * <p>
	 * The source is encoded with the very same transcoder used by the classic Java
	 * backend (see {@link SvgGraphics#getMetadataHex(String)}), so the produced
	 * {@code plantuml-src} is byte-for-byte compatible with the one emitted by the
	 * server and understood by editor.plantuml.com.
	 *
	 * <p>
	 * The processing instruction is appended to the main group, exactly as the
	 * classic backend appends it to {@code getG()}.
	 *
	 * @param metadata the raw PlantUML source to embed (may be {@code null})
	 * @see <a href="https://github.com/plantuml/plantuml/issues/2761">issue #2761</a>
	 */
	public void addCommentMetadata(String metadata) {
		if (metadata == null)
			return;
		// https://github.com/plantuml/plantuml/issues/2306
		final String signature = SvgGraphics.getMetadataHex(metadata);
		appendProcessingInstruction(mainGroup, "plantuml-src", signature);
	}

	@JSBody(params = { "tagName" }, script = "return document.createElementNS('http://www.w3.org/2000/svg', tagName);")
	private static native Element createSvgElement(String tagName);

	@JSBody(params = { "parent", "target",
			"data" }, script = "parent.appendChild(parent.ownerDocument.createProcessingInstruction(target, data));")
	private static native void appendProcessingInstruction(Element parent, String target, String data);

	public Element getSvgRoot() {
		return svgRoot;
	}

	/**
	 * Updates the SVG root element dimensions to match the actual diagram content,
	 * applying a scale factor.
	 *
	 * <p>
	 * The {@code viewBox} is set to the logical (unscaled) dimensions, while
	 * {@code width} and {@code height} are set to the scaled dimensions. This lets
	 * the browser render the SVG at the desired display size while preserving the
	 * internal coordinate system.
	 *
	 * @param width  the logical width of the diagram content
	 * @param height the logical height of the diagram content
	 * @param scale  the scale factor (1.0 = no scaling)
	 */
	public void updateSvgSize(double width, double height, double scale) {
		final int w = (int) Math.ceil(width);
		final int h = (int) Math.ceil(height);
		svgRoot.setAttribute("viewBox", "0 0 " + w + " " + h);
		svgRoot.setAttribute("width", format(w * scale));
		svgRoot.setAttribute("height", format(h * scale));

		// Resize the background rectangle to cover the full viewBox now that the
		// final diagram dimensions are known.
		if (pendingBackground != null) {
			pendingBackground.setAttribute("width", String.valueOf(w));
			pendingBackground.setAttribute("height", String.valueOf(h));
		}
	}

	public void setFillColor(String color) {
		this.fillColor = color != null ? color : "none";
	}

	public void setStrokeColor(String color) {
		this.strokeColor = color != null ? color : "none";
	}

	public void setStrokeWidth(double width) {
		this.strokeWidth = width;
		this.strokeDasharray = null;
	}

	public void setStrokeWidth(double width, double[] dasharray) {
		this.strokeWidth = width;
		this.strokeDasharray = dasharray;
	}

	public void drawRectangle(double x, double y, double width, double height) {
		drawRectangle(x, y, width, height, 0, 0);
	}

	public void drawRectangle(double x, double y, double width, double height, double rx, double ry) {
		Element rect = createSvgElement("rect");
		rect.setAttribute("x", format(x));
		rect.setAttribute("y", format(y));
		rect.setAttribute("width", format(width));
		rect.setAttribute("height", format(height));
		if (rx > 0)
			rect.setAttribute("rx", format(rx));
		if (ry > 0)
			rect.setAttribute("ry", format(ry));
		applyStyles(rect);
		currentGroup().appendChild(rect);
	}

	public void drawCircle(double cx, double cy, double r) {
		Element circle = createSvgElement("circle");
		circle.setAttribute("cx", format(cx));
		circle.setAttribute("cy", format(cy));
		circle.setAttribute("r", format(r));
		applyStyles(circle);
		currentGroup().appendChild(circle);
	}

	public void drawEllipse(double cx, double cy, double rx, double ry) {
		Element ellipse = createSvgElement("ellipse");
		ellipse.setAttribute("cx", format(cx));
		ellipse.setAttribute("cy", format(cy));
		ellipse.setAttribute("rx", format(rx));
		ellipse.setAttribute("ry", format(ry));
		applyStyles(ellipse);
		currentGroup().appendChild(ellipse);
	}

	public void drawLine(double x1, double y1, double x2, double y2) {
		Element line = createSvgElement("line");
		line.setAttribute("x1", format(x1));
		line.setAttribute("y1", format(y1));
		line.setAttribute("x2", format(x2));
		line.setAttribute("y2", format(y2));
		applyStrokeStyle(line);
		currentGroup().appendChild(line);
	}

	public void drawPolyline(double... points) {
		Element polyline = createSvgElement("polyline");
		polyline.setAttribute("points", formatPoints(points));
		polyline.setAttribute("fill", "none");
		applyStrokeStyle(polyline);
		currentGroup().appendChild(polyline);
	}

	public void drawPolygon(double... points) {
		Element polygon = createSvgElement("polygon");
		polygon.setAttribute("points", formatPoints(points));
		applyStyles(polygon);
		currentGroup().appendChild(polygon);
	}

	public void drawPath(String pathData) {
		Element path = createSvgElement("path");
		path.setAttribute("d", pathData);
		applyStyles(path);
		currentGroup().appendChild(path);
	}

	public void drawText(String text, double x, double y, String fontFamily, int fontSize) {
		drawText(text, x, y, fontFamily, fontSize, null, null, null, null);
	}

	public void drawText(String text, double x, double y, String fontFamily, int fontSize, String fontWeight,
			String fontStyle, String textDecoration, String backColor) {
		drawText(text, x, y, fontFamily, fontSize, fontWeight, fontStyle, textDecoration, backColor, 0);
	}

	public void drawText(String text, double x, double y, String fontFamily, int fontSize, String fontWeight,
			String fontStyle, String textDecoration, String backColor, int orientation) {
		// Draw background rectangle if backColor is specified
		if (backColor != null) {
			double[] metrics = measureTextCanvas(text, fontFamily, fontSize,
					fontWeight != null ? fontWeight : "normal");
			double width = metrics[0];
			double height = metrics[1];
			Element rect = createSvgElement("rect");
			rect.setAttribute("x", format(x));
			rect.setAttribute("y", format(y - height + 2));
			rect.setAttribute("width", format(width));
			rect.setAttribute("height", format(height));
			rect.setAttribute("fill", backColor);
			rect.setAttribute("stroke", "none");
			currentGroup().appendChild(rect);
		}

		Element textElem = createSvgElement("text");
		textElem.setAttribute("x", format(x));
		textElem.setAttribute("y", format(y));
		textElem.setAttribute("font-size", String.valueOf(fontSize));
		textElem.setAttribute("fill", fillColor);
		// Preserve whitespace (multiple spaces, tabs, etc.)
		textElem.setAttribute("xml:space", "preserve");
		textElem.setAttribute("style", "white-space: pre");
		if (fontWeight != null)
			textElem.setAttribute("font-weight", fontWeight);

		if (fontStyle != null)
			textElem.setAttribute("font-style", fontStyle);

		if (textDecoration != null)
			textElem.setAttribute("text-decoration", textDecoration);

		if (fontFamily != null) {
			textElem.setAttribute("font-family", fontFamily);

			// For monospace fonts, replace spaces with non-breaking spaces
			// to ensure consistent character width
			// if (fontFamily.equalsIgnoreCase("monospace") ||
			// fontFamily.equalsIgnoreCase("courier"))
			// text = text.replace(' ', (char) 160);
		}

		if (orientation == 90)
			textElem.setAttribute("transform", "rotate(-90 " + format(x) + " " + format(y) + ")");
		else if (orientation == 270)
			textElem.setAttribute("transform", "rotate(90 " + format(x) + " " + format(y) + ")");

		textElem.setTextContent(text);
		currentGroup().appendChild(textElem);
	}

	public Element createGroup() {
		Element group = createSvgElement("g");
		currentGroup().appendChild(group);
		return group;
	}

	public String createLinearGradient(String id, String color1, String color2, boolean horizontal) {
		Element gradient = createSvgElement("linearGradient");
		gradient.setAttribute("id", id);
		if (horizontal) {
			gradient.setAttribute("x1", "0%");
			gradient.setAttribute("y1", "0%");
			gradient.setAttribute("x2", "100%");
			gradient.setAttribute("y2", "0%");
		} else {
			gradient.setAttribute("x1", "0%");
			gradient.setAttribute("y1", "0%");
			gradient.setAttribute("x2", "0%");
			gradient.setAttribute("y2", "100%");
		}

		Element stop1 = createSvgElement("stop");
		stop1.setAttribute("offset", "0%");
		stop1.setAttribute("stop-color", color1);
		gradient.appendChild(stop1);

		Element stop2 = createSvgElement("stop");
		stop2.setAttribute("offset", "100%");
		stop2.setAttribute("stop-color", color2);
		gradient.appendChild(stop2);

		defs.appendChild(gradient);
		return "url(#" + id + ")";
	}

	private void applyStyles(Element element) {
		element.setAttribute("fill", fillColor);
		applyStrokeStyle(element);
	}

	private void applyStrokeStyle(Element element) {
		element.setAttribute("stroke", strokeColor);
		element.setAttribute("stroke-width", format(strokeWidth));
		if (strokeDasharray != null && strokeDasharray.length >= 2)
			element.setAttribute("stroke-dasharray", format(strokeDasharray[0]) + "," + format(strokeDasharray[1]));
	}

	private String format(double value) {
		return StringUtils.formatDecimal(value, 2);
	}

	private String formatPoints(double... points) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < points.length; i += 2) {
			if (sb.length() > 0)
				sb.append(" ");
			sb.append(format(points[i])).append(",").append(format(points[i + 1]));
		}
		return sb.toString();
	}

	/**
	 * Returns the SVG as a string (serialized XML).
	 */
	@JSBody(params = { "element" }, script = "return new XMLSerializer().serializeToString(element);")
	public static native String serializeToString(Element element);

	public String toSvgString() {
		return serializeToString(svgRoot);
	}

	// ========================================================================
	// Text measurement methods
	// ========================================================================

	/**
	 * Initializes the shared canvas for text measurement. Call once at startup for
	 * best performance.
	 */
	@JSBody(script = "if (!window._measureCanvas) {" + "  window._measureCanvas = document.createElement('canvas');"
			+ "  window._measureCtx = window._measureCanvas.getContext('2d');" + "}")
	public static native void initMeasureCanvas();

	/**
	 * Measures text dimensions using Canvas API (optimized with shared canvas).
	 * 
	 * @param text       The text to measure
	 * @param fontFamily Font family (e.g., "Arial")
	 * @param fontSize   Font size in pixels
	 * @param fontWeight Font weight (e.g., "normal", "bold")
	 * @return Array with [width, height]
	 */
	@JSBody(params = { "text", "fontFamily", "fontSize", "fontWeight" }, script = "if (!window._measureCtx) {"
			+ "  window._measureCanvas = document.createElement('canvas');"
			+ "  window._measureCtx = window._measureCanvas.getContext('2d');" + "}" + "var ctx = window._measureCtx;"
			+ "ctx.font = fontWeight + ' ' + fontSize + 'px ' + fontFamily;" + "var metrics = ctx.measureText(text);"
			+ "var width = metrics.width;"
			+ "var height = metrics.actualBoundingBoxAscent + metrics.actualBoundingBoxDescent;"
			+ "if (!height) height = fontSize * 1.2;" + "return [width, height];")
	public static native double[] measureTextCanvas(String text, String fontFamily, int fontSize, String fontWeight);

	/**
	 * Measures text dimensions using Canvas API (creates new canvas each time). Use
	 * measureTextCanvas() instead for better performance.
	 */
	@JSBody(params = { "text", "fontFamily", "fontSize",
			"fontWeight" }, script = "var canvas = document.createElement('canvas');"
					+ "var ctx = canvas.getContext('2d');"
					+ "ctx.font = fontWeight + ' ' + fontSize + 'px ' + fontFamily;"
					+ "var metrics = ctx.measureText(text);" + "var width = metrics.width;"
					+ "var height = metrics.actualBoundingBoxAscent + metrics.actualBoundingBoxDescent;"
					+ "if (!height) height = fontSize * 1.2;" + "return [width, height];")
	public static native double[] measureTextCanvasNoCache(String text, String fontFamily, int fontSize,
			String fontWeight);

	/**
	 * Measures text using Canvas with normal weight.
	 */
	public static double[] measureText(String text, String fontFamily, int fontSize) {
		return measureTextCanvas(text, fontFamily, fontSize, "normal");
	}

	/**
	 * Gets text width only.
	 */
	public static double getTextWidth(String text, String fontFamily, int fontSize) {
		return measureText(text, fontFamily, fontSize)[0];
	}

	/**
	 * Gets text height only.
	 */
	public static double getTextHeight(String text, String fontFamily, int fontSize) {
		return measureText(text, fontFamily, fontSize)[1];
	}

	/**
	 * Measures text using SVG getBBox() method. More accurate but requires the SVG
	 * to be in the DOM.
	 * 
	 * @param text       The text to measure
	 * @param fontFamily Font family
	 * @param fontSize   Font size in pixels
	 * @return Array with [width, height, x, y] from bounding box
	 */
	@JSBody(params = { "text", "fontFamily",
			"fontSize" }, script = "var svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');"
					+ "svg.style.position = 'absolute';" + "svg.style.visibility = 'hidden';"
					+ "document.body.appendChild(svg);"
					+ "var textEl = document.createElementNS('http://www.w3.org/2000/svg', 'text');"
					+ "textEl.setAttribute('font-family', fontFamily);" + "textEl.setAttribute('font-size', fontSize);"
					+ "textEl.textContent = text;" + "svg.appendChild(textEl);" + "var bbox = textEl.getBBox();"
					+ "var result = [bbox.width, bbox.height, bbox.x, bbox.y];" + "document.body.removeChild(svg);"
					+ "return result;")
	public static native double[] measureTextSvgBBox(String text, String fontFamily, int fontSize);

	/**
	 * Detailed text metrics using Canvas API. Returns more information about text
	 * positioning.
	 * 
	 * @return Array with [width, actualBoundingBoxAscent, actualBoundingBoxDescent,
	 *         fontBoundingBoxAscent, fontBoundingBoxDescent]
	 */
	@JSBody(params = { "text", "fontFamily", "fontSize",
			"fontWeight" }, script = "var canvas = document.createElement('canvas');"
					+ "var ctx = canvas.getContext('2d');"
					+ "ctx.font = fontWeight + ' ' + fontSize + 'px ' + fontFamily;" + "var m = ctx.measureText(text);"
					+ "return [" + "  m.width," + "  m.actualBoundingBoxAscent || fontSize * 0.8,"
					+ "  m.actualBoundingBoxDescent || fontSize * 0.2," + "  m.fontBoundingBoxAscent || fontSize * 0.8,"
					+ "  m.fontBoundingBoxDescent || fontSize * 0.2" + "];")
	public static native double[] getDetailedTextMetrics(String text, String fontFamily, int fontSize,
			String fontWeight);

	// ========================================================================
	// Centered character drawing
	// ========================================================================

	/**
	 * Draws a single character centered at the specified position. Uses SVG
	 * text-anchor and dominant-baseline for centering.
	 * 
	 * @param c          The character to draw
	 * @param x          Center X position
	 * @param y          Center Y position
	 * @param fontFamily Font family
	 * @param fontSize   Font size in pixels
	 */
	public void drawCenteredCharacter(char c, double x, double y, String fontFamily, int fontSize) {
		Element textElem = createSvgElement("text");
		textElem.setAttribute("x", format(x));
		textElem.setAttribute("y", format(y));
		textElem.setAttribute("font-family", fontFamily);
		textElem.setAttribute("font-size", String.valueOf(fontSize));
		textElem.setAttribute("fill", fillColor);
		// Center horizontally
		textElem.setAttribute("text-anchor", "middle");
		// Center vertically (dominant-baseline: central centers on x-height)
		textElem.setAttribute("dominant-baseline", "central");
		textElem.setTextContent(String.valueOf(c));
		currentGroup().appendChild(textElem);
	}

	// ========================================================================
	// Image drawing
	// ========================================================================

	/**
	 * Draws an image at the specified position using a data URL. The image is
	 * embedded directly in the SVG as a base64-encoded PNG.
	 * 
	 * @param dataUrl PNG data URL (data:image/png;base64,...)
	 * @param x       X position
	 * @param y       Y position
	 * @param width   Image width
	 * @param height  Image height
	 */
	public void drawImage(String dataUrl, double x, double y, int width, int height) {
		Element image = createSvgElement("image");
		image.setAttribute("x", format(x));
		image.setAttribute("y", format(y));
		image.setAttribute("width", String.valueOf(width));
		image.setAttribute("height", String.valueOf(height));
		// Use href for SVG 2.0 compatibility (xlink:href is deprecated)
		image.setAttribute("href", dataUrl);
		// Also set xlink:href for older browser compatibility
		setXlinkHref(image, dataUrl);
		currentGroup().appendChild(image);
	}

	@JSBody(params = { "element",
			"href" }, script = "element.setAttributeNS('http://www.w3.org/1999/xlink', 'xlink:href', href);")
	private static native void setXlinkHref(Element element, String href);

	// ========================================================================
	// SVG image embedding
	// ========================================================================

	/**
	 * Embeds an SVG image at the specified position. The SVG content is parsed and
	 * inserted as a nested SVG element.
	 * 
	 * @param image UImageSvg containing the SVG data
	 * @param x     X position
	 * @param y     Y position
	 */
	public void drawSvgImage(net.sourceforge.plantuml.klimt.shape.UImageSvg image, double x, double y) {
		final double svgScale = image.getScale();
		String svg = image.getSvg(false);

		// Handle scaling if needed
		if (svgScale != 1) {
			svg = wrapWithScaleTransform(svg, svgScale);
		}

		// Create a group to position the embedded SVG
		Element wrapper = createSvgElement("g");
		wrapper.setAttribute("transform", "translate(" + format(x) + "," + format(y) + ")");

		// Parse and insert the SVG content
		insertSvgContent(wrapper, svg);

		currentGroup().appendChild(wrapper);
	}

	/**
	 * Wraps SVG content with a scale transform.
	 */
	private String wrapWithScaleTransform(String svg, double scale) {
		String svg2 = svg.replace('\n', ' ').replace('\r', ' ');
		if (!svg2.contains("<g ") && !svg2.contains("<g>")) {
			svg = svg.replaceFirst("\\<svg\\>", "<svg><g>");
			svg = svg.replaceFirst("\\</svg\\>", "</g></svg>");
		}
		final String factor = format(scale);
		svg = svg.replaceFirst("\\<g\\b", "<g transform=\"scale(" + factor + "," + factor + ")\" ");
		return svg;
	}

	/**
	 * Parses SVG string and inserts its content into the parent element.
	 */
	@JSBody(params = { "parent", "svgContent" }, script = "var parser = new DOMParser();"
			+ "var doc = parser.parseFromString(svgContent, 'image/svg+xml');" + "var svgElem = doc.documentElement;"
			+ "if (svgElem && svgElem.tagName.toLowerCase() === 'svg') {"
			+ "  var imported = document.importNode(svgElem, true);" + "  parent.appendChild(imported);" + "}")
	private static native void insertSvgContent(Element parent, String svgContent);

}
