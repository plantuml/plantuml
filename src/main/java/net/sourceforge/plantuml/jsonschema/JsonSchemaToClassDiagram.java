/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 * 
 *
 */
package net.sourceforge.plantuml.jsonschema;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.sourceforge.plantuml.json.JsonArray;
import net.sourceforge.plantuml.json.JsonObject;
import net.sourceforge.plantuml.json.JsonValue;

/**
 * Converts a JSON Schema document into the body of a PlantUML class diagram.
 * <p>
 * Mapping rules:
 * <ul>
 * <li>the root schema and every entry of <code>definitions</code> /
 * <code>$defs</code> becomes a class;</li>
 * <li>each property is listed as <code>name : type</code>, required
 * properties are shown in bold;</li>
 * <li>a <code>$ref</code> is drawn as an arrow to the referenced class, with
 * a multiplicity (<code>1</code>, <code>0..1</code> or <code>*</code>);</li>
 * <li>inline object properties become their own class, linked by
 * composition;</li>
 * <li>string enumerations defined in <code>definitions</code> become
 * <code>enum</code>;</li>
 * <li><code>allOf</code> with a <code>$ref</code> is drawn as inheritance,
 * inline <code>allOf</code> members are merged into the class.</li>
 * </ul>
 * Every class is keyed by the JSON pointer of its schema, so that a
 * <code>$ref</code> to an inline schema reuses the class drawn for it. A
 * malformed keyword (e.g. a <code>title</code> that is not a string) is
 * ignored rather than reported.
 */
public class JsonSchemaToClassDiagram {

	private static final int MAX_INLINE_ENUM = 5;

	private static final char ZWSP = '\u200B';

	private final JsonObject root;
	private final Map<String, SchemaClass> classes = new LinkedHashMap<>();
	private final Set<String> names = new HashSet<>();
	private final List<String> edges = new ArrayList<>();
	private final Set<String> edgeSet = new HashSet<>();
	private final Deque<SchemaClass> queue = new ArrayDeque<>();
	private int counter = 0;

	static class SchemaClass {
		final String id;
		final String pointer;
		final String name;
		final JsonValue schema;
		final List<String> lines = new ArrayList<>();
		final Map<String, Field> fields = new HashMap<>();
		String kind = "class";
		String stereotype;

		SchemaClass(String id, String pointer, String name, JsonValue schema) {
			this.id = id;
			this.pointer = pointer;
			this.name = name;
			this.schema = schema;
		}
	}

	static class Field {
		final int index;
		boolean required;
		String type;

		Field(int index, boolean required, String type) {
			this.index = index;
			this.required = required;
			this.type = type;
		}
	}

	public JsonSchemaToClassDiagram(JsonObject root) {
		this.root = root;
	}

	/**
	 * @return the class diagram body (without <code>@startuml</code> /
	 *         <code>@enduml</code>)
	 */
	public List<String> convert() {
		if (shouldDrawRoot(root))
			getOrCreate("#", rootName(), root);

		for (String container : new String[] { "definitions", "$defs" }) {
			final JsonValue defs = root.get(container);
			if (defs != null && defs.isObject())
				for (JsonObject.Member m : defs.asObject())
					getOrCreate("#/" + container + "/" + escapePointer(m.getName()), m.getName(), m.getValue());
		}

		while (queue.isEmpty() == false)
			fill(queue.removeFirst());

		final List<String> out = new ArrayList<>();
		for (SchemaClass c : classes.values()) {
			final StringBuilder sb = new StringBuilder();
			sb.append(c.kind).append(" \"").append(sanitize(c.name).replace('"', '\'')).append("\" as ")
					.append(c.id);
			if (c.stereotype != null)
				sb.append(" <<").append(c.stereotype).append(">>");
			if (c.lines.isEmpty()) {
				out.add(sb.toString());
			} else {
				out.add(sb.append(" {").toString());
				for (String line : c.lines)
					out.add("  " + line);
				out.add("}");
			}
		}
		out.addAll(edges);
		return out;
	}

	private String rootName() {
		return str(root, "title", "Root");
	}

	private static boolean shouldDrawRoot(JsonObject schema) {
		for (String key : new String[] { "properties", "type", "allOf", "anyOf", "oneOf", "items", "enum",
				"additionalProperties", "$ref" })
			if (schema.contains(key))
				return true;
		return false;
	}

	private SchemaClass getOrCreate(String pointer, String name, JsonValue schema) {
		SchemaClass result = classes.get(pointer);
		if (result == null) {
			result = new SchemaClass("S" + (++counter), pointer, uniqueName(name), schema);
			classes.put(pointer, result);
			queue.add(result);
		}
		return result;
	}

