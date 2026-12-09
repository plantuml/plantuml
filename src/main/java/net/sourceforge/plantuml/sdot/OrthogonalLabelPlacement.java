/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2025, Arnaud Roques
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
 */
package net.sourceforge.plantuml.sdot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.geom.RectangleArea;
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.geom.XPoint2D;
import net.sourceforge.plantuml.klimt.shape.DotPath;

/**
 * Places edge labels in diagram coordinates. The caller registers the painted
 * connector widths and decorations before placing labels. Each placed label
 * reserves its bounds for subsequent labels.
 */
final class OrthogonalLabelPlacement {
	private static final double LABEL_GAP = 2;
	// Closest distance between a label and the axis of its own connector.
	private static final double LABEL_OFFSET = 4;
	// Rounding when a strip is rebuilt from its distance must not make it touch the obstacle it clears.
	private static final double EPSILON = 1e-9;
	private final List<RectangleArea> obstacles = new ArrayList<>();
	private final Map<DotPath, PathStroke> strokes = new IdentityHashMap<>();
	OrthogonalLabelPlacement(List<RectangleArea> nodes) {
		for (RectangleArea node : nodes)
			obstacles.add(OrthogonalPath.expand(node, LABEL_GAP));
	}

	void addPath(DotPath path, double strokeWidth) {
		final PathStroke stroke = new PathStroke(strokeWidth / 2);
		for (XCubicCurve2D curve : path.getBeziers())
			addSegment(curve, 0, LABEL_GAP + stroke.radius, stroke.bounds);
		strokes.put(path, stroke);
		obstacles.addAll(stroke.bounds);
	}

	void addDecoration(RectangleArea bounds) {
		reserve(bounds);
	}

	void addClusterBorder(RectangleArea area) {
		for (RectangleArea side : OrthogonalPath.sides(area))
			reserve(side);
	}

	private void addSegment(XCubicCurve2D curve, int depth, double clearance, List<RectangleArea> stroke) {
		// Subdivision gives curved fallback edges tighter bounds and leaves
		// more room for labels next to the stroke.
		if (depth < 3 && isAxisAligned(curve) == false) {
			final XCubicCurve2D left = XCubicCurve2D.none();
			final XCubicCurve2D right = XCubicCurve2D.none();
			curve.subdivide(left, right);
			addSegment(left, depth + 1, clearance, stroke);
			addSegment(right, depth + 1, clearance, stroke);
			return;
		}
		stroke.add(strokeBounds(curve, clearance));
	}

	private static boolean isAxisAligned(XCubicCurve2D curve) {
		return (curve.x1 == curve.x2 && curve.x1 == curve.ctrlx1 && curve.x1 == curve.ctrlx2)
				|| (curve.y1 == curve.y2 && curve.y1 == curve.ctrly1 && curve.y1 == curve.ctrly2);
	}

	private static RectangleArea strokeBounds(XCubicCurve2D curve, double padding) {
		final RectangleArea bounds = RectangleArea.build(curve.getP1(), curve.getP2())
				.merge(new XPoint2D(curve.ctrlx1, curve.ctrly1)).merge(new XPoint2D(curve.ctrlx2, curve.ctrly2));
		return OrthogonalPath.expand(bounds, padding);
	}

	private UTranslate reserve(RectangleArea area) {
		obstacles.add(OrthogonalPath.expand(area, LABEL_GAP));
		return area.getPosition();
	}

	/**
	 * Places the middle label of an orthogonal route as close to the route as
	 * the obstacles allow and, among equally close places, nearest the middle.
	 */
	UTranslate placeMidpoint(DotPath path, XDimension2D dimension) {
		final double length = length(path);
		final Stretch stretch = new Stretch(path, dimension, 0, length, length / 2, false, null);
		// No place is closer to the route than one right beside it, so the
		// search around the middle, which reaches past bends, is only needed
		// without one.
		final Place beside = stretch.besideRoute(new Place(null, stretch.clearance(), Double.POSITIVE_INFINITY));
		if (beside != null)
			return reserve(beside.area);
		return reserve(place(stretch, stretch.nearestFree(pointAt(path, length / 2), null)));
	}

	/**
	 * Places the label of one end of an orthogonal route beside the half of the
	 * route that leads to it, as near that end as the obstacles allow, with
	 * both row centers on the side of its own end.
	 */
	UTranslate placeEndpoint(DotPath path, boolean head, XDimension2D dimension, double rowOffset) {
		final double length = length(path);
		final XPoint2D endpoint = head ? path.getEndPoint() : path.getStartPoint();
		final XPoint2D other = head ? path.getStartPoint() : path.getEndPoint();
		final EndpointHalfPlane ownSide = halfPlane(endpoint, other, dimension, rowOffset);
		final Stretch stretch = new Stretch(path, dimension, head ? length / 2 : 0, head ? length : length / 2,
				head ? length : 0, true, ownSide);
		return reserve(place(stretch, stretch.nearestFree(endpoint, ownSide)));
	}

