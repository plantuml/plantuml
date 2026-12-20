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

import net.sourceforge.plantuml.ScaleSimple;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.core.AbstractDiagram;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandScale extends SingleLineCommand2<AbstractDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("scale");

	public static final CommandScale ME = new CommandScale();

	private CommandScale() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandScale.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("scale"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf(1, "SCALE", "([0-9.]+)"), //
				new RegexOptional( //
						new RegexConcat( //
								RegexLeaf.spaceZeroOrMore(), //
								new RegexLeaf("/"), //
								RegexLeaf.spaceZeroOrMore(), //
								new RegexLeaf(1, "DIV", "([0-9.]+)") //
						)), RegexLeaf.end()); //
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// 'scale 1.5' or 'scale 2/3' multiplies the size of the final image.
		final String scale = arg.get("SCALE", 0);
		final String div = arg.get("DIV", 0);
		sb.append("Scaling the diagram by a factor of ").append(scale);
		if (div != null)
			sb.append(" / ").append(div);

		// Zero is detected on the raw strings, to mirror the validation of
		// executeArg without risking a NumberFormatException here.
		if (scale.matches("[0.]+") || (div != null && div.matches("[0.]+")))
			sb.append(" (rejected at execution: scale cannot be zero)");

		return sb.toString();
	}

	@Override
	protected CommandExecutionResult executeArg(AbstractDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		// "1.2.3" goes through the regex
		double scale = NumberParser.parseDouble(arg.get("SCALE", 0), Double.NaN);
		if (Double.isNaN(scale))
			return CommandExecutionResult.error("Invalid number \"" + arg.get("SCALE", 0) + "\"");
		if (scale == 0)
			return CommandExecutionResult.error("Scale cannot be zero");

		if (arg.get("DIV", 0) != null) {
			final double div = NumberParser.parseDouble(arg.get("DIV", 0), Double.NaN);
			if (Double.isNaN(div))
				return CommandExecutionResult.error("Invalid number \"" + arg.get("DIV", 0) + "\"");
			if (div == 0)
				return CommandExecutionResult.error("Scale cannot be zero");

			scale /= div;
		}
		diagram.setScale(new ScaleSimple(scale));
		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
