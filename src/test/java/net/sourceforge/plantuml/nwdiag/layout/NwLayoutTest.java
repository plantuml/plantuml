package net.sourceforge.plantuml.nwdiag.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.nwdiag.NwDiagram;
import net.sourceforge.plantuml.nwdiag.model.NwModel;
import net.sourceforge.plantuml.nwdiag.model.NwNode;

/**
 * The abstract layout of NWDIAG.md, 4.2: levels and columns, no unit.
 * <p>
 * The expected layouts of the Vega examples T01 to T16 are written with
 * {@link NwLayout#dump()}: one line per level, a bus with the columns it spans
 * ({@code ==} a network, {@code --} the hidden bus of a peer link, {@code x} the
 * nodes whose line crosses it), or the nodes of the level in their columns
 * ({@code .} for an empty column). They have the column count of today's SVG
 * references and no crossing, but in T12.15 and T12.16: {@code e2} goes from
 * {@code n1} down to {@code n3}, and {@code n2} between them is {@code width = full},
 * so no column avoids it.
 */
class NwLayoutTest {

	private static final File VEGA = new File("src/test/resources/vega/nwdiag");

	private static final Map<String, String> EXPECTED = new LinkedHashMap<>();

	private static void expect(String test, String... levels) {
		final StringBuilder sb = new StringBuilder();
		for (String level : levels)
			sb.append(level).append('\n');
		EXPECTED.put(test, sb.toString());
	}

