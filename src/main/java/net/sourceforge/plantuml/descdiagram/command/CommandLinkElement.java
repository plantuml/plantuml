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
 * Contribution :  Hisashi Miyashita
 *
 */
package net.sourceforge.plantuml.descdiagram.command;

import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.LeafType;
import net.sourceforge.plantuml.abel.Link;
import net.sourceforge.plantuml.abel.LinkArg;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.classdiagram.command.CommandLinkClass;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.decoration.LinkDecor;
import net.sourceforge.plantuml.decoration.LinkType;
import net.sourceforge.plantuml.decoration.symbol.USymbol;
import net.sourceforge.plantuml.decoration.symbol.USymbols;
import net.sourceforge.plantuml.descdiagram.DescriptionDiagram;
import net.sourceforge.plantuml.klimt.color.ColorParser;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.Colors;
import net.sourceforge.plantuml.klimt.color.NoSuchColorException;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.plasma.Quark;
import net.sourceforge.plantuml.regex.FirstTokens;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.skin.ActorStyle;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.stereo.StereotypePattern;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.utils.Direction;
import net.sourceforge.plantuml.utils.LineLocation;

public class CommandLinkElement extends SingleLineCommand2<DescriptionDiagram> {

	// 'nonode' must be listed before 'node' isn't required (regex alternation
	// tries every branch at each position), but it must be listed *somewhere*:
	// without its own branch, a bare 'node' alternative never matches it (the
	// third character mismatches: 'd' vs 'n'), so it fails to parse at all
	// rather than being treated as a per-transition opt-out of node style.
	private static final String KEY1 = "dotted|dashed|plain|bold|hidden|norank|single|node|nonode|thickness=\\d+";
	private static final String UBREX_KEY1 = "dotted┇dashed┇plain┇bold┇hidden┇norank┇single┇node┇nonode┇thickness=〇+〴d";

	private static final String KEY2 = ",dotted|,dashed|,plain|,bold|,hidden|,norank|,single|,node|,nonode|,thickness=\\d+";
	private static final String UBREX_KEY2 = ",dotted┇,dashed┇,plain┇,bold┇,hidden┇,norank┇,single┇,node┇,nonode┇,thickness=〇+〴d";

	public static final String LINE_STYLE = "(?:#\\w+|" + CommandLinkElement.KEY1 + ")(?:,#\\w+|"
			+ CommandLinkElement.KEY2 + ")*";
	public static final String UBREX_LINE_STYLE = "【 #〇+〴w ┇" + CommandLinkElement.UBREX_KEY1 + "】 〇*【 ,#〇+〴w ┇"
			+ CommandLinkElement.UBREX_KEY2 + "】";

	private static final String LINE_STYLE_MULTIPLES = LINE_STYLE + "(?:(?:;" + LINE_STYLE + ")*)";
	public static final String STYLE_COLORS_MULTIPLES = "-\\[(" + LINE_STYLE_MULTIPLES + "*)\\]->";

	public CommandLinkElement() {
		super(getRegexConcat());
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FirstTokens.ANYTHING;
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandLinkElement.class.getName(), RegexLeaf.start(), //
				getGroup("ENT1"), //

				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexLeaf(1, "FIRST_LABEL", "[%g]([^%g]+)[%g]")), //
				RegexLeaf.spaceZeroOrMore(), //
//				new RegexOptional(new RegexLeaf("STEREO1", "(\\<\\<.*\\>\\>)")), //
//				RegexLeaf.spaceZeroOrMore(), //

				new RegexLeaf(1, "HEAD1", LinkDecor.getRegexDecors1()), //
				new RegexLeaf(1, "BODY1", "([-=.~]+)"), //
				new RegexLeaf(1, "ARROW_STYLE1", "(?:\\[(" + LINE_STYLE_MULTIPLES + ")\\])?"), //
				new RegexOptional(
						new RegexLeaf(1, "DIRECTION", "(left|right|up|down|le?|ri?|up?|do?)(?=[-=.~0()\\[])")), //
				new RegexOptional(new RegexLeaf(1, "INSIDE", "(0|\\(0\\)|\\(0|0\\))(?=[-=.~])")), //
				new RegexLeaf(1, "ARROW_STYLE2", "(?:\\[(" + LINE_STYLE + ")\\])?"), //
				new RegexLeaf(1, "BODY2", "([-=.~]*)"), //
				new RegexLeaf(1, "HEAD2", LinkDecor.getRegexDecors2()), //

