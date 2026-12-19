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

import net.sourceforge.plantuml.asciiverse.AsciiBlock;
import net.sourceforge.plantuml.real.Real;
import net.sourceforge.plantuml.sequencediagram.Event;

public interface Tile extends AsciiBlock {

	public double getPreferredHeight();

	public void onGaugeResolved();

	public YGauge getYGauge();

	public void addConstraints();

	// ASCII counterpart of addConstraints(): declares this tile's constraints
	// on the dedicated ASCII Real graph (getAsciiPosB/C/D... on LivingSpace),
	// convention 1.0 = 1 char. Default no-op so the ~30 existing Tile
	// implementations compile unchanged; each is migrated incrementally,
	// exactly like asciiDraw()/asciiDimension().
	public default void asciiAddConstraints() {
	}

	public default Real getAsciiMinX() {
		return null;
	}

	public default Real getAsciiMaxX() {
		return null;
	}

	public Real getMinX();

	public Real getMaxX();

	// The bound a GroupingTile should size its own drawn frame around, as
	// opposed to getMinX()/getMaxX() -- which most tiles answer identically,
	// hence the default delegating straight to them. They diverge only for a
	// tile whose LAYOUT reservation (what keeps the next/previous participant
	// far enough away, unrelated to this) is deliberately wider than what it
	// actually draws: a self-message loop's fixed component width reserves a
	// few pixels nothing ever paints into (see
	// ComponentRoseSelfArrow.getDrawnWidth()), which a group wrapped around
	// just that loop has no reason to inherit as blank space inside its own
	// frame. CommunicationTileSelf and its two note-wrapping siblings are the
	// only overrides; everything else -- including participant spacing
	// itself, which deliberately keeps using getMinX()/getMaxX() -- is
	// unaffected.
	public default Real getDrawnMinX() {
		return getMinX();
	}

	public default Real getDrawnMaxX() {
		return getMaxX();
	}

	public double getMiddleX();

	public Event getEvent();

	public double getContactPointRelative();

	// The lowest drawn Y of the contact line: for a slanted message the
	// receiving end sits below the base contact point, so anything that has to
	// clear the whole arrow (a duration between two messages) must anchor there
	// https://github.com/plantuml/plantuml/issues/2361
	public default double getContactPointLowestRelative() {
		return getContactPointRelative();
	}

	public double getZZZ();

	public boolean matchAnchor(String anchor);

}
