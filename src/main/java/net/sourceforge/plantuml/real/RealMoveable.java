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
package net.sourceforge.plantuml.real;

abstract class RealMoveable extends AbstractReal implements Real {

	private final RealDebug creationPoint;

	RealMoveable(RealLine line) {
		super(line);
		this.creationPoint = RealDebug.create();
	}

	final public void printCreationStackTrace() {
		RealDebug.printCreationStackTrace(creationPoint);
	}

	abstract void move(double delta);

	// True for a RealImpl and for a fixed offset from one. Reading any other Real
	// before RealLine.compile() can give a value that is not final (RealDeltaLive)
	// or freeze it (RealMax, RealMin)
	boolean isFixedFromImpl() {
		return false;
	}

	final public Real addFixed(double delta) {
		return new RealDelta(this, delta);
	}

}
