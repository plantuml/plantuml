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

import java.util.List;

/**
 * A bus of the diagram: a network, visible, or the hidden bus of a peer link. The
 * slots are numbered in declaration order: that order is the only meaning the
 * order of the statements keeps, and it gives the layout its levels.
 */
public abstract class NwSlot {

	private final int index;

	NwSlot(int index) {
		this.index = index;
	}

	/**
	 * The position of the slot among all the slots, counted from 0.
	 */
	public final int getIndex() {
		return index;
	}

	/**
	 * False for the hidden bus of a peer link.
	 */
	public abstract boolean isVisible();

	/**
	 * The nodes on this bus, in declaration order.
	 */
	public abstract List<NwNode> getMembers();

	public final boolean contains(NwNode node) {
		return getMembers().contains(node);
	}

}
