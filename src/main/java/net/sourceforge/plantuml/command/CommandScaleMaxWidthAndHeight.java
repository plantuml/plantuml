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

import net.sourceforge.plantuml.ScaleMaxWidthAndHeight;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.core.AbstractDiagram;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandScaleMaxWidthAndHeight extends SingleLineCommand2<AbstractDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("scale");

	public static final CommandScaleMaxWidthAndHeight ME = new CommandScaleMaxWidthAndHeight();

	private CommandScaleMaxWidthAndHeight() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandScaleMaxWidthAndHeight.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("scale"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf("max"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf(1, "WIDTH", "([0-9.]+)"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("[*x]"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf(1, "HEIGHT", "([0-9.]+)"), RegexLeaf.end()); //
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		// 'scale max WxH' shrinks the final image if needed so that it fits
		// within W x H pixels, keeping its aspect ratio (it never enlarges it).
		return "Limiting the size of the diagram to " + arg.get("WIDTH", 0) + " x " + arg.get("HEIGHT", 0) + " pixels";
	}

	@Override
	protected CommandExecutionResult executeArg(AbstractDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final double width = NumberParser.parseDouble(arg.get("WIDTH", 0), Double.NaN);
		if (Double.isNaN(width))
			return CommandExecutionResult.error("Invalid number \"" + arg.get("WIDTH", 0) + "\"");
		final double height = NumberParser.parseDouble(arg.get("HEIGHT", 0), Double.NaN);
		if (Double.isNaN(height))
			return CommandExecutionResult.error("Invalid number \"" + arg.get("HEIGHT", 0) + "\"");
		diagram.setScale(new ScaleMaxWidthAndHeight(width, height));
		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