	static {
		expect("T01.01-simple-network-wrapped", //
				"== dmz 0..0");
		expect("T01.02-simple-network-unwrapped", //
				"== dmz 0..0");
		expect("T01.03-simple-elements", //
				"== dmz 0..1", //
				"web01 web02");
		expect("T01.04-simple-two-networks", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..1", //
				"db01 db02");
		expect("T02.01-addresses-multiple", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..1", //
				"db01 db02");
		expect("T03.01-group-inside-network", //
				"== Sample_front 0..1", //
				"web01 web02", //
				"== Sample_back 0..1", //
				"db01 db02");
		expect("T03.02-group-outside-network", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..2", //
				"db01 . db02");
		expect("T03.03-group-two-groups", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..1", //
				"db01 db02");
		expect("T03.04-group-three-groups", //
				"== dmz 0..2", //
				"web01 web02 web03", //
				"== internal 0..2", //
				"db01 db02 db03");
		expect("T04.01-extended-network", //
				"== Sample_front 0..1", //
				"web01 web02", //
				"== Sample_back 0..1", //
				"db01 db02");
		expect("T04.02-extended-group", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..1", //
				"db01");
		expect("T05.01-sprites-stdlib", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..1", //
				"db01 db02");
		expect("T06.01-openiconic", //
				"== dmz 0..2", //
				"user web01 web02", //
				"== internal 0..2", //
				"db02 ptr db01");
		expect("T07.01-same-node-three-networks", //
				"== dmz 0..1", //
				"web01 web02", //
				"== internal 0..2", //
				". . db01", //
				"== internal2 0..2");
		expect("T08.01-peer-network", //
				"inet", //
				"-- inet -- router 0..0", //
				"router", //
				"== #1 0..1", //
				"web01 web02");
		expect("T09.01-peer-group-none", //
				"internet", //
				"-- internet -- router 0..0", //
				"router", //
				"== proxy 0..0", //
				"app", //
				"== default 0..0", //
				"db");
		expect("T09.02-peer-group-first", //
				"internet", //
				"-- internet -- router 0..0", //
				"router", //
				"== proxy 0..0", //
				"app", //
				"== default 0..0", //
				"db");
		expect("T09.03-peer-group-second", //
				"internet", //
				"-- internet -- router 0..0", //
				"router", //
				"== proxy 0..0", //
				"app", //
				"== default 0..0", //
				"db");
		expect("T09.04-peer-group-third", //
				"internet", //
				"-- internet -- router 0..0", //
				"router", //
				"== proxy 0..0", //
				"app", //
				"== default 0..0", //
				"db");
		expect("T10.01-title-caption-header-footer-legend", //
				"== inet 0..0", //
				"web01");
		expect("T11.01-shadow-default", //
				"== nw 0..1", //
				"server internet");
		expect("T11.02-shadow-none", //
				"== nw 0..1", //
				"server internet");
		expect("T12.01-width-two-none", //
				"== NETWORK_BASE 0..2", //
				"dev_A dev_B dev_C", //
				"== IntNET1 0..1", //
				"dev_M");
		expect("T12.02-width-two-full-all", //
				"== NETWORK_BASE 0..2", //
				"dev_A dev_B dev_C", //
				"== IntNET1 0..2", //
				"dev_M");
		expect("T12.03-width-two-full-first", //
				"== NETWORK_BASE 0..2", //
				"dev_A dev_B dev_C", //
				"== IntNET1 0..1", //
				"dev_M");
		expect("T12.04-width-two-full-second", //
				"== NETWORK_BASE 0..2", //
				"dev_A dev_B dev_C", //
				"== IntNET1 0..2", //
				"dev_M");
		expect("T12.05-width-three-none", //
				"== Network1 0..0", //
				"a1", //
				"== Network2 0..1", //
				"b1 b2", //
				"== Network3 0..3", //
				"c1 c2 c3 c4");
		expect("T12.06-width-three-full-all", //
				"== Network1 0..3", //
				"a1", //
				"== Network2 0..3", //
				"b1 b2", //
				"== Network3 0..3", //
				"c1 c2 c3 c4");
		expect("T12.07-width-three-full-first", //
				"== Network1 0..3", //
				"a1", //
				"== Network2 0..1", //
				"b1 b2", //
				"== Network3 0..3", //
				"c1 c2 c3 c4");
		expect("T12.08-width-three-full-middle", //
				"== Network1 0..0", //
				"a1", //
				"== Network2 0..3", //
				"b1 b2", //
				"== Network3 0..3", //
				"c1 c2 c3 c4");
		expect("T12.09-width-base-none", //
				"== NETWORK_BASE 0..1", //
				"dev_A dev_B", //
				"== IntNET1 0..1", //
				"dev_M", //
				"== IntNET2 0..1");
		expect("T12.10-width-base-full-first", //
				"== NETWORK_BASE 0..1", //
				"dev_A dev_B", //
				"== IntNET1 0..1", //
				"dev_M", //
				"== IntNET2 0..1");
		expect("T12.11-width-base-full-two", //
				"== NETWORK_BASE 0..1", //
				"dev_A dev_B", //
				"== IntNET1 0..1", //
				"dev_M", //
				"== IntNET2 0..1");
		expect("T12.12-width-base-full-all", //
				"== NETWORK_BASE 0..1", //
				"dev_A dev_B", //
				"== IntNET1 0..1", //
				"dev_M", //
				"== IntNET2 0..1");
		expect("T12.13-width-e1-none", //
				"== n1 0..2", //
				"e2 e3 e1", //
				"== n2 1..2", //
				". e4 e5", //
				"== n3 0..0", //
				"e6");
		expect("T12.14-width-e1-full-first", //
				"== n1 0..2", //
				"e2 e3 e1", //
				"== n2 1..2", //
				". e4 e5", //
				"== n3 0..0", //
				"e6");
		expect("T12.15-width-e1-full-two", //
				"== n1 0..2", //
				"e1 e2 e3", //
				"== n2 0..2 x e2", //
				"e4 . e5", //
				"== n3 0..1", //
				"e6");
		expect("T12.16-width-e1-full-all", //
				"== n1 0..2", //
				"e1 e2 e3", //
				"== n2 0..2 x e2", //
				"e4 . e5", //
				"== n3 0..2", //
				"e6");
		expect("T13.01-internal-network-plain", //
				"== LAN1 0..0", //
				"a", //
				"== LAN2 0..0", //
				"switch", //
				"-- switch -- equip 0..0", //
				"equip", //
				"-- equip -- printer 0..0", //
				"printer");
		expect("T13.02-internal-network-addresses", //
				"== LAN1 0..0", //
				"a", //
				"== LAN2 0..0", //
				"switch", //
				"-- switch -- equip 0..0", //
				"equip", //
				"-- equip -- printer 0..0", //
				"printer");
		expect("T14.01-style-default", //
				"== DMZ 0..1", //
				"web01 web02", //
				"== Internal 0..1", //
				"db01");
		expect("T14.02-style-global", //
				"== DMZ 0..1", //
				"web01 web02", //
				"== Internal 0..1", //
				"db01");
		expect("T14.03-style-global-colors", //
				"== DMZ 0..1", //
				"web01 web02", //
				"== Internal 0..1", //
				"db01");
		expect("T15.01-shapes-actor-to-component", //
				"== Network 0..7", //
				"Actor Agent Artifact Boundary Card Cloud Collections Component");
		expect("T15.02-shapes-control-to-interface", //
				"== Network 0..7", //
				"Control Database Entity File Folder Frame Hexagon Interface");
		expect("T15.03-shapes-label-to-usecase", //
				"== Network 0..8", //
				"Label Node Package Person Queue Stack Rectangle Storage Usecase");
		expect("T15.04-shapes-folder-alone", //
				"== Network 0..0", //
				"Folder");
		expect("T15.05-shapes-hexagon-alone", //
				"== Network 0..0", //
				"Hexagon");
		expect("T15.06-shapes-folder-hexagon", //
				"== Network 0..1", //
				"Folder Hexagon");
		expect("T15.07-shapes-folder-hexagon-long-label", //
				"== Network 0..1", //
				"Folder Hexagon");
		expect("T16.01-issue195-node-on-three-networks", //
				"== dg 0..0", //
				"router", //
				"== telekom 1..1", //
				". draytek", //
				"== external 0..1", //
				"firewall");
		expect("T16.02-issue408-group-before-networks", //
				"internet", //
				"-- internet -- ingress 0..0", //
				"ingress", //
				"== proxy 0..0", //
				"app", //
				"== default 0..0", //
				"db");
		expect("T16.03-issue532-groups-without-overlap", //
				"fed_a", //
				"-- fed_a -- dataSource 0..0", //
				"dataSource", //
				"== scope_A 0..0", //
				"FSA", //
				"== middle 0..0", //
				"FSB", //
				"== scope_B 0..0", //
				"userB", //
				"-- userB -- searchB 0..0", //
				"searchB");
		expect("T16.04-issue800-hide-footbox", //
				"== dmz 0..1", //
				"web01 web02");
		expect("T16.05-issue827-hostname-hyphen-dot", //
				"== internal-lan.example 0..1", //
				"web-01.example.com db-01.example.com");
		expect("T16.06-issue1222-shape-in-group", //
				"== internal 0..3", //
				"web01 web02 db01 db02");
		expect("T16.07-issue1224-node-color", //
				"== nw 0..2", //
				"a b c");
		expect("T16.08-issue1226-group-border-style", //
				"== DMZ 0..1", //
				"web01 web02", //
				"== Internal 0..1", //
				"db01");
		expect("T16.09-issue1301-group-wrong-network", //
				"== net1 0..0", //
				"thing_1", //
				"== net2 0..0", //
				"thing_2");
		expect("T16.10-issue1754-material-sprite", //
				"node");
	}

