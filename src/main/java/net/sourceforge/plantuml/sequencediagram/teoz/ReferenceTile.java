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
package net.sourceforge.plantuml.sequencediagram.teoz;

import net.sourceforge.plantuml.asciiverse.ADimension2D;
import net.sourceforge.plantuml.asciiverse.AGroupFrame;
import net.sourceforge.plantuml.asciiverse.ANote;
import net.sourceforge.plantuml.asciiverse.AsciiBlock;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.real.Real;
import net.sourceforge.plantuml.sequencediagram.Event;
import net.sourceforge.plantuml.sequencediagram.Note;
import net.sourceforge.plantuml.sequencediagram.NotePosition;
import net.sourceforge.plantuml.sequencediagram.Participant;
import net.sourceforge.plantuml.sequencediagram.Reference;
import net.sourceforge.plantuml.skin.Area;
import net.sourceforge.plantuml.skin.Component;
import net.sourceforge.plantuml.skin.ComponentType;
import net.sourceforge.plantuml.skin.Context2D;
import net.sourceforge.plantuml.style.ISkinParam;

public class ReferenceTile extends AbstractTile implements Tile {

	private final Reference reference;
	private final TileArguments tileArguments;
	private Real first;
	private Real last;
	private final YGauge yGauge;

	private Component noteLeft;
	private Component noteRight;
	private AsciiBlock asciiNoteLeft;
	private AsciiBlock asciiNoteRight;

	public Event getEvent() {
		return reference;
	}

	public ReferenceTile(Reference reference, TileArguments tileArguments, YGauge currentY) {
		super(tileArguments.getStringBounder(), currentY);
		this.reference = reference;
		this.tileArguments = tileArguments;
		this.yGauge = YGauge.create(currentY.getMax(), getPreferredHeight());

		for (Note noteOnMessage : reference.getNoteOnMessages()) {
			final ISkinParam skinParam2 = noteOnMessage.getSkinParamBackcolored(tileArguments.getSkinParam());
			final Component note = tileArguments.getSkin().createComponentNote(noteOnMessage.getUsedStyles(),
					noteOnMessage.getNoteStyle().getNoteComponentType(), skinParam2, noteOnMessage.getDisplay(),
					noteOnMessage.getColors());
			final AsciiBlock asciiNote = noteOnMessage.getDisplay().marginLR(1, 3);
			if (noteOnMessage.getPosition() == NotePosition.RIGHT) {
				noteRight = note;
				asciiNoteRight = asciiNote;
			} else {
				noteLeft = note;
				asciiNoteLeft = asciiNote;
			}
		}
	}

	@Override
	public YGauge getYGauge() {
		return yGauge;
	}

	private void init(StringBounder stringBounder) {
		if (first != null)
			return;

		for (Participant p : reference.getParticipant()) {
			final LivingSpace livingSpace = tileArguments.getLivingSpace(p);
			final Real pos = livingSpace.getPosC(stringBounder);
			if (first == null || pos.getCurrentValue() < first.getCurrentValue())
				this.first = livingSpace.getPosB(stringBounder);

			if (last == null || pos.getCurrentValue() > last.getCurrentValue())
				this.last = livingSpace.getPosD(stringBounder);

		}
		final Component comp = getComponent(stringBounder);
		final XDimension2D dim = comp.getPreferredDimension(stringBounder);
		if (reference.getParticipant().size() == 1)
			this.last = this.last.addAtLeast(0);

		this.last.ensureBiggerThan(this.first.addFixed(dim.getWidth()));

	}

	private Component getComponent(StringBounder stringBounder) {
		Display strings = Display.empty();
		strings = strings.add("ref");
		strings = strings.addAll(reference.getStrings());

		final Component comp = tileArguments.getSkin().createComponent(reference.getUsedStyles(),
				ComponentType.REFERENCE, null, tileArguments.getSkinParam(), strings);
		return comp;
	}

	public void drawU(UGraphic ug) {
		// Self-translate prologue: absolute gauge position
		ug = ug.apply(UTranslate.dy(getYGauge().getMin().getCurrentValue()));
		final StringBounder stringBounder = ug.getStringBounder();
		init(stringBounder);
		final Component comp = getComponent(stringBounder);
		final XDimension2D dim = comp.getPreferredDimension(stringBounder);
		final Area area = Area.create(last.getCurrentValue() - first.getCurrentValue(), dim.getHeight());

		comp.drawU(ug.apply(UTranslate.dx(first.getCurrentValue())), area, (Context2D) ug);

		if (noteLeft != null) {
			final double wn = noteLeft.getPreferredWidth(stringBounder);
			final double hn = noteLeft.getPreferredHeight(stringBounder);
			noteLeft.drawU(ug.apply(UTranslate.dx(first.getCurrentValue() - wn)), new Area(new XDimension2D(wn, hn)),
					(Context2D) ug);
		}

		if (noteRight != null) {
			final double wn = noteRight.getPreferredWidth(stringBounder);
			final double hn = noteRight.getPreferredHeight(stringBounder);
			noteRight.drawU(ug.apply(UTranslate.dx(last.getCurrentValue())), new Area(new XDimension2D(wn, hn)),
					(Context2D) ug);
		}

	}

