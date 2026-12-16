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

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.nwdiag.model.NwPeerLink;
import net.sourceforge.plantuml.nwdiag.model.NwSlot;

/**
 * The levels of a diagram, from top to bottom: a level for every bus and every
 * node (NWDIAG.md, 4.2).
 * <p>
 * Each slot gets a bus level, in slot order. A node sits on the level just below
 * the first slot it belongs to, and hangs from it. The upper end of a peer link that
 * belongs to no earlier slot sits just above the hidden bus of the link, and hangs
 * from nothing. A node that belongs to nothing sits on the first level. With
 * {@code arrangement = alternate}, every other node that is only on that network
 * sits just above its bus. The levels nobody uses are dropped.
 */
final class NwLevels {

	private final NwModel model;
	private final Map<NwSlot, Integer> busLevels = new HashMap<>();
	private final Map<NwNode, Integer> nodeLevels = new HashMap<>();
	private final Map<NwNode, NwSlot> hanging = new HashMap<>();
	private final Set<Integer> buses = new HashSet<>();
	private final int count;

	NwLevels(NwModel model) {
		this.model = model;
		// Before the compaction: the bus of slot i at 2i+1, the nodes below it at 2i+2,
		// the nodes above it at 2i
		final Map<NwSlot, Integer> bus = new HashMap<>();
		final Map<NwNode, Integer> node = new HashMap<>();
		for (NwSlot slot : model.getSlots())
			bus.put(slot, 2 * slot.getIndex() + 1);

		for (NwSlot slot : model.getSlots()) {
			final int level = bus.get(slot);
			if (slot instanceof NwPeerLink) {
				final NwPeerLink link = (NwPeerLink) slot;
				if (node.containsKey(link.getUpper()) == false)
					node.put(link.getUpper(), level - 1);
				if (node.containsKey(link.getLower()) == false) {
					node.put(link.getLower(), level + 1);
					hanging.put(link.getLower(), slot);
				}
			} else {
				for (NwNode member : slot.getMembers())
					if (node.containsKey(member) == false) {
						node.put(member, level + 1);
						hanging.put(member, slot);
					}
			}
		}

		for (NwNetwork network : model.getNetworks())
			if (network.isAlternate()) {
				int k = 0;
				for (NwNode member : network.getMembers())
					if (hanging.get(member) == network && model.getSlotsOf(member).size() == 1) {
						if (k % 2 == 1)
							node.put(member, bus.get(network) - 1);
						k++;
					}
			}

		for (NwNode each : model.getNodes())
			if (node.containsKey(each) == false)
				node.put(each, 0);

		final SortedSet<Integer> used = new TreeSet<>(node.values());
		used.addAll(bus.values());
		final Map<Integer, Integer> compact = new HashMap<>();
		for (Integer level : used)
			compact.put(level, compact.size());

		for (Map.Entry<NwSlot, Integer> ent : bus.entrySet()) {
			busLevels.put(ent.getKey(), compact.get(ent.getValue()));
			buses.add(compact.get(ent.getValue()));
		}
		for (Map.Entry<NwNode, Integer> ent : node.entrySet())
			nodeLevels.put(ent.getKey(), compact.get(ent.getValue()));
		this.count = used.size();
	}

	NwModel getModel() {
		return model;
	}

	int getCount() {
		return count;
	}

	int of(NwSlot slot) {
		return busLevels.get(slot);
	}

	int of(NwNode node) {
		return nodeLevels.get(node);
	}

	/**
	 * The slot the node hangs from, or null.
	 */
	NwSlot getHanging(NwNode node) {
		return hanging.get(node);
	}

	boolean isBus(int level) {
		return buses.contains(level);
	}

	/**
	 * The highest level of the line of the node: its own level, or the bus above it.
	 */
	int top(NwNode node) {
		int result = of(node);
		for (NwSlot slot : model.getSlotsOf(node))
			result = Math.min(result, of(slot));
		return result;
	}

	/**
	 * The lowest level of the line of the node: its own level, or the lowest bus it
	 * joins.
	 */
	int bottom(NwNode node) {
		int result = of(node);
		for (NwSlot slot : model.getSlotsOf(node))
			result = Math.max(result, of(slot));
		return result;
	}

	Map<NwSlot, Integer> getBusLevels() {
		return Collections.unmodifiableMap(busLevels);
	}

	Map<NwNode, Integer> getNodeLevels() {
		return Collections.unmodifiableMap(nodeLevels);
	}

}
