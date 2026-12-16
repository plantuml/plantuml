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
package net.sourceforge.plantuml.mindmap.txt;

import java.util.ArrayList;
import java.util.List;

import net.sourceforge.plantuml.asciiverse.ACanvas;
import net.sourceforge.plantuml.asciiverse.ADimension2D;
import net.sourceforge.plantuml.asciiverse.ALabelBox;
import net.sourceforge.plantuml.asciiverse.AsciiBlock;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;
import net.sourceforge.plantuml.mindmap.Idea;
import net.sourceforge.plantuml.mindmap.IdeaShape;
import net.sourceforge.plantuml.mindmap.MindMap;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.Style;

/**
 * A MindMap diagram drawn as text, UTXT or ATXT, laid out as the pixel rendering
 * ({@code FingerImpl}, {@code Tetris}) but in characters.
 * <p>
 * The root is in the middle, the ideas of the regular side on its right (below it,
 * top to bottom), the ones of the reverse side on its left (above it). The
 * children of an idea are packed against each other the way {@code Tetris} does:
 * a child goes as close to the previous ones as its box and the box of its own
 * children allow. The curves of the pixel rendering become a bus: a line leaves
 * the box, and splits towards every child.
 * <p>
 * The several mindmaps of one diagram are drawn one below the other. Colors,
 * sprites and OpenIconic are left out. ATXT is airier than UTXT: a space between
 * the text and the border of its box, and a blank row between two siblings left
 * to right.
 */
public final class MindMapTxt implements AsciiBlock {

	// Along the branches: from the border of a box to the bus that joins its
	// children, then to their boxes; in columns (left to right) or in rows (top to
	// bottom)
	private static final int GAP_LR = 6;
	private static final int GAP_TB = 4;
	// Across the branches: between two siblings, in rows (left to right, UTXT and
	// ATXT) or in columns (top to bottom)
	private static final int SIBLINGS_LR_UTXT = 0;
	private static final int SIBLINGS_LR_ATXT = 1;
	private static final int SIBLINGS_TB = 2;
	// Rows between two mindmaps of the same diagram
	private static final int BETWEEN_MINDMAPS = 1;

	// Without the box-drawing characters, a drawing as tight as the UTXT one cannot
	// be read: in ATXT, the columns between the text and the border of its box, and
	// the rows between two siblings left to right
	private final int padding;
	private final int siblingsLR;

	private final List<ACanvas> canvases = new ArrayList<>();

	public MindMapTxt(List<MindMap> mindmaps, boolean topToBottom, boolean unicode) {
		this.padding = unicode ? 0 : 1;
		this.siblingsLR = unicode ? SIBLINGS_LR_UTXT : SIBLINGS_LR_ATXT;
		for (MindMap mindmap : mindmaps) {
			final Idea regular = mindmap.getRegularRoot();
			if (regular == null)
				continue;
			final ACanvas canvas = new ACanvas(unicode, true);
			drawMindMap(canvas, regular, mindmap.getReverseRoot(), topToBottom);
			canvases.add(canvas);
		}
	}

	@Override
	public ADimension2D asciiDimension() {
		int width = 0;
		int height = 0;
		for (ACanvas canvas : canvases) {
			final ADimension2D dim = canvas.asciiDimension();
			width = Math.max(width, dim.getWidth());
			if (height > 0)
				height += BETWEEN_MINDMAPS;
			height += dim.getHeight();
		}
		return new ADimension2D(width, height);
	}

	@Override
	public void asciiDraw(InfinitePlan plan) {
		int y = 0;
		for (ACanvas canvas : canvases) {
			canvas.asciiDraw(plan.move(0, y));
			y += canvas.asciiDimension().getHeight() + BETWEEN_MINDMAPS;
		}
	}

	private ALabelBox createLabel(Idea idea) {
		final Style style = idea.getStyle();
		final boolean rounded = style.value(PName.RoundCorner).asDouble() > 0;
		return ALabelBox.create(idea.getLabel(), idea.getShape() != IdeaShape.NONE, rounded,
				style.getHorizontalAlignment(), padding);
	}