	/**
	 * Two different schemas never share a name on the diagram, otherwise their
	 * fields could not tell them apart (e.g. two inline <code>oneOf</code>
	 * variants of the same property).
	 */
	private String uniqueName(String name) {
		String result = name;
		int i = 2;
		while (names.contains(result))
			result = name + " (" + (i++) + ")";
		names.add(result);
		return result;
	}

	// ------------------------------------------------------------------
	// Filling a class
	// ------------------------------------------------------------------

	private void fill(SchemaClass c) {
		if (c.schema == null || c.schema.isObject() == false) {
			c.stereotype = c.schema != null && c.schema.isFalse() ? "never" : "any";
			return;
		}
		final JsonObject s = c.schema.asObject();

		if (isArray(s.get("enum")) && hasProperties(s) == false) {
			fillEnum(c, s.get("enum").asArray());
			return;
		}

		final String ref = ref(s);
		if (isObjectLike(s) == false && ref == null && hasCombinator(s) == false) {
			// A named primitive type, e.g. "uri": {"type":"string","format":"uri"}
			c.stereotype = typeName(s);
			addConstraints(c, s);
			return;
		}

		final Set<String> required = requiredSet(s);
		addProperties(c, c.pointer, s, required);

		if (ref != null)
			inherit(c, ref);

		final JsonValue allOf = s.get("allOf");
		if (isArray(allOf)) {
			int i = 0;
			for (JsonValue member : allOf.asArray()) {
				final String memberPointer = c.pointer + "/allOf/" + (i++);
				if (member.isObject() == false)
					continue;
				final JsonObject mo = member.asObject();
				final String memberRef = ref(mo);
				if (memberRef != null)
					inherit(c, memberRef);
				else
					addProperties(c, memberPointer, mo, union(required, requiredSet(mo)));
			}
		}

		for (String comb : new String[] { "oneOf", "anyOf" }) {
			final JsonValue alt = s.get(comb);
			if (isArray(alt) == false)
				continue;
			if (hasProperties(s) == false && c.stereotype == null)
				c.stereotype = comb;
			int i = 0;
			for (JsonValue member : alt.asArray()) {
				final String type = typeOf(member, c.pointer + "/" + comb + "/" + (i++), c, comb, "1", true);
				if (isRefOrInlineObject(member) == false)
					c.lines.add("{field} " + comb + " : " + type);
			}
		}

		addAdditionalProperties(c, s);

		if (isArrayType(s)) {
			c.stereotype = "array";
			final JsonValue items = s.get("items");
			if (items != null)
				c.lines.add("{field} items : " + typeOf(items, c.pointer + "/items", c, "items", "*", false));
		}
	}

	private void fillEnum(SchemaClass c, JsonArray values) {
		boolean allStrings = true;
		for (JsonValue v : values)
			if (v.isString() == false)
				allStrings = false;
		if (allStrings) {
			c.kind = "enum";
			for (JsonValue v : values)
				c.lines.add("{field} " + sanitize(v.asString()));
		} else {
			c.stereotype = "enum";
			for (JsonValue v : values)
				c.lines.add("{field} " + sanitize(v.toString()));
		}
	}

	private void addProperties(SchemaClass c, String pointer, JsonObject s, Set<String> required) {
		final JsonValue props = s.get("properties");
		if (props == null || props.isObject() == false)
			return;
		for (JsonObject.Member m : props.asObject()) {
			final String name = m.getName();
			final boolean req = required.contains(name);
			final String type = typeOf(m.getValue(), pointer + "/properties/" + escapePointer(name), c, name,
					req ? "1" : "0..1", true);
			final Field existing = c.fields.get(name);
			if (existing == null) {
				c.fields.put(name, new Field(c.lines.size(), req, type));
				c.lines.add(fieldLine(name, req, type));
			} else {
				// The same property is also constrained by an allOf member: both apply
				existing.required |= req;
				if (existing.type.equals(type) == false)
					existing.type = existing.type + " & " + type;
				c.lines.set(existing.index, fieldLine(name, existing.required, existing.type));
			}
		}
	}

	private static String fieldLine(String name, boolean required, String type) {
		final String display = required ? "**" + sanitize(name) + "**" : sanitize(name);
		return "{field} " + display + " : " + type;
	}

	private void addAdditionalProperties(SchemaClass c, JsonObject s) {
		final JsonValue ap = s.get("additionalProperties");
		if (ap == null || ap.isBoolean())
			return;
		c.lines.add("{field} [key: string] : "
				+ typeOf(ap, c.pointer + "/additionalProperties", c, "[key]", "*", true));
	}

