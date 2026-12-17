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
 * In characters, a position is the index of a cell and a line takes a cell of its
 * own (the right border of a group is the cell it is drawn on); in pixels, a line
 * has no width. {@link #getLineWidth()} tells them apart.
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
	XDimension2D getNetworkLabelSize(NwNetwork network);

	/**
	 * The top of the label of the network, from the top of its bus.
	 */
	double getNetworkLabelTop(NwNetwork network);

	/**
	 * The least room between the labels of two networks, one above the other.
	 */
	double getNetworkLabelSpacing();

	/**
	 * The label of the group, written in its header. Zero when it has none.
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
	 * Between the network labels and the first bus.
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
	 * Between a side of a group and the place its label may start or end.
	 */
	double getGroupLabelInset();

	/**
	 * The room kept free on each side of the label of a group, between it and the
	 * lines.
	 */
	double getGroupLabelPadding();

	/**
	 * The room between the top of the group and the boxes of its highest level: its
	 * border and its label.
	 */
	double getGroupHeader(NwGroup group);

	/**
	 * The room between the boxes of a group and its bottom border, and above the
	 * boxes of its other levels.
	 */
	double getGroupFooter();

	/**
	 * The top of the label of a group, from the top of the group.
	 */
	double getGroupLabelTop();

	/**
	 * The least room between a bus and a box.
	 */
	double getMinimalRoom();

	/**
	 * The height of a bus, and of the elbow of a peer link.
	 */
	double getBusHeight();

	/**
	 * How far a bus goes beyond the outer columns it joins.
	 */
	double getBusOverhang();

	/**
	 * The width of a network that has no node in a diagram that has no column.
	 */
	double getEmptyBusWidth();

	/**
	 * The width of a line: one cell in characters, none in pixels.
	 */
	double getLineWidth();

}