	// The best place beside the stretch, unless the free place near its anchor,
	// which may lie past a bend or the corner of a node, is better.
	private static RectangleArea place(Stretch stretch, RectangleArea near) {
		final Place beside = stretch.besideRoute(stretch.measure(near));
		return beside == null ? near : beside.area;
	}

	private static double length(DotPath path) {
		double length = 0;
		for (XCubicCurve2D segment : path.getBeziers())
			length += segment.getP1().distance(segment.getP2());
		return length;
	}

	private static XPoint2D pointAt(DotPath path, double distance) {
		double offset = 0;
		for (XCubicCurve2D segment : path.getBeziers()) {
			final double runLength = segment.getP1().distance(segment.getP2());
			if (distance <= offset + runLength && runLength > 0) {
				final double t = (distance - offset) / runLength;
				return new XPoint2D(segment.x1 + t * (segment.x2 - segment.x1), segment.y1 + t * (segment.y2 - segment.y1));
			}
			offset += runLength;
		}
		return path.getEndPoint();
	}

	/**
	 * The distances from a run at which a label beside it may become free: the
	 * nearest one, and just past each obstacle that blocks a closer one. Moving
	 * the label between two of them frees nothing. Obstacles that end alike give
	 * one distance, so that each strip is searched once.
	 */
	private SortedSet<Double> gaps(boolean horizontal, double axis, int side, double low, double high,
			double nearest) {
		final SortedSet<Double> gaps = new TreeSet<>();
		gaps.add(nearest);
		for (RectangleArea obstacle : obstacles) {
			final double minAlong = horizontal ? obstacle.getMinX() : obstacle.getMinY();
			final double maxAlong = horizontal ? obstacle.getMaxX() : obstacle.getMaxY();
			if (maxAlong <= low || minAlong >= high)
				continue;
			final double far = side > 0 ? (horizontal ? obstacle.getMaxY() : obstacle.getMaxX()) - axis
					: axis - (horizontal ? obstacle.getMinY() : obstacle.getMinX());
			if (far > nearest)
				gaps.add(far);
		}
		return gaps;
	}

	// Keeps the position assigned by the layout, and other labels off it.
	UTranslate keepLabel(UTranslate original, XDimension2D dimension) {
		return reserve(new RectangleArea(original.getDx(), original.getDy(), original.getDx() + dimension.getWidth(),
				original.getDy() + dimension.getHeight()));
	}

	UTranslate placeSplineLabel(DotPath path, UTranslate original, XDimension2D dimension) {
		final RectangleArea area = new RectangleArea(original.getDx(), original.getDy(),
				original.getDx() + dimension.getWidth(), original.getDy() + dimension.getHeight());
		final PathStroke stroke = strokes.get(path);
		// Refine the bounds of its own curve before moving a label away
		// from the position assigned by the layout.
		if (isClear(area, stroke.bounds) && path.getBeziers().stream()
				.noneMatch(curve -> intersectsStroke(area, curve, stroke.radius, 8)))
			return reserve(area);
		return placeNear(area.getPointCenter(), dimension, null);
	}

	private boolean isClear(RectangleArea area, List<RectangleArea> ignored) {
		for (RectangleArea obstacle : obstacles)
			if (intersects(area, obstacle) && ignored.contains(obstacle) == false)
				return false;
		return true;
	}

	private static boolean intersectsStroke(RectangleArea area, XCubicCurve2D curve, double radius, int subdivisions) {
		if (intersects(area, strokeBounds(curve, radius)) == false)
			return false;
		if (subdivisions == 0 || isAxisAligned(curve))
			return true;

		final XCubicCurve2D left = XCubicCurve2D.none();
		final XCubicCurve2D right = XCubicCurve2D.none();
		curve.subdivide(left, right);
		return intersectsStroke(area, left, radius, subdivisions - 1)
				|| intersectsStroke(area, right, radius, subdivisions - 1);
	}

	private static boolean intersects(RectangleArea a, RectangleArea b) {
		return a.getMinX() < b.getMaxX() && a.getMaxX() > b.getMinX()
				&& a.getMinY() < b.getMaxY() && a.getMaxY() > b.getMinY();
	}

