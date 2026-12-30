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
 * Contribution   :  Serge Wenger
 * 
 *
 */
package net.sourceforge.plantuml.statediagram.command;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.LeafType;
import net.sourceforge.plantuml.abel.Link;
import net.sourceforge.plantuml.abel.LinkArg;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.command.ParserPass;
import net.sourceforge.plantuml.command.SingleLineCommand2;
import net.sourceforge.plantuml.decoration.LinkDecor;
import net.sourceforge.plantuml.decoration.LinkType;
import net.sourceforge.plantuml.gantt.Failable;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.plasma.Quark;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.statediagram.StateDiagram;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.stereo.StereotypePattern;
import net.sourceforge.plantuml.utils.Direction;
import net.sourceforge.plantuml.utils.LineLocation;

abstract class CommandLinkStateCommon extends SingleLineCommand2<StateDiagram> {
	CommandLinkStateCommon(IRegex pattern) {
		super(pattern);
	}

	@Override
	public boolean isEligibleFor(ParserPass pass) {
		return pass == ParserPass.TWO;
	}

	protected static RegexLeaf getStatePattern(String name) {
		return new RegexLeaf(1, name,
				"([%pLN_.:]+|[%pLN_.:]+\\[H\\*?\\]|\\[\\*\\]|\\[H\\*?\\]|(?:==+)(?:[%pLN_.:]+)(?:==+))");
	}

	protected static IRegex getLinkStereotypePattern() {
		return StereotypePattern.optional("STEREOTYPE");
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		final StringBuilder sb = new StringBuilder();

		// Draws a transition between two states, created when needed. The
		// special endpoints are decoded like in getEntityStart/getEntityEnd:
		// '[*]' is the initial or the final pseudo-state depending on its
		// side, '[H]' and '[H*]' are history pseudo-states, and '=name=' is a
		// synchronization bar.
		sb.append("Drawing a transition from ").append(describeEndpoint(arg.get("ENT1", 0), true)).append(" to ")
				.append(describeEndpoint(arg.get("ENT2", 0), false));

		final String label = arg.get("LABEL", 0);
		if (label != null)
			sb.append(", labelled \"").append(label).append("\"");

		if (arg.get("ARROW_CROSS_START", 0) != null)
			sb.append(", with a circled cross at the start");

		if (arg.get("ARROW_CIRCLE_END", 0) != null)
			sb.append(", with a circle decoration at the end");

		final String direction = arg.get("ARROW_DIRECTION", 0);
		if (direction != null && direction.isEmpty() == false)
			sb.append(", oriented ").append(describeDirection(direction));

		// The 'node' keyword in the style asks for the label to be drawn as an
		// intermediate transition node (see shouldUseNodeStyle).
		final String style = arg.getLazzy("ARROW_STYLE", 0);
		if (style != null) {
			sb.append(", with style '").append(style).append("'");
			if (containsStyleKeyword(style, "node"))
				sb.append(" (the label is drawn as an intermediate transition node)");
		}

		if (arg.get("STEREOTYPE", 0) != null)
			sb.append(", stereotype ").append(arg.get("STEREOTYPE", 0));

		return sb.toString();
	}

