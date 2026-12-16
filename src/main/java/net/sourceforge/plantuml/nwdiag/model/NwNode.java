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

/**
 * An element of a network diagram (a server, a router...). Its attributes may be
 * given anywhere: in a network, in a group, alone, before or after the networks.
 * They are merged, the last value given wins, so {@code cloud [shape = cloud]}
 * after the network (#1398) or inside a group (#1222) means the same thing.
 */
public final class NwNode {

	private final String name;
	private String description;
	private String shape;
	private String color;
	private String address;

	NwNode(String name) {
		this.name = name;
	}

	void setAttribute(String key, String value) {
		if ("description".equals(key))
			this.description = value;
		else if ("shape".equals(key))
			this.shape = value;
		else if ("color".equals(key))
			this.color = value;
		else if ("address".equals(key))
			this.address = value;
	}

	public String getName() {
		return name;
	}

	/**
	 * The text of the node: its description, or else its name. It may hold creole,
	 * sprites ({@code <$sprite>}) and {@code \n}.
	 */
	public String getLabel() {
		return description == null ? name : description;
	}

	/**
	 * The shape name as written ({@code cloud}, {@code database}...), or null for
	 * the default rectangle.
	 */
	public String getShape() {
		return shape;
	}

	public String getColor() {
		return color;
	}

	/**
	 * The address given to the node outside any network. It goes on the link the
	 * node hangs from when that link has no address of its own (T13.02).
	 */
	public String getAddress() {
		return address;
	}

	@Override
	public String toString() {
		return name;
	}

}
