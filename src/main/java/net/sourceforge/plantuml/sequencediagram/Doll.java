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
package net.sourceforge.plantuml.sequencediagram;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.real.Real;
import net.sourceforge.plantuml.sequencediagram.teoz.LivingSpace;
import net.sourceforge.plantuml.sequencediagram.teoz.TileArguments;
import net.sourceforge.plantuml.skin.Area;
import net.sourceforge.plantuml.skin.Component;
import net.sourceforge.plantuml.skin.ComponentType;
import net.sourceforge.plantuml.skin.Context2D;
import net.sourceforge.plantuml.skin.PaddingParam;
import net.sourceforge.plantuml.skin.SkinParamBackcolored;
import net.sourceforge.plantuml.skin.rose.Rose;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.style.StyleQuery;
import net.sourceforge.plantuml.style.WithStyle;

public class Doll implements WithStyle {

	final private List<Participant> participants = new ArrayList<>();
	// alls is only used for Teoz: refactor needed after puma will be removed
	final private Map<ParticipantEnglober, Doll> alls;
	final private ParticipantEnglober englober;
	final private StyleBuilder styleBuilder;
	final private TileArguments tileArguments;

	public static Doll createPuma(ParticipantEnglober englober, Participant first, ISkinParam skinParam, Rose skin,
			StringBounder stringBounder, StyleBuilder styleBuilder) {
		return new Doll(englober, convertFunctionToBeRemoved(skinParam, skin, stringBounder), styleBuilder, first,
				null);
	}

	public static Doll createTeoz(ParticipantEnglober englober, TileArguments tileArguments,
			Map<ParticipantEnglober, Doll> alls) {
		return new Doll(englober, tileArguments, tileArguments.getSkinParam().getCurrentStyleBuilder(), null, alls);
	}

	private static TileArguments convertFunctionToBeRemoved(ISkinParam skinParam, Rose skin,
			StringBounder stringBounder) {
		return new TileArguments(stringBounder, null, skin, skinParam, null, null);
	}

	private Doll(ParticipantEnglober englober, TileArguments tileArguments, StyleBuilder styleBuilder,
			Participant first, Map<ParticipantEnglober, Doll> alls) {
		this.englober = Objects.requireNonNull(englober);
		this.styleBuilder = styleBuilder;
		this.tileArguments = Objects.requireNonNull(tileArguments);
		this.alls = alls;

		if (first != null)
			this.participants.add(first);

	}

	@Override
	final public StyleQuery getStyleQuery() {
		return ComponentType.ENGLOBER.getStyleQuery();
	}

	final public Style[] getUsedStyles() {
		Style tmp = styleBuilder.getMergedStyle(getStyleQuery().withStereotype(englober.getStereotype()));
		final HColor backColor = englober.getBoxColor();
		if (tmp != null)
			tmp = tmp.eventuallyOverride(PName.BackGroundColor, backColor);

		return new Style[] { tmp };
	}

	final public ParticipantEnglober getParticipantEnglober() {
		return englober;
	}

	private Component getComponent() {
		final ParticipantEnglober englober = getParticipantEnglober();
		final ISkinParam s = englober.getBoxColor() == null ? tileArguments.getSkinParam()
				: new SkinParamBackcolored(tileArguments.getSkinParam(), englober.getBoxColor());
		return tileArguments.getSkin().createComponent(getUsedStyles(), ComponentType.ENGLOBER, null, s,
				englober.getTitle());
	}

	public double getTitlePreferredHeight() {
		final Component comp = tileArguments.getSkin().createComponent(getUsedStyles(), ComponentType.ENGLOBER, null,
				tileArguments.getSkinParam(), getParticipantEnglober().getTitle());
		return comp.getPreferredHeight(tileArguments.getStringBounder());
	}

	// The height above the participants: the title, then the top Padding
	public double getHeaderHeight() {
		final ClockwiseTopRightBottomLeft padding = stylePadding();
		if (padding == null)
			return getTitlePreferredHeight();

		return getTitlePreferredHeight() + padding.getTop();
	}

