package net.sourceforge.plantuml.svek;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Issue #1825: a horizontal link (one dash) must keep its tail on the left of its
 * head when the two ends live in different clusters of a container.
 * <p>
 * Graphviz keeps the order of a flat edge only between nodes of the same
 * cluster. {@link HorizontalLinkOrder} therefore wraps the plain end of such a
 * link in an anonymous cluster and declares the items of the container tail
 * first, since sibling clusters keep their declaration order. These tests check
 * that DOT text, without running Graphviz.
 */
class HorizontalLinkOrderTest {

	@Test
	void rightArrowInsideRectangle() throws Exception {
		assertOrdered("A", "U", SvekDot.of("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -right-> U", //
				"}", //
				"@enduml"));
	}

	@Test
	void oneDashArrowInsideRectangle() throws Exception {
		assertOrdered("A", "U", SvekDot.of("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -> U", //
				"}", //
				"@enduml"));
	}

	@Test
	void leftArrowInsideFrame() throws Exception {
		assertOrdered("A", "U", SvekDot.of("@startuml", //
				"frame R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  U -left-> A", //
				"}", //
				"@enduml"));
	}

	@Test
	void tailInsideTheSubCluster() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  U -right-> A", //
				"}", //
				"@enduml");
		// A is declared first in the source: the package has to move before it.
		assertDeclaredBefore(dot, "U", "A");
		assertTrue(dot.isWrapped("A"), "A must be wrapped in its own cluster:\n" + dot);
	}

	@Test
	void twoTailsTowardsOneHead() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  actor B", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -> U", //
				"  B -> U", //
				"}", //
				"@enduml");
		assertOrdered("A", "U", dot);
		assertOrdered("B", "U", dot);
	}

	@Test
	void headDeclaredFirstInNestedPackages() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"rectangle R {", //
				"  package P {", //
				"    package Q {", //
				"      usecase U", //
				"    }", //
				"  }", //
				"  package S {", //
				"    actor A", //
				"  }", //
				"  A -right-> U", //
				"}", //
				"@enduml");
		// Two sibling clusters: S has to be declared before P, nothing is wrapped.
		assertDeclaredBefore(dot, "A", "U");
	}

	@Test
	void classDiagram() throws Exception {
		assertOrdered("A", "U", SvekDot.of("@startuml", //
				"package R {", //
				"  class A", //
				"  package P {", //
				"    class U", //
				"  }", //
				"  A -> U", //
				"}", //
				"@enduml"));
	}

	@Test
	void verticalLinkIsKept() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  usecase X", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -right-> U", //
				"  A --> X", //
				"}", //
				"@enduml");
		assertOrdered("A", "U", dot);
		// X is not joined by a horizontal link: it stays out of the wrapping, and
		// its link keeps the rank difference that puts it below A.
		assertFalse(dot.isWrapped("X"), "X must not be wrapped:\n" + dot);
		assertMinlen(dot, "A", "X", 1);
		assertMinlen(dot, "A", "U", 0);
	}

	@Test
	void withoutContainerNothingIsWrapped() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"actor A", //
				"package P {", //
				"  usecase U", //
				"}", //
				"A -right-> U", //
				"@enduml");
		// At the root, the edges come before any node and decide the order alone.
		assertFalse(dot.isWrapped("A"), "nothing is wrapped at the root:\n" + dot);
		assertMinlen(dot, "A", "U", 0);
	}

	@Test
	void leftToRightIsLeftAlone() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"left to right direction", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -right-> U", //
				"}", //
				"@enduml");
		assertFalse(dot.isWrapped("A"), "left to right mode is left as it is:\n" + dot);
	}

	/**
	 * {@code left} is a plain node of R, {@code right} a node of the package P of
	 * R: the plain node is wrapped and declared first, so that Graphviz keeps it
	 * on the left.
	 */
	private static void assertOrdered(String left, String right, SvekDot dot) {
		assertDeclaredBefore(dot, left, right);
		assertTrue(dot.isWrapped(left), left + " must be wrapped in its own cluster:\n" + dot);
	}

	private static void assertDeclaredBefore(SvekDot dot, String first, String second) {
		assertTrue(dot.nodePosition(first) < dot.nodePosition(second),
				first + " must be declared before " + second + ":\n" + dot);
	}

	private static void assertMinlen(SvekDot dot, String from, String to, int minlen) {
		final List<String> edges = dot.edgeAttributes(from, to);
		assertTrue(edges.size() == 1, "one edge expected from " + from + " to " + to + ":\n" + dot);
		assertTrue(edges.get(0).contains("minlen=" + minlen + ","),
				"edge " + from + " -> " + to + " must have minlen=" + minlen + ": " + edges.get(0));
	}
}
