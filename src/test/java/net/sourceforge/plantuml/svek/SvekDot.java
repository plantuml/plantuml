package net.sourceforge.plantuml.svek;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.atmp.CucaDiagram;
import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.LeafType;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.dot.GraphvizVersion;
import net.sourceforge.plantuml.dot.GraphvizVersionFinder;

/**
 * The DOT text that Svek gives to Graphviz for a diagram, built without
 * Graphviz: neither run nor looked for. Tests on it check the part of the
 * layout that PlantUML is responsible for.
 */
final class SvekDot {

	static final GraphvizVersion GRAPHVIZ_12 = GraphvizVersionFinder
			.parse("dot - graphviz version 12.1.2 (20240928.0832)");

	private final CucaDiagram diagram;
	private final CucaDiagramFileMakerSvek maker;
	private final String dot;

	private SvekDot(CucaDiagram diagram, CucaDiagramFileMakerSvek maker, String dot) {
		this.diagram = diagram;
		this.maker = maker;
		this.dot = dot;
	}

	static SvekDot of(String... source) throws Exception {
		return of(false, source);
	}

	static SvekDot withNewrank(String... source) throws Exception {
		return of(true, source);
	}

	private static SvekDot of(boolean newrank, String... source) throws Exception {
		final Diagram diagram = new SourceStringReader(String.join("\n", source)).getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof CucaDiagram, "not a Graphviz diagram: " + diagram.getClass().getName());
		final CucaDiagram cuca = (CucaDiagram) diagram;
		final CucaDiagramFileMakerSvek maker = cuca.createFileMakerSvek();
		final String dot = maker.getDotString(new FileFormatOption(FileFormat.SVG), GRAPHVIZ_12, newrank);
		assertNotNull(dot, "the diagram is too small to need Graphviz");
		return new SvekDot(cuca, maker, dot);
	}

	String text() {
		return dot;
	}

	/** The name of the node of this entity in the DOT text. */
	String uid(String name) {
		final SvekNode node = maker.getBibliotekon().getNode(entity(name));
		assertNotNull(node, "no node for " + name);
		return node.getUid();
	}

	DotStringFactory dotStringFactory() {
		return maker.getDotStringFactory();
	}

	/** The entity of this name, whatever the packages around it. */
	private Entity entity(String name) {
		final List<Entity> all = new ArrayList<>(diagram.leafs());
		all.addAll(diagram.groups());
		Entity result = null;
		for (Entity entity : all)
			if (entity.getName().equals(name)) {
				assertTrue(result == null, "two entities are named " + name);
				result = entity;
			}
		assertNotNull(result, "no entity " + name);
		return result;
	}

	/** The attributes of the node statement of this entity, as written in the DOT text. */
	String nodeAttributes(String name) {
		final Matcher m = Pattern.compile("(?m)^" + Pattern.quote(uid(name)) + " \\[(.*)\\];$").matcher(dot);
		assertTrue(m.find(), "no node statement for " + name + " in\n" + dot);
		return m.group(1);
	}

	/** The attributes of every edge statement going from one entity to another. */
	List<String> edgeAttributes(String from, String to) {
		final Pattern p = Pattern.compile("(?m)^" + Pattern.quote(uid(from)) + "(?::\\w+)?->"
				+ Pattern.quote(uid(to)) + "(?::\\w+)? ?\\[(.*)\\];$");
		final List<String> result = new ArrayList<>();
		final Matcher m = p.matcher(dot);
		while (m.find())
			result.add(m.group(1));
		return result;
	}

	/** Where the node statement of this entity starts in the DOT text. */
	int nodePosition(String name) {
		final Matcher m = Pattern.compile("(?m)^" + Pattern.quote(uid(name)) + " \\[").matcher(dot);
		assertTrue(m.find(), "no node statement for " + name + " in\n" + dot);
		return m.start();
	}

	/** Tells whether the node of this entity is alone in an anonymous subgraph of its cluster. */
	boolean isWrapped(String name) {
		return Pattern.compile("(?m)^subgraph cluster\\w+h\\d+ \\{label=\"\";\n" + Pattern.quote(uid(name))
				+ " \\[").matcher(dot).find();
	}

	/** The names of the nodes that carry the label of a link drawn with -[node]->. */
	List<String> labelNodes() {
		final List<String> result = new ArrayList<>();
		for (Entity entity : diagram.leafs())
			if (entity.getLeafType() == LeafType.STATE_TRANSITION_LABEL)
				result.add(entity.getName());
		return result;
	}

	int count(String regex) {
		final Matcher m = Pattern.compile(regex).matcher(dot);
		int result = 0;
		while (m.find())
			result++;
		return result;
	}

	@Override
	public String toString() {
		return dot;
	}
}
