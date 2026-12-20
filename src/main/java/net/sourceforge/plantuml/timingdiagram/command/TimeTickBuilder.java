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
package net.sourceforge.plantuml.timingdiagram.command;

import java.math.BigDecimal;

import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexOptional;
import net.sourceforge.plantuml.regex.RegexOr;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.timingdiagram.Clocks;
import net.sourceforge.plantuml.timingdiagram.TimeTick;
import net.sourceforge.plantuml.timingdiagram.TimingFormat;
import net.sourceforge.plantuml.utils.NumberParser;

public class TimeTickBuilder {

	public static IRegex expressionAtWithoutArobase(String name) {
		return new RegexOr( //
				new RegexLeaf(2, name + "CODE", ":([%pLN_.]+)([-+][.\\d]+)?"), //
				new RegexLeaf(3, name + "DATE", "(\\d+)/(\\d+)/(\\d+)"), //
				new RegexLeaf(3, name + "HOUR", "(\\d+):(\\d+):(\\d+)"), //
				new RegexLeaf(2, name + "DIGIT", "(\\+?)(-?\\d+\\.?\\d*)"), //
				new RegexLeaf(2, name + "CLOCK", "([%pLN_.@]+)\\*(\\d+)"));
	}

	public static IRegex expressionAtWithArobase(String name) {
		return new RegexConcat( //
				new RegexLeaf("@"), //
				expressionAtWithoutArobase(name));
	}

	public static IRegex optionalExpressionAtWithArobase(String name) {
		return new RegexOptional(expressionAtWithArobase(name));
	}

	// True when the time expression NAME refers to a time label (:code) or a clock (clk*2), the only forms that
	// parseTimeTick cannot always resolve.
	// It is also true for a number the regex lets through but that cannot be read (too large for an int, or
	// "1.2.3"), which parseTimeTick resolves to null too.
	public static boolean refersToLabelOrClock(String name, RegexResult arg) {
		return arg.get(name + "CODE", 0) != null || arg.get(name + "CLOCK", 0) != null
				|| invalidNumber(name, arg) != null;
	}

	// The first number of the time expression NAME that cannot be read, or null when there is none.
	private static String invalidNumber(String name, RegexResult arg) {
		final String delta = arg.get(name + "CODE", 1);
		// [-+][.\d]+ : BigDecimal and Double read the same strings of this shape
		if (delta != null && NumberParser.isDouble(delta) == false)
			return delta;
		if (arg.get(name + "CLOCK", 0) != null && NumberParser.isInt(arg.get(name + "CLOCK", 1)) == false)
			return arg.get(name + "CLOCK", 1);
		for (String key : new String[] { "HOUR", "DATE" })
			if (arg.get(name + key, 0) != null)
				for (int i = 0; i < 3; i++)
					if (NumberParser.isInt(arg.get(name + key, i)) == false)
						return arg.get(name + key, i);
		return null;
	}

	// The error message for a time expression NAME that parseTimeTick resolved to null.
	public static String unknownTime(String name, RegexResult arg) {
		final String invalid = invalidNumber(name, arg);
		if (invalid != null)
			return "Invalid number \"" + invalid + "\"";

		final String code = arg.get(name + "CODE", 0);
		if (code != null)
			return "Unknown time label :" + code;

		final String clockName = arg.get(name + "CLOCK", 0);
		if (clockName != null)
			return "Unknown clock " + clockName;

		return "Unknown time";
	}

	public static TimeTick parseTimeTick(String name, RegexResult arg, Clocks clock) {
		if (invalidNumber(name, arg) != null)
			return null;

		final String code = arg.get(name + "CODE", 0);
		if (code != null) {
			final String delta = arg.get(name + "CODE", 1);
			TimeTick result = clock.getCodeValue(code);
			if (result == null || delta == null)
				return result;

			final BigDecimal value = result.getTime().add(new BigDecimal(delta));
			return new TimeTick(value, TimingFormat.DECIMAL);
		}
		final String clockName = arg.get(name + "CLOCK", 0);
		if (clockName != null) {
			// Checked by invalidNumber
			final int number = NumberParser.parseInt(arg.get(name + "CLOCK", 1), 0);
			return clock.getClockValue(clockName, number);
		}
		final String hour = arg.get(name + "HOUR", 0);
		if (hour != null) {
			final int h = NumberParser.parseInt(arg.get(name + "HOUR", 0), 0);
			final int m = NumberParser.parseInt(arg.get(name + "HOUR", 1), 0);
			final int s = NumberParser.parseInt(arg.get(name + "HOUR", 2), 0);
			final BigDecimal value = new BigDecimal(3600 * h + 60 * m + s);
			return new TimeTick(value, TimingFormat.HOUR);
		}
		final String date = arg.get(name + "DATE", 0);
		if (date != null) {
			final int yy = NumberParser.parseInt(arg.get(name + "DATE", 0), 0);
			final int mm = NumberParser.parseInt(arg.get(name + "DATE", 1), 0);
			final int dd = NumberParser.parseInt(arg.get(name + "DATE", 2), 0);

			return TimingFormat.createDate(yy, mm, dd, clock.getTimingFormatDate());
		}
		final String number = arg.get(name + "DIGIT", 1);
		if (number == null)
			return clock.getNow();

		final boolean isRelative = "+".equals(arg.get(name + "DIGIT", 0));
		BigDecimal value = new BigDecimal(number);
		if (isRelative && clock.getNow() != null)
			value = clock.getNow().getTime().add(value);

		return new TimeTick(value, TimingFormat.DECIMAL);
	}

	// Pure description of the time expression matched by expressionAtWithoutArobase(name), mirroring the
	// branch order of parseTimeTick but without resolving against clock/diagram state.
	@Explain
	public static String describeTime(String name, RegexResult arg) {
		if (arg.get(name + "CODE", 0) != null) {
			final String delta = arg.get(name + "CODE", 1);
			if (delta != null)
				return "time '" + arg.get(name + "CODE", 0) + "' shifted by " + delta;
			return "time '" + arg.get(name + "CODE", 0) + "'";
		}
		if (arg.get(name + "CLOCK", 0) != null)
			return "tick " + arg.get(name + "CLOCK", 1) + " of clock '" + arg.get(name + "CLOCK", 0) + "'";
		if (arg.get(name + "HOUR", 0) != null)
			return "hour " + arg.get(name + "HOUR", 0) + ":" + arg.get(name + "HOUR", 1) + ":" + arg.get(name + "HOUR", 2);
		if (arg.get(name + "DATE", 0) != null)
			return "date " + arg.get(name + "DATE", 0) + "/" + arg.get(name + "DATE", 1) + "/" + arg.get(name + "DATE", 2);
		final String number = arg.get(name + "DIGIT", 1);
		if (number != null) {
			final boolean isRelative = "+".equals(arg.get(name + "DIGIT", 0));
			if (isRelative)
				return "a relative offset of " + number;
			return "time " + number;
		}
		// No numeric value: parseTimeTick falls back to the current time
		return "the current time";
	}

}