	private String describeEndpoint(String code, boolean start) {
		if (code.startsWith("[*]"))
			return start ? "the initial pseudo-state" : "the final pseudo-state";

		if (code.equalsIgnoreCase("[H]"))
			return "the shallow history of the current state";

		if (code.endsWith("[H]"))
			return "the shallow history of '" + code.substring(0, code.length() - 3) + "'";

		if (code.equalsIgnoreCase("[H*]"))
			return "the deep history of the current state";

		if (code.endsWith("[H*]"))
			return "the deep history of '" + code.substring(0, code.length() - 4) + "'";

		if (code.startsWith("=") && code.endsWith("="))
			return "the synchronization bar '" + removeEquals(code) + "'";

		return "'" + code + "'";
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
	protected CommandExecutionResult executeArg(StateDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final String ent1 = arg.get("ENT1", 0);
		final String ent2 = arg.get("ENT2", 0);

		final Entity cl1 = getEntityStart(location, diagram, ent1);
		if (cl1 == null)
			return CommandExecutionResult
					.error("The state " + ent1 + " cannot be used here.");

		final Entity cl2 = getEntityEnd(location, diagram, ent2);
		if (cl2 == null)
			return CommandExecutionResult
					.error("The state " + ent2 + " cannot be used here.");

		String queue = arg.get("ARROW_BODY1", 0) + arg.get("ARROW_BODY2", 0);
		final Direction dir = getDirection(arg);

		if (dir == Direction.LEFT || dir == Direction.RIGHT)
			queue = "-";

		final int length = queue.length();

		final boolean crossStart = arg.get("ARROW_CROSS_START", 0) != null;
		final boolean circleEnd = arg.get("ARROW_CIRCLE_END", 0) != null;
		final LinkType linkType = new LinkType(circleEnd ? LinkDecor.ARROW_AND_CIRCLE : LinkDecor.ARROW,
				crossStart ? LinkDecor.CIRCLE_CROSS : LinkDecor.NONE);

		final Display label = Display.getWithNewlines(diagram.getPragma(), arg.get("LABEL", 0));

		// Check if we should use node style for this transition
		final boolean useNodeStyle = shouldUseNodeStyle(diagram, arg);

		// Check if we have a non-empty label that should become an intermediate
		// transition node
		if (useNodeStyle && label != null && !Display.isNull(label) && !label.toString().trim().isEmpty()) {
			// Create intermediate transition node for the label
			return createTransitionWithIntermediateNode(diagram, location, cl1, cl2, label, linkType, length, dir, arg);
		} else {
			// Original direct link behavior for unlabeled transitions or when node style is
			// not requested
			final LinkArg linkArg = LinkArg.build(label, length, diagram.getSkinParam().classAttributeIconSize() > 0);
			Link link = new Link(location, diagram, diagram.getSkinParam().getCurrentStyleBuilder(), cl1, cl2, linkType,
					linkArg);
			if (dir == Direction.LEFT || dir == Direction.UP)
				link = link.getInv();

			link.applyStyle(arg.getLazzy("ARROW_STYLE", 0));
			if (arg.get("STEREOTYPE", 0) != null) {
				final Stereotype stereotype = Stereotype.build(arg.get("STEREOTYPE", 0));
				link.setStereotype(stereotype);
			}
			diagram.addLink(link);

			return CommandExecutionResult.ok();
		}
	}

	private Direction getDirection(RegexResult arg) {
		final String arrowDirection = arg.get("ARROW_DIRECTION", 0);
		if (arrowDirection != null)
			return StringUtils.getQueueDirection(arrowDirection);

		return getDefaultDirection();
	}

	protected Direction getDefaultDirection() {
		return null;
	}

	private Entity getEntityStart(LineLocation location, StateDiagram diagram, final String code) {
		if (code.startsWith("[*]"))
			return diagram.getStart(location);

		return getEntity(location, diagram, code);
	}

	private Entity getEntityEnd(LineLocation location, StateDiagram diagram, final String code) {
		if (code.startsWith("[*]"))
			return diagram.getEnd(location);

		return getEntity(location, diagram, code);
	}

	private Entity getEntity(LineLocation location, StateDiagram diagram, final String code) {
		if (code.equalsIgnoreCase("[H]"))
			return diagram.getHistorical(location);

		if (code.endsWith("[H]"))
			return diagram.getHistorical(location, code.substring(0, code.length() - 3));

		if (code.equalsIgnoreCase("[H*]"))
			return diagram.getDeepHistory(location);

		if (code.endsWith("[H*]"))
			return diagram.getDeepHistory(location, code.substring(0, code.length() - 4));

		if (code.startsWith("=") && code.endsWith("=")) {
			final String codeString1 = removeEquals(code);
			final Quark<Entity> quark = diagram.quarkInContext(true, diagram.cleanId(codeString1));
			if (quark.getData() != null)
				return quark.getData();
			return diagram.reallyCreateLeaf(location, quark, Display.getWithNewlines(quark), LeafType.SYNCHRO_BAR,
					null);
		}

		if (diagram.getCurrentGroup().getName().equals(code))
			return diagram.getCurrentGroup();

		final Failable<Quark<Entity>> safe = diagram.quarkInContextSafe(true, diagram.cleanId(code));
		if (safe.isFail())
			return null;

		final Quark<Entity> quark = safe.get();
		if (diagram.checkConcurrentStateOk(quark) == false)
			return null;

		if (quark.getData() != null)
			return quark.getData();

		// A top-level transition can declare A.x implicitly, just like "state A.x".
		// Inside a composite, keep rejecting unresolved relative references (#2455).
		if (quark.getParent().getData() == null && diagram.isTopLevel() == false)
			return null;

		if (diagram.ensureParentState(location, quark) == false)
			return null;

		return diagram.reallyCreateLeaf(location, quark, Display.getWithNewlines(diagram.getPragma(), quark.getName()),
				LeafType.STATE, null);
	}

	private String removeEquals(String code) {
		while (code.startsWith("="))
			code = code.substring(1);

		while (code.endsWith("="))
			code = code.substring(0, code.length() - 1);

		return code;
	}

	private boolean shouldUseNodeStyle(StateDiagram diagram, RegexResult arg) {
		// 'nonode' is a per-transition override that forces node style off, even
		// when the global skinparam setting below would otherwise turn it on.
		// This must be checked with an exact token match: a naive
		// arrowStyle.contains("node") would (wrongly) also match inside
		// "nonode" itself and turn node style back on.
		final String arrowStyle = arg.getLazzy("ARROW_STYLE", 0);
		if (containsStyleKeyword(arrowStyle, "nonode"))
			return false;

		// The "node" keyword in the arrow style is a per-transition override
		if (containsStyleKeyword(arrowStyle, "node"))
			return true;

		// Fall back to global skinparam setting
		final String globalSetting = diagram.getSkinParam().getValue("statediagramedgelabelstyle");
		if (globalSetting != null && globalSetting.equalsIgnoreCase("node"))
			return true;

		// Default to normal (original behavior)
		return false;
	}

	private static boolean containsStyleKeyword(String arrowStyle, String keyword) {
		if (arrowStyle == null)
			return false;

		for (String part : arrowStyle.split("[,;]"))
			if (part.trim().equalsIgnoreCase(keyword))
				return true;

		return false;
	}

	private CommandExecutionResult createTransitionWithIntermediateNode(StateDiagram diagram, LineLocation location,
			Entity source, Entity target, Display label, LinkType linkType, int length, Direction dir,
					RegexResult arg) {

		// Create the intermediate transition node
		final Quark<Entity> transitionQuark = getFreeTransitionQuark(diagram, source, target, label);
		final Entity transitionNode = diagram.reallyCreateLeaf(location, transitionQuark, label,
				LeafType.STATE_TRANSITION_LABEL, null);

		// Set transition node stereotype to make it visually distinct
		transitionNode.setStereotype(Stereotype.build("<<transition>>"));

		// STEP 1: Create first link: source -> transition node (no arrow decoration on
		// intermediate link)
		// Use length=2 to get minlen=1, which places transition node at rank(source)+1
		final LinkType firstLinkType = new LinkType(LinkDecor.NONE, LinkDecor.NONE);
		final LinkArg firstLinkArg = LinkArg.build(Display.NULL, 2,
				diagram.getSkinParam().classAttributeIconSize() > 0);
		Link firstLink = new Link(location, diagram, diagram.getSkinParam().getCurrentStyleBuilder(), source,
				transitionNode, firstLinkType, firstLinkArg);
		// High weight to control horizontal positioning - keeps this edge straight
		firstLink.setWeight(10.0);

		// STEP 2: Create second link: transition node -> target (with original arrow
		// decoration)
		// Use length=2 to get minlen=1, placing target at rank(transition)+1 =
		// rank(source)+2
		final LinkArg secondLinkArg = LinkArg.build(Display.NULL, 2,
				diagram.getSkinParam().classAttributeIconSize() > 0);
		Link secondLink = new Link(location, diagram, diagram.getSkinParam().getCurrentStyleBuilder(), transitionNode,
				target, linkType, secondLinkArg);
		// High weight to control horizontal positioning - keeps this edge straight
		secondLink.setWeight(10.0);

		// Handle direction for visible links
		if (dir == Direction.LEFT || dir == Direction.UP) {
			firstLink = firstLink.getInv();
			secondLink = secondLink.getInv();
		}

		// Apply styles (but filter out "node" keyword to avoid issues)
		final String arrowStyle = arg.getLazzy("ARROW_STYLE", 0);
		if (arrowStyle != null) {
			// Remove "node" from the style string since it's not a visual style
			final String filteredStyle = arrowStyle.replaceAll("(?i),?node,?", "").replaceAll(",,", ",")
					.replaceAll("^,|,$", "");
			if (!filteredStyle.isEmpty()) {
				firstLink.applyStyle(filteredStyle);
				secondLink.applyStyle(filteredStyle);
			}
		}

		// Add visible links to the diagram - high weight keeps them straight/aligned
		diagram.addLink(firstLink);
		diagram.addLink(secondLink);

		return CommandExecutionResult.ok();
	}

	// The name is based on source, target and label, followed by the first number
	// that is still free: several transitions may share the same three. It ends up
	// in some outputs (SCXML ids), so it must be the same from one run to another.
	private Quark<Entity> getFreeTransitionQuark(StateDiagram diagram, Entity source, Entity target, Display label) {
		final String labelText = label.toString().replaceAll("[^a-zA-Z0-9_]", "_");
		final String prefix = "transition_" + source.getName() + "_" + target.getName() + "_" + labelText + "_";
		for (int i = 1;; i++) {
			final Quark<Entity> quark = diagram.quarkInContext(true, diagram.cleanId(prefix + i));
			if (quark.getData() == null)
				return quark;
		}
	}

}
