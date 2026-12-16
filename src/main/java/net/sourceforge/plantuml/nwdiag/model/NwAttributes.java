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
 */
package net.sourceforge.plantuml.nwdiag.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The attributes a network diagram knows, for each kind of object, and the parsing
 * of the attribute list of an element ({@code web01 [address = "x", shape = cloud]}).
 * <p>
 * An attribute that is not in this table is reported, with its line and the list
 * of the known ones (#1223), instead of being silently dropped.
 */
public enum NwAttributes {

	NETWORK("a network", "address", "arrangement", "color", "description", "width"), //
	NODE("a node", "address", "color", "description", "shape"), //
	GROUP("a group", "color", "description"), //
	// Nothing yet: the address and the label of a peer link come later (#1752, #2218)
	PEER_LINK("a peer link");

	private static final Pattern ATTRIBUTE = Pattern.compile("\\s*(\\w+)\\s*=\\s*(\"([^\"]*)\"|[^\\s,]+)");

	private final String what;
	private final List<String> names;

	private NwAttributes(String what, String... names) {
		this.what = what;
		this.names = Collections.unmodifiableList(Arrays.asList(names));
	}

	public List<String> getNames() {
		return names;
	}

	public boolean isKnown(String name) {
		return names.contains(name);
	}

	/**
	 * The names of the given list that are not attributes of this kind, in their
	 * order.
	 */
	public List<String> unknownOf(Collection<String> given) {
		final List<String> result = new ArrayList<>();
		for (String name : given)
			if (isKnown(name) == false)
				result.add(name);

		return result;
	}

	/**
	 * The lines of the warning about unknown attributes of this kind.
	 *
	 * @param unknown the unknown names, not empty
	 * @param line    the line of the statement, counted from 1
	 */
	public String[] unknownWarning(List<String> unknown, int line) {
		final StringBuilder sb = new StringBuilder();
		for (String name : unknown) {
			if (sb.length() > 0)
				sb.append(", ");
			sb.append('"').append(name).append('"');
		}
		final String first = "Line " + line + ": unknown attribute" + (unknown.size() > 1 ? "s " : " ") + sb
				+ " for " + what + ".";
		if (names.isEmpty())
			return new String[] { first, "There is no attribute for " + what + "." };
		return new String[] { first, "Known attributes for " + what + ": " + String.join(", ", names) + "." };
	}

	/**
	 * Parses the inside of the brackets of an element: {@code key = value} pairs,
	 * the value in double quotes or up to the next space or comma. The last value of
	 * a key wins; the keys keep their order.
	 */
	public static Map<String, String> parse(String definition) {
		final Map<String, String> result = new LinkedHashMap<>();
		if (definition == null)
			return result;

		final Matcher m = ATTRIBUTE.matcher(definition);
		while (m.find()) {
			final String name = m.group(1);
			final String value = m.group(3) == null ? m.group(2) : m.group(3);
			result.put(name, value);
		}
		return result;
	}

}
