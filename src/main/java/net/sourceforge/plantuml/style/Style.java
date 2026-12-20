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

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;

import net.sourceforge.plantuml.klimt.Fashion;
import net.sourceforge.plantuml.klimt.LineBreakStrategy;
import net.sourceforge.plantuml.klimt.UStroke;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.Colors;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.color.HColors;
import net.sourceforge.plantuml.klimt.creole.CreoleMode;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.UFont;
import net.sourceforge.plantuml.klimt.font.UFontFace;
import net.sourceforge.plantuml.klimt.font.UFontFactory;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.style.value.Specificity;
import net.sourceforge.plantuml.style.value.Value;
import net.sourceforge.plantuml.style.value.ValueColor;
import net.sourceforge.plantuml.style.value.ValueImpl;
import net.sourceforge.plantuml.style.value.ValueNull;
import net.sourceforge.plantuml.utils.NumberParser;

public class Style {

	public static final String STAR = "*";

	private final Map<PName, Value> map;
	private final StyleQuery query;

	public Style(StyleQuery query, Map<PName, Value> map) {
		this.map = map;
		this.query = query;
	}

	public Style withAncestorRank(int rank) {
		if (query.getLevelConstraint().isStar() == false)
			throw new UnsupportedOperationException();

		final EnumMap<PName, Value> copy = new EnumMap<PName, Value>(PName.class);
		for (Entry<PName, Value> ent : this.map.entrySet())
			copy.put(ent.getKey(), ((ValueImpl) ent.getValue()).withAncestorRank(rank));

		return new Style(this.query, copy);

	}

	public void printMe() {
		if (map.size() == 0)
			return;

		System.err.println(query + " {");
		for (Entry<PName, Value> ent : map.entrySet())
			System.err.println("  " + ent.getKey() + ": " + ent.getValue().asString());

		System.err.println("}");

	}

	@Override
	public String toString() {
		return query + " " + map;
	}

	public Value value(PName name) {
		final Value result = map.get(name);
		if (result == null)
			return ValueNull.NULL;

		return result;
	}

