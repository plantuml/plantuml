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
package net.sourceforge.plantuml.nwdiag.geometry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.nwdiag.layout.NwLayout;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;

/**
 * The positions of everything a renderer draws, computed once from the layout and
 * the metrics of one medium (NWDIAG.md, 4.3). Nothing is computed while drawing.
 * <p>
 * Horizontally: the network labels end at the gutter; each column has some room
 * left of its line (half the widest box) and right of it (the other half, or the
 * widest address, written beside the line, never across it). A group is at least as
 * wide as its label.
 * <p>
 * Vertically: a bus is one row; a hidden bus takes no row, unless the peer link
 * makes an elbow on it. A level of nodes holds, from top to bottom, the addresses
 * of the links coming from the bus above, the header of a group, the boxes, then
 * the addresses of the links going down to the next bus.
 */
public final class NwGeometry {

	private final NwLayout layout;
	private final NwModel model;
	private final NwMetrics metrics;

	private final double gutter;
	private final double[] columnX;
	private final double[] left;
	private final double[] right;

	private final double[] levelY;
	private final double[] above;
	// Rows above a bus that follows another bus, for the addresses of the lines that
	// arrive on it
	private final double[] busRoom;
	private final Map<NwGroup, double[]> groups = new HashMap<>();

	public NwGeometry(NwLayout layout, NwMetrics metrics) {
		this.layout = layout;
		this.model = layout.getModel();
		this.metrics = metrics;

		// Columns
		final int columns = layout.getColumnCount();
		this.left = new double[columns];
		this.right = new double[columns];
		for (int c = 0; c < columns; c++) {
			left[c] = metrics.getMinimalHalfColumn();
			right[c] = metrics.getMinimalHalfColumn();
		}
		for (NwNode node : model.getNodes()) {
			final int c = layout.getColumn(node);
			final double width = metrics.getNodeSize(node).getWidth();
			final double offset = metrics.getLineOffset(node);
			double address = 0;
			for (NwSlot slot : model.getSlotsOf(node))
				address = Math.max(address, metrics.getAddressSize(getAddress(node, slot)).getWidth());
			left[c] = Math.max(left[c], offset);
			right[c] = Math.max(right[c], Math.max(width - offset, address + metrics.getAddressMargin()));
		}

		double labels = 0;
		for (NwNetwork network : model.getNetworks()) {
			final double width = metrics.getNetworkLabelWidth(network);
			if (width > 0)
				labels = Math.max(labels, width + metrics.getLabelGap());
		}
		this.gutter = labels;

		// A group is at least as wide as its label
		for (NwGroup group : model.getGroups()) {
			final double label = metrics.getGroupLabelWidth(group);
			if (label == 0 || group.getMembers().isEmpty())
				continue;
			final int c0 = firstColumn(group);
			final int c1 = lastColumn(group);
			double have = 2 * metrics.getGroupPadding() - 1 + metrics.getColumnGap() * (c1 - c0);
			for (int c = c0; c <= c1; c++)
				have += left[c] + right[c];
			if (have < label + metrics.getGroupLabelMargin())
				right[c1] += label + metrics.getGroupLabelMargin() - have;
		}

		this.columnX = new double[columns];
		placeColumns();
		// The label of a group never hides a line: the group widens where it costs
		// the least, between two lines or beside them
		for (NwGroup group : model.getGroups())
			if (group.getMembers().isEmpty() == false && widenForLabel(group))
				placeColumns();

		// Levels
		final int levels = layout.getLevelCount();
		this.above = new double[levels];
		this.busRoom = new double[levels];
		final double[] below = new double[levels];
		final double[] boxes = new double[levels];
		final boolean[] grouped = new boolean[levels];
		for (NwNode node : model.getNodes()) {
			final int level = layout.getLevel(node);
			boxes[level] = Math.max(boxes[level], metrics.getNodeSize(node).getHeight());
			if (model.getGroupOf(node) != null)
				grouped[level] = true;
			for (NwSlot slot : model.getSlotsOf(node)) {
				final double height = metrics.getAddressSize(getAddress(node, slot)).getHeight();
				final int bus = layout.getLevel(slot);
				if (bus < level)
					above[level] = Math.max(above[level], height);
				else if (bus > 0 && layout.getSlotAt(bus - 1) == null)
					below[bus - 1] = Math.max(below[bus - 1], height);
				else
					busRoom[bus] = Math.max(busRoom[bus], height);
			}
		}

		this.levelY = new double[levels];
		double y = 0;
		for (int level = 0; level < levels; level++) {
			levelY[level] = y;
			final NwSlot slot = layout.getSlotAt(level);
			if (slot != null) {
				y += busRoom[level] + busHeight(slot);
			} else {
				final double header = grouped[level] ? metrics.getGroupHeader() : 0;
				above[level] = Math.max(metrics.getMinimalRoom(), above[level]) + header;
				y += above[level] + boxes[level] + Math.max(metrics.getMinimalRoom(), below[level]) + header;
			}
		}

		// Groups: x0, y0, x1, y1, the cells of the border
		for (NwGroup group : model.getGroups()) {
			if (group.getMembers().isEmpty())
				continue;
			final int c1 = lastColumn(group);
			double y0 = Double.MAX_VALUE;
			double y1 = -Double.MAX_VALUE;
			for (NwNode node : group.getMembers()) {
				y0 = Math.min(y0, getBoxY(node) - metrics.getGroupHeader());
				y1 = Math.max(y1, getBoxY(node) + metrics.getNodeSize(node).getHeight());
			}
			groups.put(group, new double[] { columnX[firstColumn(group)] - metrics.getGroupPadding(), y0,
					columnX[c1] + left[c1] + right[c1] + metrics.getGroupPadding() - 1, y1 });
		}
	}

