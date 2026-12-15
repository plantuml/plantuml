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
package net.sourceforge.plantuml.klimt.drawing.eps;

import java.awt.font.TextLayout;

import net.sourceforge.plantuml.klimt.UParam;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.klimt.drawing.UDriver;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.UFont;
import net.sourceforge.plantuml.klimt.font.UFontFactory;
import net.sourceforge.plantuml.klimt.font.UnusedSpace;
import net.sourceforge.plantuml.klimt.shape.UCenteredCharacter;

public class DriverCenteredCharacterEps implements UDriver<UCenteredCharacter, EpsGraphics> {

	private final EpsStrategy strategy;

	public DriverCenteredCharacterEps(EpsStrategy strategy) {
		this.strategy = strategy;
	}

	public void draw(UCenteredCharacter centeredCharacter, double x, double y, ColorMapper mapper, UParam param,
			EpsGraphics eps) {
		final char c = centeredCharacter.getChar();

		// When the text is written as PostScript text (EPS_TEXT, EPS_DETERMINISTIC),
		// write the character as text too, as DriverCenteredCharacterSvg does for
		// SVG_DETERMINISTIC: the outline of the AWT glyph depends on the fonts of the
		// machine.
		if (strategy == EpsStrategy.WITH_MACRO_AND_TEXT) {
			eps.setStrokeColor(param.getColor().toColor(mapper));
			((EpsGraphicsMacroAndText) eps).drawText(String.valueOf(c),
					FontConfiguration.blackBlueTrue(UFontFactory.monospace(14)), x - 5, y + 5);
			return;
		}

		final UFont font = centeredCharacter.getFont();
		final UnusedSpace unusedSpace = UnusedSpace.getUnusedSpace(font, c);

		final double xpos = x - unusedSpace.getCenterX() - 0.5;
		final double ypos = y - unusedSpace.getCenterY() - 0.5;

		final TextLayout t = font.createTextLayout("" + c);
		eps.setStrokeColor(param.getColor().toColor(mapper));
		DriverTextEps.drawPathIterator(eps, xpos, ypos, t.getOutline(null));
	}

}