	// The root box at (0, 0), then each side from the border of the root it leaves
	private void drawMindMap(ACanvas canvas, Idea regular, Idea reverse, boolean topToBottom) {
		final ALabelBox root = createLabel(regular);
		root.draw(canvas, 0, 0);
		final int width = root.getWidth();
		final int height = root.getHeight();
		final Frame right;
		final Frame left;
		if (topToBottom) {
			right = new Frame(width / 2, height - 1, 1, true);
			left = new Frame(width / 2, 0, -1, true);
		} else {
			right = new Frame(width - 1, root.getMiddle(), 1, false);
			left = new Frame(0, root.getMiddle(), -1, false);
		}
		drawSide(canvas, regular, right);
		if (reverse != null)
			drawSide(canvas, reverse, left);
	}

	private void drawSide(ACanvas canvas, Idea root, Frame frame) {
		if (root.hasChildren() == false)
			return;
		final Finger stub = new Finger(root, frame.topToBottom);
		stub.layout(frame.gap(), frame.topToBottom ? SIBLINGS_TB : siblingsLR);
		stub.draw(canvas, frame, 0, 0);
	}

	/**
	 * Where a side of the mindmap starts, and which way it goes. The layout is done
	 * along the branches (elongation) and across them (thickness): left to right,
	 * the elongation is the x and the thickness the y; top to bottom, the other way
	 * round.
	 */
	private static final class Frame {

		private final int x0;
		private final int y0;
		private final int direction;
		private final boolean topToBottom;

		Frame(int x0, int y0, int direction, boolean topToBottom) {
			this.x0 = x0;
			this.y0 = y0;
			this.direction = direction;
			this.topToBottom = topToBottom;
		}

		int gap() {
			return topToBottom ? GAP_TB : GAP_LR;
		}

		private int x(int e, int t) {
			return topToBottom ? x0 + t : x0 + direction * e;
		}

		private int y(int e, int t) {
			return topToBottom ? y0 + direction * e : y0 + t;
		}

		void line(ACanvas canvas, int e1, int t1, int e2, int t2) {
			final int xa = x(e1, t1);
			final int ya = y(e1, t1);
			final int xb = x(e2, t2);
			final int yb = y(e2, t2);
			if (ya == yb)
				canvas.hline(xa, xb, ya);
			else
				canvas.vline(xa, ya, yb);
		}

		// The box whose corners are (e, t) and (e + elongation - 1, t + thickness - 1)
		void box(ACanvas canvas, ALabelBox box, int e, int t, int elongation, int thickness) {
			final int xa = x(e, t);
			final int ya = y(e, t);
			final int xb = x(e + elongation - 1, t + thickness - 1);
			final int yb = y(e + elongation - 1, t + thickness - 1);
			box.draw(canvas, Math.min(xa, xb), Math.min(ya, yb));
		}

	}

	// The lowest across extent of the segments (along: from, to excluded) that
	// overlap [from, to); null when there is none
	private static Integer contact(List<int[]> frontier, int from, int to) {
		Integer result = null;
		for (int[] segment : frontier)
			if (segment[0] < to && from < segment[1] && (result == null || segment[2] > result))
				result = segment[2];
		return result;
	}

	/**
	 * An idea and its children (its nail, as {@code FingerImpl} says), in the
	 * coordinates of its side: the elongation from where the line arrives in its box,
	 * the thickness from that line.
	 */
	private final class Finger {

		// Null for the root of a side: the root box is drawn apart, and the lines
		// leave from its border, an elongation of 1
		private final ALabelBox box;
		private final int elongation;
		private final int thickness;
		// Across, where the line meets the box
		private final int middle;
		private final List<Finger> nail = new ArrayList<>();

		// Set by layout(): across, the line of each child and the extent of all the
		// children, from the line of this idea; along, the extent of the whole finger
		private int[] centers;
		private int nailMin;
		private int nailMax;
		private int fullElongation;