	private static NwModel parse(String source) {
		final Diagram diagram = new SourceStringReader(source).getBlocks().get(0).getDiagram();
		return assertInstanceOf(NwDiagram.class, diagram).getModel();
	}

	private static String readVega(String test) throws IOException {
		final String text = new String(Files.readAllBytes(new File(VEGA, test + ".puml").toPath()),
				StandardCharsets.UTF_8);
		if (text.startsWith("---"))
			return text.substring(text.indexOf("\n---\n") + 5);
		return text;
	}

	private static String lines(String... levels) {
		return String.join("\n", levels) + "\n";
	}

	@TestFactory
	List<DynamicTest> vega_examples() {
		final List<DynamicTest> result = new ArrayList<>();
		for (final Map.Entry<String, String> ent : EXPECTED.entrySet())
			result.add(DynamicTest.dynamicTest(ent.getKey(), () -> {
				final NwLayout layout = NwLayout.create(parse(readVega(ent.getKey())));
				assertEquals(ent.getValue(), layout.dump());
			}));
		return result;
	}

	@Test
	void every_vega_example_has_its_expected_layout() {
		final List<String> missing = new ArrayList<>();
		final String[] files = VEGA.list();
		Arrays.sort(files);
		for (String file : files)
			if (file.matches("T(0\\d|1[0-6])\\..*\\.puml") && EXPECTED.containsKey(file.replace(".puml", "")) == false)
				missing.add(file);
		assertEquals("[]", missing.toString());
	}

