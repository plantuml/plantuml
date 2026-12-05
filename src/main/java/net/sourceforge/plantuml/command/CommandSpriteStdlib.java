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

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.TitledDiagram;
import net.sourceforge.plantuml.klimt.sprite.Sprite;
import net.sourceforge.plantuml.preproc.Stdlib;
import net.sourceforge.plantuml.preproc.StdlibSpriteMissing;
import net.sourceforge.plantuml.preproc.StdlibSpritesTeaVM;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.utils.LineLocation;

public class CommandSpriteStdlib extends SingleLineCommand2<TitledDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("sprite");

	public static final CommandSpriteStdlib ME = new CommandSpriteStdlib();

	private CommandSpriteStdlib() {
		super(getRegexConcat());
	}

	private static IRegex getRegexConcat() {
		return RegexConcat.build(CommandSpriteStdlib.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("sprite"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexLeaf("\\$"), //
				new RegexLeaf(1, "NAME", "([-%pLN_]+)"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf(2, "STDLIB", "#([^#]+)#([^%s]+)"), //
				RegexLeaf.end());
	}

	@Override
	protected CommandExecutionResult executeArg(TitledDiagram system, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		try {
			final String exportedName = arg.get("STDLIB", 1);
			final String name = arg.get("NAME", 0);
			if (TeaVM.isTeaVM() && TeaVM.isC() == false) {
				final Sprite sprite = StdlibSpritesTeaVM.sprite(system.getSkinParam().getPathSystem(),
						arg.get("STDLIB", 0), exportedName);
				if (sprite == null)
					return CommandExecutionResult.error("Cannot read sprite library " + arg.get("STDLIB", 0));
				system.addSprite(name, sprite);
				return CommandExecutionResult.ok();
			}
			final Stdlib lib = Stdlib.retrieve(arg.get("STDLIB", 0));
			Sprite sprite = lib.readSprite(exportedName);
			if (sprite == null)
				sprite = new StdlibSpriteMissing("#" + lib.getName() + "#" + exportedName);

			system.addSprite(name, sprite);
		} catch (IOException e) {
			return CommandExecutionResult.error("Cannot read sprite " + e.toString());
		}
		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
