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
package net.sourceforge.plantuml.klimt.creole.command;

import java.util.Collection;
import java.util.Collections;

import net.sourceforge.plantuml.klimt.creole.legacy.StripeSimple;
import net.sourceforge.plantuml.regex.Matcher2;
import net.sourceforge.plantuml.regex.Pattern2;
import net.sourceforge.plantuml.style.ISkinSimple;
import net.sourceforge.plantuml.utils.NumberParser;

public class CommandCreoleSpace implements Command {

	@Override
	public Collection<String> starters() {
		return Collections.singleton("<s");
	}

	private static final Pattern2 pattern = Pattern2.cmpile("^(\\<space:(\\d+)/?\\>)");

	private CommandCreoleSpace() {
	}

	public static Command create() {
		return new CommandCreoleSpace();
	}

	@Override
	public int matchingSize(String line, int pos) {
		final Matcher2 m = pattern.matcher(line, pos);
		if (m.find() == false)
			return 0;

		return m.group(1).length();
	}

	@Override
	public int executeAndAdvance(ISkinSimple skinSimple, String line, int pos, StripeSimple stripe) {
		final Matcher2 m = pattern.matcher(line, pos);
		if (m.find() == false)
			throw new IllegalStateException();

		// final int size = Integer.parseInt(m.group(2));
		// final FontConfiguration fc1 = stripe.getActualFontConfiguration();
		// final FontConfiguration fc2 = fc1.changeSize(size);
		// stripe.setActualFontConfiguration(fc2);
		// stripe.analyzeAndAdd(m.group(3));
		// A size too large for an int is ignored
		final int size = NumberParser.parseInt(m.group(2), -1);
		if (size != -1)
			stripe.addSpace(size);
		// stripe.setActualFontConfiguration(fc1);
		return m.group(1).length();
	}

}
