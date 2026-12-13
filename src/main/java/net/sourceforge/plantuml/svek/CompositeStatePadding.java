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
package net.sourceforge.plantuml.svek;

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.GroupType;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.svek.image.EntityImageStateCommon;

/**
 * The style paddings of a composite state (issue #2622), one per zone: the name
 * ("state name"), the description ("state description") and the body around the
 * inner states ("state body"). The three sub-styles inherit "state { Padding }".
 *
 * A zone whose style declares no Padding (or only "root" does, see
 * Style#getPaddingNotFromRoot) keeps the spacing an autonomous composite state
 * (InnerStateAutonom) has always had. When no zone declares one, callers keep
 * their historical code untouched: see {@link #isPadded()}.
 */
public final class CompositeStatePadding {

	/** 5 above and below the name, centered in 10 on each side. */
	private static final ClockwiseTopRightBottomLeft DEFAULT_NAME = ClockwiseTopRightBottomLeft
			.topRightBottomLeft(IEntityImage.MARGIN, 2 * IEntityImage.MARGIN, IEntityImage.MARGIN_LINE,
					2 * IEntityImage.MARGIN);

	/** 5 around the inner states, 15 on the right. */
	private static final ClockwiseTopRightBottomLeft DEFAULT_BODY = ClockwiseTopRightBottomLeft.topRightBottomLeft(
			IEntityImage.MARGIN_LINE, IEntityImage.MARGIN + 2 * IEntityImage.MARGIN_LINE, IEntityImage.MARGIN,
			IEntityImage.MARGIN);

	private final ClockwiseTopRightBottomLeft name;
	private final ClockwiseTopRightBottomLeft description;
	private final ClockwiseTopRightBottomLeft body;

	private CompositeStatePadding(ClockwiseTopRightBottomLeft name, ClockwiseTopRightBottomLeft description,
			ClockwiseTopRightBottomLeft body) {
		this.name = name;
		this.description = description;
		this.body = body;
	}

	private static final CompositeStatePadding NONE = new CompositeStatePadding(null, null, null);

	/**
	 * How much wider than its label Graphviz and Smetana make a cluster: 8 on each
	 * side.
	 */
	private static final double LABEL_TO_CLUSTER_WIDTH = 16;

	/**
	 * How much shorter than the drawn name and description the label of a cluster has
	 * always been (ClusterHeader): keeping it keeps the room between them and the
	 * inner states.
	 */
	private static final double DRAWN_TO_LABEL_HEIGHT = 5;

	/**
	 * The paddings of a group that Cluster.drawUState draws as a composite state (a
	 * state of a state diagram, without symbol); none for any other group.
	 */
	public static CompositeStatePadding ofCluster(Entity group) {
		final ISkinParam skinParam = group.getSkinParam();
		if (skinParam.getDiagramType() != DiagramType.STATE || group.getUSymbol() != null
				|| group.getGroupType() != GroupType.STATE)
			return NONE;
		return of(group.getStereotype(), skinParam.getCurrentStyleBuilder());
	}

	/** The width of the cluster label, so that the cluster holds both zones. */
	public int getClusterLabelWidth(XDimension2D dimName, XDimension2D dimDescription) {
		final double width = Math.max(getNameZone(dimName).getWidth(), getDescriptionZone(dimDescription).getWidth());
		return (int) Math.ceil(Math.max(0, width - LABEL_TO_CLUSTER_WIDTH));
	}

	/** The width of a cluster whose label is labelWidth wide. */
	public double getClusterWidth(int labelWidth) {
		return labelWidth + LABEL_TO_CLUSTER_WIDTH;
	}

	/** The height of the cluster label, for both zones. */
	public int getClusterLabelHeight(XDimension2D dimName, XDimension2D dimDescription) {
		final double height = getNameZone(dimName).getHeight() + getDescriptionZone(dimDescription).getHeight();
		return (int) Math.ceil(Math.max(0, height - DRAWN_TO_LABEL_HEIGHT));
	}

	public static CompositeStatePadding of(Stereotype stereotype, StyleBuilder styleBuilder) {
		return new CompositeStatePadding(
				EntityImageStateCommon.getStyleStateName(stereotype, styleBuilder).getPaddingNotFromRoot(styleBuilder),
				EntityImageStateCommon.getStyleStateDescription(stereotype, styleBuilder)
						.getPaddingNotFromRoot(styleBuilder),
				EntityImageStateCommon.getStyleStateBody(stereotype, styleBuilder).getPaddingNotFromRoot(styleBuilder));
	}

	public boolean isPadded() {
		return name != null || description != null || body != null;
	}

	private ClockwiseTopRightBottomLeft getName() {
		if (name == null)
			return DEFAULT_NAME;
		return name;
	}

	/**
	 * Whether the body declares a Padding: it is then measured from the inner states,
	 * otherwise the historical one is measured from the inner diagram and its margins.
	 */
	public boolean hasBodyPadding() {
		return body != null;
	}

	public ClockwiseTopRightBottomLeft getBody() {
		if (body == null)
			return DEFAULT_BODY;
		return body;
	}

	/** The name zone, from the top border to the line under the name. */
	public XDimension2D getNameZone(XDimension2D dimName) {
		final ClockwiseTopRightBottomLeft p = getName();
		return dimName.delta(p.getLeft() + p.getRight(), p.getTop() + p.getBottom());
	}

	/**
	 * The description zone, between the line under the name and the line under the
	 * description, empty when there is no description. Without a Padding of its own,
	 * the description sits on the line, 5 above the next one, in a box 20 wider.
	 */
	public XDimension2D getDescriptionZone(XDimension2D dimDescription) {
		if (dimDescription.getHeight() == 0)
			return new XDimension2D(0, 0);
		if (description == null)
			return dimDescription.delta(2 * IEntityImage.MARGIN + 2 * IEntityImage.MARGIN_LINE,
					IEntityImage.MARGIN);
		return dimDescription.delta(description.getLeft() + description.getRight(),
				description.getTop() + description.getBottom());
	}

	/** The body zone, the inner states and the padding around them. */
	public XDimension2D getBodyZone(XDimension2D dimInner) {
		final ClockwiseTopRightBottomLeft p = getBody();
		return dimInner.delta(p.getLeft() + p.getRight(), p.getTop() + p.getBottom());
	}

	/** Draws the name centered between the left and the right padding of its zone. */
	public void drawName(UGraphic ug, TextBlock title, XDimension2D dimName, double width) {
		final ClockwiseTopRightBottomLeft p = getName();
		final double x = p.getLeft() + (width - p.getLeft() - p.getRight() - dimName.getWidth()) / 2;
		title.drawU(ug.apply(new UTranslate(x, p.getTop())));
	}

	/** Draws the description; ug is at the top left corner of its zone. */
	public void drawDescription(UGraphic ug, TextBlock attribute, XDimension2D dimDescription,
			HorizontalAlignment alignment, double width) {
		if (description == null) {
			alignment.draw(ug, attribute, IEntityImage.MARGIN, 0, width);
			return;
		}
		final double inner = width - description.getLeft() - description.getRight();
		final double x = description.getLeft() + alignment.getPosition(dimDescription.getWidth(), inner);
		attribute.drawU(ug.apply(new UTranslate(x, description.getTop())));
	}

}
