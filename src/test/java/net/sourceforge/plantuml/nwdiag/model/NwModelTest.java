package net.sourceforge.plantuml.nwdiag.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.nwdiag.NwDiagram;
import net.sourceforge.plantuml.warning.Warning;

/**
 * The model records facts: the order of the statements only gives the order of the
 * slots and of the nodes, never the meaning of a statement (NWDIAG.md, 4.1).
 */
class NwModelTest {

	private static NwDiagram parse(String... lines) {
		final StringBuilder sb = new StringBuilder("@startnwdiag\n");
		for (String line : lines)
			sb.append(line).append('\n');
		sb.append("@endnwdiag\n");
		final Diagram diagram = new SourceStringReader(sb.toString()).getBlocks().get(0).getDiagram();
		return assertInstanceOf(NwDiagram.class, diagram);
	}

	private static String names(List<NwNode> nodes) {
		final List<String> result = new ArrayList<>();
		for (NwNode node : nodes)
			result.add(node.getName());
		return String.join(" ", result);
	}

	@Test
	void slots_are_networks_and_peer_links_in_declaration_order() {
		// T13.02
		final NwModel model = parse("network LAN1 {", "a [address = \"a1\"];", "}", //
				"network LAN2 {", "a [address = \"a2\"];", "switch [address = \"s2\"];", "}", //
				"switch -- equip;", "equip [address = \"e3\"];", "equip -- printer;", "printer [address = \"USB\"];")
				.getModel();
		assertEquals(4, model.getSlots().size());
		assertEquals("LAN1", ((NwNetwork) model.getSlots().get(0)).getName());
		assertEquals("a switch", names(model.getSlots().get(1).getMembers()));
		final NwPeerLink link = assertInstanceOf(NwPeerLink.class, model.getSlots().get(2));
		assertEquals("switch", link.getUpper().getName());
		assertEquals("equip", link.getLower().getName());
		assertEquals(false, link.isVisible());
		assertEquals("a switch equip printer", names(new ArrayList<>(model.getNodes())));

		final NwNode a = model.getNode("a");
		assertEquals("a1", ((NwNetwork) model.getSlots().get(0)).getAddressOf(a));
		assertEquals("a2", ((NwNetwork) model.getSlots().get(1)).getAddressOf(a));
		// declared outside any network: an address of the node itself
		assertEquals("e3", model.getNode("equip").getAddress());
		assertNull(a.getAddress());
		assertEquals(2, model.getSlotsOf(model.getNode("equip")).size());
	}

	@Test
	void attributes_given_anywhere_are_merged() {
		// #1398: the shape after the network; #1222: the shape in a group
		final NwModel model = parse("network dmz {", "web01;", "cloud;", "}", "cloud [shape = cloud];", //
				"group {", "web01 [shape = database, description = \"Web\"];", "}").getModel();
		assertEquals("cloud", model.getNode("cloud").getShape());
		assertEquals("database", model.getNode("web01").getShape());
		assertEquals("Web", model.getNode("web01").getLabel());
		assertEquals("cloud", model.getNode("cloud").getLabel());
		assertSame(model.getGroups().get(0), model.getGroupOf(model.getNode("web01")));
		assertNull(model.getGroupOf(model.getNode("cloud")));
	}

	@Test
	void an_attachment_keeps_its_address_when_named_again() {
		final NwModel model = parse("network dmz {", "address = \"210.x.x.x/24\"", "width = full",
				"color = \"#ffaaaa\"", "web01 [address = \"210.x.x.1\"];", "web01;", "}").getModel();
		final NwNetwork dmz = model.getNetworks().get(0);
		assertEquals("210.x.x.1", dmz.getAddressOf(model.getNode("web01")));
		assertEquals("210.x.x.x/24", dmz.getAddress());
		assertEquals("#ffaaaa", dmz.getColor());
		assertTrue(dmz.isFullWidth());
		assertEquals(1, dmz.getAttachments().size());
	}

	@Test
	void a_group_inside_a_network_gets_its_own_attributes() {
		// T03.01
		final NwModel model = parse("network front {", "web01;", "group web {", "color = \"#ffaaaa\"",
				"description = \"Web\"", "web01;", "web02;", "}", "}").getModel();
		final NwGroup group = model.getGroups().get(0);
		assertEquals("web", group.getName());
		assertEquals("Web", group.getDescription());
		assertEquals("#ffaaaa", group.getColor());
		assertEquals("web01 web02", names(group.getMembers()));
		assertEquals("web01 web02", names(model.getNetworks().get(0).getMembers()));
		assertNull(model.getNetworks().get(0).getColor());
	}

	@Test
	void unknown_attributes_are_reported_with_their_line() {
		// #1223
		final NwDiagram diagram = parse("network dmz {", "web01 [adress = \"x\", shape = cloud];", "}", //
				"group {", "width = full", "web01", "}");
		final List<String> lines = new ArrayList<>();
		for (Warning warning : diagram.getWarnings())
			lines.addAll(warning.getMessage());
		assertEquals("[Line 3: unknown attribute \"adress\" for a node., " //
				+ "Known attributes for a node: address, color, description, shape., " //
				+ "Line 6: unknown attribute \"width\" for a group., " //
				+ "Known attributes for a group: color, description.]", lines.toString());
		// the known ones are kept
		assertEquals("cloud", diagram.getModel().getNode("web01").getShape());
	}

}
