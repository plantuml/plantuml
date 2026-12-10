package net.sourceforge.plantuml.svek;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The DOT text written for the ports of a component, checked without running
 * Graphviz.
 */
class PortDotTest {

	/**
	 * Issue #1236: in left-to-right mode the lines between two components must come
	 * out horizontal.
	 * <p>
	 * A port with a short label used to be a plain {@code shape=rect} node, and a
	 * port with a long label a {@code shape=plaintext} label table. The two have
	 * different heights inside Graphviz (12px against about 36px), so the step
	 * between the ports of one container differed from the step of the other and
	 * the connecting lines came out slanted. Every port is now a label table.
	 */
	@Test
	void everyPortIsALabelTable() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"left to right direction", //
				"component A {", //
				"  portout \"name\"", //
				"  portout \"longerName\"", //
				"  portout \"longestFooBarName\"", //
				"}", //
				"component B {", //
				"  portin \"destName\"", //
				"  portin \"longerDestName\"", //
				"  portin \"longestFooBarDestName\"", //
				"}", //
				"name --> destName", //
				"longerName --> longerDestName", //
				"longestFooBarName --> longestFooBarDestName", //
				"@enduml");

		for (String port : new String[] { "name", "longerName", "longestFooBarName", "destName", "longerDestName",
				"longestFooBarDestName" }) {
			final String attributes = dot.nodeAttributes(port);
			assertTrue(attributes.startsWith("shape=plaintext,label=<<TABLE "),
					"port " + port + " must be a label table: " + attributes);
			assertTrue(attributes.contains("PORT=\"P\""), "port " + port + " has no P port: " + attributes);
		}
	}

	private static final String[] PORTOUT_LINKED_INSIDE = { "@startuml", //
			"[i]", //
			"component C {", //
			"  portin p1", //
			"  portout po1", //
			"  portout po2", //
			"  component c1", //
			"  component c2", //
			"}", //
			"[o]", //
			"i --> p1", //
			"p1 --> c1", //
			"c1 --> c2", //
			"po1 --> c2", //
			"c2 --> po2", //
			"po2 --> o", //
			"@enduml" };

	/**
	 * Issue #2457: a portout must sit on the bottom edge of its container, also when
	 * it is linked to a node inside that container ({@code po1 --> c2}).
	 * <p>
	 * {rank=sink} is applied by Graphviz after the ranking and can then leave the
	 * ports in the middle of the container. {@link PortoutRanking} writes
	 * {rank=same} for the ports instead, with an invisible edge from every node of
	 * the content to every portout.
	 */
	@Test
	void portoutsAreRankedBelowTheContent() throws Exception {
		final SvekDot dot = SvekDot.of(PORTOUT_LINKED_INSIDE);
		final String po1 = dot.uid("po1");
		final String po2 = dot.uid("po2");

		assertTrue(dot.text().contains("{rank=same;" + po1 + ";" + po2 + ";}"),
				"the portouts must share one rank:\n" + dot);
		assertFalse(dot.text().contains("rank=sink"), "no rank=sink once the portouts are ranked:\n" + dot);

		for (String inside : new String[] { "c1", "c2" })
			for (String port : new String[] { "po1", "po2" })
				assertTrue(dot.edgeAttributes(inside, port).contains("style=invis"),
						inside + " must push " + port + " below it:\n" + dot);
	}

	/** A cluster that only holds ports keeps its historical {rank=sink}. */
	@Test
	void portsWithoutContentKeepRankSink() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"component C {", //
				"  portout po1", //
				"  portout po2", //
				"}", //
				"[o]", //
				"po1 --> o", //
				"po2 --> o", //
				"@enduml");
		assertTrue(dot.text().contains("{rank=sink;" + dot.uid("po1") + ";" + dot.uid("po2") + ";}"),
				"rank=sink expected:\n" + dot);
	}
}
