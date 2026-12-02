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
		assertEquals("  {field} red", out.get(1));
		assertEquals("  {field} green", out.get(2));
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
	void keywords_of_the_wrong_type_are_ignored() {
		final List<String> out = convert("{\"title\":5,\"properties\":{\"x\":{\"type\":\"string\",\"format\":1},"
				+ "\"y\":{\"$ref\":5}},\"$defs\":{\"E\":{\"enum\":\"x\"}}}");
		assertEquals("class \"Root\" as S1 {", out.get(0));
		assertTrue(out.contains("  {field} x : string"));
		assertTrue(out.contains("  {field} y : any"));
		assertFalse(out.contains("S1 --> \"0..1\" S1 : y"));
	}

	@Test
	void inline_oneOf_variants_of_a_property_get_their_own_class() {
		final List<String> out = convert("{\"properties\":{\"v\":{\"oneOf\":[{\"properties\":{\"a\":{\"type\":\"string\"}}},"
				+ "{\"properties\":{\"b\":{\"type\":\"integer\"}}}]}}}");
		assertTrue(out.contains("  {field} v : Root.v | Root.v (2)"));
		assertTrue(out.contains("  {field} a : string"));
		assertTrue(out.contains("  {field} b : integer"));
		assertTrue(out.contains("S1 *-- \"0..1\" S2 : v"));
		assertTrue(out.contains("S1 *-- \"0..1\" S3 : v"));
	}

	@Test
	void inline_oneOf_variants_of_a_definition_are_drawn() {
		final List<String> out = convert("{\"$defs\":{\"Shape\":{\"oneOf\":[{\"properties\":{\"r\":{\"type\":\"number\"}}},"
				+ "{\"$ref\":\"#/$defs/Sq\"}]},\"Sq\":{\"properties\":{\"side\":{\"type\":\"number\"}}}}}");
		assertTrue(out.contains("class \"Shape.oneOf\" as S3 {"));
		assertTrue(out.contains("  {field} r : number"));
		assertTrue(out.contains("S1 *-- \"1\" S3 : oneOf"));
		assertTrue(out.contains("S1 --> \"1\" S2 : oneOf"));
	}

	@Test
	void property_repeated_in_allOf_is_listed_once() {
		final List<String> out = convert("{\"$defs\":{\"C\":{\"required\":[\"p\"],"
				+ "\"properties\":{\"p\":{\"properties\":{\"x\":{\"type\":\"string\"}}}},"
				+ "\"allOf\":[{\"properties\":{\"p\":{\"properties\":{\"y\":{\"type\":\"string\"}}}}}]}}}");
		assertTrue(out.contains("  {field} **p** : C.p & C.p (2)"));
		assertTrue(out.contains("  {field} x : string"));
		assertTrue(out.contains("  {field} y : string"));
	}

	@Test
	void percent_encoded_ref_reuses_the_definition() {
		final List<String> out = convert("{\"$defs\":{\"Foo Bar\":{\"type\":\"object\"}},"
				+ "\"properties\":{\"f\":{\"$ref\":\"#/$defs/Foo%20Bar\"}}}");
		assertTrue(out.contains("class \"Foo Bar\" as S2"));
		assertTrue(out.contains("S1 --> \"0..1\" S2 : f"));
		assertFalse(out.contains("class \"Foo Bar\" as S3"));
	}

	@Test
	void ref_to_an_inline_schema_reuses_its_class() {
		final List<String> out = convert("{\"properties\":{\"ship\":{\"properties\":{\"c\":{\"type\":\"string\"}}},"
				+ "\"bill\":{\"$ref\":\"#/properties/ship\"}}}");
		assertTrue(out.contains("S1 *-- \"0..1\" S2 : ship"));
		assertTrue(out.contains("S1 --> \"0..1\" S2 : bill"));
		assertFalse(out.contains("class \"ship\" as S3"));
	}

	@Test
	void anchor_refs_are_resolved() {
		final List<String> out = convert("{\"$defs\":{\"A\":{\"$anchor\":\"a\",\"type\":\"object\"},"
				+ "\"B\":{\"$id\":\"#b\",\"type\":\"object\"}},"
				+ "\"properties\":{\"f\":{\"$ref\":\"#a\"},\"g\":{\"$ref\":\"#b\"}}}");
		assertTrue(out.contains("S1 --> \"0..1\" S2 : f"));
		assertTrue(out.contains("S1 --> \"0..1\" S3 : g"));
		for (String line : out)
			assertFalse(line.contains("external"), line);
	}

	@Test
	void pointers_are_percent_decoded() {
		assertEquals("#/$defs/Foo Bar", JsonSchemaToClassDiagram.canonicalPointer("#/$defs/Foo%20Bar"));
		assertEquals("#/$defs/a~1b", JsonSchemaToClassDiagram.canonicalPointer("#/$defs/a~1b"));
		assertEquals("#/$defs/caf\u00e9", JsonSchemaToClassDiagram.canonicalPointer("#/$defs/caf%C3%A9"));
		assertEquals("100%", JsonSchemaToClassDiagram.percentDecode("100%"));
	}

	@Test
	void class_body_markup_is_neutralized() {
		for (String s : new String[] { "..", "==", "--", "a---b", "__" }) {
			final String out = JsonSchemaToClassDiagram.sanitize(s);
			for (String markup : new String[] { "..", "==", "--", "__" })
				assertFalse(out.contains(markup), s);
		}
		assertFalse(JsonSchemaToClassDiagram.sanitize("{static}").startsWith("{s"));
		for (String s : new String[] { "-x", "+x", "#x", "~x", "= x", "* x", "|x" })
			assertFalse(JsonSchemaToClassDiagram.sanitize(s).startsWith(s.substring(0, 1)), s);
	}

	@Test
	void creole_and_angle_brackets_are_neutralized() {
		assertFalse(JsonSchemaToClassDiagram.sanitize("a <b> **c**").contains("<"));
		assertFalse(JsonSchemaToClassDiagram.sanitize("a <b> **c**").contains("**"));
	}

}
