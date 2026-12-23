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
package net.sourceforge.plantuml.tim.builtin;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.sourceforge.plantuml.text.StringLocated;
import net.sourceforge.plantuml.tim.EaterException;
import net.sourceforge.plantuml.tim.TContext;
import net.sourceforge.plantuml.tim.TFunctionSignature;
import net.sourceforge.plantuml.tim.TMemory;
import net.sourceforge.plantuml.tim.expression.TValue;

public class RandomFunction extends SimpleReturnFunction {

	private static final TFunctionSignature SIGNATURE = new TFunctionSignature("%random", 2);

	public TFunctionSignature getSignature() {
		return SIGNATURE;
	}

	@Override
	public boolean canCover(int nbArg, Set<String> namedArgument) {
		return nbArg == 0 || nbArg == 1 || nbArg == 2;
	}

	// Shared by all the diagrams (and threads): the function holds no state of its own.
	private static final Random RANDOM = new Random();

	/** A number in [0, bound). Shared by <code>%random</code> and <code>puml.random</code>. */
	public static synchronized int nextInt(int bound) {
		return RANDOM.nextInt(bound);
	}

	@Override
	public TValue executeReturnFunction(TContext context, TMemory memory, StringLocated location, List<TValue> values,
			Map<String, TValue> named) throws EaterException {
		switch (values.size()) {
		case 0:
			return TValue.fromInt(nextInt(2));

		case 1:
			final Integer mx = values.get(0).toInt();
			if (mx <= 0)
				throw new EaterException("%random: the bound must be greater than 0", location);
			return TValue.fromInt(nextInt(mx));

		case 2:
			final Integer min = values.get(0).toInt();
			final Integer max = values.get(1).toInt();
			// max - min as a long: it can overflow an int, like %random(-2000000000, 2000000000)
			if ((long) max - min <= 0)
				throw new EaterException("%random: the maximum must be greater than the minimum", location);
			if ((long) max - min > Integer.MAX_VALUE)
				throw new EaterException("%random: the range is too large", location);
			return TValue.fromInt(nextInt(max - min) + min);

		default:
			assert false; // Should not append because of canCover()
			throw new EaterException("Error on Random: Too many argument", location);
		}
	}
}
