package net.sourceforge.plantuml.svek;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Node-style edge labels in a component diagram with "linetype ortho": each
 * labelled link goes through a node that carries its label, so that the ortho
 * router of Graphviz keeps every segment horizontal or vertical (an ortho edge
 * cannot carry a plain label). Checked on the DOT text, without Graphviz. The
 * rounding of the bends is checked in {@code DotPathRoundCornersTest}.
 */
class EdgeLabelNodeOrthoTest {

	@Test
	void perLinkNodeLabels() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"skinparam linetype ortho", //
				"component Client", //
				"component Server", //
				"database DB", //
				"Client -[node]-> Server : request / auth", //
				"Server --> DB : query", //
				"Client -[node]-> DB : bulk\\nload", //
				"@enduml");

		assertTrue(dot.text().contains("\nsplines=ortho;"), "ortho expected:\n" + dot);
		assertEquals(2, dot.labelNodes().size(), "label nodes");
		assertThroughLabelNode(dot, "Client", "Server");
		assertThroughLabelNode(dot, "Client", "DB");
		assertPlainLabel(dot, "Server", "DB");
	}

	@Test
	void skinparamNodeLabelsAndNonode() throws Exception {
		final SvekDot dot = SvekDot.of("@startuml", //
				"skinparam linetype ortho", //
				"skinparam componentDiagramEdgeLabelStyle node", //
				"left to right direction", //
				"component Client", //
				"component Server", //
				"database DB", //
				"Client --> Server : request / auth", //
				"Server -[nonode]-> DB : query", //
				"Client --> DB : bulk load", //
				"@enduml");

		assertTrue(dot.text().contains("\nsplines=ortho;"), "ortho expected:\n" + dot);
		assertEquals(2, dot.labelNodes().size(), "label nodes");
		assertThroughLabelNode(dot, "Client", "Server");
		assertThroughLabelNode(dot, "Client", "DB");
		// The -[nonode]-> link keeps its plain label.
		assertPlainLabel(dot, "Server", "DB");
	}

	/** The link is split in two edges, one on each side of a label node. */
	private static void assertThroughLabelNode(SvekDot dot, String from, String to) {
		assertTrue(dot.edgeAttributes(from, to).isEmpty(), from + " -> " + to + " must not be direct:\n" + dot);
		int found = 0;
		for (String label : dot.labelNodes())
			if (dot.edgeAttributes(from, label).size() == 1 && dot.edgeAttributes(label, to).size() == 1)
				found++;
		assertEquals(1, found, from + " -> " + to + " must go through one label node:\n" + dot);
	}

	private static void assertPlainLabel(SvekDot dot, String from, String to) {
		final List<String> edges = dot.edgeAttributes(from, to);
		assertEquals(1, edges.size(), "one direct edge from " + from + " to " + to + ":\n" + dot);
		assertTrue(edges.get(0).contains("xlabel=<"), "the label stays on the edge: " + edges.get(0));
	}
}