	// The diagram of #2038
	private static final String ISSUE_2038 = "@startnwdiag\n" //
			+ "e1\n" //
			+ "network n1 {\n e1\n e2\n e3\n}\n" //
			+ "network n2 {\n e3\n e4\n e5\n}\n" //
			+ "network n3 {\n e2\n e6\n e7\n e8\n}\n" //
			+ "@endnwdiag\n";

	@Test
	void issue2038_a_node_named_before_any_network_hangs_from_its_first_network() {
		final NwModel model = parse(ISSUE_2038);
		final NwLayout layout = NwLayout.create(model);
		final NwNode e1 = model.getNode("e1");
		assertSame(model.getSlots().get(0), layout.getHangingSlot(e1));
		assertEquals(layout.getLevel(model.getNode("e2")), layout.getLevel(e1));
	}

	@Test
	void issue2038_first_fit_has_a_crossing() {
		final NwModel model = parse(ISSUE_2038);
		final NwLevels levels = new NwLevels(model);
		final Map<NwNode, Integer> columns = NwColumns.firstFit(levels);
		final List<String> order = new ArrayList<>();
		for (String name : Arrays.asList("e1", "e2", "e3", "e4", "e5", "e6", "e7", "e8"))
			order.add(name + "@" + columns.get(model.getNode(name)));
		// e2 goes down from n1 to n3, through n2 that spans columns 0 to 2
		assertEquals("[e1@0, e2@1, e3@2, e4@0, e5@2, e6@0, e7@1, e8@2]", order.toString());
	}

	@Test
	void issue2038_the_crossing_pass_removes_it() {
		final NwLayout layout = NwLayout.create(parse(ISSUE_2038));
		assertEquals(lines( //
				"== n1 0..2", //
				"e2 e3 e1", //
				"== n2 1..2", //
				". e4 e5", //
				"== n3 0..2", //
				"e6 e7 e8"), layout.dump());
		assertEquals(0, layout.getCrossingCount());
		assertEquals(3, layout.getColumnCount());
	}

	@Test
	void issue2038_alternate_arrangement() {
		final NwLayout layout = NwLayout.create(parse(ISSUE_2038.replace("{\n", "{\n arrangement = alternate\n")));
		// the level between n1 and n2 holds the nodes below n1 and e5 above n2
		assertEquals(lines( //
				"== n1 0..3", //
				"e2 e3 e5 e1", //
				"== n2 1..2", //
				". e7 e4", //
				"== n3 0..1", //
				"e6 e8"), layout.dump());
		assertEquals(0, layout.getCrossingCount());
		assertTrue(layout.isAbove(layout.getModel().getNode("e5")));
	}

	@Test
	void alternate_arrangement_halves_the_width() {
		// T15.01, as drawn in NWDIAG.md, 4.2
		final String source = "@startnwdiag\nnetwork Network {\n arrangement = alternate\n" //
				+ " Actor [shape = actor]\n Agent [shape = agent]\n Artifact [shape = artifact]\n" //
				+ " Boundary [shape = boundary]\n Card [shape = card]\n Cloud [shape = cloud]\n" //
				+ " Collections [shape = collections]\n Component [shape = component]\n}\n@endnwdiag\n";
		assertEquals(lines( //
				"Agent Boundary Cloud Component", //
				"== Network 0..3", //
				"Actor Artifact Card Collections"), NwLayout.create(parse(source)).dump());
	}

	@Test
	void a_node_on_nothing_sits_on_the_first_level() {
		final NwModel model = parse("@startnwdiag\nalone\nnetwork n {\n a\n}\n@endnwdiag\n");
		final NwLayout layout = NwLayout.create(model);
		assertEquals(lines("alone", "== n 0..0", "a"), layout.dump());
		assertNull(layout.getHangingSlot(model.getNode("alone")));
	}

	@Test
	void a_line_joins_every_bus_on_its_way() {
		// T12.09: dev_B goes down to IntNET2 through IntNET1, which it joins
		final NwModel model = parse(readVegaUnchecked("T12.09-width-base-none"));
		final NwLayout layout = NwLayout.create(model);
		final NwNode devB = model.getNode("dev_B");
		assertEquals(layout.getLevel(model.getSlots().get(0)), layout.getTop(devB));
		assertEquals(layout.getLevel(model.getSlots().get(2)), layout.getBottom(devB));
		assertTrue(layout.getCrossings(devB).isEmpty());
	}

	private static String readVegaUnchecked(String test) {
		try {
			return readVega(test);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

}
