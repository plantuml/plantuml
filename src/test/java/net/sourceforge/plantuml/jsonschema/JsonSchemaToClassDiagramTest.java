package net.sourceforge.plantuml.jsonschema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.json.Json;

class JsonSchemaToClassDiagramTest {

	private static List<String> convert(String json) {
		return new JsonSchemaToClassDiagram(Json.parse(json).asObject()).convert();
	}

	@Test
	void root_properties_become_fields_and_required_is_bold() {
		final List<String> out = convert("{\"title\":\"Person\",\"type\":\"object\",\"required\":[\"name\"],"
				+ "\"properties\":{\"name\":{\"type\":\"string\"},\"born\":{\"type\":\"string\",\"format\":\"date\"}}}");
		assertEquals("class \"Person\" as S1 {", out.get(0));
		assertEquals("  {field} **name** : string", out.get(1));
		assertEquals("  {field} born : string(date)", out.get(2));
		assertEquals("}", out.get(3));
	}

	@Test
	void ref_creates_an_arrow_with_multiplicity() {
		final List<String> out = convert("{\"type\":\"object\",\"required\":[\"a\"],\"properties\":{"
				+ "\"a\":{\"$ref\":\"#/$defs/A\"},\"b\":{\"$ref\":\"#/definitions/B\"},"
				+ "\"list\":{\"type\":\"array\",\"items\":{\"$ref\":\"#/$defs/A\"}}},"
				+ "\"$defs\":{\"A\":{\"type\":\"object\"}},\"definitions\":{\"B\":{\"type\":\"object\"}}}");
		assertTrue(out.contains("  {field} **a** : A"));
		assertTrue(out.contains("  {field} list : A[]"));
		assertTrue(out.contains("S1 --> \"1\" S3 : a"));
		assertTrue(out.contains("S1 --> \"0..1\" S2 : b"));
		assertTrue(out.contains("S1 --> \"*\" S3 : list"));
	}

	@Test
	void string_enum_definition_becomes_enum() {
		final List<String> out = convert("{\"$defs\":{\"Color\":{\"enum\":[\"red\",\"green\"]}}}");
		assertEquals("enum \"Color\" as S1 {", out.get(0));
		assertEquals("  red", out.get(1));
		assertEquals("  green", out.get(2));
	}

	@Test
	void schema_with_only_definitions_has_no_root_class() {
		final List<String> out = convert("{\"definitions\":{\"A\":{\"type\":\"object\"}}}");
		assertEquals(1, out.size());
		assertEquals("class \"A\" as S1", out.get(0));
	}

	@Test
	void inline_object_becomes_composition() {
		final List<String> out = convert("{\"title\":\"Order\",\"properties\":{\"ship\":{\"type\":\"object\","
				+ "\"properties\":{\"city\":{\"type\":\"string\"}}}}}");
		assertTrue(out.contains("class \"Order.ship\" as S2 {"));
		assertTrue(out.contains("S1 *-- \"0..1\" S2 : ship"));
	}

	@Test
	void allOf_ref_is_inheritance_and_inline_members_are_merged() {
		final List<String> out = convert("{\"$defs\":{\"Base\":{\"type\":\"object\"},"
				+ "\"Child\":{\"allOf\":[{\"$ref\":\"#/$defs/Base\"},{\"properties\":{\"x\":{\"type\":\"integer\"}}}]}}}");
		assertTrue(out.contains("S1 <|-- S2"));
		assertTrue(out.contains("  {field} x : integer"));
	}

	@Test
	void nullable_array_and_union_types() {
		final List<String> out = convert("{\"properties\":{\"runs\":{\"type\":[\"array\",\"null\"],"
				+ "\"items\":{\"type\":\"string\"}},\"n\":{\"type\":[\"string\",\"null\"]}}}");
		assertTrue(out.contains("  {field} runs : string[] | null"));
		assertTrue(out.contains("  {field} n : string | null"));
	}

	@Test
	void recursive_and_external_refs() {
		final List<String> out = convert("{\"title\":\"Node\",\"properties\":{"
				+ "\"children\":{\"type\":\"array\",\"items\":{\"$ref\":\"#\"}},"
				+ "\"owner\":{\"$ref\":\"https://example.com/person.json\"}}}");
		assertTrue(out.contains("S1 --> \"*\" S1 : children"));
		assertTrue(out.contains("class \"person.json\" as S2 <<external>>"));
	}

	@Test
	void creole_and_angle_brackets_are_neutralized() {
		assertFalse(JsonSchemaToClassDiagram.sanitize("a <b> **c**").contains("<"));
		assertFalse(JsonSchemaToClassDiagram.sanitize("a <b> **c**").contains("**"));
	}

}
