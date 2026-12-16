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
package net.sourceforge.plantuml.nwdiag.layout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;

/**
 * Where everything is, without any unit (NWDIAG.md, 4.2): a level for every bus and
 * every node, a column for every node, the columns every bus spans, and the line of
 * every node with the buses it goes through. The text and the pixel renderings both
 * draw from it, so they are the same diagram.
 * <p>
 * The columns come from a first-fit in declaration order. Only if a line goes
 * through a bus it does not join (a crossing), a second pass is tried, and kept if
 * it has fewer crossings, then fewer columns.
 * <p>
 * Immutable.
 */
public final class NwLayout {

	private final NwModel model;
	private final NwLevels levels;
	private final Map<NwNode, Integer> columns;
	private final int columnCount;

	private NwLayout(NwLevels levels, Map<NwNode, Integer> columns) {
		this.model = levels.getModel();
		this.levels = levels;
		this.columns = Collections.unmodifiableMap(new HashMap<>(columns));
		int max = -1;
		for (Integer column : columns.values())
			max = Math.max(max, column);
		this.columnCount = max + 1;
	}

	public static NwLayout create(NwModel model) {
		final NwLevels levels = new NwLevels(model);
		final NwLayout firstFit = new NwLayout(levels, NwColumns.firstFit(levels));
		if (firstFit.getCrossingCount() == 0)
			return firstFit;

		final NwLayout crossingPass = new NwLayout(levels, NwColumns.crossingPass(levels));
		if (crossingPass.isBetterThan(firstFit))
			return crossingPass;
		return firstFit;
	}

	private boolean isBetterThan(NwLayout other) {
		if (getCrossingCount() != other.getCrossingCount())
			return getCrossingCount() < other.getCrossingCount();
		return getColumnCount() < other.getColumnCount();
	}

	public NwModel getModel() {
		return model;
	}

	/**
	 * The number of levels: they are numbered from 0, top to bottom.
	 */
	public int getLevelCount() {
		return levels.getCount();
	}

	/**
	 * The number of columns: they are numbered from 0, left to right.
	 */
	public int getColumnCount() {
		return columnCount;
	}

	public int getLevel(NwSlot slot) {
		return levels.of(slot);
	}

	public int getLevel(NwNode node) {
		return levels.of(node);
	}

	public int getColumn(NwNode node) {
		return columns.get(node);
	}

	/**
	 * The slot at that level, or null when the level holds nodes.
	 */
	public NwSlot getSlotAt(int level) {
		for (NwSlot slot : model.getSlots())
			if (levels.of(slot) == level)
				return slot;
		return null;
	}

	/**
	 * The nodes of that level, from left to right.
	 */
	public List<NwNode> getNodesAt(int level) {
		final List<NwNode> result = new ArrayList<>();
		for (NwNode node : model.getNodes())
			if (levels.of(node) == level)
				result.add(node);
		Collections.sort(result, (n1, n2) -> Integer.compare(getColumn(n1), getColumn(n2)));
		return result;
	}

	/**
	 * The slot the node hangs from: the first slot it is on, unless it sits above
	 * it. Null for the upper end of a peer link that is on no earlier slot, and for a
	 * node on no slot.
	 */
	public NwSlot getHangingSlot(NwNode node) {
		return levels.getHanging(node);
	}

	/**
	 * True when the node sits above the bus it hangs from ({@code arrangement =
	 * alternate}).
	 */
	public boolean isAbove(NwNode node) {
		final NwSlot slot = getHangingSlot(node);
		return slot != null && getLevel(node) < getLevel(slot);
	}

	/**
	 * The highest level of the line of the node: its own level, or the bus above it.
	 */
	public int getTop(NwNode node) {
		return levels.top(node);
	}

	/**
	 * The lowest level of the line of the node: its own level, or the lowest bus it
	 * joins.
	 */
	public int getBottom(NwNode node) {
		return levels.bottom(node);
	}

	/**
	 * The first column the bus spans. A network spans the columns of its nodes, or
	 * every column when it is {@code width = full} or empty; the hidden bus of a peer
	 * link spans the columns of its two ends.
	 */
	public int getFirstColumn(NwSlot slot) {
		if (isWholeWidth(slot))
			return 0;
		int result = Integer.MAX_VALUE;
		for (NwNode node : slot.getMembers())
			result = Math.min(result, getColumn(node));
		return result;
	}

	public int getLastColumn(NwSlot slot) {
		if (isWholeWidth(slot))
			return Math.max(columnCount - 1, 0);
		int result = Integer.MIN_VALUE;
		for (NwNode node : slot.getMembers())
			result = Math.max(result, getColumn(node));
		return result;
	}

	private boolean isWholeWidth(NwSlot slot) {
		return slot.getMembers().isEmpty() || (slot instanceof NwNetwork && ((NwNetwork) slot).isFullWidth());
	}

	/**
	 * The networks the line of the node goes through without joining them: the bus
	 * is drawn over the line.
	 */
	public List<NwNetwork> getCrossings(NwNode node) {
		final List<NwNetwork> result = new ArrayList<>();
		final int column = getColumn(node);
		for (NwNetwork network : model.getNetworks()) {
			if (network.contains(node))
				continue;
			final int level = getLevel(network);
			if (level > getTop(node) && level < getBottom(node) && column >= getFirstColumn(network)
					&& column <= getLastColumn(network))
				result.add(network);
		}
		return result;
	}

	public int getCrossingCount() {
		int result = 0;
		for (NwNode node : model.getNodes())
			result += getCrossings(node).size();
		return result;
	}

	/**
	 * The layout as text, one line per level: a bus with the columns it spans and
	 * the nodes that cross it, or the nodes of the level in their columns ({@code .}
	 * for an empty column). For the tests and for debugging.
	 */
	public String dump() {
		final StringBuilder sb = new StringBuilder();
		for (int level = 0; level < getLevelCount(); level++) {
			final NwSlot slot = getSlotAt(level);
			if (slot instanceof NwPeerLink)
				sb.append("-- ").append(slot);
			else if (slot != null)
				sb.append("== ").append(name((NwNetwork) slot));
			if (slot != null) {
				sb.append(' ').append(getFirstColumn(slot)).append("..").append(getLastColumn(slot));
				final List<String> crossing = new ArrayList<>();
				for (NwNode node : model.getNodes())
					if (slot instanceof NwNetwork && getCrossings(node).contains(slot))
						crossing.add(node.getName());
				if (crossing.size() > 0)
					sb.append(" x ").append(String.join(" ", crossing));
			} else {
				final List<String> cells = new ArrayList<>();
				for (NwNode node : getNodesAt(level)) {
					while (cells.size() < getColumn(node))
						cells.add(".");
					cells.add(node.getName());
				}
				sb.append(String.join(" ", cells));
			}
			sb.append('\n');
		}
		return sb.toString();
	}

	private static String name(NwNetwork network) {
		if (network.getName().length() == 0)
			return "#" + network.getIndex();
		return network.getName();
	}

}
