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
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;

/**
 * Gives every node a column (NWDIAG.md, 4.2).
 * <p>
 * A node occupies its column over its line, from its own level to the lowest bus it
 * joins. A group is a block: its members are packed inside it (they may stack in one
 * column), and no other node may enter the rectangle of the block.
 * <p>
 * Two orders are known. {@link #firstFit} takes the blocks in declaration order and
 * puts each one at the first free column, as the former {@code NTetris} did, so the
 * usual diagrams keep their picture. {@link #crossingPass} takes them level by level,
 * those whose lines go down the deepest first, each one at the first free column
 * from the bus it hangs from, rightwards: a line that goes down far is placed before
 * the nodes that would push it under a bus it does not join.
 */
final class NwColumns {

	// A group, or a single node
	private static final class Block {

		private final List<NwNode> members;
		private final boolean group;

		Block(List<NwNode> members, boolean group) {
			this.members = members;
			this.group = group;
		}
	}

	private final NwLevels levels;
	private final NwModel model;
	private final NwOccupancy occupancy;
	private final Map<NwNode, Integer> columns = new HashMap<>();

	private NwColumns(NwLevels levels) {
		this.levels = levels;
		this.model = levels.getModel();
		this.occupancy = new NwOccupancy(levels);
	}

	static Map<NwNode, Integer> firstFit(NwLevels levels) {
		final NwColumns result = new NwColumns(levels);
		for (Block block : result.blocks())
			result.place(block, 0);
		return result.columns;
	}

	static Map<NwNode, Integer> crossingPass(NwLevels levels) {
		final NwColumns result = new NwColumns(levels);
		final List<Block> blocks = result.blocks();
		// A stable sort: the declaration order stays between equal blocks
		Collections.sort(blocks, new Comparator<Block>() {
			public int compare(Block b1, Block b2) {
				final int cmp = Integer.compare(result.firstLevel(b1), result.firstLevel(b2));
				if (cmp != 0)
					return cmp;
				return Integer.compare(result.depth(b2), result.depth(b1));
			}
		});
		for (Block block : blocks)
			result.place(block, result.anchor(block));
		return result.columns;
	}

	// The blocks, in the order of the first attachment of their first member: the
	// slots in order, then the nodes on no slot
	private List<Block> blocks() {
		final Set<NwNode> order = new LinkedHashSet<>();
		for (NwSlot slot : model.getSlots())
			order.addAll(slot.getMembers());
		order.addAll(model.getNodes());

		final List<Block> result = new ArrayList<>();
		final Set<NwNode> seen = new HashSet<>();
		for (NwNode node : order) {
			if (seen.contains(node))
				continue;
			final NwGroup group = model.getGroupOf(node);
			final List<NwNode> members = group == null ? Collections.singletonList(node) : group.getMembers();
			result.add(new Block(members, group != null));
			seen.addAll(members);
		}
		return result;
	}

	private int firstLevel(Block block) {
		int result = Integer.MAX_VALUE;
		for (NwNode node : block.members)
			result = Math.min(result, levels.of(node));
		return result;
	}

	// The lowest bus a member joins
	private int depth(Block block) {
		int result = 0;
		for (NwNode node : block.members)
			for (NwSlot slot : model.getSlotsOf(node))
				result = Math.max(result, levels.of(slot));
		return result;
	}

	// The column of the bus the block hangs from: the upper end of its peer link, or
	// the leftmost node already placed on its network
	private int anchor(Block block) {
		int result = Integer.MAX_VALUE;
		for (NwNode node : block.members) {
			final NwSlot slot = levels.getHanging(node);
			if (slot == null)
				continue;
			if (slot instanceof NwPeerLink) {
				final Integer upper = columns.get(((NwPeerLink) slot).getUpper());
				if (upper != null)
					return upper;
			}
			for (NwNode member : slot.getMembers()) {
				final Integer column = columns.get(member);
				if (column != null)
					result = Math.min(result, column);
			}
		}
		return result == Integer.MAX_VALUE ? 0 : result;
	}

	// The block at the first free column from start, rightwards
	private void place(Block block, int start) {
		// Inside the block, the members are packed by a local first-fit
		final NwOccupancy local = new NwOccupancy(levels);
		final int[] offsets = new int[block.members.size()];
		int width = 0;
		int top = Integer.MAX_VALUE;
		int bottom = Integer.MIN_VALUE;
		for (int i = 0; i < offsets.length; i++) {
			final NwNode node = block.members.get(i);
			int c = 0;
			while (local.isFree(c, levels.top(node), levels.bottom(node)) == false)
				c++;
			local.take(c, levels.top(node), levels.bottom(node));
			offsets[i] = c;
			width = Math.max(width, c + 1);
			top = Math.min(top, levels.top(node));
			bottom = Math.max(bottom, levels.bottom(node));
		}

		for (int x = start;; x++)
			if (fits(block, offsets, width, top, bottom, x)) {
				for (int i = 0; i < offsets.length; i++) {
					final NwNode node = block.members.get(i);
					columns.put(node, x + offsets[i]);
					if (block.group == false)
						occupancy.take(x + offsets[i], levels.top(node), levels.bottom(node));
				}
				// A group is a rectangle: no other node may enter it
				if (block.group)
					for (int k = 0; k < width; k++)
						occupancy.take(x + k, top, bottom);
				return;
			}
	}

	private boolean fits(Block block, int[] offsets, int width, int top, int bottom, int x) {
		if (block.group)
			for (int k = 0; k < width; k++)
				if (occupancy.isFree(x + k, top, bottom) == false)
					return false;

		for (int i = 0; i < offsets.length; i++) {
			final NwNode node = block.members.get(i);
			if (occupancy.isFree(x + offsets[i], levels.top(node), levels.bottom(node)) == false)
				return false;
		}
		return true;
	}

}
