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

import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;

/**
 * The questions of the geometry that need a unit (NWDIAG.md, 4.3): the size of the
 * things to draw, and the gaps between them. Implemented once per medium:
 * characters for the text output, pixels for the image formats.
 * <p>
 * A position is the index of a cell in characters: a gap of 1 is one character, the
 * right border of a group is the cell it is drawn on.
 */
public interface NwMetrics {

	/**
	 * The box of the node, its label inside.
	 */
	XDimension2D getNodeSize(NwNode node);

	/**
	 * Where the line of the node meets its box, from the left of the box.
	 */
	double getLineOffset(NwNode node);

	/**
	 * The text of an address, written beside a line. A comma separates several
	 * addresses, one per line of text. Zero for null.
	 */
	XDimension2D getAddressSize(String address);

	/**
	 * The label of the network, written left of its bus, with its own address under
	 * it. Zero when the network has neither name nor address.
	 */
	double getNetworkLabelWidth(NwNetwork network);

	/**
	 * The label of the group, written on its top border. Zero when it has none.
	 */
	double getGroupLabelWidth(NwGroup group);

	/**
	 * The least room on each side of the line of a column.
	 */
	double getMinimalHalfColumn();

	/**
	 * The room an address needs right of its line, more than its width.
	 */
	double getAddressMargin();

	/**
	 * Between a line and the address written beside it.
	 */
	double getAddressGap();

	/**
	 * Between the network labels and the first column.
	 */
	double getLabelGap();

	/**
	 * Between two columns.
	 */
	double getColumnGap();

	/**
	 * Between two columns when one of them is in a group and the other one is not
	 * in the same group.
	 */
	double getGroupGap();

	/**
	 * Between the columns of a group and its border.
	 */
	double getGroupPadding();

	/**
	 * The room a group gives its label, more than its width.
	 */
	double getGroupLabelMargin();

	/**
	 * The header of a level that holds a group member, and its footer: the room of
	 * the borders of the group.
	 */
	double getGroupHeader();

	/**
	 * The least room between a bus and a box.
	 */
	double getMinimalRoom();

	/**
	 * The height of a bus, and of the elbow of a peer link.
	 */
	double getBusHeight();

	/**
	 * The width of a network that has no node in a diagram that has no column.
	 */
	double getEmptyBusWidth();

}