	// The room under the participants, down to the bottom of the frame
	public double getFrameBottom() {
		final ClockwiseTopRightBottomLeft padding = stylePadding();
		if (padding == null)
			return FRAME_BOTTOM;

		return padding.getBottom();
	}

	// The style Padding of the box, the room between its frame and its
	// participants, or null when the style declares none (or only "root" does):
	// the frame is then 4 px beside its participants and 5 px below them.
	// See https://github.com/plantuml/plantuml/issues/2622
	private ClockwiseTopRightBottomLeft stylePadding() {
		return getUsedStyles()[0].getPaddingNotFromRoot(styleBuilder);
	}

	public static final double FRAME_BOTTOM = 5;
	private static final double FRAME_INSET = 4;

	// How far the frame is drawn outside the participants' margins: 4 px, less
	// when the Padding asks for less
	private double getInsetLeft() {
		final ClockwiseTopRightBottomLeft padding = stylePadding();
		if (padding == null)
			return FRAME_INSET;

		return Math.min(FRAME_INSET, padding.getLeft());
	}

	private double getInsetRight() {
		final ClockwiseTopRightBottomLeft padding = stylePadding();
		if (padding == null)
			return FRAME_INSET;

		return Math.min(FRAME_INSET, padding.getRight());
	}

	public final Participant getFirst2TOBEPRIVATE() {
		return participants.get(0);
	}

	public final Participant getLast2TOBEPRIVATE() {
		return participants.get(participants.size() - 1);
	}

	private Real getPosA(StringBounder stringBounder) {
		return getFirstLivingSpace().getPosA(stringBounder);
	}

	// Live counterpart of getPosA(), used only by addNeighborConstraintBefore()
	// -- see the comment on LivingSpace.getPosALive()/getPosELive() for why.
	private Real getPosALive(StringBounder stringBounder) {
		return getFirstLivingSpace().getPosALive(stringBounder);
	}

	private Real getPosB(StringBounder stringBounder) {
		return getFirstLivingSpace().getPosB(stringBounder);
	}

	private Real getPosD(StringBounder stringBounder) {
		return getLastLivingSpace().getPosD(stringBounder);
	}

	private Real getPosE(StringBounder stringBounder) {
		return getLastLivingSpace().getPosE(stringBounder);
	}

	// Live counterpart of getPosE(), used only by addConstraintAfter() -- see
	// the comment on LivingSpace.getPosALive()/getPosELive() for why.
	private Real getPosELive(StringBounder stringBounder) {
		return getLastLivingSpace().getPosELive(stringBounder);
	}

	private Real getPosAA(StringBounder stringBounder) {
		final LivingSpace previous = tileArguments.getLivingSpaces().previous(getFirstLivingSpace());
		if (previous == null)
			return tileArguments.getXOrigin();

		return previous.getPosD(stringBounder);
	}

	private LivingSpace getFirstLivingSpace() {
		return tileArguments.getLivingSpace(getFirst2TOBEPRIVATE());
	}

	private LivingSpace getLastLivingSpace() {
		return tileArguments.getLivingSpace(getLast2TOBEPRIVATE());
	}

	public boolean contains(Participant p) {
		return participants.contains(p);
	}

	public void addParticipant(Participant p) {
		participants.add(Objects.requireNonNull(p));
	}

	@Override
	public String toString() {
		return "Doll:" + englober.getTitle().toString() + " " + participants;
	}

	private double getTitleWidth() {
		return getComponent().getPreferredWidth(tileArguments.getStringBounder());
	}