	/**
	 * Places an endpoint label of a spline with both row centers on the
	 * attachment's side of the perpendicular bisector. The row offset measures
	 * how far the row nearer to the opposite endpoint sits vertically from the
	 * block center.
	 */
	UTranslate placeEndpoint(XPoint2D endpoint, XPoint2D otherEndpoint, XDimension2D dimension, double rowOffset) {
		return placeNear(endpoint, dimension, halfPlane(endpoint, otherEndpoint, dimension, rowOffset));
	}

	// The admissible centers of an endpoint label: the whole block on its own
	// side of the bisector when it fits there, or null if both ends meet.
	private static EndpointHalfPlane halfPlane(XPoint2D endpoint, XPoint2D otherEndpoint, XDimension2D dimension,
			double rowOffset) {
		if (endpoint.equals(otherEndpoint))
			return null;

		final double dx = otherEndpoint.x - endpoint.x;
		final double dy = otherEndpoint.y - endpoint.y;
		final double halfSpan = (dx * dx + dy * dy) / 2;
		final double extent = Math.abs(dx) * (dimension.getWidth() / 2 + LABEL_GAP)
				+ Math.abs(dy) * (dimension.getHeight() / 2 + LABEL_GAP);
		// Leave room to place the block just past its own node. Keep
		// the center of each stacked row on its side of the bisector.
		final double centerLimit = halfSpan - Math.abs(dy) * rowOffset - LABEL_GAP * Math.hypot(dx, dy);
		final double limit = Math.min(Math.max(halfSpan - extent, extent), centerLimit);
		return new EndpointHalfPlane(endpoint, dx, dy, limit);
	}

	private UTranslate placeNear(XPoint2D anchor, XDimension2D dimension, EndpointHalfPlane halfPlane) {
		return reserve(nearest(anchor, dimension, halfPlane));
	}

	// The free place nearest to the anchor, without reserving it.
	private RectangleArea nearest(XPoint2D anchor, XDimension2D dimension, EndpointHalfPlane halfPlane) {
		final double halfWidth = dimension.getWidth() / 2;
		final double halfHeight = dimension.getHeight() / 2;
		// The axes through the anchor reach free space even when all nearby positions are blocked.
		XPoint2D best = closestOnAxis(anchor, dimension, halfPlane, true, anchor.y, null);
		best = closestOnAxis(anchor, dimension, halfPlane, false, anchor.x, best);
		// A closer label can touch an obstacle's edge off both axes, for example
		// just below a node and beside the connector leaving its bottom port.
		for (RectangleArea obstacle : obstacles) {
			best = closestOnAxis(anchor, dimension, halfPlane, true, obstacle.getMinY() - halfHeight, best);
			best = closestOnAxis(anchor, dimension, halfPlane, true, obstacle.getMaxY() + halfHeight, best);
			best = closestOnAxis(anchor, dimension, halfPlane, false, obstacle.getMinX() - halfWidth, best);
			best = closestOnAxis(anchor, dimension, halfPlane, false, obstacle.getMaxX() + halfWidth, best);
		}
		return new RectangleArea(best.x - halfWidth, best.y - halfHeight, best.x + halfWidth, best.y + halfHeight);
	}

	private XPoint2D closestOnAxis(XPoint2D anchor, XDimension2D dimension, EndpointHalfPlane halfPlane,
			boolean horizontal, double across, XPoint2D best) {
		final double along = horizontal ? anchor.x : anchor.y;
		final double crossOffset = across - (horizontal ? anchor.y : anchor.x);
		final double bestDistance = best == null ? Double.POSITIVE_INFINITY : anchor.distanceSq(best);
		if (crossOffset * crossOffset >= bestDistance)
			return best;

		final double halfWidth = dimension.getWidth() / 2;
		final double halfHeight = dimension.getHeight() / 2;
		double from = Double.NEGATIVE_INFINITY;
		double to = Double.POSITIVE_INFINITY;
		if (halfPlane != null) {
			final double[] range = halfPlane.range(horizontal, across);
			from = range[0];
			to = range[1];
			if (from > to)
				return best;
		}
		final double halfAcross = horizontal ? halfHeight : halfWidth;
		final double halfAlong = horizontal ? halfWidth : halfHeight;
		final double position = findCenter(horizontal, across - halfAcross, across + halfAcross, halfAlong, from, to,
				along);
		final double alongOffset = position - along;
		if (alongOffset * alongOffset + crossOffset * crossOffset < bestDistance)
			return horizontal ? new XPoint2D(position, across) : new XPoint2D(across, position);
		return best;
	}

