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
package net.sourceforge.plantuml.nwdiag.pixel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sourceforge.plantuml.decoration.symbol.USymbol;
import net.sourceforge.plantuml.decoration.symbol.USymbols;
import net.sourceforge.plantuml.klimt.Fashion;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.color.NoSuchColorException;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.nwdiag.geometry.NwMetrics;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.skin.ActorStyle;
import net.sourceforge.plantuml.skin.ComponentStyle;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleQueries;
import net.sourceforge.plantuml.svek.PackageStyle;

/**
 * The metrics of the image formats, in pixels (NWDIAG.md, 4.3): the boxes are the
 * {@link USymbol}s of the nodes, the texts are measured by the
 * {@link StringBounder}, their fonts and alignments come from the style
 * ({@code nwdiagDiagram}: {@code network}, {@code server}, {@code arrow},
 * {@code group}).
 * <p>
 * It also builds the text blocks the renderer draws, so that what is drawn is what
 * was measured.
 */
public final class NwMetricsPixel implements NwMetrics {

	// The room above and below the text of an address, beside its line
	static final double ADDRESS_PADDING = 2;

	private final StringBounder stringBounder;
	private final ISkinParam skinParam;
	private final Map<NwNode, TextBlock> boxes = new HashMap<>();
	private final Map<String, TextBlock> addresses = new HashMap<>();
	private final Map<NwNetwork, TextBlock> networkLabels = new HashMap<>();
	private final Map<NwGroup, TextBlock> groupLabels = new HashMap<>();

	public NwMetricsPixel(StringBounder stringBounder, ISkinParam skinParam) {
		this.stringBounder = stringBounder;
		this.skinParam = skinParam;
	}

	Style getStyle(SName name) {
		if (name == SName.group)
			return skinParam.getCurrentStyleBuilder().getMergedStyle(StyleQueries.NWDIAG_GROUP);
		return skinParam.getCurrentStyleBuilder().getMergedStyle(StyleQueries.NWDIAG.add(name));
	}

	HColorSet getColorSet() {
		return skinParam.getIHtmlColorSet();
	}

	/**
	 * The color given by an attribute, or null when there is none or it is not a
	 * color.
	 */
	HColor getColor(String color) {
		if (color == null)
			return null;
		try {
			return getColorSet().getColor(color);
		} catch (NoSuchColorException e) {
			return null;
		}
	}

	private TextBlock text(Display display, SName name, HorizontalAlignment alignment) {
		final Style style = getStyle(name);
		return display.create(style.getFontConfiguration(getColorSet()), alignment, skinParam);
	}

	private TextBlock text(Display display, SName name) {
		return text(display, name, getStyle(name).getHorizontalAlignment());
	}

	private static List<String> addressLines(String address) {
		final List<String> result = new ArrayList<>();
		if (address == null)
			return result;
		for (String part : address.split(","))
			if (part.trim().length() > 0)
				result.add(part.trim());
		return result;
	}

	/**
	 * The box of the node: its shape, its label inside, its color.
	 */
	TextBlock getBox(NwNode node) {
		TextBlock result = boxes.get(node);
		if (result == null) {
			result = createBox(node);
			boxes.put(node, result);
		}
		return result;
	}

	private TextBlock createBox(NwNode node) {
		Fashion fashion = getStyle(SName.server).getSymbolContext(getColorSet());
		final HColor color = getColor(node.getColor());
		if (color != null)
			fashion = fashion.withBackColor(color);
		final TextBlock label = text(Display.getWithNewlines(skinParam.getPragma(), node.getLabel()), SName.server);
		final USymbol shape = getShape(node);
		final TextBlock empty = TextBlockUtils.empty(0, 0);
		final TextBlock box = shape.asSmall(empty, label, empty, fashion, HorizontalAlignment.CENTER);
		if (shape == USymbols.HEXAGON)
			return new NwHexagon(box, fashion);
		return box;
	}

	private static USymbol getShape(NwNode node) {
		if (node.getShape() == null)
			return USymbols.RECTANGLE;
		final USymbol result = USymbols.fromString(node.getShape(), ActorStyle.STICKMAN, ComponentStyle.RECTANGLE,
				PackageStyle.RECTANGLE);
		return result == null ? USymbols.RECTANGLE : result;
	}

