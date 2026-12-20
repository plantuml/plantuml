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
package net.sourceforge.plantuml.command;

import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.TitledDiagram;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandPage extends SingleLineCommand2<TitledDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("page");

	public static final CommandPage ME = new CommandPage();

	private CommandPage() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandPage.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("page"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf(1, "NB1", "(\\d+)"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("x*"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf(1, "NB2", "(\\d+)"), RegexLeaf.end()); //
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// 'page 2x3' splits the diagram into a grid of pages, here 2
		// horizontally and 3 vertically.
		final String horizontal = arg.get("NB1", 0);
		final String vertical = arg.get("NB2", 0);
		sb.append("Splitting the diagram into ").append(horizontal).append(" x ").append(vertical).append(" pages (")
				.append(horizontal).append(" horizontally, ").append(vertical).append(" vertically)");

		if (horizontal.matches("0+") || vertical.matches("0+"))
			sb.append(" (rejected at execution: arguments must be positive)");

		return sb.toString();
	}

	@Override
	protected CommandExecutionResult executeArg(TitledDiagram system, LineLocation location, RegexResult arg,
			ParserPass currentPass) {

		// -1 when a number is too large for an int
		final int horizontal = NumberParser.parseInt(arg.get("NB1", 0), -1);
		final int vertical = NumberParser.parseInt(arg.get("NB2", 0), -1);
		if (horizontal == -1 || vertical == -1)
			return CommandExecutionResult.error("Invalid number");
		if (horizontal <= 0 || vertical <= 0)
			return CommandExecutionResult.error("Argument must be positive");

		system.setSplitPagesHorizontal(horizontal);
		system.setSplitPagesVertical(vertical);
		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