	private void placeColumns() {
		double x = gutter + metrics.getLabelGap() + 1;
		if (model.getGroups().isEmpty() == false)
			x += metrics.getGroupPadding();
		for (int c = 0; c < columnX.length; c++) {
			columnX[c] = x;
			final NwGroup g1 = groupOfColumn(c);
			final NwGroup g2 = groupOfColumn(c + 1);
			final boolean border = g1 != g2 && (g1 != null || g2 != null);
			x += left[c] + right[c] + (border ? metrics.getGroupGap() : metrics.getColumnGap());
		}
	}

	/**
	 * Makes room for the label of the group on its top border, between the lines
	 * that cross it. Returns true when a column was widened.
	 */
	private boolean widenForLabel(NwGroup group) {
		final double label = metrics.getGroupLabelWidth(group);
		if (label == 0)
			return false;
		// The label is written with a space on each side, from the second cell after
		// the corner to the second cell before the other one
		final double need = label + 2;
		final int c0 = firstColumn(group);
		final int c1 = lastColumn(group);
		final int top = topLevel(group);
		final List<Integer> crossing = new ArrayList<>();
		for (int c = c0; c <= c1; c++)
			for (NwNode node : model.getNodes())
				if (layout.getColumn(node) == c && crossesLevel(node, top) && crossing.contains(c) == false)
					crossing.add(c);

		final double x0 = columnX[c0] - metrics.getGroupPadding();
		final double x1 = columnX[c1] + left[c1] + right[c1] + metrics.getGroupPadding() - 1;
		if (crossing.isEmpty())
			return widen(right, c1, need - (x1 - x0 - 3));

		// The stretches of free border: before the first line, between two lines,
		// after the last one. The one that misses the least is widened.
		double best = Double.MAX_VALUE;
		double[] side = null;
		int column = 0;
		final int first = crossing.get(0);
		final int last = crossing.get(crossing.size() - 1);
		double missing = need - (lineX(first) - x0 - 2);
		if (missing < best) {
			best = missing;
			side = left;
			column = first;
		}
		for (int k = 0; k + 1 < crossing.size(); k++) {
			missing = need - (lineX(crossing.get(k + 1)) - lineX(crossing.get(k)) - 1);
			if (missing < best) {
				best = missing;
				side = right;
				column = crossing.get(k);
			}
		}
		missing = need - (x1 - lineX(last) - 2);
		if (missing < best) {
			best = missing;
			side = right;
			column = last;
		}
		return widen(side, column, best);
	}

	private static boolean widen(double[] side, int column, double missing) {
		if (missing <= 0)
			return false;
		side[column] += missing;
		return true;
	}

	private double lineX(int column) {
		return columnX[column] + left[column];
	}

	// The level of the highest member: the top border of the group is on it
	private int topLevel(NwGroup group) {
		int result = Integer.MAX_VALUE;
		for (NwNode node : group.getMembers())
			result = Math.min(result, layout.getLevel(node));
		return result;
	}

	// True when the line of the node goes through the room above the boxes of that
	// level of nodes
	private boolean crossesLevel(NwNode node, int level) {
		final int own = layout.getLevel(node);
		final NwSlot hanging = layout.getHangingSlot(node);
		if (hanging != null && layout.getLevel(hanging) < level && level <= own)
			return true;
		int lowest = own;
		for (NwSlot slot : model.getSlotsOf(node))
			lowest = Math.max(lowest, layout.getLevel(slot));
		return own < level && level < lowest;
	}

