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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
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
 */
public class JsonSchemaToClassDiagram {

	private static final int MAX_INLINE_ENUM = 5;

	private final JsonObject root;
	private final Map<String, SchemaClass> classes = new LinkedHashMap<>();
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
		String kind = "class";
		String stereotype;

		SchemaClass(String id, String pointer, String name, JsonValue schema) {
			this.id = id;
			this.pointer = pointer;
			this.name = name;
			this.schema = schema;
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
			getOrCreate("#", root.getString("title", "Root"), root);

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
			sb.append(c.kind).append(" \"").append(c.name.replace('"', '\'')).append("\" as ").append(c.id);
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
			result = new SchemaClass("S" + (++counter), pointer, name, schema);
			classes.put(pointer, result);
			queue.add(result);
		}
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

		if (s.contains("enum") && hasProperties(s) == false) {
			fillEnum(c, s);
			return;
		}

		if (isObjectLike(s) == false && s.contains("$ref") == false && hasCombinator(s) == false) {
			// A named primitive type, e.g. "uri": {"type":"string","format":"uri"}
			c.stereotype = typeName(s);
			addConstraints(c, s);
			return;
		}

		final Set<String> required = requiredSet(s);
		addProperties(c, s, required);

		if (s.contains("$ref"))
			inherit(c, s.getString("$ref", ""));

		final JsonValue allOf = s.get("allOf");
		if (allOf != null && allOf.isArray())
			for (JsonValue member : allOf.asArray()) {
				if (member.isObject() == false)
					continue;
				final JsonObject mo = member.asObject();
				if (mo.contains("$ref"))
					inherit(c, mo.getString("$ref", ""));
				else
					addProperties(c, mo, union(required, requiredSet(mo)));
			}

		for (String comb : new String[] { "oneOf", "anyOf" }) {
			final JsonValue alt = s.get(comb);
			if (alt == null || alt.isArray() == false)
				continue;
			if (hasProperties(s) == false && c.stereotype == null)
				c.stereotype = comb;
			for (JsonValue member : alt.asArray()) {
				final String type = typeOf(member, c, comb, "1", false);
				if (isRefOrInlineObject(member) == false)
					c.lines.add("{field} " + comb + " : " + type);
			}
		}

		addAdditionalProperties(c, s);