				RegexLeaf.spaceZeroOrMore(), //
				new RegexOptional(new RegexLeaf(1, "SECOND_LABEL", "[%g]([^%g]+)[%g]")), //
				RegexLeaf.spaceZeroOrMore(), //

				getGroup("ENT2"), //
				RegexLeaf.spaceZeroOrMore(), //
//				new RegexOptional(new RegexLeaf("STEREO2", "(\\<\\<.*\\>\\>)")), //
//				RegexLeaf.spaceZeroOrMore(), //

				color().getRegex(), //
				StereotypePattern.optional("STEREOTYPE"), //
				new RegexLeaf(1, "LABEL_LINK", "(?::[%s]*(.+))?"), //
				RegexLeaf.end());
	}

	private static ColorParser color() {
		return ColorParser.simpleColor(ColorType.LINE);
	}

	private String getHead(RegexResult arg, final String key) {
		String result = arg.get(key, 0);
		result = trimAndLowerCase(result);
		return result.replace("_", "");
	}

	private LinkType getLinkType(RegexResult arg) {
		final String head1 = getHead(arg, "HEAD1");
		final String head2 = getHead(arg, "HEAD2");
		final LinkDecor d1 = LinkDecor.lookupDecors1(head1);
		final LinkDecor d2 = LinkDecor.lookupDecors2(head2);

		LinkType result = new LinkType(d2, d1);
		final String queue = getQueue(arg);
		if (queue.contains("."))
			result = result.goDashed();
		else if (queue.contains("~"))
			result = result.goDotted();
		else if (queue.contains("="))
			result = result.goBold();

		final String middle = arg.get("INSIDE", 0);
		if ("0".equals(middle))
			result = result.withMiddleCircle();
		else if ("0)".equals(middle))
			result = result.withMiddleCircleCircled1();
		else if ("(0".equals(middle))
			result = result.withMiddleCircleCircled2();
		else if ("(0)".equals(middle))
			result = result.withMiddleCircleCircled();

		return result;
	}

	private static String trimAndLowerCase(String s) {
		if (s == null)
			return "";

		return StringUtils.goLowerCase(StringUtils.trin(s));
	}

	private Direction getDirection(RegexResult arg) {
		final String dir = arg.get("DIRECTION", 0);
		if (dir == null) {
			return StringUtils.getQueueDirection(getQueue(arg));
			// return Direction.DOWN;
		}
		return StringUtils.getQueueDirection(dir);
	}

	private String getQueue(RegexResult arg) {
		return arg.get("BODY1", 0) + arg.get("BODY2", 0);
	}

	private static RegexLeaf getGroup(String name) {
		return new RegexLeaf(1, name, "(" + //
				"[%pLN_.]+" + //
				"|" + //
				"[%g][^%g]+[%g]" + //
				"|" + //
				"\\(\\)[%s]*[%pLN_.]+" + //
				"|" + //
				"\\(\\)[%s]*[%g][^%g]+[%g]" + //
				"|" + //
				":[^:]+:/?" + //
				"|" + //
				"(?!\\[\\*\\])\\[[^\\[\\]]+\\]" + //
				"|" + //
				"\\((?!\\*\\))[^)]+\\)/?" + //
				")");
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// Draws a link between two elements, created when needed with a shape
		// deduced from the notation, like in getDummy(): '()x' is an
		// interface, '(x)' a usecase, ':x:' an actor, '[x]' a component, and a
		// trailing '/' selects the business variant.
		sb.append("Drawing ").append(CommandLinkClass.describeRelation(getHead(arg, "HEAD1"), getHead(arg, "HEAD2")))
				.append(" between ").append(describeEndpoint(arg.get("ENT1", 0))).append(" and ")
				.append(describeEndpoint(arg.get("ENT2", 0)));

		// Mirror getLinkType: '.' makes the line dashed, '~' dotted and '='
		// bold.
		final String queue = getQueue(arg);
		if (queue.contains("."))
			sb.append(", dashed");
		else if (queue.contains("~"))
			sb.append(", dotted");
		else if (queue.contains("="))
			sb.append(", bold");

		final String direction = arg.get("DIRECTION", 0);
		if (direction != null && direction.isEmpty() == false)
			sb.append(", oriented ").append(describeDirection(direction));

		if (arg.get("INSIDE", 0) != null)
			sb.append(", with a middle circle");

		// The 'node' keyword in the style asks for the label to be drawn as an
		// intermediate entity (see shouldUseNodeStyle).
		final String style = arg.getLazzy("ARROW_STYLE", 0);
		if (style != null) {
			sb.append(", with style '").append(style).append("'");
			if (containsNodeKeyword(style))
				sb.append(" (the label is drawn as an intermediate node)");
		}

		final String firstLabel = arg.get("FIRST_LABEL", 0);
		if (firstLabel != null)
			sb.append(", label \"").append(firstLabel).append("\" on the first end");

		final String secondLabel = arg.get("SECOND_LABEL", 0);
		if (secondLabel != null)
			sb.append(", label \"").append(secondLabel).append("\" on the second end");

		final String label = arg.get("LABEL_LINK", 0);
		if (label != null)
			sb.append(", labelled \"").append(label).append("\"");

		if (arg.get("COLOR", 0) != null)
			sb.append(", line color ").append(arg.get("COLOR", 0));

		if (arg.get("STEREOTYPE", 0) != null)
			sb.append(", stereotype ").append(arg.get("STEREOTYPE", 0));

		return sb.toString();
	}

	private String describeEndpoint(String ent) {
		if (ent.startsWith("()")) {
			final String name = StringUtils
					.eventuallyRemoveStartingAndEndingDoubleQuote(StringUtils.trin(ent.substring(2)));
			return "the interface '" + name + "'";
		}

		final char codeChar = ent.length() > 2 ? ent.charAt(0) : 0;
		final boolean endWithSlash = ent.endsWith("/");
		if (codeChar == '(') {
			final String name = ent.substring(1, ent.length() - (endWithSlash ? 2 : 1));
			return (endWithSlash ? "the business usecase '" : "the usecase '") + name + "'";
		}

		if (codeChar == ':') {
			final String name = ent.substring(1, ent.length() - (endWithSlash ? 2 : 1));
			return (endWithSlash ? "the business actor '" : "the actor '") + name + "'";
		}

		if (codeChar == '[')
			return "the component '" + ent.substring(1, ent.length() - 1) + "'";

		return "'" + StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(ent) + "'";
	}

	private String describeDirection(String direction) {
		switch (Character.toLowerCase(direction.charAt(0))) {
		case 'l':
			return "to the left";
		case 'r':
			return "to the right";
		case 'u':
			return "upwards";
		default:
			return "downwards";
		}
	}

	@Override
	protected CommandExecutionResult executeArg(DescriptionDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) throws NoSuchColorException {
		final String ent1 = arg.get("ENT1", 0);
		final String ent2 = arg.get("ENT2", 0);
		final String ent1clean = diagram.cleanId(ent1);
		final String ent2clean = diagram.cleanId(ent2);

		final LinkType linkType = getLinkType(arg);
		final Direction dir = getDirection(arg);
		final String queue;
		if (dir == Direction.LEFT || dir == Direction.RIGHT)
			queue = "-";
		else
			queue = getQueue(arg);

		final Labels labels = new Labels(arg);

		final Entity cl1;
		final Entity cl2;
		if (diagram.isGroup(ent1clean) && diagram.isGroup(ent2clean)) {
			cl1 = diagram.getGroup(ent1clean);
			cl2 = diagram.getGroup(ent2clean);
		} else {
			cl1 = getDummy(location, diagram, ent1);
			cl2 = getDummy(location, diagram, ent2);
		}
		final Display labelLink = Display.getWithNewlines(diagram.getPragma(), labels.getLabelLink());

		// When the label has to be drawn as a node, the link is split in two around
		// an intermediate entity holding the label (see createLinkWithLabelNode).
		if (isLabelDrawnAsNode(labelLink) && shouldUseNodeStyle(diagram, arg))
			return createLinkWithLabelNode(diagram, location, arg, cl1, cl2, labelLink, linkType, queue.length(), dir,
					labels);

		final LinkArg linkArg = LinkArg.build(labelLink, queue.length(),
				diagram.getSkinParam().classAttributeIconSize() > 0);
		Link link = new Link(location, diagram, diagram.getSkinParam().getCurrentStyleBuilder(), cl1, cl2, linkType,
				linkArg.withQuantifier(labels.getFirstLabel(), labels.getSecondLabel())
						.withDistanceAngle(diagram.getLabeldistance(), diagram.getLabelangle()));
		if (dir == Direction.LEFT || dir == Direction.UP)
			link = link.getInv();

		link.setLinkArrow(labels.getLinkArrow());
		final Colors colors = color().getColor(arg, diagram.getSkinParam().getIHtmlColorSet());
		if (colors == null)
			return CommandExecutionResult.badColor();
		link.setColors(colors);
		link.applyStyle(arg.getLazzy("ARROW_STYLE", 0));
		if (arg.get("STEREOTYPE", 0) != null) {
			final Stereotype stereotype = Stereotype.build(arg.get("STEREOTYPE", 0));
			link.setStereotype(stereotype);
		}
		diagram.addLink(link);
		return CommandExecutionResult.ok();
	}

	private static boolean isLabelDrawnAsNode(Display label) {
		return Display.isNull(label) == false && label.toString().trim().isEmpty() == false;
	}

	private static boolean shouldUseNodeStyle(DescriptionDiagram diagram, RegexResult arg) {
		final String arrowStyle = arg.getLazzy("ARROW_STYLE", 0);

		// An invisible link must not leave a visible label behind
		if (containsKeyword(arrowStyle, "hidden"))
			return false;

		// 'nonode' is a per-link override that forces node style off, even when
		// the diagram wide setting below would otherwise turn it on
		if (containsKeyword(arrowStyle, "nonode"))
			return false;

		// The 'node' keyword in the arrow style is a per-link override
		if (containsNodeKeyword(arrowStyle))
			return true;

		// ...otherwise the diagram wide setting applies
		return "node".equalsIgnoreCase(diagram.getSkinParam().getValue("componentdiagramedgelabelstyle"));
	}

	private static boolean containsNodeKeyword(String arrowStyle) {
		return containsKeyword(arrowStyle, "node");
	}

	private static boolean containsKeyword(String arrowStyle, String keyword) {
		if (arrowStyle == null)
			return false;

		for (String part : arrowStyle.split("[,;]"))
			if (StringUtils.trin(part).equalsIgnoreCase(keyword))
				return true;

		return false;
	}

	// Replaces a single 'cl1 --> cl2 : label' link by 'cl1 -- label -> cl2', the
	// label becoming a real entity that dot has to make room for. The decorations
	// stay on the outer ends of the chain and both links are given a high weight so
	// that dot keeps them aligned.
	private CommandExecutionResult createLinkWithLabelNode(DescriptionDiagram diagram, LineLocation location,
			RegexResult arg, Entity cl1, Entity cl2, Display label, LinkType linkType, int length, Direction dir,
			Labels labels) throws NoSuchColorException {

		final Entity labelNode = createLabelNode(diagram, location, label);

		final boolean manageVisibility = diagram.getSkinParam().classAttributeIconSize() > 0;
		final LinkArg firstArg = LinkArg.build(Display.NULL, length, manageVisibility)
				.withQuantifier(labels.getFirstLabel(), null)
				.withDistanceAngle(diagram.getLabeldistance(), diagram.getLabelangle());
		final LinkArg secondArg = LinkArg.build(Display.NULL, length, manageVisibility)
				.withQuantifier(null, labels.getSecondLabel())
				.withDistanceAngle(diagram.getLabeldistance(), diagram.getLabelangle());

		// getDecor1() is the decoration on the cl2 side and getDecor2() the one on the
		// cl1 side, so each half keeps only the decoration of the end it still touches.
		final StyleBuilder styleBuilder = diagram.getSkinParam().getCurrentStyleBuilder();
		Link first = new Link(location, diagram, styleBuilder, cl1, labelNode, linkType.withoutDecors1(), firstArg);
		Link second = new Link(location, diagram, styleBuilder, labelNode, cl2, linkType.withoutDecors2(), secondArg);

		if (dir == Direction.LEFT || dir == Direction.UP) {
			first = first.getInv();
			second = second.getInv();
		}

		final Colors colors = color().getColor(arg, diagram.getSkinParam().getIHtmlColorSet());
		if (colors == null)
			return CommandExecutionResult.badColor();
		final String arrowStyle = arg.getLazzy("ARROW_STYLE", 0);
		final Stereotype stereotype = arg.get("STEREOTYPE", 0) == null ? null
				: Stereotype.build(arg.get("STEREOTYPE", 0));

		for (Link link : Arrays.asList(first, second)) {
			// Keep the two halves on a straight line through the label node
			link.setWeight(10.0);
			link.setLinkArrow(labels.getLinkArrow());
			link.setColors(colors);
			link.applyStyle(arrowStyle);
			if (stereotype != null)
				link.setStereotype(stereotype);
			diagram.addLink(link);
		}

		return CommandExecutionResult.ok();
	}

	private Entity createLabelNode(DescriptionDiagram diagram, LineLocation location, Display label) {
		// The name is only there to give the entity an identity: loop until an unused
		// one is found so that a user entity cannot be silently reused.
		while (true) {
			final String name = diagram.getUniqueSequence("edge_label_");
			final Quark<Entity> quark = diagram.quarkInContext(true, diagram.cleanId(name));
			if (quark.getData() == null)
				return diagram.reallyCreateLeaf(location, quark, label, LeafType.STATE_TRANSITION_LABEL, null);
		}
	}

