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
package net.sourceforge.plantuml.wbs.txt;

import java.util.ArrayList;
import java.util.List;

import net.sourceforge.plantuml.asciiverse.ACanvas;
import net.sourceforge.plantuml.asciiverse.ADimension2D;
import net.sourceforge.plantuml.asciiverse.ALabelBox;
import net.sourceforge.plantuml.asciiverse.AsciiBlock;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;
import net.sourceforge.plantuml.mindmap.IdeaShape;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.utils.Direction;
import net.sourceforge.plantuml.wbs.WElement;

/**
 * A WBS diagram drawn as text, UTXT or ATXT, laid out as the pixel rendering
 * ({@code Fork}, {@code ITFComposed}, {@code ITFLeaf}) but in characters.
 * <p>
 * The root sits above a bus from which hang the subtrees of its children, side by
 * side. Below every other node, a vertical line from the middle of its box joins
 * its children, stacked: the left ones on its left, the right ones on its right.
 * <p>
 * Colors, sprites, OpenIconic and the arrows between nodes ({@code A -> B}) are
 * left out. ATXT is airier than UTXT: a space between the text and the border of
 * its box, and a blank row between two stacked siblings, as between a box and its
 * first children.
 */
public final class WbsTxt implements AsciiBlock {

	// Columns between two subtrees hanging from the root
	private static final int FORK_GAP = 3;
	// Columns from the line of a node to the boxes of its children: two for the
	// line, the third one is the border of the box
	private static final int INDENT = 3;

	// Without the box-drawing characters, a drawing as tight as the UTXT one cannot
	// be read: in ATXT, the columns between the text and the border of its box, and
	// the rows between two stacked siblings, as between a box and its first children
	private final int padding;
	private final int siblings;

	private final ACanvas canvas;

	public WbsTxt(WElement root, boolean unicode) {
		this.padding = unicode ? 0 : 1;
		this.siblings = unicode ? 0 : 1;
		this.canvas = new ACanvas(unicode, false);
		if (root != null)
			drawFork(root);
	}

	@Override
	public ADimension2D asciiDimension() {
		return canvas.asciiDimension();
	}

	@Override
	public void asciiDraw(InfinitePlan plan) {
		canvas.asciiDraw(plan);
	}

	private static boolean isAutoWidth(WElement idea) {
		return "auto".equalsIgnoreCase(idea.getStyle().value(PName.Width).asString());
	}

	private ALabelBox createLabel(WElement idea) {
		if (idea.getShape() == IdeaShape.PSEUDO)
			return null;
		final Style style = idea.getStyle();
		final boolean rounded = style.value(PName.RoundCorner).asDouble() > 0;
		return ALabelBox.create(idea.getLabel(), idea.getShape() != IdeaShape.NONE, rounded,
				style.getHorizontalAlignment(), padding);
	}

	// The same width for the boxes of all the children, as the pixel rendering
	private static void applyAutoWidth(WElement parent, List<Tree> children) {
		if (isAutoWidth(parent) == false)
			return;
		int width = 0;
		for (Tree child : children)
			width = Math.max(width, child.getBoxWidth());
		for (Tree child : children)
			child.setMinBoxWidth(width);
	}

	private void drawFork(WElement root) {
		final ALabelBox main = createLabel(root);
		final List<Tree> children = new ArrayList<>();
		for (WElement child : root.getChildren(Direction.RIGHT))
			children.add(new Tree(child));
		applyAutoWidth(root, children);

		final int mainWidth = main == null ? 0 : main.getWidth();
		final int mainHeight = main == null ? 0 : main.getHeight();
		if (children.isEmpty()) {
			if (main != null)
				main.draw(canvas, 0, 0);
			return;
		}

		final int[] xs = new int[children.size()];
		int x = 0;
		for (int i = 0; i < children.size(); i++) {
			final Tree child = children.get(i);
			child.layout();
			xs[i] = x;
			x += child.width + FORK_GAP;
		}
		final int firstX = xs[0] + children.get(0).lineX;
		final int lastX = xs[xs.length - 1] + children.get(children.size() - 1).lineX;

		// The root is centered above the lines of its first and last children
		final int stem = (firstX + lastX) / 2;
		if (main != null)
			main.draw(canvas, stem - mainWidth / 2, 0);

		// A row for the stem, the bus, a row for the lines down to the children
		final int busY = mainHeight + 1;
		final int top = mainHeight + 3;
		canvas.vline(stem, Math.max(mainHeight - 1, 0), busY);
		canvas.hline(firstX, lastX, busY);
		for (int i = 0; i < children.size(); i++) {
			final Tree child = children.get(i);
			canvas.vline(xs[i] + child.lineX, busY, top);
			child.draw(canvas, xs[i], top);
		}
	}