	private double findCenter(boolean horizontal, double low, double high, double halfWidth, double from, double to,
			double target) {
		final double preferred = Math.max(from, Math.min(to, target));
		final List<BlockedInterval> blockers = new ArrayList<>();
		boolean preferredBlocked = false;
		// Each obstacle overlapping this strip rules out an interval of label centers.
		for (RectangleArea obstacle : obstacles) {
			final double minAcross = horizontal ? obstacle.getMinY() : obstacle.getMinX();
			final double maxAcross = horizontal ? obstacle.getMaxY() : obstacle.getMaxX();
			final double start = (horizontal ? obstacle.getMinX() : obstacle.getMinY()) - halfWidth;
			final double end = (horizontal ? obstacle.getMaxX() : obstacle.getMaxY()) + halfWidth;
			if (minAcross < high - EPSILON && maxAcross > low + EPSILON && start < to && end > from) {
				blockers.add(new BlockedInterval(start, end));
				if (start < preferred && preferred < end)
					preferredBlocked = true;
			}
		}
		if (preferredBlocked == false)
			return preferred;

		// The nearest free center is at a boundary of the merged interval
		// containing the preferred center. Touching intervals leave a free point.
		blockers.sort(Comparator.comparingDouble(interval -> interval.start));
		double left = Double.NEGATIVE_INFINITY;
		double right = Double.NEGATIVE_INFINITY;
		for (BlockedInterval interval : blockers) {
			if (interval.start >= right) {
				if (preferred < right)
					break;
				left = interval.start;
			}
			right = Math.max(right, interval.end);
		}

		if (left < from)
			return right <= to ? right : Double.NaN;
		if (right > to)
			return left;
		return preferred - left <= right - preferred ? left : right;
	}

	private static final class BlockedInterval {
		private final double start;
		private final double end;

		BlockedInterval(double start, double end) {
			this.start = start;
			this.end = end;
		}
	}

	private static final class PathStroke {
		private final double radius;
		private final List<RectangleArea> bounds = new ArrayList<>();

		PathStroke(double radius) {
			this.radius = radius;
		}
	}

	// A place beside a route: how far it lies from the route, and how far along
	// the route from the point the label belongs to.
	private static final class Place {
		private final RectangleArea area;
		private final double gap;
		private final double along;

		Place(RectangleArea area, double gap, double along) {
			this.area = area;
			this.gap = gap;
			this.along = along;
		}
	}

	// The part of a route beside which a label goes, between two distances from its start.
	private final class Stretch {
		private final DotPath path;
		private final XDimension2D dimension;
		private final double low;
		private final double high;
		// The distance from the start of the route of the point the label belongs to.
		private final double preferred;
		private final boolean endLabel;
		// Where the center of an end label may go, null for a middle label or a
		// route that ends where it starts.
		private final EndpointHalfPlane halfPlane;

		Stretch(DotPath path, XDimension2D dimension, double low, double high, double preferred, boolean endLabel,
				EndpointHalfPlane halfPlane) {
			this.path = path;
			this.dimension = dimension;
			this.low = low;
			this.high = high;
			this.preferred = preferred;
			this.endLabel = endLabel;
			this.halfPlane = halfPlane;
		}

		/**
		 * Whether the first place is better than the second. A middle label belongs
		 * to the whole link and comes as close to it as it can. An end label
		 * belongs to one end and comes as close to that end as it can.
		 */
		boolean better(Place place, Place other) {
			if (other == null)
				return true;
			if (endLabel)
				return Math.hypot(place.gap, place.along) < Math.hypot(other.gap, other.along);
			return place.gap < other.gap || place.gap == other.gap && place.along < other.along;
		}

		// Where an area lies in relation to the route, by its nearest run.
		Place measure(RectangleArea area) {
			final XPoint2D center = area.getPointCenter();
			Place best = null;
			double offset = 0;
			for (XCubicCurve2D segment : path.getBeziers()) {
				final double runLength = segment.getP1().distance(segment.getP2());
				final double dx = Math.max(0, Math.max(Math.min(segment.x1, segment.x2) - area.getMaxX(),
						area.getMinX() - Math.max(segment.x1, segment.x2)));
				final double dy = Math.max(0, Math.max(Math.min(segment.y1, segment.y2) - area.getMaxY(),
						area.getMinY() - Math.max(segment.y1, segment.y2)));
				final double t = runLength == 0 ? 0
						: Math.max(0, Math.min(1, ((center.x - segment.x1) * (segment.x2 - segment.x1)
								+ (center.y - segment.y1) * (segment.y2 - segment.y1)) / (runLength * runLength)));
				final Place place = new Place(area, Math.hypot(dx, dy), Math.abs(offset + t * runLength - preferred));
				if (best == null || better(place, best))
					best = place;
				offset += runLength;
			}
			return best;
		}

