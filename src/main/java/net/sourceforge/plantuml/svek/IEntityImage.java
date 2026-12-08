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

import net.sourceforge.plantuml.abel.Hideable;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.shape.TextBlock;

public interface IEntityImage extends Hideable, TextBlock {

	public static final int CORNER = 25;
	public static final int MARGIN = 5;
	public static final int MARGIN_LINE = 5;

	public ShapeType getShapeType();

	public Margins getShield(StringBounder stringBounder);

	/**
	 * The room Smetana keeps around the image for what the image draws outside of
	 * it. By default the shield the dot pipeline keeps with its label table.
	 */
	public default Margins getLayoutShield(StringBounder stringBounder) {
		return getShield(stringBounder);
	}

	public double getOverscanX(StringBounder stringBounder);

	public default boolean isCrash() {
		return false;
	}

	/**
	 * How far from each corner the painted border starts to run straight along
	 * the sides of the image's box, or a negative value if the image does not
	 * paint its box. Orthogonal routing in Smetana moves edge attachments only
	 * along that straight part.
	 */
	public default double getStraightBorderInset() {
		return -1;
	}

}