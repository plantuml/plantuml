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
package net.sourceforge.plantuml.nwdiag.layout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which levels of which columns are taken: a sparse set, with no limit on the
 * number of columns.
 * <p>
 * A column holds vertical intervals of levels. Two intervals may share a column
 * when one ends on the bus where the other starts: a node right under another one.
 */
final class NwOccupancy {

	private final NwLevels levels;
	private final Map<Integer, List<int[]>> taken = new HashMap<>();

	NwOccupancy(NwLevels levels) {
		this.levels = levels;
	}

	boolean isFree(int column, int top, int bottom) {
		final List<int[]> list = taken.get(column);
		if (list == null)
			return true;

		for (int[] interval : list) {
			final int a = interval[0];
			final int b = interval[1];
			final boolean apart = bottom < a || top > b;
			final boolean touching = (bottom == a && levels.isBus(a)) || (top == b && levels.isBus(b));
			if (apart == false && touching == false)
				return false;
		}
		return true;
	}

	void take(int column, int top, int bottom) {
		List<int[]> list = taken.get(column);
		if (list == null) {
			list = new ArrayList<>();
			taken.put(column, list);
		}
		list.add(new int[] { top, bottom });
	}

}