	private void addConstraints(SchemaClass c, JsonObject s) {
		final String format = str(s, "format", null);
		if (format != null)
			c.lines.add("{field} format : " + sanitize(format));
		for (String key : new String[] { "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "minLength",
				"maxLength", "minItems", "maxItems" }) {
			final JsonValue v = s.get(key);
			if (v != null && v.isNumber())
				c.lines.add("{field} " + key + " : " + v.toString());
		}
		if (s.contains("pattern"))
			c.lines.add("{field} pattern : \u2039regex\u203A");
	}

	private void inherit(SchemaClass c, String ref) {
		final SchemaClass target = resolve(ref);
		addEdge(target.id + " <|-- " + c.id);
	}

	// ------------------------------------------------------------------
	// Type computation
	// ------------------------------------------------------------------

	/**
	 * Computes the label of a property type, and records the edges induced by
	 * <code>$ref</code> and inline objects.
	 * 
	 * @param pointer the JSON pointer of <code>schema</code>, used as the key
	 *                of the class drawn for an inline object
	 */
	private String typeOf(JsonValue schema, String pointer, SchemaClass owner, String prop, String mult,
			boolean inlineNested) {
		if (schema == null)
			return "any";
		if (schema.isBoolean())
			return schema.isTrue() ? "any" : "never";
		if (schema.isObject() == false)
			return "any";

		final JsonObject s = schema.asObject();

		final String ref = ref(s);
		if (ref != null) {
			final SchemaClass target = resolve(ref);
			addEdge(owner.id + " --> \"" + mult + "\" " + target.id + " : " + sanitize(prop));
			return sanitize(target.name);
		}

		if (s.contains("const"))
			return "const " + sanitize(s.get("const").toString());

		if (s.contains("enum"))
			return inlineEnum(s.get("enum"));

		for (String comb : new String[] { "oneOf", "anyOf", "allOf" }) {
			final JsonValue alt = s.get(comb);
			if (isArray(alt) && hasProperties(s) == false) {
				final String sep = comb.equals("allOf") ? " & " : " | ";
				final StringBuilder sb = new StringBuilder();
				int i = 0;
				for (JsonValue member : alt.asArray()) {
					if (sb.length() > 0)
						sb.append(sep);
					sb.append(typeOf(member, pointer + "/" + comb + "/" + (i++), owner, prop, mult, inlineNested));
				}
				return sb.toString();
			}
		}

		if (isArrayType(s)) {
			final JsonValue items = s.get("items");
			if (isArray(items)) {
				final StringBuilder sb = new StringBuilder("[");
				int i = 0;
				for (JsonValue item : items.asArray()) {
					if (sb.length() > 1)
						sb.append(", ");
					sb.append(typeOf(item, pointer + "/items/" + (i++), owner, prop, "1", inlineNested));
				}
				return sb.append("]").toString();
			}
			final String inner = items == null ? "any"
					: typeOf(items, pointer + "/items", owner, prop, "*", inlineNested);
			final String array = inner.contains(" ") ? "(" + inner + ")[]" : inner + "[]";
			return array + otherTypes(s, "array");
		}

		if (hasProperties(s) && inlineNested) {
			final String name = str(s, "title", owner.name + "." + prop);
			final SchemaClass nested = getOrCreate(pointer, name, s);
			addEdge(owner.id + " *-- \"" + mult + "\" " + nested.id + " : " + sanitize(prop));
			return sanitize(nested.name);
		}

		final JsonValue ap = s.get("additionalProperties");
		if (ap != null && ap.isBoolean() == false && hasProperties(s) == false)
			return "Map[string, " + typeOf(ap, pointer + "/additionalProperties", owner, prop, "*", inlineNested)
					+ "]";

		final String type = typeName(s);
		final String format = str(s, "format", null);
		return format == null ? type : type + "(" + sanitize(format) + ")";
	}

	private String inlineEnum(JsonValue values) {
		if (values.isArray() == false)
			return "enum";
		final StringBuilder sb = new StringBuilder();
		int count = 0;
		for (JsonValue v : values.asArray()) {
			if (count == MAX_INLINE_ENUM) {
				sb.append(" | \u2026");
				break;
			}
			if (count > 0)
				sb.append(" | ");
			sb.append(sanitize(v.toString()));
			count++;
		}
		return sb.toString();
	}

