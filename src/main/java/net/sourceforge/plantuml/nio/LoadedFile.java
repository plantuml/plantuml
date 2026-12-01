/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2026, Arnaud Roques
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
 */
package net.sourceforge.plantuml.nio;

import java.util.Objects;

/**
 * A file a {@link FileLoader} delivers: its text, and the identifier the host
 * gives it.
 */
public final class LoadedFile {

	private final String id;
	private final String text;

	/**
	 * @param id   identifies the file for the host, typically its absolute path
	 *             or URI. It is handed back as <code>from</code> for the names
	 *             written in the file, and it is what the include strategies
	 *             compare, as it is.
	 * @param text the content of the file
	 */
	public LoadedFile(String id, String text) {
		if (Objects.requireNonNull(id, "id").isEmpty())
			throw new IllegalArgumentException("The identifier of a loaded file must not be empty");
		this.id = id;
		this.text = Objects.requireNonNull(text, "text");
	}

	public String getId() {
		return id;
	}

	public String getText() {
		return text;
	}

}
