package net.sourceforge.plantuml.jsonschema;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.classdiagram.ClassDiagram;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

class JsonSchemaDiagramFactoryTest {

	private static Diagram diagram(String... lines) {
		final StringBuilder sb = new StringBuilder("@startjsonschema\n");
		for (String line : lines)
			sb.append(line).append('\n');
		sb.append("@endjsonschema\n");
		return new SourceStringReader(sb.toString()).getBlocks().get(0).getDiagram();
	}

	@Test
	void schema_becomes_a_class_diagram() {
		assertInstanceOf(ClassDiagram.class, diagram("{\"title\":\"A\",\"properties\":{\"x\":{\"type\":\"string\"}}}"));
	}

	@Test
	void style_on_a_single_line_is_passed_through() {
		assertInstanceOf(ClassDiagram.class, diagram("<style>class { BackgroundColor pink }</style>",
				"{\"title\":\"A\",\"properties\":{\"x\":{\"type\":\"string\"}}}"));
	}

	@Test
	void style_block_is_passed_through() {
		assertInstanceOf(ClassDiagram.class, diagram("<style>", "class {", "  BackgroundColor pink", "}", "</style>",
				"{\"title\":\"A\"}"));
	}

	@Test
	void invalid_json_is_an_error() {
		assertInstanceOf(PSystemError.class, diagram("{\"title\":\"A\",", "\"properties\": }"));
	}

	@Test
	void keyword_of_the_wrong_type_does_not_crash() {
		assertInstanceOf(ClassDiagram.class, diagram("{\"title\":5,\"properties\":{\"x\":{\"format\":1}}}"));
	}

	@Test
	void metadata_gives_back_the_original_source() {
		final String metadata = diagram("title T", "{\"title\":\"A\",\"properties\":{\"x\":{\"type\":\"string\"}}}")
				.getMetadata();
		assertTrue(metadata.startsWith("@startjsonschema\n"), metadata);
		assertFalse(metadata.startsWith("@startuml"), metadata);
	}

}