	private static String typeName(JsonObject s) {
		final JsonValue type = s.get("type");
		if (type == null)
			return hasProperties(s) ? "object" : "any";
		if (type.isString())
			return sanitize(type.asString());
		if (type.isArray()) {
			final StringBuilder sb = new StringBuilder();
			for (JsonValue t : type.asArray()) {
				if (sb.length() > 0)
					sb.append(" | ");
				sb.append(sanitize(t.isString() ? t.asString() : t.toString()));
			}
			return sb.toString();
		}
		return "any";
	}

	// ------------------------------------------------------------------
	// $ref resolution
	// ------------------------------------------------------------------

	private SchemaClass resolve(String ref) {
		if (ref.equals("#") || ref.isEmpty())
			return getOrCreate("#", rootName(), root);

		if (ref.startsWith("#/")) {
			// "#/$defs/Foo%20Bar" and "#/$defs/Foo Bar" are the same schema
			final String pointer = canonicalPointer(ref);
			final SchemaClass existing = classes.get(pointer);
			if (existing != null)
				return existing;
			final String last = unescapeTilde(pointer.substring(pointer.lastIndexOf('/') + 1));
			final JsonValue target = followPointer(pointer);
			if (target == null)
				return external(ref, last);
			final String name = target.isObject() ? str(target.asObject(), "title", last) : last;
			return getOrCreate(pointer, name, target);
		}

		if (ref.startsWith("#")) {
			// Plain name fragment: "$anchor" (2019-09+) or "$id": "#name" (draft 6/7)
			final String pointer = findAnchor(root, "#", percentDecode(ref.substring(1)));
			if (pointer != null)
				return resolve(pointer);
		}

		// External reference: draw a stub class
		String name = ref;
		final int hash = name.indexOf('#');
		if (hash >= 0 && hash < name.length() - 1)
			name = name.substring(name.lastIndexOf('/') + 1);
		else {
			if (hash >= 0)
				name = name.substring(0, hash);
			name = name.substring(name.lastIndexOf('/') + 1);
		}
		return external(ref, name.isEmpty() ? ref : name);
	}

	private SchemaClass external(String ref, String name) {
		SchemaClass result = classes.get(ref);
		if (result == null) {
			result = new SchemaClass("S" + (++counter), ref, uniqueName(name), null);
			result.stereotype = "external";
			classes.put(ref, result);
		}
		return result;
	}

	/**
	 * Returns the pointer (in canonical form) of the subschema declaring the
	 * given plain name anchor, or <code>null</code>.
	 */
	private static String findAnchor(JsonValue value, String pointer, String anchor) {
		if (value.isObject()) {
			final JsonObject o = value.asObject();
			if (anchor.equals(str(o, "$anchor", null)) || ("#" + anchor).equals(str(o, "$id", null)))
				return pointer;
			for (JsonObject.Member m : o) {
				final String found = findAnchor(m.getValue(), pointer + "/" + escapePointer(m.getName()), anchor);
				if (found != null)
					return found;
			}
		} else if (value.isArray()) {
			int i = 0;
			for (JsonValue v : value.asArray()) {
				final String found = findAnchor(v, pointer + "/" + (i++), anchor);
				if (found != null)
					return found;
			}
		}
		return null;
	}

	/**
	 * Follows a pointer in canonical form (see {@link #canonicalPointer}).
	 */
	private JsonValue followPointer(String pointer) {
		JsonValue current = root;
		for (String raw : pointer.substring(2).split("/", -1)) {
			final String token = unescapeTilde(raw);
			if (current == null)
				return null;
			if (current.isObject())
				current = current.asObject().get(token);
			else if (current.isArray())
				try {
					current = current.asArray().get(Integer.parseInt(token));
				} catch (RuntimeException e) {
					return null;
				}
			else
				return null;
		}
		return current;
	}

	/**
	 * Turns a <code>#/...</code> URI fragment into the form used as class key:
	 * percent-decoded, with only <code>~</code> and <code>/</code> escaped.
	 */
	static String canonicalPointer(String ref) {
		final StringBuilder sb = new StringBuilder("#");
		for (String token : ref.substring(2).split("/", -1))
			sb.append('/').append(escapePointer(unescapeTilde(percentDecode(token))));
		return sb.toString();
	}

	private static String escapePointer(String s) {
		return s.replace("~", "~0").replace("/", "~1");
	}

	private static String unescapeTilde(String s) {
		return s.replace("~1", "/").replace("~0", "~");
	}

