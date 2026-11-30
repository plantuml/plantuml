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

/**
 * A {@code <TD>}: a text, a nested table, or nothing.
 */
public final class HtmlCell {

	private final HtmlAttributes attributes;
	private HtmlText text;
	private HtmlTable table;
	private boolean ruledBefore;

	HtmlCell(HtmlAttributes attributes) {
		this.attributes = attributes;
	}

	void setText(HtmlText text) {
		this.text = text;
	}

	void setTable(HtmlTable table) {
		this.table = table;
	}

	void setRuledBefore() {
		this.ruledBefore = true;
	}

	public HtmlAttributes getAttributes() {
		return attributes;
	}

	/** The text of the cell, or {@code null}. */
	public HtmlText getText() {
		return text;
	}

	/** The nested table of the cell, or {@code null}. */
	public HtmlTable getTable() {
		return table;
	}

	/** {@code true} when the cell follows a {@code <VR/>}. */
	public boolean isRuledBefore() {
		return ruledBefore;
	}

	public int getColspan() {
		return span("COLSPAN");
	}

	public int getRowspan() {
		return span("ROWSPAN");
	}

	private int span(String name) {
		final Double value = attributes.getNumber(name);
		if (value == null || value < 1)
			return 1;
		return (int) Math.min(65535, Math.round(value));
	}

	@Override
	public String toString() {
		final String content = table != null ? table.toString() : text != null ? "'" + text + "'" : "";
		return (ruledBefore ? "| " : "") + "TD(" + content + ")";
	}

	// ------------------------------------------------------------------
	// Layout, set by HtmlBlock

	int row;
	int column;
	double border;
	double padding;
	double width;
	double height;
	/** Position, relative to the top left corner of the label. */
	double x;
	double y;
	double boxWidth;
	double boxHeight;

}
