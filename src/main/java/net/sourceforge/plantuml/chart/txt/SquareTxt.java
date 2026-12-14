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
package net.sourceforge.plantuml.chart.txt;

import java.util.ArrayList;
import java.util.List;

import net.sourceforge.plantuml.chart.PieChart;
import net.sourceforge.plantuml.chart.SquareRenderer;

/**
 * A square pie drawn as text: a grid of 10 x 10 cells, with the same number of cells per
 * slice and the same order as the graphic one (see {@link SquareRenderer}), and its legend
 * on the right. A cell is two characters wide, so that the grid looks square.
 */
final class SquareTxt {

	private static final int SIDE = 10;
	private static final String LEGEND_GAP = "    ";

	private SquareTxt() {
	}

	static List<String> getLines(PieChart pie, TxtCharset charset) {
		final int[] cells = SquareRenderer.getCells(pie, SIDE * SIDE);

		final StringBuilder grid = new StringBuilder();
		for (int i = 0; i < cells.length; i++)
			for (int j = 0; j < cells[i]; j++)
				grid.append(charset.squareFill(i)).append(charset.squareFill(i));

		final List<String> legend = getLegend(pie, charset);
		final int top = Math.max(0, (SIDE - legend.size()) / 2);
		final int rows = Math.max(SIDE, top + legend.size());
		final String empty = String.format("%" + (2 * SIDE) + "s", "");

		final List<String> result = new ArrayList<>();
		for (int row = 0; row < rows; row++) {
			String line = row < SIDE ? grid.substring(2 * SIDE * row, 2 * SIDE * (row + 1)) : empty;
			final int entry = row - top;
			if (entry >= 0 && entry < legend.size())
				line += LEGEND_GAP + legend.get(entry);
			result.add(CharGrid.rtrim(line));
		}
		return result;
	}

	// One line per slice: its fill, its name, then what "labels" and "percent" ask for,
	// in aligned columns. A slice without cells is listed too
	private static List<String> getLegend(PieChart pie, TxtCharset charset) {
		final List<PieChart.Slice> slices = pie.getSlices();
		final List<String> names = new ArrayList<>();
		final List<String> labels = new ArrayList<>();
		int nameWidth = 0;
		int labelWidth = 0;
		for (PieChart.Slice slice : slices) {
			final String name = slice.getName() == null ? Integer.toString(slice.getIndex() + 1) : slice.getName();
			final String label = pie.getLabel(slice);
			names.add(name);
			labels.add(label);
			nameWidth = Math.max(nameWidth, name.length());
			if (label != null)
				labelWidth = Math.max(labelWidth, label.length());
		}

		final List<String> result = new ArrayList<>();
		for (int i = 0; i < slices.size(); i++) {
			final StringBuilder sb = new StringBuilder();
			sb.append(charset.squareFill(i)).append(' ').append(names.get(i));
			if (labels.get(i) != null) {
				pad(sb, nameWidth - names.get(i).length() + 2);
				pad(sb, labelWidth - labels.get(i).length());
				sb.append(labels.get(i));
			}
			result.add(sb.toString());
		}
		return result;
	}

	private static void pad(StringBuilder sb, int count) {
		for (int i = 0; i < count; i++)
			sb.append(' ');
	}
}