	static String percentDecode(String s) {
		if (s.indexOf('%') == -1)
			return s;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		int i = 0;
		while (i < s.length()) {
			final char ch = s.charAt(i);
			if (ch == '%' && i + 2 < s.length()) {
				final int hi = Character.digit(s.charAt(i + 1), 16);
				final int lo = Character.digit(s.charAt(i + 2), 16);
				if (hi >= 0 && lo >= 0) {
					bytes.write(hi * 16 + lo);
					i += 3;
					continue;
				}
			}
			final int cp = s.codePointAt(i);
			final byte[] utf8 = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);
			bytes.write(utf8, 0, utf8.length);
			i += Character.charCount(cp);
		}
		return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
	}

	// ------------------------------------------------------------------
	// Helpers
	// ------------------------------------------------------------------

	private void addEdge(String edge) {
		if (edgeSet.add(edge))
			edges.add(edge);
	}

	/**
	 * Reads a keyword that must be a string, ignoring it when it is not.
	 */
	private static String str(JsonObject s, String key, String defaultValue) {
		final JsonValue v = s.get(key);
		return v != null && v.isString() ? v.asString() : defaultValue;
	}

	private static String ref(JsonObject s) {
		return str(s, "$ref", null);
	}

	private static boolean isArray(JsonValue v) {
		return v != null && v.isArray();
	}

	private static boolean hasProperties(JsonObject s) {
		final JsonValue p = s.get("properties");
		return p != null && p.isObject();
	}

	private static boolean hasCombinator(JsonObject s) {
		return isArray(s.get("allOf")) || isArray(s.get("oneOf")) || isArray(s.get("anyOf"));
	}

	private static boolean isArrayType(JsonObject s) {
		return hasType(s, "array") || (s.get("type") == null && s.contains("items"));
	}

	/**
	 * Tells whether <code>type</code> is the given type, or a list containing
	 * it (e.g. <code>["array", "null"]</code>).
	 */
	private static boolean hasType(JsonObject s, String expected) {
		final JsonValue type = s.get("type");
		if (type == null)
			return false;
		if (type.isString())
			return type.asString().equals(expected);
		if (type.isArray())
			for (JsonValue t : type.asArray())
				if (t.isString() && t.asString().equals(expected))
					return true;
		return false;
	}

	/**
	 * Returns the other members of a <code>type</code> list, as
	 * <code>" | null"</code>, or an empty string.
	 */
	private static String otherTypes(JsonObject s, String excluded) {
		final JsonValue type = s.get("type");
		if (type == null || type.isArray() == false)
			return "";
		final StringBuilder sb = new StringBuilder();
		for (JsonValue t : type.asArray())
			if (t.isString() && t.asString().equals(excluded) == false)
				sb.append(" | ").append(sanitize(t.asString()));
		return sb.toString();
	}

	private static boolean isObjectLike(JsonObject s) {
		if (hasProperties(s) || isArrayType(s))
			return true;
		final JsonValue ap = s.get("additionalProperties");
		if (ap != null && ap.isObject())
			return true;
		return hasType(s, "object");
	}

	private static boolean isRefOrInlineObject(JsonValue v) {
		return v.isObject() && (ref(v.asObject()) != null || hasProperties(v.asObject()));
	}

	private static Set<String> requiredSet(JsonObject s) {
		final Set<String> result = new HashSet<>();
		final JsonValue req = s.get("required");
		if (isArray(req))
			for (JsonValue v : req.asArray())
				if (v.isString())
					result.add(v.asString());
		return result;
	}

	private static Set<String> union(Set<String> a, Set<String> b) {
		final Set<String> result = new HashSet<>(a);
		result.addAll(b);
		return result;
	}

	/**
	 * Neutralizes characters that would be interpreted by the class diagram
	 * parser or by Creole: a zero width space is inserted inside every
	 * sensitive sequence, and angle brackets are replaced by single angle
	 * quotation marks.
	 */
	static String sanitize(String s) {
		final StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			if (c == '\n' || c == '\r' || c == '\t')
				sb.append(' ');
			else if (c == '<')
				sb.append('\u2039');
			else if (c == '>')
				sb.append('\u203A');
			else
				sb.append(c);
		}
		String result = sb.toString();
		// A loop, as "---" needs two passes
		for (String markup : new String[] { "**", "//", "__", "--", "~~", "\"\"", "..", "==" })
			while (result.contains(markup))
				result = result.replace(markup, markup.charAt(0) + "" + ZWSP + markup.charAt(1));
		// "{static}", "{abstract}"... would be read as a modifier
		if (result.startsWith("{"))
			result = "{" + ZWSP + result.substring(1);
		// A leading "-", "+", "#" or "~" is a visibility, "=", "*" or "|" is Creole
		else if (result.length() > 0 && "-+#~=*|".indexOf(result.charAt(0)) >= 0)
			result = ZWSP + result;
		return result;
	}

}
