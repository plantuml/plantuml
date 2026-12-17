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
import java.util.Collections;
import java.util.List;

import net.sourceforge.plantuml.klimt.UPath;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColors;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.MinMax;
import net.sourceforge.plantuml.klimt.geom.XPoint2D;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.klimt.shape.UDrawable;
import net.sourceforge.plantuml.klimt.shape.URectangle;
import net.sourceforge.plantuml.nwdiag.geometry.NwGeometry;
import net.sourceforge.plantuml.nwdiag.layout.NwLayout;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;

/**
 * A network diagram drawn in pixels (NWDIAG.md, 4.4): the geometry computed with
 * {@link NwMetricsPixel}, drawn with a {@link UGraphic}. The same layout and the
 * same geometry as the text output, only the unit changes.
 * <p>
 * The drawing order makes the overlaps right: the groups first, the buses, the
 * lines (a line jumps over a bus it does not join), the addresses, the labels of
 * the groups, the boxes, and the labels of the networks.
 */
public final class NwPixel implements TextBlock {

	private static final double MARGIN = 5;

	private final NwLayout layout;
	private final ISkinParam skinParam;

	public NwPixel(NwLayout layout, ISkinParam skinParam) {
		this.layout = layout;
		this.skinParam = skinParam;
	}

	@Override
	public XDimension2D calculateDimension(StringBounder stringBounder) {
		final MinMax minMax = getMinMax(stringBounder);
		return new XDimension2D(minMax.getWidth() + 2 * MARGIN, minMax.getHeight() + 2 * MARGIN);
	}

	@Override
	public void drawU(UGraphic ug) {
		final MinMax minMax = getMinMax(ug.getStringBounder());
		new Painter(ug.getStringBounder())
				.drawU(ug.apply(new UTranslate(MARGIN - minMax.getMinX(), MARGIN - minMax.getMinY())));
	}

	@Override
	public MinMax getMinMax(StringBounder stringBounder) {
		final MinMax result = TextBlockUtils.getMinMax(new Painter(stringBounder), stringBounder, false);
		if (result.getMinX() > result.getMaxX())
			return MinMax.getEmpty(true);
		return result;
	}

	private final class Painter implements UDrawable {

		private final NwModel model = layout.getModel();
		private final StringBounder stringBounder;
		private final NwMetricsPixel metrics;
		private final NwGeometry geometry;

		Painter(StringBounder stringBounder) {
			this.stringBounder = stringBounder;
			this.metrics = new NwMetricsPixel(stringBounder, skinParam);
			this.geometry = new NwGeometry(layout, metrics);
		}

		@Override
		public void drawU(UGraphic ug) {
			for (NwGroup group : model.getGroups())
				drawGroup(ug, group);
			for (NwNetwork network : model.getNetworks())
				drawBus(ug, network);

			final UGraphic lines = applyLine(ug, metrics.getStyle(SName.arrow));
			for (NwNode node : model.getNodes())
				drawLine(lines, node);
			for (NwSlot slot : model.getSlots())
				if (geometry.isElbow(slot))
					drawElbow(lines, (NwPeerLink) slot);

			for (NwNode node : model.getNodes())
				drawAddresses(ug, node);
			for (NwGroup group : model.getGroups())
				drawGroupLabel(ug, group);
			for (NwNode node : model.getNodes())
				metrics.getBox(node).drawU(ug.apply(new UTranslate(geometry.getBoxX(node), geometry.getBoxY(node))));
			for (NwNetwork network : model.getNetworks())
				draw(ug, metrics.getNetworkLabel(network), geometry.getNetworkLabelX(network),
						geometry.getNetworkLabelY(network));
		}

		private UGraphic applyLine(UGraphic ug, Style style) {
			final HColor color = style.value(PName.LineColor).asColor(metrics.getColorSet());
			return ug.apply(color).apply(style.getStroke());
		}

		private HColor background(Style style, String color) {
			final HColor result = metrics.getColor(color);
			if (result != null)
				return result;
			return style.value(PName.BackGroundColor).asColor(metrics.getColorSet());
		}

		private void draw(UGraphic ug, TextBlock block, double x, double y) {
			if (block != null)
				block.drawU(ug.apply(new UTranslate(x, y)));
		}

		private void drawGroup(UGraphic ug, NwGroup group) {
			final double[] border = geometry.getGroupBorder(group);
			if (border == null)
				return;
			final Style style = metrics.getStyle(SName.group);
			final URectangle rect = URectangle.build(border[2] - border[0], border[3] - border[1]);
			rect.setDeltaShadow(style.getShadowing());
			applyLine(ug, style).apply(background(style, group.getColor()).bg())
					.apply(new UTranslate(border[0], border[1])).draw(rect);
		}