	/**
	 * The addresses, one per line: a comma separates them. Null when there is none.
	 */
	TextBlock getAddress(String address) {
		final List<String> lines = addressLines(address);
		if (lines.isEmpty())
			return null;
		final String key = String.join(",", lines);
		TextBlock result = addresses.get(key);
		if (result == null) {
			result = text(Display.create(lines), SName.arrow);
			addresses.put(key, result);
		}
		return result;
	}

	/**
	 * The label of the network, then its own address. Null when it has neither.
	 */
	TextBlock getNetworkLabel(NwNetwork network) {
		if (networkLabels.containsKey(network) == false)
			networkLabels.put(network, createNetworkLabel(network));
		return networkLabels.get(network);
	}

	private Display networkLines(NwNetwork network) {
		Display result = Display.empty();
		if (network.getLabel() != null && network.getLabel().length() > 0)
			result = Display.getWithNewlines(skinParam.getPragma(), network.getLabel());
		return result.addAll(Display.create(addressLines(network.getAddress())));
	}

	private TextBlock createNetworkLabel(NwNetwork network) {
		final Display lines = networkLines(network);
		if (lines.size() == 0)
			return null;
		return text(lines, SName.network);
	}

	/**
	 * The label of the group, or null.
	 */
	TextBlock getGroupLabel(NwGroup group) {
		if (groupLabels.containsKey(group) == false) {
			final String description = group.getDescription();
			groupLabels.put(group, description == null ? null
					: text(Display.getWithNewlines(skinParam.getPragma(), description), SName.group));
		}
		return groupLabels.get(group);
	}

	private XDimension2D size(TextBlock block) {
		if (block == null)
			return new XDimension2D(0, 0);
		return block.calculateDimension(stringBounder);
	}

	@Override
	public XDimension2D getNodeSize(NwNode node) {
		return size(getBox(node));
	}

	@Override
	public double getLineOffset(NwNode node) {
		return getNodeSize(node).getWidth() / 2;
	}

	@Override
	public XDimension2D getAddressSize(String address) {
		final TextBlock block = getAddress(address);
		if (block == null)
			return new XDimension2D(0, 0);
		return size(block).delta(0, 2 * ADDRESS_PADDING);
	}

	@Override
	public XDimension2D getNetworkLabelSize(NwNetwork network) {
		return size(getNetworkLabel(network));
	}

	// The first line of the label is centered on the bus
	@Override
	public double getNetworkLabelTop(NwNetwork network) {
		final Display lines = networkLines(network);
		if (lines.size() == 0)
			return 0;
		final double first = size(text(Display.create(lines.get(0)), SName.network)).getHeight();
		return (getBusHeight() - first) / 2;
	}

	@Override
	public double getNetworkLabelSpacing() {
		return 4;
	}

	@Override
	public double getGroupLabelWidth(NwGroup group) {
		return size(getGroupLabel(group)).getWidth();
	}

	@Override
	public double getMinimalHalfColumn() {
		return 20;
	}

	@Override
	public double getAddressMargin() {
		return getAddressGap() + 8;
	}

	@Override
	public double getAddressGap() {
		return 4;
	}

	@Override
	public double getLabelGap() {
		return 8;
	}

	@Override
	public double getColumnGap() {
		return 20;
	}

	@Override
	public double getGroupGap() {
		return 30;
	}

	@Override
	public double getGroupPadding() {
		return 10;
	}

	@Override
	public double getGroupLabelMargin() {
		return 2 * (getGroupLabelInset() + getGroupLabelPadding());
	}

	@Override
	public double getGroupLabelInset() {
		return 4;
	}

	@Override
	public double getGroupLabelPadding() {
		return 4;
	}

	// The label is written inside the group, above the boxes
	@Override
	public double getGroupHeader(NwGroup group) {
		final double label = size(getGroupLabel(group)).getHeight();
		if (label == 0)
			return getGroupFooter();
		return getGroupLabelTop() + label + getGroupLabelTop();
	}

	@Override
	public double getGroupFooter() {
		return getGroupPadding();
	}

	@Override
	public double getGroupLabelTop() {
		return 4;
	}

	@Override
	public double getMinimalRoom() {
		return 24;
	}

	@Override
	public double getBusHeight() {
		return 5;
	}

	@Override
	public double getBusOverhang() {
		return 10;
	}

	@Override
	public double getEmptyBusWidth() {
		return 70;
	}

	@Override
	public double getLineWidth() {
		return 0;
	}

}
