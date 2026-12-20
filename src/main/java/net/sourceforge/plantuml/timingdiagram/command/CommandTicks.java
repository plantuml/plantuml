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
package net.sourceforge.plantuml.timingdiagram.command;

import java.util.Collection;

import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.regex.FirstTokens;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOr;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.timingdiagram.AbstractNumericPlayer;
import net.sourceforge.plantuml.timingdiagram.Player;
import net.sourceforge.plantuml.timingdiagram.TimingDiagram;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandTicks extends SingleLineCommand2<TimingDiagram> {

	public CommandTicks() {
		super(getRegexConcat());
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FirstTokens.ANYTHING;
	}

	private static IRegex getRegexConcat() {
		return RegexConcat.build(CommandTicks.class.getName(), RegexLeaf.start(), //
				new RegexLeaf(1, "PLAYER", "([%pLN_.@]+)"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf("ticks"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexOr(new RegexLeaf("every"),
						new RegexConcat(new RegexLeaf("num"), RegexLeaf.spaceOneOrMore(), new RegexLeaf("on"),
								RegexLeaf.spaceOneOrMore(), new RegexLeaf("multiple"))),
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf(1, "NUM", "([0-9]+)"), //
				RegexLeaf.end());
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final String code = arg.get("PLAYER", 0);
		final String num = arg.get("NUM", 0);
		// executeArg fails when no player exists with this code
		// The tick interval is applied only when the player is analog; it is silently ignored otherwise
		return "Setting the tick interval of player '" + code + "' to " + num;
	}

	@Override
	final protected CommandExecutionResult executeArg(TimingDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final String code = arg.get("PLAYER", 0);
		final Player player = diagram.getPlayer(code);
		if (player == null) {
			return CommandExecutionResult.error("No such participant " + code);
		}
		if (player instanceof AbstractNumericPlayer) {
			// -1 when too large for an int
			final int ticks = NumberParser.parseInt(arg.get("NUM", 0), -1);
			if (ticks == -1)
				return CommandExecutionResult.error("Invalid number \"" + arg.get("NUM", 0) + "\"");
			// The ticks are the multiples of this number, so 0 crashed with a division by zero
			if (ticks == 0)
				return CommandExecutionResult.error("The tick interval must be greater than 0");
			((AbstractNumericPlayer) player).setTicks(ticks);
		}
		return CommandExecutionResult.ok();
	}

}
