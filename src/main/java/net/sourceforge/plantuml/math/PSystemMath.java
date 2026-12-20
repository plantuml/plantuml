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
package net.sourceforge.plantuml.math;


import java.io.IOException;
import java.io.OutputStream;

import net.sourceforge.plantuml.DirectOsDiagram;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.core.DiagramDescription;
import net.sourceforge.plantuml.core.ImageData;
import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.preproc.PreprocessingArtifact;
import net.sourceforge.plantuml.utils.NumberParser;

public class PSystemMath extends DirectOsDiagram implements FormulaDiagram {

	private String math = "";
	private float scale = 1;
	// The defaults have a dark variant (white formula on a dark box). A color given with
	// "color" or "backgroundcolor" is used as is, in both modes.
	private HColor color = ScientificEquationSafe.DEFAULT_FOREGROUND;
	private HColor backColor = ScientificEquationSafe.DEFAULT_BACKGROUND;

	public PSystemMath(UmlSource source, PreprocessingArtifact preprocessing) {
		super(source, preprocessing);
	}

	public DiagramDescription getDescription() {
		return new DiagramDescription("(Math)");
	}

	@Override
	final protected ImageData exportDiagramNow(OutputStream os, int num, FileFormatOption fileFormat)
			throws IOException {
		final ScientificEquationSafe asciiMath = ScientificEquationSafe.fromAsciiMath(math);
		return asciiMath.export(os, fileFormat, scale, color, backColor);
	}

	public TextBlock getFormulaBlock() {
		return ScientificEquationSafe.fromAsciiMath(math).getTextBlock(color, getFormulaBackground());
	}

	public HColor getFormulaBackground() {
		return backColor;
	}

	public double getFormulaScale() {
		return scale;
	}

	public void doCommandLine(String line) {
		// The options may be indented: read their values from the trimmed line, where lineLower found them
		final String trimmed = StringUtils.trin(line);
		final String lineLower = StringUtils.goLowerCase(trimmed);
		final String colorParam = "color ";
		final String backParam = "backgroundcolor ";
		if (lineLower.startsWith(colorParam)) {
			final HColor col3 = getColor(trimmed.substring(colorParam.length()));
			if (col3 != null) {
				color = col3;
			}
		} else if (lineLower.startsWith(backParam)) {
			final HColor col3 = getColor(trimmed.substring(backParam.length()));
			if (col3 != null) {
				backColor = col3;
			}
		} else if (lineLower.startsWith("scale ")) {
			final String value = trimmed.substring("scale ".length());
			// Not a number: ignored. Float.parseFloat cannot throw once isDouble agreed.
			if (NumberParser.isDouble(value)) {
				final float scale1 = Float.parseFloat(value);
				if (scale1 > 0)
					scale = scale1;
			}
		} else if (lineLower.startsWith("dpi ")) {
			final String value = trimmed.substring("dpi ".length());
			// Not a number: ignored. Float.parseFloat cannot throw once isDouble agreed.
			if (NumberParser.isDouble(value)) {
				final float dpi1 = Float.parseFloat(value);
				if (dpi1 > 0)
					scale = dpi1 / 96;
			}
		} else {
			this.math = line;

		}
	}

	private HColor getColor(final String col) {
		return col == null ? null : HColorSet.instance().getColorOrWhite(col);
	}

}