	public double getShadowing() {
		final Value result = map.get(PName.Shadowing);
		if (result == null)
			return 0;

		// Same meaning as the legacy "skinparam shadowing true/false"
		// (see FromSkinparamToStyle.getShadowingValue), so that both syntaxes agree.
		final String raw = result.asString();
		if (raw != null) {
			final String s = raw.trim();
			if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("yes"))
				return 3;
			if (s.equalsIgnoreCase("false") || s.equalsIgnoreCase("no"))
				return 0;
		}
		return result.asDoubleDefaultTo(0);
	}

	public boolean hasValue(PName name) {
		return map.containsKey(name);
	}

	public Style mergeWith(Style other, MergeStrategy strategy) {
		if (other == null)
			return this;

		final EnumMap<PName, Value> both = new EnumMap<PName, Value>(this.map);
		for (Entry<PName, Value> ent : other.map.entrySet()) {
			final Value previous = this.map.get(ent.getKey());
			if (previous != null && previous.getSpecificity().hasStereotype()
					&& strategy == MergeStrategy.KEEP_EXISTING_VALUE_OF_STEREOTYPE)
				continue;
			final PName key = ent.getKey();
			both.put(key, ((ValueImpl) ent.getValue()).mergeWith(previous));
		}
		return new Style(this.query.mergeWith(other.getQuery()), both);
	}

	/**
	 * Layers a nested child selector's style (e.g. "group.header") on top of
	 * this legacy/sibling style (e.g. flat "groupHeader"), WITHOUT letting
	 * properties that "nested" only carries because they cascaded down from
	 * its own parent selector (e.g. plain "group") overwrite this style's own
	 * values.
	 *
	 * <p>
	 * A style resolved for a nested signature such as [.., group, header]
	 * inherits, via the normal style cascade, every rule that already applies
	 * to its parent [.., group] -- that parent's own resolved style is exactly
	 * that same cascade minus the (possibly absent) rule declared at the
	 * nested path itself. So for any property the user never actually set
	 * inside a "header { }" block, "nested"'s value is guaranteed identical to
	 * "nestedParent"'s -- only a property genuinely declared at the nested
	 * level can differ. Filtering on that difference isolates exactly the
	 * header-specific overrides before merging them onto this style, so a
	 * property this style already defines independently (like a legacy
	 * "groupHeader" border thickness) is left alone unless "header {}" itself
	 * says otherwise.
	 */
	public Style mergeNestedChildOver(Style nested, Style nestedParent, MergeStrategy strategy) {
		if (nested == null)
			return this;

		final EnumMap<PName, Value> divergentOnly = new EnumMap<PName, Value>(PName.class);
		for (Entry<PName, Value> ent : nested.map.entrySet()) {
			final Value ancestorValue = nestedParent == null ? null : nestedParent.map.get(ent.getKey());
			if (ancestorValue == null || ancestorValue.asString().equals(ent.getValue().asString()) == false)
				divergentOnly.put(ent.getKey(), ent.getValue());
		}

		if (divergentOnly.isEmpty())
			return this;

		return this.mergeWith(new Style(nested.query, divergentOnly), strategy);
	}

	public Style eventuallyOverride(PName param, HColor color) {
		if (color == null)
			return this;

		final EnumMap<PName, Value> result = new EnumMap<PName, Value>(this.map);
		final Value old = result.get(param);
		result.put(param, new ValueColor(color, old.getSpecificity()));
		return new Style(this.query, result);
	}

	public Style eventuallyOverride(PName param, double value) {
		return eventuallyOverride(param, "" + value);
	}

	public Style eventuallyOverride(PName param, String value) {
		final EnumMap<PName, Value> result = new EnumMap<PName, Value>(this.map);
		result.put(param, ValueImpl.regular(value, Specificity.forcedOverride()));
		return new Style(this.query, result);
	}

	public Style eventuallyOverride(Colors colors) {
		Style result = this;
		if (colors != null) {
			final HColor back = colors.getColor(ColorType.BACK);
			if (back != null)
				result = result.eventuallyOverride(PName.BackGroundColor, back);

			final HColor line = colors.getColor(ColorType.LINE);
			if (line != null)
				result = result.eventuallyOverride(PName.LineColor, line);

			final HColor text = colors.getColor(ColorType.TEXT);
			if (text != null)
				result = result.eventuallyOverride(PName.FontColor, text);

		}
		return result;
	}

	public Style eventuallyOverride(Fashion symbolContext) {
		Style result = this;
		if (symbolContext != null) {
			final HColor back = symbolContext.getBackColor();
			if (back != null)
				result = result.eventuallyOverride(PName.BackGroundColor, back);

		}
		return result;
	}

	public StyleQuery getQuery() {
		return query;
	}

	/**
	 * Builds a {@link UFont} from the style properties {@code FontName},
	 * {@code FontStyle}, {@code FontWeight} and {@code FontSize}.
	 *
	 * <p>
	 * {@code FontStyle} provides the base face (italic axis + weight via keywords
	 * like {@code bold}). If a separate {@code FontWeight} property is present (CSS
	 * 100-900 or keywords), it overrides only the weight axis, preserving the
	 * italic setting from {@code FontStyle}.
	 *
	 * @return a {@link UFont} for all style-driven text rendering paths
	 */
	public UFont getUFont() {
		final String fontName = value(PName.FontName).asString();
		int size = value(PName.FontSize).asIntButMinusOneIfError();
		if (size == -1)
			size = 14;

		UFontFace face = value(PName.FontStyle).asFontFace();
		final UFontFace weightFace = value(PName.FontWeight).asFontFace();
		if (weightFace.getCssWeight() != 400)
			face = face.withWeight(weightFace.getCssWeight());

		return UFontFactory.build(fontName, face, size);
	}

	public FontConfiguration getFontConfiguration(HColorSet set) {
		return getFontConfiguration(set, null);
	}

	public FontConfiguration getFontConfiguration(HColorSet set, Colors colors) {
		final UFont font = getUFont();
		HColor color = colors == null ? null : colors.getColor(ColorType.TEXT);
		if (color == null)
			color = value(PName.FontColor).asColor(set);

		final HColor hyperlinkColor = value(PName.HyperLinkColor).asColor(set);
		return FontConfiguration.create(font, color, hyperlinkColor, getHyperlinkUnderlineStroke());
	}

	/**
	 * The stroke used to underline hyperlinks. A thickness of 0 (what
	 * {@code skinparam HyperlinkUnderline false} is converted to) means no
	 * underline: every text driver skips an underline that thin.
	 */
	public UStroke getHyperlinkUnderlineStroke() {
		return getStroke(PName.HyperlinkUnderlineThickness, PName.HyperlinkUnderlineStyle);
	}

	public Fashion getSymbolContext(HColorSet set, Colors colors) {
		HColor backColor = colors == null ? null : colors.getColor(ColorType.BACK);
		if (backColor == null)
			backColor = value(PName.BackGroundColor).asColor(set);
		HColor foreColor = colors == null ? null : colors.getColor(ColorType.LINE);
		if (foreColor == null)
			foreColor = value(PName.LineColor).asColor(set);
		final double deltaShadowing = getShadowing();
		final double roundCorner = value(PName.RoundCorner).asDouble();
		final double diagonalCorner = value(PName.DiagonalCorner).asDouble();
		return new Fashion(backColor, foreColor).withStroke(getStroke()).withDeltaShadow(deltaShadowing)
				.withCorner(roundCorner, diagonalCorner);
	}

	public Fashion getSymbolContext(HColorSet set) {
		return getSymbolContext(set, null);
	}

	public Style eventuallyOverride(UStroke stroke) {
		if (stroke == null)
			return this;

		Style result = this.eventuallyOverride(PName.LineThickness, stroke.getThickness());
		final double space = stroke.getDashSpace();
		final double visible = stroke.getDashVisible();
		result = result.eventuallyOverride(PName.LineStyle, "" + visible + "-" + space);
		return result;
	}

	public UStroke getStroke() {
		return getStroke(PName.LineThickness, PName.LineStyle);
	}

	private UStroke getStroke(final PName thicknessParam, final PName styleParam) {
		final double thickness = value(thicknessParam).asDouble();
		final String dash = value(styleParam).asString();
		if (dash.length() == 0)
			return UStroke.withThickness(thickness);

		// A dash that cannot be read gives a plain line
		final StringTokenizer st = new StringTokenizer(dash, "-;,");
		if (st.hasMoreTokens() == false)
			return UStroke.withThickness(thickness);
		final String visible = st.nextToken().trim();
		final double dashVisible = NumberParser.parseDouble(visible, Double.NaN);
		// NaN is either an invalid number or a "NaN" literal, read as such before
		if (Double.isNaN(dashVisible) && NumberParser.isDouble(visible) == false)
			return UStroke.withThickness(thickness);
		double dashSpace = dashVisible;
		if (st.hasMoreTokens()) {
			final String space = st.nextToken().trim();
			dashSpace = NumberParser.parseDouble(space, Double.NaN);
			if (Double.isNaN(dashSpace) && NumberParser.isDouble(space) == false)
				return UStroke.withThickness(thickness);
		}
		return new UStroke(dashVisible, dashSpace, thickness);
	}

	public UStroke getStroke(Colors colors) {
		final UStroke stroke = colors.getSpecificLineStroke();
		if (stroke == null)
			return getStroke();

		return stroke;
	}

	public LineBreakStrategy wrapWidth() {
		final String value = value(PName.MaximumWidth).asString();
		return new LineBreakStrategy(value);
	}

	public ClockwiseTopRightBottomLeft getPadding() {
		final String padding = value(PName.Padding).asString();
		return ClockwiseTopRightBottomLeft.read(padding);
	}

	/**
	 * This style's Padding for a box whose spacing predates style padding (a class,
	 * the fields of an object), or null for "keep the historical spacing". That is
	 * the case when no selector declares a Padding, but also when the one that wins
	 * is the global "root { Padding ... }": many themes declare one for the other
	 * diagrams, and honouring it here would move every themed class (issue #2622).
	 * A Padding declared on "element", "class", "object", a stereotype... is used.
	 */
	public ClockwiseTopRightBottomLeft getPaddingNotFromRoot(StyleBuilder styleBuilder) {
		if (isDeclaredNotFromRoot(PName.Padding, styleBuilder) == false)
			return null;

		return getPadding();
	}

	public ClockwiseTopRightBottomLeft getMargin() {
		final String margin = value(PName.Margin).asString();
		return ClockwiseTopRightBottomLeft.read(margin);
	}

	/**
	 * The Margin counterpart of {@link #getPaddingNotFromRoot(StyleBuilder)}: this
	 * style's Margin, or null when no selector declares one or when the one that
	 * wins is the global "root { Margin ... }".
	 */
	public ClockwiseTopRightBottomLeft getMarginNotFromRoot(StyleBuilder styleBuilder) {
		if (isDeclaredNotFromRoot(PName.Margin, styleBuilder) == false)
			return null;

		return getMargin();
	}

	private boolean isDeclaredNotFromRoot(PName name, StyleBuilder styleBuilder) {
		if (hasValue(name) == false)
			return false;

		final Style root = styleBuilder.getMergedStyle(StyleQueries.ROOT);
		if (root != null && root.hasValue(name)
				&& root.value(name).getSpecificity().compareTo(value(name).getSpecificity()) == 0)
			return false;

		return true;
	}

	public HorizontalAlignment getHorizontalAlignment() {
		return value(PName.HorizontalAlignment).asHorizontalAlignment();
	}

	public static final String ID_TITLE = "_title";
	public static final String ID_CAPTION = "_caption";
	public static final String ID_LEGEND = "_legend";

	public TextBlock createTextBlockBordered(Display note, HColorSet set, ISkinSimple spriteContainer, String id,
			LineBreakStrategy lineBreak) {
		final HorizontalAlignment alignment = this.getHorizontalAlignment();
		final FontConfiguration fc = this.getFontConfiguration(set);

		final TextBlock textBlock = note.create0(fc, alignment, spriteContainer, lineBreak, CreoleMode.FULL, null,
				null);

		final HColor backgroundColor = this.value(PName.BackGroundColor).asColor(set);
		final HColor lineColor = this.value(PName.LineColor).asColor(set);
		final UStroke stroke = this.getStroke();
		final int cornersize = this.value(PName.RoundCorner).asInt();
		final ClockwiseTopRightBottomLeft margin = this.getMargin();
		final ClockwiseTopRightBottomLeft padding = this.getPadding();
		final TextBlock result = TextBlockUtils.bordered(textBlock, stroke, lineColor, backgroundColor, cornersize,
				padding, id);
		return TextBlockUtils.withMargin(result, margin);
	}

	public UGraphic applyStrokeAndLineColor(UGraphic ug, HColorSet colorSet) {
		final HColor color = value(PName.LineColor).asColor(colorSet);
		if (color == null)
			ug = ug.apply(HColors.none());
		else
			ug = ug.apply(color);

		ug = ug.apply(getStroke());
		return ug;
	}

	public Colors toColors(HColorSet colorSet) {
		return Colors.empty().applyStyle(this, colorSet);

	}

}