	public double getPreferredHeight() {
		final Component comp = getComponent(getStringBounder());
		final XDimension2D dim = comp.getPreferredDimension(getStringBounder());
		return dim.getHeight();
	}

	public void addConstraints() {
	}

	public Real getMinX() {
		init(getStringBounder());
		if (noteLeft != null) {
			final double wn = noteLeft.getPreferredWidth(getStringBounder());
			return this.first.addFixed(-wn);
		}

		return this.first;
	}

	public Real getMaxX() {
		init(getStringBounder());
		if (noteRight != null) {
			final double wn = noteRight.getPreferredWidth(getStringBounder());
			return this.last.addFixed(wn);
		}
		return this.last;
	}

	// ===================== ASCII =====================
	//
	// ASCII counterpart of init()/drawU(): a frame with a "ref" tab, from the
	// leftmost to the rightmost participant, hiding the lifelines behind it.

	private static final String ASCII_TITLE = "ref";

	// By position: "ref over B, A" names its participants in reverse order
	private LivingSpace asciiSpace(boolean rightmost) {
		LivingSpace result = null;
		double resultPos = 0;
		for (Participant p : reference.getParticipant()) {
			final LivingSpace ls = tileArguments.getLivingSpace(p);
			final double pos = ls.getAsciiPosB().getCurrentValue();
			if (result == null || (rightmost ? pos > resultPos : pos < resultPos)) {
				result = ls;
				resultPos = pos;
			}
		}
		return result;
	}

	// Room for the text (a border and a space on each side) and for the tab
	private int asciiMinWidth() {
		return Math.max(reference.getStrings().asciiDimension().getWidth() + 4, ASCII_TITLE.length() + 6);
	}

	// How far the frame reaches past the box of a single participant, whose
	// width is fixed: the next participant has to move away instead
	private int asciiOverflow() {
		final LivingSpace right = asciiSpace(true);
		if (right != asciiSpace(false))
			return 0;

		return Math.max(0, asciiMinWidth() - right.getParticipant().asciiDimension().getWidth());
	}

	@Override
	public void asciiAddConstraints() {
		final LivingSpace left = asciiSpace(false);
		final LivingSpace right = asciiSpace(true);
		if (left == right)
			right.ensureAsciiMarginAfter(asciiOverflow());
		else
			right.getAsciiPosD().ensureBiggerThan(left.getAsciiPosB().addFixed(asciiMinWidth()));
	}

	// Exclusive, like LivingSpace.getAsciiPosD()
	private Real asciiFrameRight() {
		return asciiSpace(true).getAsciiPosD().addFixed(asciiOverflow());
	}

	private static ADimension2D asciiNoteDimension(AsciiBlock note) {
		return note == null ? new ADimension2D(0, 0) : new ANote(note).asciiDimension();
	}

	@Override
	public Real getAsciiMinX() {
		return asciiSpace(false).getAsciiPosB().addFixed(-asciiNoteDimension(asciiNoteLeft).getWidth());
	}

	@Override
	public Real getAsciiMaxX() {
		return asciiFrameRight().addFixed(asciiNoteDimension(asciiNoteRight).getWidth() - 1);
	}

	// The three rows of the tab, the text and the bottom border
	private int asciiFrameHeight() {
		return reference.getStrings().size() + 4;
	}

	// One blank row below, like the other tiles
	@Override
	public ADimension2D asciiDimension() {
		final int width = (int) (getAsciiMaxX().getCurrentValue() - getAsciiMinX().getCurrentValue()) + 1;
		final int notesHeight = Math.max(asciiNoteDimension(asciiNoteLeft).getHeight(),
				asciiNoteDimension(asciiNoteRight).getHeight());
		return new ADimension2D(width, Math.max(asciiFrameHeight(), notesHeight) + 1);
	}

	@Override
	public void asciiDraw(InfinitePlan plan) {
		final int left = (int) asciiSpace(false).getAsciiPosB().getCurrentValue();
		final int right = (int) asciiFrameRight().getCurrentValue();
		final int height = asciiFrameHeight();
		final InfinitePlan framePlan = plan.move(left, 0);
		framePlan.opacify(right - left, height);
		final AGroupFrame frame = new AGroupFrame(new ADimension2D(right - left, height), ASCII_TITLE);
		frame.asciiDraw(framePlan);

		// In Unicode, the tab of a group continues down to the bottom border:
		// here, the text takes that place
		final int bodyRow = frame.getBodyRowOffset();
		final InfinitePlan divider = framePlan.move(ASCII_TITLE.length() + 3, 0);
		divider.move(0, bodyRow).opacify(1, height - bodyRow - 1);
		divider.move(0, height - 1).muteChar('\u2567', '\u2550');
		reference.getStrings().asciiDraw(framePlan.move(2, bodyRow));

		if (asciiNoteLeft != null)
			plan.createNoteBox(asciiNoteLeft).asciiDraw(plan.move((int) getAsciiMinX().getCurrentValue(), 0));
		if (asciiNoteRight != null)
			plan.createNoteBox(asciiNoteRight).asciiDraw(plan.move(right, 0));
	}

}
