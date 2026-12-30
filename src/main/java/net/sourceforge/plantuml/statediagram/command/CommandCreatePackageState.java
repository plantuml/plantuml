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
package net.sourceforge.plantuml.statediagram.command;

import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.GroupType;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.classdiagram.command.CommandCreateClassMultilines;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.gantt.Failable;
import net.sourceforge.plantuml.klimt.color.ColorParser;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.Colors;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.plasma.Quark;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexOr;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.statediagram.StateDiagram;
import net.sourceforge.plantuml.stereo.Stereogroup;
import net.sourceforge.plantuml.stereo.Stereotag;
import net.sourceforge.plantuml.url.Url;
import net.sourceforge.plantuml.url.UrlBuilder;
import net.sourceforge.plantuml.url.UrlMode;
import net.sourceforge.plantuml.utils.LineLocation;

public class CommandCreatePackageState extends SingleLineCommand2<StateDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("state");

	public CommandCreatePackageState() {
		super(getRegexConcat());
	}

	@Override
	public boolean isEligibleFor(ParserPass pass) {
		return pass == ParserPass.ONE || pass == ParserPass.TWO || pass == ParserPass.THREE;
	}

	private static IRegex getRegexConcat() {
		return RegexConcat.build(CommandCreatePackageState.class.getName(), RegexLeaf.start(), //
				new RegexLeaf("state"), //
				RegexLeaf.spaceOneOrMore(), //
				new RegexOr(//
						new RegexConcat(//
								new RegexLeaf(1, "CODE1", "([%pLN_.]+)"), //
								RegexLeaf.spaceOneOrMore(), //
								new RegexLeaf("as"), //
								RegexLeaf.spaceOneOrMore(), //
								new RegexLeaf(1, "DISPLAY1", "[%g]([^%g]+)[%g]")), //
						new RegexConcat(//
								new RegexOptional(new RegexConcat( //
										new RegexLeaf(1, "DISPLAY2", "[%g]([^%g]+)[%g]"), //
										RegexLeaf.spaceOneOrMore(), //
										new RegexLeaf("as"), //
										RegexLeaf.spaceOneOrMore() //
								)), //
								new RegexLeaf(1, "CODE2", "([%pLN_.]+)"))), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf(4, "TAGS1", Stereotag.pattern() + "?"), //
				Stereogroup.optionalStereogroup(), //
				new RegexLeaf(4, "TAGS2", Stereotag.pattern() + "?"), //
				RegexLeaf.spaceZeroOrMore(), //
				UrlBuilder.OPTIONAL, //
				RegexLeaf.spaceZeroOrMore(), //
				color().getRegex(), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexLeaf(2, "LINECOLOR", "##(?:\\[(dotted|dashed|bold)\\])?(\\w+)?")),
				new RegexLeaf("(?:[%s]*\\{|[%s]+begin)"), RegexLeaf.end());
	}

	private static ColorParser color() {
		return ColorParser.simpleColor(ColorType.BACK);
	}

	private String getNotNull(RegexResult arg, String v1, String v2) {
		if (arg.get(v1, 0) == null)
			return arg.get(v2, 0);

		return arg.get(v1, 0);
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// 'state Name {' (or 'state Name begin') opens a composite state,
		// closed by '}'. The code and the display may be written in both
		// orders, hence the getNotNull lookups, like in executeArg.
		sb.append("Starting the composite state '").append(getNotNull(arg, "CODE1", "CODE2")).append("'");

		final String display = getNotNull(arg, "DISPLAY1", "DISPLAY2");
		if (display != null)
			sb.append(" displayed as \"").append(display).append("\"");

		final Stereogroup stereogroup = Stereogroup.build(arg);
		if (stereogroup.isEmpty() == false)
			sb.append(", stereotyped ").append(arg.get("STEREOGROUP", 0));

		// The stereotag may be written before or after the stereotypes
		// (TAGS1/TAGS2), hence the lazzy lookup, like in executeArg.
		final String tags = arg.getLazzy("TAGS", 0);
		if (tags != null && tags.isEmpty() == false)
			sb.append(", tagged ").append(tags);

		if (arg.get(UrlBuilder.URL_KEY, 0) != null)
			sb.append(", with a URL link");

		if (arg.get("COLOR", 0) != null)
			sb.append(", background color ").append(arg.get("COLOR", 0));

		// '##[style]color' sets the border style and color.
		if (arg.get("LINECOLOR", 1) != null)
			sb.append(", line color ").append(arg.get("LINECOLOR", 1));

		if (arg.get("LINECOLOR", 0) != null)
			sb.append(", line style ").append(arg.get("LINECOLOR", 0));

		return sb.toString();
	}

	@Override
	protected CommandExecutionResult executeArg(StateDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final String idShort = getNotNull(arg, "CODE1", "CODE2");
		final Failable<Quark<Entity>> safe = diagram.quarkInContextSafe(true, idShort);
		if (safe.isFail() || diagram.ensureParentState(location, safe.get()) == false)
			return CommandExecutionResult.error("The state " + idShort + " cannot be used here.");

		final Quark<Entity> quark = safe.get();

		final String display = getNotNull(arg, "DISPLAY1", "DISPLAY2");

		diagram.gotoGroup(location, quark,
				Display.getWithNewlines(diagram.getPragma(), display == null ? quark.getName() : display),
				GroupType.STATE);
		final Entity p = diagram.getCurrentGroup();
		if (display != null)
			p.setDisplay(Display.getWithNewlines(diagram.getPragma(), display));

		final Stereogroup stereogroup = Stereogroup.build(arg);
		p.setStereotype(stereogroup.buildStereotype());

		final String urlString = arg.get(UrlBuilder.URL_KEY, 0);
		if (urlString != null) {
			final UrlBuilder urlBuilder = new UrlBuilder(diagram.getSkinParam().getValue("topurl"), UrlMode.STRICT);
			final Url url = urlBuilder.getUrl(urlString);
			p.addUrl(url);
		}

		final HColorSet colorSet = diagram.getSkinParam().getIHtmlColorSet();
		Colors colors = color().getColor(arg, colorSet);
		if (colors == null)
			return CommandExecutionResult.badColor();
		final String s = arg.get("LINECOLOR", 1);

		final HColor lineColor = s == null ? null : colorSet.getColorOrNull(s);
		if (s != null && lineColor == null)
			return CommandExecutionResult.badColor();
		if (lineColor != null)
			colors = colors.add(ColorType.LINE, lineColor);

		if (arg.get("LINECOLOR", 0) != null)
			colors = colors.addLegacyStroke(arg.get("LINECOLOR", 0));

		final Colors innerColors = stereogroup.getInnerColors(colorSet);
		if (innerColors == null)
			return CommandExecutionResult.badColor();
		colors = colors.mergeWith(innerColors);

		p.setColors(colors);

		CommandCreateClassMultilines.addTags(p, arg.getLazzy("TAGS", 0));

		return CommandExecutionResult.ok();
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
