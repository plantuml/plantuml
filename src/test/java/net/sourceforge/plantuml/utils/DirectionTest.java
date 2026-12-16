package net.sourceforge.plantuml.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.klimt.geom.XPoint2D;

// https://github.com/plantuml/plantuml/issues/3131
class DirectionTest {

	@Test
	void exactVectorIsVertical() {
		assertEquals(Direction.DOWN, Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10, 120)));
		assertEquals(Direction.UP, Direction.fromVector(new XPoint2D(10, 120), new XPoint2D(10, 20)));
	}

	@Test
	void exactVectorIsHorizontal() {
		assertEquals(Direction.RIGHT, Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(60, 20)));
		assertEquals(Direction.LEFT, Direction.fromVector(new XPoint2D(60, 20), new XPoint2D(10, 20)));
	}

	@Test
	void samePointHasNoDirection() {
		assertNull(Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10, 20)));
	}

	@Test
	void realDiagonalVectorIsRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(30, 40)));
	}

	@Test
	void subPixelVerticalOffsetIsStillVertical() {
		// Layout can leave a sub-pixel offset between points meant to share a
		// column center; the worm machinery must not treat that as a diagonal.
		assertEquals(Direction.DOWN, Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10.0005, 120)));
		assertEquals(Direction.UP, Direction.fromVector(new XPoint2D(10.0005, 120), new XPoint2D(10, 20)));
	}

	@Test
	void subPixelHorizontalOffsetIsStillHorizontal() {
		assertEquals(Direction.RIGHT, Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(60, 20.0005)));
		assertEquals(Direction.LEFT, Direction.fromVector(new XPoint2D(60, 20.0005), new XPoint2D(10, 20)));
	}

	@Test
	void subPixelSegmentHasNoDirection() {
		assertNull(Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10.0005, 20.0005)));
	}

	@Test
	void toleranceMatchesSnakeSame() {
		// Just below the shared tolerance: accepted.
		final double below = Direction.EPSILON * 0.9;
		assertNull(Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10 + below, 20)));
		// Clearly beyond it: a real diagonal, still rejected.
		final double beyond = Direction.EPSILON * 10;
		assertThrows(IllegalArgumentException.class,
				() -> Direction.fromVector(new XPoint2D(10, 20), new XPoint2D(10 + beyond, 20 + beyond)));
	}

}