		// The root of a side
		Finger(Idea root, boolean topToBottom) {
			this.box = null;
			this.elongation = 1;
			this.thickness = 1;
			this.middle = 0;
			for (Idea child : root.getChildren())
				nail.add(new Finger(createLabel(child), child, topToBottom));
		}

		private Finger(ALabelBox box, Idea idea, boolean topToBottom) {
			this.box = box;
			this.elongation = topToBottom ? box.getHeight() : box.getWidth();
			this.thickness = topToBottom ? box.getWidth() : box.getHeight();
			this.middle = topToBottom ? box.getWidth() / 2 : box.getMiddle();
			for (Idea child : idea.getChildren())
				nail.add(new Finger(createLabel(child), child, topToBottom));
		}

		/**
		 * The children are placed one after the other, each one as close to the
		 * previous ones as possible: its box against their extent along the box, and
		 * the extent of its own children against their extent further along, as
		 * {@code Tetris} does with its {@code SymetricalTee}. Then the line of this
		 * idea goes in the middle of the lines of the first and of the last children.
		 */
		void layout(int gap, int siblings) {
			fullElongation = elongation;
			if (nail.isEmpty())
				return;
			centers = new int[nail.size()];
			final List<int[]> frontier = new ArrayList<>();
			int min = Integer.MAX_VALUE;
			int max = Integer.MIN_VALUE;
			for (int i = 0; i < nail.size(); i++) {
				final Finger child = nail.get(i);
				child.layout(gap, siblings);
				// The box of the child, then its children and the lines to them
				final int boxEnd = child.elongation;
				final int boxMin = -child.middle;
				final int boxMax = child.thickness - 1 - child.middle;
				final boolean hasNail = child.nail.isEmpty() == false;
				final int nailEnd = child.fullElongation;
				final int nailMin = hasNail ? Math.min(child.nailMin, 0) : 0;
				final int nailMax = hasNail ? Math.max(child.nailMax, 0) : 0;

				int center = 0;
				if (i > 0) {
					center = Integer.MIN_VALUE;
					final Integer contactBox = contact(frontier, 0, boxEnd);
					if (contactBox != null)
						center = Math.max(center, contactBox + 1 + siblings - boxMin);
					if (hasNail) {
						final Integer contactNail = contact(frontier, boxEnd, nailEnd);
						if (contactNail != null)
							center = Math.max(center, contactNail + 1 + siblings - nailMin);
					}
				}
				centers[i] = center;
				frontier.add(new int[] { 0, boxEnd, center + boxMax });
				min = Math.min(min, center + boxMin);
				max = Math.max(max, center + boxMax);
				if (hasNail) {
					frontier.add(new int[] { boxEnd, nailEnd, center + nailMax });
					min = Math.min(min, center + nailMin);
					max = Math.max(max, center + nailMax);
				}
				fullElongation = Math.max(fullElongation, elongation - 1 + gap + child.fullElongation);
			}
			final int shift = -Math.floorDiv(centers[0] + centers[centers.length - 1], 2);
			for (int i = 0; i < centers.length; i++)
				centers[i] += shift;
			this.nailMin = min + shift;
			this.nailMax = max + shift;
		}

		/**
		 * Draws the finger: along, its box starts at e; across, its line is at t.
		 */
		void draw(ACanvas canvas, Frame frame, int e, int t) {
			if (box != null)
				frame.box(canvas, box, e, t - middle, elongation, thickness);
			if (nail.isEmpty())
				return;
			final int out = e + elongation - 1;
			final int bus = out + frame.gap() / 2;
			final int in = out + frame.gap();
			frame.line(canvas, out, t, bus, t);
			int busMin = t;
			int busMax = t;
			for (int i = 0; i < nail.size(); i++) {
				final int center = t + centers[i];
				busMin = Math.min(busMin, center);
				busMax = Math.max(busMax, center);
				frame.line(canvas, bus, center, in, center);
				nail.get(i).draw(canvas, frame, in, center);
			}
			frame.line(canvas, bus, busMin, bus, busMax);
		}

	}

}
