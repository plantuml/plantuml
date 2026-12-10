package net.sourceforge.plantuml.klimt.shape;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D;
import net.sourceforge.plantuml.klimt.geom.XPoint2D;

/**
 * "!pragma edgeCornerRadius" on an orthogonal link: every bend becomes a small
 * arc, no bigger than the radius, and everything between the arcs stays
 * horizontal or vertical.
 */
class DotPathRoundCornersTest {

	private static final double RADIUS = 5;
	private static final double EPSILON = 0.5;

	@Test
	void everyBendBecomesASmallArc() {
		// Down, right, down: two bends, as an ortho link through a label node.
		final DotPath path = polyline(new XPoint2D(10, 10), new XPoint2D(10, 50), new XPoint2D(80, 50),
				new XPoint2D(80, 120));

		path.muteToRoundOrthogonalPaths(RADIUS);

		int arcs = 0;
		int straights = 0;
		for (XCubicCurve2D c : path.getBeziers()) {
			final double width = spread(c.x1, c.ctrlx1, c.ctrlx2, c.x2);
			final double height = spread(c.y1, c.ctrly1, c.ctrly2, c.y2);
			if (width <= EPSILON || height <= EPSILON) {
				straights++;
			} else {
				arcs++;
				assertTrue(width <= RADIUS + EPSILON && height <= RADIUS + EPSILON,
						"corner arc " + width + " x " + height + " is bigger than the radius " + RADIUS);
			}
		}
		assertEquals(2, arcs, "one arc per bend");
		assertEquals(3, straights, "the three runs stay straight");
		assertEquals(new XPoint2D(10, 10), path.getStartPoint());
		assertEquals(new XPoint2D(80, 120), path.getEndPoint());
	}

	@Test
	void aSlantedPathIsLeftAlone() {
		final DotPath path = polyline(new XPoint2D(10, 10), new XPoint2D(40, 50), new XPoint2D(40, 90));
		final String before = path.toString();

		path.muteToRoundOrthogonalPaths(RADIUS);

		assertEquals(before, path.toString());
	}

	@Test
	void aStraightPathIsLeftAlone() {
		final DotPath path = polyline(new XPoint2D(10, 10), new XPoint2D(10, 50), new XPoint2D(10, 90));

		path.muteToRoundOrthogonalPaths(RADIUS);

		assertEquals(2, path.getBeziers().size());
	}

	/** Each segment as a cubic whose control points sit on it, as Graphviz writes ortho links. */
	private static DotPath polyline(XPoint2D... points) {
		final List<XCubicCurve2D> beziers = new ArrayList<>();
		for (int i = 0; i + 1 < points.length; i++) {
			final XPoint2D a = points[i];
			final XPoint2D b = points[i + 1];
			beziers.add(new XCubicCurve2D(a.getX(), a.getY(), a.getX(), a.getY(), b.getX(), b.getY(), b.getX(),
					b.getY()));
		}
		return DotPath.fromBeziers(beziers);
	}

	private static double spread(double... values) {
		final double[] sorted = values.clone();
		Arrays.sort(sorted);
		return sorted[sorted.length - 1] - sorted[0];
	}
}