	private int firstColumn(NwGroup group) {
		int result = Integer.MAX_VALUE;
		for (NwNode node : group.getMembers())
			result = Math.min(result, layout.getColumn(node));
		return result;
	}

	private int lastColumn(NwGroup group) {
		int result = Integer.MIN_VALUE;
		for (NwNode node : group.getMembers())
			result = Math.max(result, layout.getColumn(node));
		return result;
	}

	// The last group declared with a node in that column
	private NwGroup groupOfColumn(int column) {
		NwGroup result = null;
		for (NwGroup group : model.getGroups())
			for (NwNode node : group.getMembers())
				if (layout.getColumn(node) == column)
					result = group;
		return result;
	}

	private double busHeight(NwSlot slot) {
		if (slot.isVisible() || isElbow(slot))
			return metrics.getBusHeight();
		return 0;
	}

	public NwLayout getLayout() {
		return layout;
	}

	/**
	 * True for the hidden bus of a peer link whose two ends are not in the same
	 * column: the link turns on it.
	 */
	public boolean isElbow(NwSlot slot) {
		return slot instanceof NwPeerLink && layout.getFirstColumn(slot) != layout.getLastColumn(slot);
	}

	/**
	 * The address written on the link of the node to that slot: the one given in the
	 * network, or else, on the link the node hangs from, the one given to the node
	 * itself. Null when there is none.
	 */
	public String getAddress(NwNode node, NwSlot slot) {
		if (slot instanceof NwNetwork) {
			final String address = ((NwNetwork) slot).getAddressOf(node);
			if (address != null)
				return address;
		}
		if (layout.getHangingSlot(node) == slot)
			return node.getAddress();
		return null;
	}

	/**
	 * The network labels end just before this x.
	 */
	public double getGutter() {
		return gutter;
	}

	public double getLineX(NwNode node) {
		final int c = layout.getColumn(node);
		return columnX[c] + left[c];
	}

	public double getBoxX(NwNode node) {
		return getLineX(node) - metrics.getLineOffset(node);
	}

	public double getBoxY(NwNode node) {
		final int level = layout.getLevel(node);
		return levelY[level] + above[level];
	}

	public XDimension2D getBoxSize(NwNode node) {
		return metrics.getNodeSize(node);
	}

	public double getBusY(NwSlot slot) {
		final int level = layout.getLevel(slot);
		return levelY[level] + busRoom[level];
	}

	/**
	 * The first cell of the bus. A network spans its columns, from just before the
	 * first one to just after the last one.
	 */
	public double getBusStart(NwSlot slot) {
		if (columnX.length == 0)
			return gutter + metrics.getLabelGap();
		if (slot instanceof NwPeerLink)
			return Math.min(getLineX(((NwPeerLink) slot).getUpper()), getLineX(((NwPeerLink) slot).getLower()));
		return columnX[layout.getFirstColumn(slot)] - 1;
	}

	/**
	 * The last cell of the bus.
	 */
	public double getBusEnd(NwSlot slot) {
		if (columnX.length == 0)
			return gutter + metrics.getLabelGap() + metrics.getEmptyBusWidth() - 1;
		if (slot instanceof NwPeerLink)
			return Math.max(getLineX(((NwPeerLink) slot).getUpper()), getLineX(((NwPeerLink) slot).getLower()));
		final int c = layout.getLastColumn(slot);
		return columnX[c] + left[c] + right[c];
	}

	public double getAddressX(NwNode node) {
		return getLineX(node) + metrics.getAddressGap();
	}

	/**
	 * The top of the address of the link of the node to that slot: just under the
	 * bus (or the hidden bus of a peer link) for a link coming from above, just over
	 * the bus for a link going down to it. Either way it is out of the border of a
	 * group.
	 */
	public double getAddressY(NwNode node, NwSlot slot) {
		if (layout.getLevel(slot) > layout.getLevel(node))
			return getBusY(slot) - metrics.getAddressSize(getAddress(node, slot)).getHeight();
		return getBusY(slot) + busHeight(slot);
	}

	/**
	 * The border of the group: the cells x0, y0, x1, y1 of its corners.
	 */
	public double[] getGroupBorder(NwGroup group) {
		final double[] border = groups.get(group);
		return border == null ? null : border.clone();
	}

	public List<NwGroup> getGroups() {
		return Collections.unmodifiableList(model.getGroups());
	}

}
