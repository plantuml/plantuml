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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.asciiverse.ADimension2D;
import net.sourceforge.plantuml.asciiverse.AsciiBlock;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;
import net.sourceforge.plantuml.nwdiag.geometry.NwGeometry;
import net.sourceforge.plantuml.nwdiag.layout.NwLayout;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;
import net.sourceforge.plantuml.skin.Pragma;

/**
 * A network diagram drawn as text, UTXT or ATXT (NWDIAG.md, 4.4): the geometry of
 * the characters, drawn through an {@link NwCharset}. Sprites, OpenIconic and colors
 * are left out.
 * <p>
 * The drawing order makes the overlaps right: the groups first, then the buses,
 * then the lines (a line goes behind a bus it does not join), the labels of the
 * groups between the lines, and the boxes last.
 */
public final class NwTxt implements AsciiBlock {

	private static final Set<String> ROUNDED = new HashSet<>(
			Arrays.asList("cloud", "database", "storage", "usecase", "person", "actor"));

	private final NwLayout layout;
	private final NwModel model;
	private final NwMetricsTxt metrics;
	private final NwGeometry geometry;
	private final NwCharset charset;
	private final NwTxtCanvas canvas = new NwTxtCanvas();

	public NwTxt(NwLayout layout, Pragma pragma, boolean unicode) {
		this.layout = layout;
		this.model = layout.getModel();
		this.metrics = new NwMetricsTxt(pragma);
		this.geometry = new NwGeometry(layout, metrics);
		this.charset = new NwCharset(unicode);
		drawGroups();
		drawBuses();
		for (NwNode node : model.getNodes())
			drawLine(node);
		for (NwSlot slot : model.getSlots())
			if (geometry.isElbow(slot))
				drawElbow((NwPeerLink) slot);
		drawGroupLabels();
		for (NwNode node : model.getNodes())
			drawBox(node);
	}

	@Override
	public ADimension2D asciiDimension() {
		return canvas.getDimension();
	}

	@Override
	public void asciiDraw(InfinitePlan plan) {
		canvas.drawOn(plan);
	}

	private static int cell(double value) {
		return (int) Math.round(value);
	}

	private void drawGroups() {
		for (NwGroup group : model.getGroups()) {
			final double[] border = geometry.getGroupBorder(group);
			if (border == null)
				continue;
			final int x0 = cell(border[0]);
			final int y0 = cell(border[1]);
			final int x1 = cell(border[2]);
			final int y1 = cell(border[3]);
			for (int x = x0; x <= x1; x++) {
				canvas.put(x, y0, charset.groupH());
				canvas.put(x, y1, charset.groupH());
			}
			for (int y = y0; y <= y1; y++) {
				canvas.put(x0, y, charset.groupV());
				canvas.put(x1, y, charset.groupV());
			}
			canvas.put(x0, y0, charset.groupCorner(0));
			canvas.put(x1, y0, charset.groupCorner(1));
			canvas.put(x1, y1, charset.groupCorner(2));
			canvas.put(x0, y1, charset.groupCorner(3));
		}
	}

	private void drawBuses() {
		final int gutter = cell(geometry.getGutter());
		for (NwNetwork network : model.getNetworks()) {
			final int y = cell(geometry.getBusY(network));
			for (int x = cell(geometry.getBusStart(network)); x <= cell(geometry.getBusEnd(network)); x++)
				canvas.put(x, y, charset.bus());
			final List<String> labels = metrics.getNetworkLines(network);
			for (int k = 0; k < labels.size(); k++)
				canvas.text(gutter - labels.get(k).length(), y + k, labels.get(k));
		}
	}

	// The line of the node: up to the bus or the peer it hangs from, and down through
	// every lower bus it joins
	private void drawLine(NwNode node) {
		final int x = cell(geometry.getLineX(node));
		final int top = cell(geometry.getBoxY(node));
		final int bottom = top + cell(geometry.getBoxSize(node).getHeight()) - 1;
		final int level = layout.getLevel(node);

		final NwSlot hanging = layout.getHangingSlot(node);
		if (hanging != null && layout.getLevel(hanging) < level) {
			final int bus = cell(geometry.getBusY(hanging));
			if (hanging.isVisible()) {
				vline(x, bus + 1, top - 1);
				junction(x, bus, false, true);
			} else if (geometry.isElbow(hanging)) {
				vline(x, bus + 1, top - 1);
			} else {
				vline(x, bus, top - 1);
			}
			drawAddress(node, hanging);
		}

		final List<NwSlot> lowers = new ArrayList<>();
		for (NwSlot slot : model.getSlotsOf(node))
			if (layout.getLevel(slot) > level)
				lowers.add(slot);
		if (lowers.isEmpty())
			return;

		NwSlot deepest = lowers.get(0);
		for (NwSlot slot : lowers)
			if (layout.getLevel(slot) > layout.getLevel(deepest))
				deepest = slot;
		final int end = cell(geometry.getBusY(deepest));
		if (deepest.isVisible() || geometry.isElbow(deepest))
			vline(x, bottom + 1, end - 1);
		else
			vline(x, bottom + 1, end);
		for (NwSlot slot : lowers) {
			final int bus = cell(geometry.getBusY(slot));
			junction(x, bus, true, bus < end);
			drawAddress(node, slot);
		}
	}

