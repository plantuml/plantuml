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
package net.sourceforge.plantuml.sequencediagram.command;

import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.sequencediagram.SequenceDiagram;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandAutoNewpage extends SingleLineCommand2<SequenceDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("autonewpage");

	public CommandAutoNewpage() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandAutoNewpage.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("autonewpage"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf(1, "VALUE", "(\\d+)"), RegexLeaf.end()); //
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		// Intent: start a new page automatically every VALUE messages. Note
		// that SequenceDiagram.setAutonewpage() is currently a no-op, so this
		// command is parsed but has no effect on the rendering.
		final String value = arg.get("VALUE", 0);
		return "Requesting a new page automatically every " + value
				+ " messages (currently ignored by the rendering engine)";
	}

	@Override
	protected CommandExecutionResult executeArg(SequenceDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final Integer value = NumberParser.parseIntOrNull(arg.get("VALUE", 0));
		if (value == null)
			return CommandExecutionResult.error("Invalid number \"" + arg.get("VALUE", 0) + "\"");
		diagram.setAutonewpage(value);
		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