//	private String removeStartingParenthesis(String s) {
//		if (s.startsWith("()"))
//			return s.substring(2);
//		return s;
//	}

	private Entity getDummy(LineLocation location, DescriptionDiagram diagram, String ident) {
		if (ident.startsWith("()")) {
			ident = diagram.cleanId(ident);
			final Quark<Entity> quark = diagram.quarkInContext(true, ident);
			if (quark.getData() != null)
				return quark.getData();
			return diagram.reallyCreateLeaf(location, quark,
					Display.getWithNewlines(diagram.getPragma(), quark.getName()), LeafType.DESCRIPTION,
					USymbols.INTERFACE);
		}

		final char codeChar = ident.length() > 2 ? ident.charAt(0) : 0;
		final boolean endWithSlash = ident.endsWith("/");
		ident = diagram.cleanId(ident);
		final Quark<Entity> quark = diagram.quarkInContext(true, ident);

		if (diagram.isGroup(quark))
			return quark.getData();
		if (quark.getData() != null)
			return quark.getData();
		final Display display = Display.getWithNewlines(diagram.getPragma(), quark.getName());

		if (codeChar == '(') {
			if (endWithSlash)
				return diagram.reallyCreateLeaf(location, quark, display, LeafType.USECASE_BUSINESS,
						USymbols.USECASE_BUSINESS);
			else
				return diagram.reallyCreateLeaf(location, quark, display, LeafType.USECASE, USymbols.USECASE);
		} else if (codeChar == ':') {
			if (endWithSlash)
				return diagram.reallyCreateLeaf(location, quark, display, LeafType.DESCRIPTION,
						ActorStyle.STICKMAN_BUSINESS.toUSymbol());
			else
				return diagram.reallyCreateLeaf(location, quark, display, LeafType.DESCRIPTION,
						diagram.getSkinParam().actorStyle().toUSymbol());

		} else if (codeChar == '[') {
			final USymbol sym = diagram.getSkinParam().componentStyle().toUSymbol();
			return diagram.reallyCreateLeaf(location, quark, display, LeafType.DESCRIPTION, sym);
		}

		return diagram.reallyCreateLeaf(location, quark, display, LeafType.STILL_UNKNOWN, null);
	}

}