	// The height of subtrees stacked one below the other
	private int stackHeight(List<Tree> trees) {
		int result = 0;
		for (int i = 0; i < trees.size(); i++) {
			if (i > 0)
				result += siblings;
			result += trees.get(i).height;
		}
		return result;
	}

	/**
	 * A node below the root and its subtree, at (0, 0) until drawn.
	 */
	private final class Tree {

		private final ALabelBox box0;
		private ALabelBox box;
		private final List<Tree> left = new ArrayList<>();
		private final List<Tree> right = new ArrayList<>();

		// Set by layout(): the column of the vertical line of the node (the middle
		// of its box), the left of its box, the size of the subtree
		private int lineX;
		private int boxX;
		private int width;
		private int height;

		Tree(WElement idea) {
			this.box0 = createLabel(idea);
			this.box = box0;
			for (WElement child : idea.getChildren(Direction.LEFT))
				left.add(new Tree(child));
			for (WElement child : idea.getChildren(Direction.RIGHT))
				right.add(new Tree(child));
			final List<Tree> all = new ArrayList<>(left);
			all.addAll(right);
			applyAutoWidth(idea, all);
		}

		// The natural width of the box, whatever the width auto of the siblings
		int getBoxWidth() {
			return box0 == null ? 0 : box0.getWidth();
		}

		void setMinBoxWidth(int minWidth) {
			if (box0 != null)
				box = box0.withMinWidth(minWidth);
		}

		private int boxWidth() {
			return box == null ? 0 : box.getWidth();
		}

		private int boxHeight() {
			return box == null ? 0 : box.getHeight();
		}

		private int middle() {
			return box == null ? 0 : box.getMiddle();
		}

		// The columns where a line arriving from the left or from the right meets
		// the node: the borders of its box, or its own line when it has none
		private int entryLeft() {
			return box == null ? lineX : boxX;
		}

		private int entryRight() {
			return box == null ? lineX : boxX + boxWidth() - 1;
		}

		// The rows from the top of the node to its first children, below its box; a
		// pseudo node has none, its line goes straight on to them
		private int childrenTop() {
			if (box == null)
				return 0;
			return box.getHeight() + siblings;
		}

		private boolean isLeaf() {
			return left.isEmpty() && right.isEmpty();
		}

		void layout() {
			final int w = boxWidth();
			int leftWidth = 0;
			for (Tree child : left) {
				child.layout();
				leftWidth = Math.max(leftWidth, child.width);
			}
			int rightWidth = 0;
			for (Tree child : right) {
				child.layout();
				rightWidth = Math.max(rightWidth, child.width);
			}
			lineX = w / 2;
			if (left.isEmpty() == false)
				lineX = Math.max(lineX, INDENT + leftWidth - 1);
			boxX = lineX - w / 2;
			width = Math.max(boxX + w, lineX + 1);
			if (right.isEmpty() == false)
				width = Math.max(width, lineX + INDENT + rightWidth);
			if (isLeaf())
				height = boxHeight();
			else
				height = childrenTop() + Math.max(stackHeight(left), stackHeight(right));
		}

		void draw(ACanvas canvas, int x, int y) {
			if (box != null)
				box.draw(canvas, x + boxX, y);
			if (isLeaf())
				return;

			final int line = x + lineX;
			final int start = y + Math.max(boxHeight() - 1, 0);
			int end = start;

			int childY = y + childrenTop();
			for (Tree child : left) {
				final int childX = line - INDENT - child.width + 1;
				final int mid = childY + child.middle();
				child.draw(canvas, childX, childY);
				canvas.hline(childX + child.entryRight(), line, mid);
				end = Math.max(end, mid);
				childY += child.height + siblings;
			}
			childY = y + childrenTop();
			for (Tree child : right) {
				final int childX = line + INDENT;
				final int mid = childY + child.middle();
				child.draw(canvas, childX, childY);
				canvas.hline(line, childX + child.entryLeft(), mid);
				end = Math.max(end, mid);
				childY += child.height + siblings;
			}
			canvas.vline(line, start, end);
		}

	}

}
