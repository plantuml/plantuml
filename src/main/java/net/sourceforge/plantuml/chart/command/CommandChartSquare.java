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
package net.sourceforge.plantuml.chart.command;

import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.chart.ChartDiagram;
import net.sourceforge.plantuml.chart.ChartSeries;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.utils.LineLocation;

/**
 * A square pie (a waffle chart): a pie drawn as a grid of 10 x 10 cells, written like a pie
 * (see {@link CommandChartPie}):
 * <pre>
 * square "Air" [Nitrogen: 78, Oxygen: 21, Argon: 1] labels percent
 * </pre>
 * Options, in any order: "labels" shows the value of each slice, "percent" its share, both
 * in the legend. "donut" is refused.
 */
public class CommandChartSquare extends SingleLineCommand2<ChartDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("square");

	public CommandChartSquare() {
		super(false, getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandChartSquare.class.getName(), RegexLeaf.start(), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("square"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexLeaf(1, "STEREO", "(\\<\\<.+?\\>\\>)")), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(ChartSeriesName.regex("labels", "percent", "donut")), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexLeaf(1, "DATA", ChartDataItems.BRACKETED)), //
				new RegexLeaf(1, "OPTIONS", "((?:[%s]+(?:labels|percent|donut(?:[%s]+[0-9.]+%)?))*)"), //
				RegexLeaf.spaceZeroOrMore(), //
				RegexLeaf.end());
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		return null;
	}

	@Override
	protected CommandExecutionResult executeArg(ChartDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final String stereo = arg.get("STEREO", 0);
		final String name = ChartSeriesName.get(arg);
		final String rawData = arg.get("DATA", 0);
		final ChartDataItems data = ChartDataItems.parse(rawData,
				diagram.getSkinParam().getIHtmlColorSet());
		if (data.getError() != null)
			return CommandExecutionResult.error(data.getError());

		final ChartSeries series = new ChartSeries(name, ChartSeries.SeriesType.PIE, data.getValues());
		series.setSquare(true);
		data.applyTo(series);
		if (stereo != null)
			series.setStereotype(Stereotype.build(stereo));

		final String options = arg.get("OPTIONS", 0);
		if (options != null)
			for (String word : StringUtils.trin(options).split("[\\s ]+")) {
				if (word.equals("labels"))
					series.setShowLabels(true);
				else if (word.equals("percent"))
					series.setShowPercent(true);
				else if (word.equals("donut"))
					return CommandExecutionResult.error("\"donut\" cannot be used with \"square\"");
			}

		if (rawData == null)
			return diagram.openSeries(series);
		return diagram.addSeries(series);
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