	// A line goes behind a bus it does not join: the bus is left as it is
	private void vline(int x, int y1, int y2) {
		for (int y = y1; y <= y2; y++)
			if (charset.isBus(canvas.get(x, y)) == false)
				canvas.put(x, y, charset.line());
	}

	private void junction(int x, int y, boolean fromAbove, boolean fromBelow) {
		final char c = canvas.get(x, y);
		if (charset.isBus(c) == false)
			return;
		final boolean up = fromAbove || c == charset.busUp() || c == charset.busBoth();
		final boolean down = fromBelow || c == charset.busDown() || c == charset.busBoth();
		if (up && down)
			canvas.put(x, y, charset.busBoth());
		else if (up)
			canvas.put(x, y, charset.busUp());
		else
			canvas.put(x, y, charset.busDown());
	}

	private void drawAddress(NwNode node, NwSlot slot) {
		final List<String> lines = metrics.getAddressLines(geometry.getAddress(node, slot));
		final int x = cell(geometry.getAddressX(node));
		final int y = cell(geometry.getAddressY(node, slot));
		for (int k = 0; k < lines.size(); k++)
			canvas.text(x, y + k, lines.get(k));
	}

	// The two ends of a peer link that are not in the same column, joined on the row
	// of its hidden bus
	private void drawElbow(NwPeerLink link) {
		final int y = cell(geometry.getBusY(link));
		final int x1 = cell(geometry.getBusStart(link));
		final int x2 = cell(geometry.getBusEnd(link));
		for (int x = x1 + 1; x < x2; x++)
			if (canvas.get(x, y) == ' ')
				canvas.put(x, y, charset.elbow());
		for (NwNode end : link.getMembers()) {
			final int x = cell(geometry.getLineX(end));
			final boolean up = layout.getLevel(end) < layout.getLevel(link);
			canvas.put(x, y, charset.elbowCorner(up, x == x1));
		}
	}

	// On the top border, between the lines when there is room
	private void drawGroupLabels() {
		for (NwGroup group : model.getGroups()) {
			final String label = metrics.getGroupLabel(group);
			final double[] border = geometry.getGroupBorder(group);
			if (label == null || border == null)
				continue;
			final String text = " " + label + " ";
			final int x0 = cell(border[0]);
			final int y0 = cell(border[1]);
			final int x1 = cell(border[2]);
			int start = x0 + 2;
			for (int x = x0 + 2; x < x1 - text.length(); x++)
				if (isFreeOfLines(x, y0, text.length())) {
					start = x;
					break;
				}
			canvas.text(start, y0, text);
		}
	}

	private boolean isFreeOfLines(int x, int y, int length) {
		for (int k = 0; k < length; k++)
			if (canvas.get(x + k, y) == charset.line())
				return false;
		return true;
	}

	// The box hides what is behind it; the line of the node meets its border
	private void drawBox(NwNode node) {
		final List<String> lines = metrics.getNodeLines(node);
		final int x0 = cell(geometry.getBoxX(node));
		final int y0 = cell(geometry.getBoxY(node));
		final int width = cell(geometry.getBoxSize(node).getWidth());
		final int y1 = y0 + lines.size() + 1;
		final boolean rounded = node.getShape() != null
				&& ROUNDED.contains(StringUtils.goLowerCase(node.getShape()));

		for (int x = x0; x < x0 + width; x++) {
			canvas.put(x, y0, charset.boxH());
			canvas.put(x, y1, charset.boxH());
		}
		canvas.put(x0, y0, charset.boxCorner(0, rounded));
		canvas.put(x0 + width - 1, y0, charset.boxCorner(1, rounded));
		canvas.put(x0 + width - 1, y1, charset.boxCorner(2, rounded));
		canvas.put(x0, y1, charset.boxCorner(3, rounded));
		for (int k = 0; k < lines.size(); k++) {
			final String line = lines.get(k);
			final int pad = width - 2 - line.length();
			canvas.put(x0, y0 + 1 + k, charset.boxV());
			for (int x = x0 + 1; x < x0 + width - 1; x++)
				canvas.put(x, y0 + 1 + k, ' ');
			canvas.text(x0 + 1 + pad / 2, y0 + 1 + k, line);
			canvas.put(x0 + width - 1, y0 + 1 + k, charset.boxV());
		}

		final int x = cell(geometry.getLineX(node));
		final NwSlot hanging = layout.getHangingSlot(node);
		if (hanging != null && layout.getLevel(hanging) < layout.getLevel(node))
			canvas.put(x, y0, charset.boxTop());
		for (NwSlot slot : model.getSlotsOf(node))
			if (layout.getLevel(slot) > layout.getLevel(node))
				canvas.put(x, y1, charset.boxBottom());
	}

}
