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
 */
package net.sourceforge.plantuml.nwdiag.pixel;

import net.sourceforge.plantuml.klimt.Fashion;
import net.sourceforge.plantuml.klimt.UPath;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;

/**
 * A node of shape hexagon: {@code USymbolHexagon.asSmall()} places the label but
 * draws no outline (description diagrams draw it from the Graphviz polygon), so the
 * outline is drawn here, its flat top and bottom over the label.
 */
final class NwHexagon implements TextBlock {

	private final TextBlock label;
	private final Fashion fashion;

	NwHexagon(TextBlock label, Fashion fashion) {
		this.label = label;
		this.fashion = fashion;
	}

	@Override
	public XDimension2D calculateDimension(StringBounder stringBounder) {
		return label.calculateDimension(stringBounder);
	}

	@Override
	public void drawU(UGraphic ug) {
		final XDimension2D dim = calculateDimension(ug.getStringBounder());
		final double width = dim.getWidth();
		final double height = dim.getHeight();
		final double dx = width / 4;
		final UPath outline = UPath.none();
		outline.moveTo(0, height / 2);
		outline.lineTo(dx, 0);
		outline.lineTo(width - dx, 0);
		outline.lineTo(width, height / 2);
		outline.lineTo(width - dx, height);
		outline.lineTo(dx, height);
		outline.lineTo(0, height / 2);
		outline.closePath();
		outline.setDeltaShadow(fashion.getDeltaShadow());
		fashion.apply(ug).draw(outline);
		label.drawU(ug);
	}

}
