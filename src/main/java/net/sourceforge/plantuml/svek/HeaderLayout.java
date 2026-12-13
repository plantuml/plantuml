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

import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockEmpty;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.utils.MathUtils;

public class HeaderLayout {

	final private TextBlock name;
	final private TextBlock stereo;
	final private TextBlock generic;
	final private TextBlock circledCharacter;
	final private ClockwiseTopRightBottomLeft padding;

	/**
	 * The space between the circled character and the text, when a style padding
	 * replaces the margins the blocks used to carry: the name always had 3.
	 */
	private static final double GAP_AFTER_CIRCLE = 3;

	public HeaderLayout(TextBlock circledCharacter, TextBlock stereo, TextBlock name, TextBlock generic) {
		this(circledCharacter, stereo, name, generic, null);
	}

	/**
	 * With a null padding, the historical layout: each block comes with its own
	 * margins, and 10 is added to the height of the text. Otherwise the blocks come
	 * without margins and the padding is the space between the border and them; the
	 * generic box still sits on the top right corner, beyond the padding (issue #2622).
	 */
	public HeaderLayout(TextBlock circledCharacter, TextBlock stereo, TextBlock name, TextBlock generic,
			ClockwiseTopRightBottomLeft padding) {
		this.circledCharacter = protectAgaintNull(circledCharacter);
		this.stereo = protectAgaintNull(stereo);
		this.name = protectAgaintNull(name);
		this.generic = protectAgaintNull(generic);
		this.padding = padding;
	}

	private static TextBlock protectAgaintNull(TextBlock block) {
		if (block == null) {
			return new TextBlockEmpty();
		}
		return block;
	}

	public XDimension2D getDimension(StringBounder stringBounder) {
		final XDimension2D nameDim = name.calculateDimension(stringBounder);
		final XDimension2D genericDim = generic.calculateDimension(stringBounder);
		final XDimension2D stereoDim = stereo.calculateDimension(stringBounder);
		final XDimension2D circleDim = circledCharacter.calculateDimension(stringBounder);

		if (padding != null) {
			final double width = padding.getLeft() + circleDim.getWidth() + gapAfterCircle(circleDim)
					+ Math.max(stereoDim.getWidth(), nameDim.getWidth()) + padding.getRight() + genericDim.getWidth();
			final double content = Math.max(circleDim.getHeight(), stereoDim.getHeight() + nameDim.getHeight());
			final double height = Math.max(content + padding.getTop() + padding.getBottom(), genericDim.getHeight());
			return new XDimension2D(width, height);
		}

		final double width = circleDim.getWidth() + Math.max(stereoDim.getWidth(), nameDim.getWidth())
				+ genericDim.getWidth();
		final double height = MathUtils.max(circleDim.getHeight(), stereoDim.getHeight() + nameDim.getHeight() + 10,
				genericDim.getHeight());
		return new XDimension2D(width, height);
	}

	private static double gapAfterCircle(XDimension2D circleDim) {
		if (circleDim.getWidth() == 0)
			return 0;
		return GAP_AFTER_CIRCLE;
	}

	public void drawU(UGraphic ug, double width, double height) {

		final StringBounder stringBounder = ug.getStringBounder();
		final XDimension2D nameDim = name.calculateDimension(stringBounder);
		final XDimension2D genericDim = generic.calculateDimension(stringBounder);
		final XDimension2D stereoDim = stereo.calculateDimension(stringBounder);
		final XDimension2D circleDim = circledCharacter.calculateDimension(stringBounder);

		if (padding != null) {
			drawPadded(ug, width, height, nameDim, genericDim, stereoDim, circleDim);
			return;
		}

		final double widthStereoAndName = Math.max(stereoDim.getWidth(), nameDim.getWidth());
		final double suppWith = Math.max(0, width - circleDim.getWidth() - widthStereoAndName - genericDim.getWidth());
		if (TeaVM.a()) assert suppWith >= 0;

		final double h2 = Math.min(circleDim.getWidth() / 4, suppWith * 0.1);
		final double h1 = (suppWith - h2) / 2;
		if (TeaVM.a()) assert h1 >= 0;
		if (TeaVM.a()) assert h2 >= 0;

		final double xCircle = h1;
		final double yCircle = (height - circleDim.getHeight()) / 2;
		circledCharacter.drawU(ug.apply(new UTranslate(xCircle, yCircle)));

		final double diffHeight = height - stereoDim.getHeight() - nameDim.getHeight();
		final double xStereo = circleDim.getWidth() + (widthStereoAndName - stereoDim.getWidth()) / 2 + h1 + h2;
		final double yStereo = diffHeight / 2;
		stereo.drawU(ug.apply(new UTranslate(xStereo, yStereo)));

		final double xName = circleDim.getWidth() + (widthStereoAndName - nameDim.getWidth()) / 2 + h1 + h2;
		final double yName = diffHeight / 2 + stereoDim.getHeight();
		name.drawU(ug.apply(new UTranslate(xName, yName)));

		if (genericDim.getWidth() > 0) {
			final double delta = 4;
			final double xGeneric = width - genericDim.getWidth() + delta;
			final double yGeneric = -delta;
			generic.drawU(ug.apply(new UTranslate(xGeneric, yGeneric)));
		}
	}

	private void drawPadded(UGraphic ug, double width, double height, XDimension2D nameDim, XDimension2D genericDim,
			XDimension2D stereoDim, XDimension2D circleDim) {
		final double gap = gapAfterCircle(circleDim);
		final double widthStereoAndName = Math.max(stereoDim.getWidth(), nameDim.getWidth());
		final double innerWidth = width - padding.getLeft() - padding.getRight() - genericDim.getWidth();
		final double innerHeight = height - padding.getTop() - padding.getBottom();

		// Any extra width is spread as in the historical layout: the circle and the
		// text move towards the center, the text a little more.
		final double suppWith = Math.max(0, innerWidth - circleDim.getWidth() - gap - widthStereoAndName);
		final double h2 = Math.min(circleDim.getWidth() / 4, suppWith * 0.1);
		final double h1 = (suppWith - h2) / 2;

		final double xCircle = padding.getLeft() + h1;
		final double yCircle = padding.getTop() + (innerHeight - circleDim.getHeight()) / 2;
		circledCharacter.drawU(ug.apply(new UTranslate(xCircle, yCircle)));

		final double xText = xCircle + circleDim.getWidth() + gap + h2;
		final double yStereo = padding.getTop() + (innerHeight - stereoDim.getHeight() - nameDim.getHeight()) / 2;
		stereo.drawU(ug.apply(new UTranslate(xText + (widthStereoAndName - stereoDim.getWidth()) / 2, yStereo)));

		final double yName = yStereo + stereoDim.getHeight();
		name.drawU(ug.apply(new UTranslate(xText + (widthStereoAndName - nameDim.getWidth()) / 2, yName)));

		if (genericDim.getWidth() > 0) {
			final double delta = 4;
			generic.drawU(ug.apply(new UTranslate(width - genericDim.getWidth() + delta, -delta)));
		}
	}

}