		if (isArrayType(s)) {
			c.stereotype = "array";
			final JsonValue items = s.get("items");
			if (items != null)
				c.lines.add("{field} items : " + typeOf(items, c, "items", "*", false));
		}
	}

	private void fillEnum(SchemaClass c, JsonObject s) {
		final JsonArray values = s.get("enum").asArray();
		boolean allStrings = true;
		for (JsonValue v : values)
			if (v.isString() == false)
				allStrings = false;
		if (allStrings) {
			c.kind = "enum";
			for (JsonValue v : values)
				c.lines.add(sanitize(v.asString()));
		} else {
			c.stereotype = "enum";
			for (JsonValue v : values)
				c.lines.add("{field} " + sanitize(v.toString()));
		}
	}

	private void addProperties(SchemaClass c, JsonObject s, Set<String> required) {
		final JsonValue props = s.get("properties");
		if (props == null || props.isObject() == false)
			return;
		for (JsonObject.Member m : props.asObject()) {
			final String name = m.getName();
			final boolean req = required.contains(name);
			final String type = typeOf(m.getValue(), c, name, req ? "1" : "0..1", true);
			final String display = req ? "**" + sanitize(name) + "**" : sanitize(name);
			c.lines.add("{field} " + display + " : " + type);
		}
	}

	private void addAdditionalProperties(SchemaClass c, JsonObject s) {
		final JsonValue ap = s.get("additionalProperties");
		if (ap == null || ap.isBoolean())
			return;
		c.lines.add("{field} [key: string] : " + typeOf(ap, c, "[key]", "*", true));
	}

	private void addConstraints(SchemaClass c, JsonObject s) {
		final String format = s.getString("format", null);
		if (format != null)
			c.lines.add("{field} format : " + sanitize(format));
		for (String key : new String[] { "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "minLength",
				"maxLength", "minItems", "maxItems" }) {
			final JsonValue v = s.get(key);
			if (v != null && v.isNumber())
				c.lines.add("{field} " + key + " : " + v.toString());
		}
		if (s.contains("pattern"))
			c.lines.add("{field} pattern : <regex>");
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
	 */
	private String typeOf(JsonValue schema, SchemaClass owner, String prop, String mult, boolean inlineNested) {
		if (schema == null)
			return "any";
		if (schema.isBoolean())
			return schema.isTrue() ? "any" : "never";
		if (schema.isObject() == false)
			return "any";

		final JsonObject s = schema.asObject();

		if (s.contains("$ref")) {
			final SchemaClass target = resolve(s.getString("$ref", ""));
			addEdge(owner.id + " --> \"" + mult + "\" " + target.id + " : " + sanitize(prop));
			return sanitize(target.name);
		}

		if (s.contains("const"))
			return "const " + sanitize(s.get("const").toString());

		if (s.contains("enum"))
			return inlineEnum(s.get("enum"));

		for (String comb : new String[] { "oneOf", "anyOf", "allOf" }) {
			final JsonValue alt = s.get(comb);
			if (alt != null && alt.isArray() && hasProperties(s) == false) {
				final String sep = comb.equals("allOf") ? " & " : " | ";
				final StringBuilder sb = new StringBuilder();
				for (JsonValue member : alt.asArray()) {
					if (sb.length() > 0)
						sb.append(sep);
					sb.append(typeOf(member, owner, prop, mult, inlineNested));
				}
				return sb.toString();
			}
		}

		if (isArrayType(s)) {
			final JsonValue items = s.get("items");
			if (items != null && items.isArray()) {
				final StringBuilder sb = new StringBuilder("[");
				for (JsonValue item : items.asArray()) {
					if (sb.length() > 1)
						sb.append(", ");
					sb.append(typeOf(item, owner, prop, "1", inlineNested));
				}
				return sb.append("]").toString();
			}
			final String inner = items == null ? "any" : typeOf(items, owner, prop, "*", inlineNested);
			final String array = inner.contains(" ") ? "(" + inner + ")[]" : inner + "[]";
			return array + otherTypes(s, "array");
		}

		if (hasProperties(s) && inlineNested) {
			final String pointer = owner.pointer + "/properties/" + escapePointer(prop);
			final String name = s.getString("title", owner.name + "." + prop);
			final SchemaClass nested = getOrCreate(pointer, name, s);
			addEdge(owner.id + " *-- \"" + mult + "\" " + nested.id + " : " + sanitize(prop));
			return sanitize(nested.name);
		}

		final JsonValue ap = s.get("additionalProperties");
		if (ap != null && ap.isBoolean() == false && hasProperties(s) == false)
			return "Map[string, " + typeOf(ap, owner, prop, "*", inlineNested) + "]";

		final String type = typeName(s);
		final String format = s.getString("format", null);
		return format == null ? type : type + "(" + sanitize(format) + ")";
	}

	private String inlineEnum(JsonValue values) {
		if (values.isArray() == false)
			return "enum";
		final StringBuilder sb = new StringBuilder();
		int count = 0;
		for (JsonValue v : values.asArray()) {
			if (count == MAX_INLINE_ENUM) {
				sb.append(" | …");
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
			return type.asString();
		if (type.isArray()) {
			final StringBuilder sb = new StringBuilder();
			for (JsonValue t : type.asArray()) {
				if (sb.length() > 0)
					sb.append(" | ");
				sb.append(t.isString() ? t.asString() : t.toString());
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
			return getOrCreate("#", root.getString("title", "Root"), root);

		if (ref.startsWith("#/")) {
			final JsonValue target = followPointer(ref.substring(2));
			final String last = unescapePointer(ref.substring(ref.lastIndexOf('/') + 1));
			if (target != null) {
				final String name = target.isObject() ? target.asObject().getString("title", last) : last;
				final SchemaClass existing = classes.get(ref);
				return existing != null ? existing : getOrCreate(ref, name, target);
			}
			return external(ref, last);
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
			result = new SchemaClass("S" + (++counter), ref, name, null);
			result.stereotype = "external";
			classes.put(ref, result);
		}
		return result;
	}

	private JsonValue followPointer(String path) {
		JsonValue current = root;
		for (String raw : path.split("/", -1)) {
			final String token = unescapePointer(raw);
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

	private static String escapePointer(String s) {
		return s.replace("~", "~0").replace("/", "~1");
	}

	private static String unescapePointer(String s) {
		return percentDecode(s).replace("~1", "/").replace("~0", "~");
	}

	private static String percentDecode(String s) {
		if (s.indexOf('%') == -1)
			return s;
		try {
			return java.net.URLDecoder.decode(s.replace("+", "%2B"), "UTF-8");
		} catch (Exception e) {
			return s;
		}
	}

	// ------------------------------------------------------------------
	// Helpers
	// ------------------------------------------------------------------

	private void addEdge(String edge) {
		if (edgeSet.add(edge))
			edges.add(edge);
	}

	private static boolean hasProperties(JsonObject s) {
		final JsonValue p = s.get("properties");
		return p != null && p.isObject();
	}

	private static boolean hasCombinator(JsonObject s) {
		return s.contains("allOf") || s.contains("oneOf") || s.contains("anyOf");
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
				sb.append(" | ").append(t.asString());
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
		return v.isObject() && (v.asObject().contains("$ref") || hasProperties(v.asObject()));
	}

	private static Set<String> requiredSet(JsonObject s) {
		final Set<String> result = new HashSet<>();
		final JsonValue req = s.get("required");
		if (req != null && req.isArray())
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
	 * parser or by Creole.
	 */
	static String sanitize(String s) {
		final StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			if (c == '\n' || c == '\r' || c == '\t')
				sb.append(' ');
			else if (c == '<')
				sb.append('‹');
			else if (c == '>')
				sb.append('›');
			else
				sb.append(c);
		}
		String result = sb.toString();
		// Avoid accidental Creole markup
		result = result.replace("**", "*​*").replace("//", "/​/").replace("__", "_​_")
				.replace("--", "-​-").replace("~~", "~​~").replace("\"\"", "\"​\"");
		return result;
	}

}
