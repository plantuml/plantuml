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
package net.sourceforge.plantuml.ngdot.html;

import java.util.LinkedHashMap;
import java.util.Map;

import net.sourceforge.plantuml.ngdot.attr.DotNumbers;
import java.util.Locale;

/**
 * The attributes of an element, by upper-case name.
 */
public final class HtmlAttributes {

	private final Map<String, String> map = new LinkedHashMap<String, String>();

	void put(String name, String value) {
		map.put(name.toUpperCase(Locale.ROOT), value);
	}

	public String get(String name) {
		return map.get(name);
	}

	public boolean contains(String name) {
		return map.containsKey(name);
	}

	/** A number, or {@code null} if the attribute is missing or not a number. */
	public Double getNumber(String name) {
		return DotNumbers.parseFirst(map.get(name));
	}

	/** An upper-case keyword, or {@code null}. */
	public String getKeyword(String name) {
		final String value = map.get(name);
		return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
	}

	public boolean isTrue(String name) {
		return DotNumbers.parseBoolean(map.get(name), false);
	}

	@Override
	public String toString() {
		return map.toString();
	}

}
