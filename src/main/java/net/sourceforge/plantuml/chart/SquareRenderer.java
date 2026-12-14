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
package net.sourceforge.plantuml.chart;

import java.util.ArrayList;
import java.util.List;

import net.sourceforge.plantuml.klimt.UStroke;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.URectangle;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleQueries;

/**
 * Draws a square pie (a waffle chart): a grid of 10 x 10 cells, each slice taking a number
 * of cells proportional to its share. The cells are filled in the order of the values, row
 * by row from the top left. The names, with what "labels" and "percent" ask, are written
 * in the legend, on the right unless another position is given.
 */
public class SquareRenderer {

	private static final int SIDE = 10;
	private static final double CELL = 26;
	private static final double GAP = 2;
	private static final double MARGIN = 20;
	private static final double LEGEND_MARGIN = 20;

	private final ISkinParam skinParam;
	private final PieChart pie;
	private final ChartDiagram.LegendPosition legendPosition;
	private final Style style;
	private final List<HColor> colors = new ArrayList<>();
	private final int[] cells;

	public SquareRenderer(ISkinParam skinParam, PieChart pie) {
		this.skinParam = skinParam;
		this.pie = pie;
		this.legendPosition = pie.getLegendPosition() == ChartDiagram.LegendPosition.NONE
				? ChartDiagram.LegendPosition.RIGHT
				: pie.getLegendPosition();
		this.style = ChartRenderer.getSeriesStyle(skinParam, StyleQueries.CHARTDIAG_SQUARE, pie.getSeries());
		for (PieChart.Slice slice : pie.getSlices()) {
			HColor color = pie.getSeries().getItemColor(slice.getIndex());
			if (color == null)
				color = ChartRenderer.getDefaultColor(skinParam, slice.getIndex());
			colors.add(color);
		}
		this.cells = getCells(pie, SIDE * SIDE);
	}

	/**
	 * The number of cells of each slice, out of the given count, by the largest remainder
	 * method: each slice first gets the whole part of its share, and the cells left go to the
	 * largest fractional parts, the first slice winning a tie. A slice can get no cell.
	 */
	public static int[] getCells(PieChart pie, int count) {
		final List<PieChart.Slice> slices = pie.getSlices();
		final int[] result = new int[slices.size()];
		final double[] remainders = new double[slices.size()];
		int left = count;
		for (int i = 0; i < slices.size(); i++) {
			final double share = count * slices.get(i).getValue() / pie.getTotal();
			result[i] = (int) Math.floor(share);
			remainders[i] = share - result[i];
			left -= result[i];
		}
		for (; left > 0; left--) {
			int best = 0;
			for (int i = 1; i < slices.size(); i++)
				if (remainders[i] > remainders[best])
					best = i;
			result[best]++;
			remainders[best] = -1;
		}
		return result;
	}

	private ChartLegendBlock getLegend() {
		final ChartLegendBlock legend = new ChartLegendBlock(skinParam, legendPosition);
		final List<PieChart.Slice> slices = pie.getSlices();
		for (int i = 0; i < slices.size(); i++) {
			final String name = slices.get(i).getName();
			final String label = pie.getLabel(slices.get(i));
			if (name != null && label != null)
				legend.add(name + " " + label, colors.get(i));
			else if (name != null || label != null)
				legend.add(name != null ? name : label, colors.get(i));
		}
		return legend;
	}

	private static double gridSize() {
		return SIDE * CELL + (SIDE - 1) * GAP;
	}

	public XDimension2D calculateDimension(StringBounder stringBounder) {
		double width = gridSize() + 2 * MARGIN;
		double height = gridSize() + 2 * MARGIN;
		final XDimension2D legend = getLegend().calculateDimension(stringBounder);
		if (legendPosition == ChartDiagram.LegendPosition.LEFT || legendPosition == ChartDiagram.LegendPosition.RIGHT) {
			width += legend.getWidth() + LEGEND_MARGIN;
			height = Math.max(height, legend.getHeight() + 2 * MARGIN);
		} else {
			height += legend.getHeight() + LEGEND_MARGIN;
			width = Math.max(width, legend.getWidth() + 2 * MARGIN);
		}
		return new XDimension2D(width, height);
	}

	public void drawU(UGraphic ug) {
		final StringBounder stringBounder = ug.getStringBounder();
		final XDimension2D dim = calculateDimension(stringBounder);
		final ChartLegendBlock legend = getLegend();
		final XDimension2D legendDim = legend.calculateDimension(stringBounder);
		final double boxSize = gridSize() + 2 * MARGIN;

		// Where the box of the grid starts, the legend being on one of its sides
		double boxX = (dim.getWidth() - boxSize) / 2;
		double boxY = (dim.getHeight() - boxSize) / 2;
		final double legendX;
		final double legendY;
		switch (legendPosition) {
		case LEFT:
			boxX = legendDim.getWidth() + LEGEND_MARGIN;
			legendX = MARGIN;
			legendY = (dim.getHeight() - legendDim.getHeight()) / 2;
			break;
		case RIGHT:
			boxX = 0;
			legendX = boxSize - MARGIN + LEGEND_MARGIN;
			legendY = (dim.getHeight() - legendDim.getHeight()) / 2;
			break;
		case TOP:
			boxY = legendDim.getHeight() + LEGEND_MARGIN;
			legendX = (dim.getWidth() - legendDim.getWidth()) / 2;
			legendY = MARGIN;
			break;
		default:
			boxY = 0;
			legendX = (dim.getWidth() - legendDim.getWidth()) / 2;
			legendY = boxSize - MARGIN + LEGEND_MARGIN;
			break;
		}
		legend.drawU(ug.apply(new UTranslate(legendX, legendY)));
		drawCells(ug.apply(new UTranslate(boxX + MARGIN, boxY + MARGIN)));
	}

	private void drawCells(UGraphic ug) {
		final HColor lineColor = style.value(PName.LineColor).asColor(skinParam.getIHtmlColorSet());
		final double thickness = style.value(PName.LineThickness).asDouble();
		int cell = 0;
		for (int i = 0; i < cells.length; i++) {
			final HColor color = colors.get(i);
			final UGraphic ugCell = ug.apply(color.bg()).apply(lineColor == null ? color : lineColor)
					.apply(UStroke.withThickness(thickness));
			for (int j = 0; j < cells[i]; j++, cell++) {
				final double x = (cell % SIDE) * (CELL + GAP);
				final double y = (cell / SIDE) * (CELL + GAP);
				ugCell.apply(new UTranslate(x, y)).draw(URectangle.build(CELL, CELL));
			}
		}
	}

}