		// How close to the route a label beside it may come. An end label only
		// keeps the gap to the painted stroke, as in the corner at its node.
		double clearance() {
			final double stroke = LABEL_GAP + strokes.get(path).radius;
			return endLabel ? stroke : Math.max(LABEL_OFFSET, stroke);
		}

		// The free place nearest to the anchor, as far from the route as a place beside it.
		RectangleArea nearestFree(XPoint2D anchor, EndpointHalfPlane admissible) {
			final int count = obstacles.size();
			for (XCubicCurve2D segment : path.getBeziers())
				obstacles.add(strokeBounds(segment, clearance()));
			try {
				return nearest(anchor, dimension, admissible);
			} finally {
				obstacles.subList(count, obstacles.size()).clear();
			}
		}

		/**
		 * The best place for the label beside the stretch, or null if none beats
		 * the bound. Each run of the route gets the label on both sides, at every
		 * distance where a place may become free.
		 */
		Place besideRoute(Place bound) {
			final List<XCubicCurve2D> segments = path.getBeziers();
			final double nearest = clearance();
			Place best = bound;
			double offset = 0;
			for (int i = 0; i < segments.size(); i++) {
				final XCubicCurve2D segment = segments.get(i);
				final boolean horizontal = segment.y1 == segment.y2;
				final double start = horizontal ? segment.x1 : segment.y1;
				final double end = horizontal ? segment.x2 : segment.y2;
				final double axis = horizontal ? segment.y1 : segment.x1;
				final double along = (horizontal ? dimension.getWidth() : dimension.getHeight()) / 2;
				final double across = (horizontal ? dimension.getHeight() : dimension.getWidth()) / 2;
				final double direction = Math.copySign(1, end - start);
				final double target = start + direction * (preferred - offset);
				final double runLength = Math.abs(end - start);

				// Keep labels from extending past the attachment points into an
				// endpoint, and within their part of the route.
				final double startInset = Math.max(i == 0 ? along + LABEL_GAP : 0, low - offset);
				final double endInset = Math.max(i == segments.size() - 1 ? along + LABEL_GAP : 0,
						offset + runLength - high);
				offset += runLength;
				if (runLength < startInset + endInset)
					continue;
				final double from = Math.min(start + direction * startInset, end - direction * endInset);
				final double to = Math.max(start + direction * startInset, end - direction * endInset);
				for (int side = -1; side <= 1; side += 2)
					for (double gap : gaps(horizontal, axis, side, from - along, to + along, nearest)) {
						// Farther places on this side are no better.
						if (best != null && better(new Place(null, gap, 0), best) == false)
							break;
						final double center = axis + side * (gap + across);
						double first = from;
						double last = to;
						if (halfPlane != null) {
							final double[] range = halfPlane.range(horizontal, center);
							first = Math.max(first, range[0]);
							last = Math.min(last, range[1]);
							if (first > last)
								continue;
						}
						final double position = findCenter(horizontal, center - across, center + across, along, first,
								last, target);
						if (Double.isNaN(position))
							continue;
						final Place place = new Place(horizontal
								? new RectangleArea(position - along, center - across, position + along, center + across)
								: new RectangleArea(center - across, position - along, center + across, position + along),
								gap, Math.abs(position - target));
						if (better(place, best))
							best = place;
					}
			}
			return best == bound ? null : best;
		}
	}

	// A point is admissible if its displacement from the attachment,
	// projected onto the endpoint-to-endpoint vector, is within the limit.
	private static final class EndpointHalfPlane {
		private final XPoint2D attachment;
		private final double dx;
		private final double dy;
		private final double limit;

		EndpointHalfPlane(XPoint2D attachment, double dx, double dy, double limit) {
			this.attachment = attachment;
			this.dx = dx;
			this.dy = dy;
			this.limit = limit;
		}

		/**
		 * The admissible centers on a horizontal or vertical line at the given
		 * position across it, as a range along the line. Empty if from > to.
		 */
		double[] range(boolean horizontal, double across) {
			final double along = horizontal ? attachment.x : attachment.y;
			final double crossOffset = across - (horizontal ? attachment.y : attachment.x);
			final double available = limit - crossOffset * (horizontal ? dy : dx);
			final double delta = horizontal ? dx : dy;
			if (delta > 0)
				return new double[] { Double.NEGATIVE_INFINITY, along + available / delta };
			if (delta < 0)
				return new double[] { along + available / delta, Double.POSITIVE_INFINITY };
			if (available < 0)
				return new double[] { Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };
			return new double[] { Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY };
		}
	}
}
