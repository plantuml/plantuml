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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A {@code <TABLE>}: its rows of cells, with the horizontal and vertical
 * rules between them.
 */
public final class HtmlTable {

	private final HtmlAttributes attributes;
	private final HtmlFont font;
	private final List<List<HtmlCell>> rows = new ArrayList<List<HtmlCell>>();
	/** The rows that follow an {@code <HR/>}. */
	private final List<Integer> ruledRows = new ArrayList<Integer>();

	HtmlTable(HtmlAttributes attributes, HtmlFont font) {
		this.attributes = attributes;
		this.font = font;
	}

	void addRow(boolean afterRule) {
		if (afterRule)
			ruledRows.add(rows.size());
		rows.add(new ArrayList<HtmlCell>());
	}

	void addCell(HtmlCell cell) {
		rows.get(rows.size() - 1).add(cell);
	}

	public HtmlAttributes getAttributes() {
		return attributes;
	}

	public HtmlFont getFont() {
		return font;
	}

	public List<List<HtmlCell>> getRows() {
		return Collections.unmodifiableList(rows);
	}

	public boolean isRuledBefore(int row) {
		return ruledRows.contains(row);
	}

	/** All the cells, row by row. */
	public List<HtmlCell> getCells() {
		final List<HtmlCell> result = new ArrayList<HtmlCell>();
		for (List<HtmlCell> row : rows)
			result.addAll(row);
		return result;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("TABLE[");
		for (int i = 0; i < rows.size(); i++) {
			if (i > 0)
				sb.append(isRuledBefore(i) ? " -- " : " ");
			sb.append(rows.get(i));
		}
		return sb.append("]").toString();
	}

	// ------------------------------------------------------------------
	// Layout, set by HtmlBlock

	int rowCount;
	int columnCount;
	double border;
	double cellBorder;
	double cellPadding;
	double cellSpacing;
	double[] widths;
	double[] heights;
	/** The top of each row (and the bottom of the last one), once placed. */
	double[] rowTops;
	double width;
	double height;
	/** Position, relative to the top left corner of the label. */
	double x;
	double y;
	double boxWidth;
	double boxHeight;

}
