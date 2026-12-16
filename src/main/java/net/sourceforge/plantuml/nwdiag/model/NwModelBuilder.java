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
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.sourceforge.plantuml.StringUtils;

/**
 * Builds the {@link NwModel} from the statements of the diagram. It keeps the
 * blocks that are open ({@code network ... {}}, {@code group ... {}}) only to know
 * which network a node is attached to and which group it is named in: a statement
 * records facts, it never builds a layout structure.
 * <p>
 * The methods that read attributes return the lines of a warning, or null when
 * every attribute is known.
 */
public final class NwModelBuilder {

	private final NwModel model = new NwModel();
	// The open blocks, the innermost last: NwNetwork or NwGroup
	private final List<Object> open = new ArrayList<>();

	public NwModel getModel() {
		return model;
	}

	public void openNetwork(String name) {
		open.add(model.addNetwork(name));
	}

	public void openGroup(String name) {
		open.add(model.addGroup(name, innermostGroup()));
	}

	public void close() {
		if (open.size() > 0)
			open.remove(open.size() - 1);
	}

	/**
	 * A node, named alone or with attributes: {@code web01 [address = "x"]}. In a
	 * network, the node is attached to it and the address goes on that link; in a
	 * group, the node is a member of it.
	 *
	 * @param line the line of the statement, counted from 1, for the warning
	 */
	public String[] node(String name, Map<String, String> attributes, int line) {
		final NwNode node = model.getOrCreateNode(name);
		final NwNetwork network = innermostNetwork();
		final NwGroup group = innermostGroup();
		for (Map.Entry<String, String> ent : attributes.entrySet())
			if (network == null || "address".equals(ent.getKey()) == false)
				node.setAttribute(ent.getKey(), ent.getValue());

		if (group != null)
			group.add(node);
		if (network != null)
			network.attach(node, attributes.get("address"));

		final List<String> unknown = NwAttributes.NODE.unknownOf(attributes.keySet());
		if (unknown.isEmpty())
			return null;
		return NwAttributes.NODE.unknownWarning(unknown, line);
	}

	/**
	 * A peer link {@code upper -- lower}, wherever it is written.
	 */
	public void peerLink(String upper, String lower) {
		model.addPeerLink(model.getOrCreateNode(upper), model.getOrCreateNode(lower));
	}

	/**
	 * A {@code key = value} line: an attribute of the innermost open block, a
	 * network or a group. The key is not case sensitive.
	 *
	 * @param line the line of the statement, counted from 1, for the warning
	 */
	public String[] attribute(String key, String value, int line) {
		key = StringUtils.goLowerCase(key);
		if (open.isEmpty())
			return new String[] {
					"Line " + line + ": \"" + key + "\" is outside any network or group, it is ignored." };

		final Object block = open.get(open.size() - 1);
		final NwAttributes kind;
		if (block instanceof NwGroup) {
			kind = NwAttributes.GROUP;
			((NwGroup) block).setAttribute(key, value);
		} else {
			kind = NwAttributes.NETWORK;
			((NwNetwork) block).setAttribute(key, value);
		}
		if (kind.isKnown(key))
			return null;
		return kind.unknownWarning(Collections.singletonList(key), line);
	}

	private NwNetwork innermostNetwork() {
		for (int i = open.size() - 1; i >= 0; i--)
			if (open.get(i) instanceof NwNetwork)
				return (NwNetwork) open.get(i);

		return null;
	}

	private NwGroup innermostGroup() {
		for (int i = open.size() - 1; i >= 0; i--)
			if (open.get(i) instanceof NwGroup)
				return (NwGroup) open.get(i);

		return null;
	}

}
