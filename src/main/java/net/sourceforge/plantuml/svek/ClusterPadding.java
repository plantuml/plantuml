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
 *
 */
package net.sourceforge.plantuml.svek;

import net.sourceforge.plantuml.klimt.geom.RectangleArea;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;

/**
 * The style Padding of a cluster (issue #2622): the room between its frame and
 * the entities and clusters it holds, and at the top between its header and
 * them.
 *
 * Graphviz and Smetana know one margin per cluster, the same on its four sides,
 * and a label at its top. The layout is asked for the largest of the left, right
 * and bottom paddings as margin, and for a label tall enough for the header and
 * the top padding; the frame is then drawn closer to the content on each side
 * that asks for less, so that what the layout reserved in excess is left empty
 * outside the frame. The frame stays wide enough for its header.
 */
public final class ClusterPadding {

	/** How much wider than its label Graphviz and Smetana make a cluster. */
	public static final int LABEL_TO_CLUSTER_WIDTH = 16;

	/**
	 * How much room Graphviz and Smetana reserve above the content of a cluster
	 * for its label, on top of the height of the label.
	 */
	public static final int LABEL_TO_CLUSTER_HEIGHT = 8;

	/** The margin of a Graphviz cluster that does not declare one. */
	public static final int GRAPHVIZ_MARGIN = 8;

	private final ClockwiseTopRightBottomLeft padding;
	private final int clusterMargin;
	private final int labelHeight;
	private final double margin;
	private final double top;
	private final double header;
	private final double minWidth;

	private ClusterPadding(ClockwiseTopRightBottomLeft padding, int clusterMargin, int labelHeight, double margin,
			double top, double header, double minWidth) {
		this.padding = padding;
		this.clusterMargin = clusterMargin;
		this.labelHeight = labelHeight;
		this.margin = margin;
		this.top = top;
		this.header = header;
		this.minWidth = minWidth;
	}

	/**
	 * What to ask the layout for.
	 *
	 * @param padding     the style Padding of the cluster
	 * @param innerMargin the room the layout already leaves between the cluster
	 *                    and its content, through the subclusters it nests inside
	 *                    it
	 * @param withLabel   whether the cluster has a label
	 * @param labelWidth  the width of its label
	 * @param labelHeight the height its label has without padding
	 * @param header      from the top of the frame to the bottom of the header,
	 *                    where the top padding starts
	 */
	public static ClusterPadding create(ClockwiseTopRightBottomLeft padding, int innerMargin, boolean withLabel,
			int labelWidth, int labelHeight, double header) {
		final double sides = Math.max(padding.getBottom(), Math.max(padding.getLeft(), padding.getRight()));
		// Without a label, only the margin makes room above the content
		final double needed = withLabel ? sides : Math.max(sides, padding.getTop());
		final int clusterMargin = Math.max(0, (int) Math.ceil(needed) - innerMargin);
		final double margin = clusterMargin + innerMargin;
		if (withLabel == false)
			return new ClusterPadding(padding, clusterMargin, 0, margin, margin, 0, 0);

		int height = labelHeight;
		final double missing = header + padding.getTop() - (labelHeight + LABEL_TO_CLUSTER_HEIGHT + margin);
		if (missing > 0)
			height += (int) Math.ceil(missing);
		return new ClusterPadding(padding, clusterMargin, height, margin, height + LABEL_TO_CLUSTER_HEIGHT + margin,
				header, labelWidth + LABEL_TO_CLUSTER_WIDTH);
	}

	/** The margin of the cluster itself. */
	public int getClusterMargin() {
		return clusterMargin;
	}

	/** The height of the label of the cluster. */
	public int getLabelHeight() {
		return labelHeight;
	}

	/**
	 * The frame of the cluster, from the box the layout gave it: closer to the
	 * content on each side whose padding is smaller than what the layout reserved.
	 */
	public RectangleArea fit(RectangleArea layout) {
		double left = Math.max(0, margin - padding.getLeft());
		double right = Math.max(0, margin - padding.getRight());
		final double room = Math.max(0, layout.getWidth() - minWidth);
		if (left + right > room) {
			// The header needs that width: give it back to both sides in proportion
			left = left * room / (left + right);
			right = room - left;
		}
		final double above = Math.max(0, top - header - padding.getTop());
		final double below = Math.max(0, margin - padding.getBottom());
		return new RectangleArea(layout.getMinX() + left, layout.getMinY() + above, layout.getMaxX() - right,
				layout.getMaxY() - below);
	}

}
