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
package net.sourceforge.plantuml.svek.image;

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.klimt.UStroke;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.StyleBuilder;

public class EntityImageStateEmptyDescription extends EntityImageStateCommon {

	final private static int MIN_WIDTH = 50;
	final private static int MIN_HEIGHT = 40;

	/**
	 * The style padding around the name, null when no style declares one (or only
	 * "root" does, see Style#getPaddingNotFromRoot): the name is then centered in a
	 * box 10 larger than it, as it always was (issue #2622).
	 */
	final private ClockwiseTopRightBottomLeft padding;

	public EntityImageStateEmptyDescription(Entity entity) {
		super(entity);
		final StyleBuilder styleBuilder = getSkinParam().getCurrentStyleBuilder();
		this.padding = getStyleStateName(entity.getStereotype(), styleBuilder).getPaddingNotFromRoot(styleBuilder);
	}

	@Override
	public XDimension2D calculateDimensionSlow(StringBounder stringBounder) {
		final XDimension2D dim = name.calculateDimension(stringBounder);
		final XDimension2D result;
		if (padding == null)
			result = dim.delta(MARGIN * 2);
		else
			result = dim.delta(padding.getLeft() + padding.getRight(), padding.getTop() + padding.getBottom());
		return result.atLeast(MIN_WIDTH, MIN_HEIGHT);
	}

	final public void drawU(UGraphic ug) {
		if (url != null)
			ug.startUrl(url);

		final StringBounder stringBounder = ug.getStringBounder();
		final XDimension2D dimTotal = calculateDimension(stringBounder);
		final XDimension2D dimHeader = name.calculateDimension(stringBounder);

		final UStroke stroke = getStyleState().getStroke(lineConfig.getColors());

		ug = applyColor(ug, getStyleStateDescription());
		ug = ug.apply(stroke);

		ug.draw(getShape(dimTotal));

		final double xDesc;
		final double yDesc;
		if (padding == null) {
			xDesc = (dimTotal.getWidth() - dimHeader.getWidth()) / 2;
			yDesc = (dimTotal.getHeight() - dimHeader.getHeight()) / 2;
		} else {
			// Centered inside the padding, the box being possibly larger (minimum size)
			xDesc = padding.getLeft()
					+ (dimTotal.getWidth() - padding.getLeft() - padding.getRight() - dimHeader.getWidth()) / 2;
			yDesc = padding.getTop()
					+ (dimTotal.getHeight() - padding.getTop() - padding.getBottom() - dimHeader.getHeight()) / 2;
		}
		name.drawU(ug.apply(new UTranslate(xDesc, yDesc)));

		if (url != null)
			ug.closeUrl();

	}

}
