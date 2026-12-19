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
package net.sourceforge.plantuml.activitydiagram3.command;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

import net.sourceforge.plantuml.activitydiagram3.ActivityDiagram3;
import net.sourceforge.plantuml.activitydiagram3.ftile.BoxStyle;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.klimt.color.ColorParser;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.Colors;
import net.sourceforge.plantuml.klimt.color.NoSuchColorException;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.stereo.Stereogroup;
import net.sourceforge.plantuml.utils.LineLocation;
import net.sourceforge.plantuml.warning.Warning;

public class CommandRepeat3 extends SingleLineCommand2<ActivityDiagram3> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("#", "repeat");

	public CommandRepeat3() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandRepeat3.class.getName(), RegexLeaf.start(), //
				ColorParser.exp4(), //
				new RegexLeaf("repeat"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexConcat( //
						new RegexLeaf(":"), //
						new RegexLeaf(1, "LABEL", "(.*?)"), //
						new RegexLeaf(";"), //
						RegexLeaf.spaceZeroOrMore() //
				)), //
				Stereogroup.optionalStereogroup(), //
				RegexLeaf.end());
	}

	private static ColorParser color() {
		return ColorParser.simpleColor(ColorType.BACK);
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// 'repeat' opens a repeat loop, closed by 'repeat while (test)'. The
		// optional ':label;' is the activity drawn at the top of the loop,
		// where the backward edge comes back.
		sb.append("Starting a repeat loop");

		final String label = arg.get("LABEL", 0);
		if (label != null && label.isEmpty() == false)
			sb.append(", with the activity \"").append(label).append("\" at the top");

		final Stereogroup stereogroup = Stereogroup.build(arg);
		if (stereogroup.isEmpty() == false) {
			sb.append(", stereotyped ").append(arg.get("STEREOGROUP", 0));
			final BoxStyle style = stereogroup.getBoxStyle();
			if (style != BoxStyle.PLAIN)
				sb.append(" (box style: ").append(style.name().toLowerCase(Locale.ENGLISH)).append(")");
		}

		// Mirror the deprecation warning emitted by executeArg; note that the
		// leading color is parsed but no longer applied.
		if (arg.get("COLOR", 0) != null)
			sb.append(" (deprecated and ignored color syntax: write <<").append(arg.get("COLOR", 0))
					.append(">> at the end of the line)");

		return sb.toString();
	}

	@Override
	protected CommandExecutionResult executeArg(ActivityDiagram3 diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) throws NoSuchColorException {
		final Display label = Display.getWithNewlines(diagram.getPragma(), arg.get("LABEL", 0));
		final Stereogroup stereogroup = Stereogroup.build(arg);
		final BoxStyle boxStyle = stereogroup.getBoxStyle();

		if (arg.get("COLOR", 0) != null) {
			final String rawLabel = arg.get("LABEL", 0);
			final String repeat = rawLabel == null ? "repeat" : "repeat :" + rawLabel + ";";
			diagram.addWarning(new Warning("This syntax is deprecated and the color is ignored: write '" + repeat
					+ " <<" + arg.get("COLOR", 0) + ">>' instead of '" + arg.get("COLOR", 0) + ":" + repeat + "'"));
		}

		final Colors colors = stereogroup.getInnerColors(diagram.getSkinParam().getIHtmlColorSet());
		if (colors == null)
			return CommandExecutionResult.badColor();
		diagram.startRepeat(label, boxStyle, colors, stereogroup);

		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