		private void drawGroupLabel(UGraphic ug, NwGroup group) {
			if (geometry.getGroupBorder(group) != null)
				draw(ug, metrics.getGroupLabel(group), geometry.getGroupLabelX(group), geometry.getGroupLabelY(group));
		}

		private void drawBus(UGraphic ug, NwNetwork network) {
			final Style style = metrics.getStyle(SName.network);
			final double x = geometry.getBusStart(network);
			final URectangle rect = URectangle.build(geometry.getBusEnd(network) - x, geometry.getBusHeight(network));
			rect.setDeltaShadow(style.getShadowing());
			applyLine(ug, style).apply(background(style, network.getColor()).bg())
					.apply(new UTranslate(x, geometry.getBusY(network))).draw(rect);
		}

		// Where a line meets the bus of a slot coming from above (top) or from below
		private double busTop(NwSlot slot) {
			if (geometry.isElbow(slot))
				return geometry.getBusY(slot) + geometry.getBusHeight(slot) / 2;
			return geometry.getBusY(slot);
		}

		private double busBottom(NwSlot slot) {
			if (geometry.isElbow(slot))
				return busTop(slot);
			return geometry.getBusY(slot) + geometry.getBusHeight(slot);
		}

		// The line of the node: up to the bus or the peer it hangs from, and down to
		// the lowest bus it joins, through the others
		private void drawLine(UGraphic ug, NwNode node) {
			final double x = geometry.getLineX(node);
			final double top = geometry.getBoxY(node) + border(node, 0);
			final double height = geometry.getBoxSize(node).getHeight();
			final double bottom = geometry.getBoxY(node) + height + border(node, height);
			final int level = layout.getLevel(node);
			final List<Double> jumps = new ArrayList<>();
			for (NwNetwork network : layout.getCrossings(node))
				jumps.add(geometry.getBusY(network));
			Collections.sort(jumps);

			final NwSlot hanging = layout.getHangingSlot(node);
			if (hanging != null && layout.getLevel(hanging) < level)
				vline(ug, x, busBottom(hanging), top, jumps);

			NwSlot deepest = null;
			for (NwSlot slot : model.getSlotsOf(node))
				if (layout.getLevel(slot) > level && (deepest == null || layout.getLevel(slot) > layout.getLevel(deepest)))
					deepest = slot;
			if (deepest != null)
				vline(ug, x, bottom, busTop(deepest), jumps);
		}

		// How far the outline of the shape is from its box where the line meets it:
		// the line goes down to the body of a folder, not to the top of its tab
		private double border(NwNode node, double y) {
			final XPoint2D point = new XPoint2D(geometry.getLineX(node) - geometry.getBoxX(node), y);
			return metrics.getBox(node).getMagneticBorder().getForceAt(stringBounder, point).getDy();
		}

		// A vertical line from y1 down to y2, jumping over the buses at the given y
		private void vline(UGraphic ug, double x, double y1, double y2, List<Double> jumps) {
			final double height = metrics.getBusHeight();
			final UPath path = UPath.none();
			path.moveTo(x, y1);
			for (double bus : jumps)
				if (bus > y1 && bus < y2) {
					path.lineTo(x, bus - 3);
					path.arcTo(4, 4, 0, 0, 1, x, bus + height + 4);
				}
			path.lineTo(x, y2);
			ug.apply(HColors.none().bg()).draw(path);
		}

		// The two ends of a peer link that are not in the same column, joined on its
		// hidden bus
		private void drawElbow(UGraphic ug, NwPeerLink link) {
			final double y = busTop(link);
			final double x1 = geometry.getBusStart(link);
			final double x2 = geometry.getBusEnd(link);
			final UPath path = UPath.none();
			path.moveTo(x1, y);
			path.lineTo(x2, y);
			ug.apply(HColors.none().bg()).draw(path);
		}

		private void drawAddresses(UGraphic ug, NwNode node) {
			final int level = layout.getLevel(node);
			final double x = geometry.getAddressX(node);
			for (NwSlot slot : model.getSlotsOf(node)) {
				final boolean drawn = layout.getLevel(slot) > level || slot == layout.getHangingSlot(node);
				if (drawn)
					draw(ug, metrics.getAddress(geometry.getAddress(node, slot)), x,
							geometry.getAddressY(node, slot) + NwMetricsPixel.ADDRESS_PADDING);
			}
		}

	}

}
