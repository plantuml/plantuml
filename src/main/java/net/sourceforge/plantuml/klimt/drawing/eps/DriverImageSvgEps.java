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

import net.sourceforge.plantuml.klimt.UParam;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.drawing.UDriver;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.shape.UImageSvg;
import net.sourceforge.plantuml.log.Logme;
import net.sourceforge.plantuml.svg.parser.ISvgSpriteParser;
import net.sourceforge.plantuml.svg.parser.SvgNanoParser;
import net.sourceforge.plantuml.svg.parser.SvgSaxParser;
import net.sourceforge.plantuml.teavm.TeaVM;

/**
 * Draws an SVG image (<code>&lt;img:foo.svg&gt;</code>) as PostScript vectors,
 * by handing the SVG to the sprite parser on a UGraphicEps that writes into the
 * same EpsGraphics. An SVG the parser cannot read is skipped rather than
 * aborting the whole export (issue #355).
 */
public class DriverImageSvgEps implements UDriver<UImageSvg, EpsGraphics> {

	private final HColor defaultBackground;
	private final StringBounder stringBounder;
	private final EpsStrategy strategy;

	public DriverImageSvgEps(HColor defaultBackground, StringBounder stringBounder, EpsStrategy strategy) {
		this.defaultBackground = defaultBackground;
		this.stringBounder = stringBounder;
		this.strategy = strategy;
	}

	public void draw(UImageSvg shape, double x, double y, ColorMapper mapper, UParam param, EpsGraphics eps) {
		final UGraphicEps ug = new UGraphicEps(defaultBackground, mapper, stringBounder, strategy, eps);
		try {
			createParser(shape.getSvg(true)).drawU(ug.apply(new UTranslate(x, y)), shape.getScale(), null, null);
		} catch (Exception e) {
			Logme.error(e);
		}
	}

	private static ISvgSpriteParser createParser(String svg) {
		// TeaVM has no javax.xml.parsers: the condition is a compile-time constant
		// there, so the SAX branch is removed from the generated code.
		if (TeaVM.isTeaVM())
			return new SvgNanoParser(svg);
		return new SvgSaxParser(svg);
	}

}
