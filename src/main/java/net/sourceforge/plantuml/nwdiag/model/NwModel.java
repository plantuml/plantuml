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
package net.sourceforge.plantuml.nwdiag.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a network diagram says, as facts: its nodes, its slots (networks and peer
 * links, in declaration order) and its groups. Nothing here knows where things
 * are drawn: that is the job of the layout.
 * <p>
 * Built by {@link NwModelBuilder} while the diagram is parsed.
 */
public final class NwModel {

	private final Map<String, NwNode> nodes = new LinkedHashMap<>();
	private final List<NwSlot> slots = new ArrayList<>();
	private final List<NwGroup> groups = new ArrayList<>();

	NwNode getOrCreateNode(String name) {
		NwNode result = nodes.get(name);
		if (result == null) {
			result = new NwNode(name);
			nodes.put(name, result);
		}
		return result;
	}

	NwNetwork addNetwork(String name) {
		final NwNetwork result = new NwNetwork(slots.size(), name);
		slots.add(result);
		return result;
	}

	NwPeerLink addPeerLink(NwNode upper, NwNode lower) {
		final NwPeerLink result = new NwPeerLink(slots.size(), upper, lower);
		slots.add(result);
		return result;
	}

	NwGroup addGroup(String name, NwGroup parent) {
		final NwGroup result = new NwGroup(name, parent);
		groups.add(result);
		return result;
	}

	/**
	 * The node of that name, or null.
	 */
	public NwNode getNode(String name) {
		return nodes.get(name);
	}

	/**
	 * Every node, in the order of its first mention.
	 */
	public Collection<NwNode> getNodes() {
		return Collections.unmodifiableCollection(nodes.values());
	}

	/**
	 * The networks and the peer links, in declaration order.
	 */
	public List<NwSlot> getSlots() {
		return Collections.unmodifiableList(slots);
	}

	public List<NwNetwork> getNetworks() {
		final List<NwNetwork> result = new ArrayList<>();
		for (NwSlot slot : slots)
			if (slot instanceof NwNetwork)
				result.add((NwNetwork) slot);

		return Collections.unmodifiableList(result);
	}

	/**
	 * The slots the node is on, in declaration order.
	 */
	public List<NwSlot> getSlotsOf(NwNode node) {
		final List<NwSlot> result = new ArrayList<>();
		for (NwSlot slot : slots)
			if (slot.contains(node))
				result.add(slot);

		return Collections.unmodifiableList(result);
	}

	public List<NwGroup> getGroups() {
		return Collections.unmodifiableList(groups);
	}

	/**
	 * The innermost group the node was named in, or null. When the node is in
	 * several groups that do not nest, the first one declared.
	 */
	public NwGroup getGroupOf(NwNode node) {
		NwGroup result = null;
		for (NwGroup group : groups)
			if (group.contains(node) && (result == null || isInside(group, result)))
				result = group;

		return result;
	}

	/**
	 * True when {@code inner} is {@code outer} or one of its descendants.
	 */
	public static boolean isInside(NwGroup inner, NwGroup outer) {
		for (NwGroup g = inner; g != null; g = g.getParent())
			if (g == outer)
				return true;

		return false;
	}

}