	public void drawMe(UGraphic ug, double height, Context2D context, Doll group) {
		final StringBounder stringBounder = ug.getStringBounder();
		final double x1 = getPosA(stringBounder).getCurrentValue() - getInsetLeft();
		final double x2 = getPosE(stringBounder).getCurrentValue() + getInsetRight();

		for (Doll current = group; current != null; current = current.getParent()) {
			final double headerHeight = current.getHeaderHeight();
			ug = ug.apply(UTranslate.dy(headerHeight));
			height -= headerHeight;
		}

		final XDimension2D dim = new XDimension2D(x2 - x1, height);
		getComponent().drawU(ug.apply(new UTranslate(x1, 1)), new Area(dim), context);
	}

	public Doll getParent() {
		final ParticipantEnglober parent = getParticipantEnglober().getParent();
		if (parent == null)
			return null;
		return alls.get(parent);
	}

	public void addInternalConstraints(StringBounder stringBounder) {
		final double titleWidth = getTitleWidth();
		final double x1 = getPosB(stringBounder).getCurrentValue();
		final double x2 = getPosD(stringBounder).getCurrentValue();
		final double actualWidth = x2 - x1;
		final double marginX = (titleWidth + 10 - actualWidth) / 2;
		if (marginX > 0) {
			getFirstLivingSpace().ensureMarginBefore(marginX);
			getLastLivingSpace().ensureMarginAfter(marginX);
		}

		final ClockwiseTopRightBottomLeft padding = stylePadding();
		if (padding != null) {
			getFirstLivingSpace().ensureMarginBefore(padding.getLeft() - getInsetLeft());
			getLastLivingSpace().ensureMarginAfter(padding.getRight() - getInsetRight());
		}
	}

	// Added for issue #2791: makes sure this box's frame clears the previous
	// participant (or another box ending right before it), instead of
	// overlapping it whenever a self-message loop or a left-hand note grows
	// this box's own leading edge (getPosA()) past its bare posB.
	//
	// Uses getPosALive() (not getPosA()) so this can safely run in the same
	// early pass as everything else in Dolls.addConstraints(): the
	// constraint it registers here is still checked, by RealLine.compile(),
	// against this box's FINAL marginBefore, however early it is registered
	// -- see the comment on LivingSpace.getPosALive()/getPosELive().
	// getPosAA() itself never needs to be live: it resolves to either
	// xorigin or the previous participant's bare posD, neither of which is
	// margin-adjusted.
	public void addNeighborConstraintBefore(StringBounder stringBounder) {
		final ClockwiseTopRightBottomLeft margin = margin();
		getPosALive(stringBounder).ensureBiggerThan(getPosAA(stringBounder).addFixed(10 + margin.getLeft()));
	}

	// Symmetric counterpart of addNeighborConstraintBefore() above: makes
	// sure the following participant clears this box's own trailing edge
	// (getPosE()). Both sides need to be live here: this box's own
	// getPosELive(), and the next participant's getPosALive() too, in case
	// that neighbour is itself the first member of another box whose own
	// margin hasn't finished growing yet either.
	public void addConstraintAfter(StringBounder stringBounder) {
		final LivingSpace next = tileArguments.getLivingSpaces().next(getLastLivingSpace());
		if (next == null)
			return;

		final ClockwiseTopRightBottomLeft margin = margin();
		next.getPosALive(stringBounder)
				.ensureBiggerThan(getPosELive(stringBounder).addFixed(20 + margin.getLeft() + margin.getRight()));
	}

	// The room outside the box, before it and after it: the style Margin of the
	// box, or else "skinparam BoxPadding" (issue #2622)
	private ClockwiseTopRightBottomLeft margin() {
		final ClockwiseTopRightBottomLeft margin = getUsedStyles()[0].getMarginNotFromRoot(styleBuilder);
		if (margin != null)
			return margin;

		return tileArguments.getSkinParam().getPaddingTOBEREMOVED(PaddingParam.BOX);
	}

	public Real getMinX(StringBounder stringBounder) {
		return getPosA(stringBounder);
	}

	public Real getMaxX(StringBounder stringBounder) {
		return getPosE(stringBounder).addFixed(10);
	}

}
