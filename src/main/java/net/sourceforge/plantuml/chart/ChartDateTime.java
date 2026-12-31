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
 */
package net.sourceforge.plantuml.chart;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) date-times accepted as
 * keys of a chart, and how they become numbers on an axis and labels back.
 * <p>
 * A date-time is written {@code yyyy-MM-dd'T'HH:mm[:ss[.fff]][Z|±HH:mm]}, as in
 * {@code 2026-12-28T07:20:47}; a space may stand for the {@code T}. A date-time
 * without an offset is read as UTC, so that the drawn chart does not depend on
 * the time zone of the machine: the ticks, placed at round values, are labeled
 * in UTC too.
 * <p>
 * The seconds of an instant are the numbers of the axis: a date-time key of a
 * series is placed as an x value, and a tick value is labeled as a date-time
 * again (see {@link ChartTicks#dateTimeTicks}).
 */
public final class ChartDateTime {

	private static final Pattern DATE_TIME = Pattern
			.compile("(\\d{4}-\\d{2}-\\d{2})[T ](\\d{2}:\\d{2})(:\\d{2})?(\\.\\d{1,9})?(Z|[+-]\\d{2}:?\\d{2})?");

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT);
	private static final DateTimeFormatter DATE_TIME_SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm", Locale.ROOT);
	private static final DateTimeFormatter DATE_TIME_SECONDS_SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss",
			Locale.ROOT);
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
	private static final DateTimeFormatter TIME_SECONDS = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
	private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm", Locale.ROOT);
	private static final DateTimeFormatter FULL_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss",
			Locale.ROOT);

	// Seconds of one day
	private static final double DAY = 86400;

	private ChartDateTime() {
	}

	/**
	 * Whether the text is the date-time accepted as a key: a date, a {@code T}
	 * or a space, an hour and a minute, then optionally the seconds, fractions of
	 * a second, and an offset ({@code Z} or {@code ±HH:mm}). The date and the time
	 * are read as they would be when drawn: a month of 13 or an hour of 25 is not
	 * a date-time.
	 */
	public static boolean isIsoDateTime(String text) {
		if (text == null)
			return false;
		final Matcher matcher = DATE_TIME.matcher(text.trim());
		if (matcher.matches() == false)
			return false;
		return parse(matcher) != null;
	}

	/**
	 * The date-time as the seconds of its instant. A date-time written without an
	 * offset counts as UTC. The caller checks the text with {@link #isIsoDateTime}
	 * first: this method returns 0 for a text that is not a date-time.
	 */
	public static double parseSeconds(String text) {
		final Matcher matcher = DATE_TIME.matcher(text.trim());
		if (matcher.matches() == false)
			return 0;
		final LocalDateTime local = parse(matcher);
		if (local == null)
			return 0;
		final String offset = matcher.group(5);
		if (offset == null || "Z".equals(offset))
			return local.toEpochSecond(ZoneOffset.UTC);
		final int sign = offset.charAt(0) == '-' ? -1 : 1;
		final String digits = offset.substring(1).replace(":", "");
		final int hours = Integer.parseInt(digits.substring(0, 2));
		final int minutes = Integer.parseInt(digits.substring(2, 4));
		return local.toEpochSecond(ZoneOffset.ofHoursMinutes(sign * hours, sign * minutes));
	}

	// The date and the time of a match of the pattern as java.time reads them, or
	// null when the date-time does not exist (a month of 13, an hour of 25, ...)
	private static LocalDateTime parse(Matcher matcher) {
		final StringBuilder iso = new StringBuilder(matcher.group(1)).append('T').append(matcher.group(2));
		if (matcher.group(3) != null)
			iso.append(matcher.group(3));
		else if (matcher.group(4) != null)
			iso.append(":00");
		if (matcher.group(4) != null)
			iso.append(matcher.group(4));
		try {
			return LocalDateTime.parse(iso);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * The label of a tick of a date-time axis: the date alone when the ticks are a
	 * day or more apart, the date and the time when the chart spans more than a
	 * day, else the time alone. Seconds are written when the ticks are less than a
	 * minute apart.
	 */
	public static String formatTick(double value, double step, double range) {
		final LocalDateTime time = ofEpochSecond(value);
		if (step >= DAY)
			return time.format(DATE);
		if (range > DAY)
			return time.format(step < 60 ? DATE_TIME_SECONDS_SHORT : DATE_TIME_SHORT);
		return time.format(step < 60 ? TIME_SECONDS : TIME);
	}

	/**
	 * The date-time of a value of a date-time axis, written in full: it labels the
	 * rows of the value table of the text output.
	 */
	public static String formatFull(double value) {
		final LocalDateTime time = ofEpochSecond(value);
		return time.format(time.getSecond() == 0 ? FULL : FULL_SECONDS);
	}

	private static LocalDateTime ofEpochSecond(double value) {
		return LocalDateTime.ofEpochSecond(Math.round(value), 0, ZoneOffset.UTC);
	}
}
