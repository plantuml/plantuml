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
package net.sourceforge.plantuml.chart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The ticks of the axes of a chart, and how their values are written. They depend
 * only on the axes, not on the way the chart is drawn: the graphic renderers and the
 * text one place their ticks at the same values, with the same labels.
 */
public final class ChartTicks {

	// Number of intervals drawn by the automatic ticks of a value axis
	private static final int TICK_INTERVALS = 5;

	private ChartTicks() {
	}

	/**
	 * A tick: its value, its position along the axis from 0 (min) to 1 (max), and its
	 * label.
	 */
	public static final class Tick {

		private final double value;
		private final double ratio;
		private final String label;

		Tick(double value, double ratio, String label) {
			this.value = value;
			this.ratio = ratio;
			this.label = label;
		}

		public double getValue() {
			return value;
		}

		public double getRatio() {
			return ratio;
		}

		public String getLabel() {
			return label;
		}
	}

	/**
	 * The ticks of a vertical value axis (and of the radial scale of a radar): custom
	 * ticks if defined, else ticks every "spacing", else five automatic intervals.
	 */
	public static List<Tick> valueTicks(ChartAxis axis) {
		final List<Tick> result = new ArrayList<>();
		final double range = axis.getMax() - axis.getMin();
		if (axis.hasCustomTicks()) {
			for (Map.Entry<Double, String> entry : axis.getCustomTicks().entrySet()) {
				final double ratio = (entry.getKey() - axis.getMin()) / range;
				// Skip if outside axis range
				if (ratio >= 0 && ratio <= 1)
					result.add(new Tick(entry.getKey(), ratio, entry.getValue()));
			}
		} else if (axis.hasTickSpacing()) {
			final double spacing = axis.getTickSpacing();
			// Calculate starting value (round up to nearest spacing interval)
			final double startValue = Math.ceil(axis.getMin() / spacing) * spacing;
			for (double value = startValue; value <= axis.getMax(); value += spacing) {
				// Avoid floating point precision issues
				if (value > axis.getMax() + spacing * 0.01)
					break;
				result.add(new Tick(value, (value - axis.getMin()) / range, formatValue(value)));
			}
		} else {
			for (int i = 0; i <= TICK_INTERVALS; i++) {
				final double value = tickValue(axis, range, i);
				result.add(new Tick(value, (double) i / TICK_INTERVALS, formatValue(value)));
			}
		}
		return result;
	}

	/**
	 * The ticks of the value axis of a horizontal chart, drawn along the bottom: always
	 * the five automatic intervals, written as integers.
	 */
	// The i-th of the automatic ticks. range * i overflows when range is above
	// Double.MAX_VALUE / 5 (an axis fitted to -1.7e308 and 1), and every tick but the
	// first was then labelled "Infinity": range / 5 * i is used in that case only, so that
	// ordinary ticks keep the exact value they always had
	private static double tickValue(ChartAxis axis, double range, int i) {
		final double scaled = range * i;
		if (Double.isInfinite(scaled))
			return axis.getMin() + range / TICK_INTERVALS * i;
		return axis.getMin() + scaled / TICK_INTERVALS;
	}

	public static List<Tick> horizontalValueTicks(ChartAxis axis) {
		final List<Tick> result = new ArrayList<>();
		final double range = axis.getMax() - axis.getMin();
		for (int i = 0; i <= TICK_INTERVALS; i++) {
			final double value = tickValue(axis, range, i);
			result.add(new Tick(value, (double) i / TICK_INTERVALS, String.format(Locale.ROOT, "%.0f", value)));
		}
		return result;
	}

	/**
	 * The ticks of a numeric h-axis (coordinate pairs, or an h-axis range): one every
	 * "spacing" when given, else about ten, starting at a multiple of the interval.
	 * They are placed by their value, as the points of the series.
	 */
	public static List<Tick> numericTicks(ChartAxis axis, Integer spacing) {
		if (axis == null)
			return Collections.emptyList();
		final List<Tick> result = new ArrayList<>();
		final double range = axis.getMax() - axis.getMin();
		final double tickInterval = spacing != null && spacing > 0 ? spacing : range / 10.0;

		// Find the starting tick value (round down to nearest multiple of tickInterval)
		final double startValue = Math.floor(axis.getMin() / tickInterval) * tickInterval;
		for (double value = startValue; value <= axis.getMax() + tickInterval * 0.01; value += tickInterval) {
			// Skip if outside axis range
			if (value < axis.getMin() - tickInterval * 0.01 || value > axis.getMax() + tickInterval * 0.01)
				continue;
			result.add(new Tick(value, (value - axis.getMin()) / range, formatNumericValue(value)));
		}
		return result;
	}

	/**
	 * The ticks of a date-time h-axis (ISO date-time keys placed by elapsed time,
	 * see {@link ChartDateTime}): one every "spacing" seconds when given, else
	 * about ten, at round intervals of a second, a minute, an hour or a day. They
	 * are placed by their value, as the points of the series, and labeled as
	 * date-times.
	 */
	public static List<Tick> dateTimeTicks(ChartAxis axis, Integer spacing) {
		if (axis == null)
			return Collections.emptyList();
		final List<Tick> result = new ArrayList<>();
		final double range = axis.getMax() - axis.getMin();
		final double tickInterval = spacing != null && spacing > 0 ? spacing : dateTimeInterval(range);

		final double startValue = Math.floor(axis.getMin() / tickInterval) * tickInterval;
		for (double value = startValue; value <= axis.getMax() + tickInterval * 0.01; value += tickInterval) {
			// Skip if outside axis range
			if (value < axis.getMin() - tickInterval * 0.01 || value > axis.getMax() + tickInterval * 0.01)
				continue;
			result.add(new Tick(value, (value - axis.getMin()) / range,
					ChartDateTime.formatTick(value, tickInterval, range)));
		}
		return result;
	}

	// The round interval of a date-time axis giving about ten ticks: a multiple of a
	// second, a minute or an hour, then one or more days (a week, a month of 30 days,
	// a year of 365 days)
	private static double dateTimeInterval(double range) {
		for (double step : new double[] { 1, 2, 5, 10, 15, 30 })
			if (fits(range, step))
				return step;
		for (double step : new double[] { 60, 120, 300, 600, 900, 1800 })
			if (fits(range, step))
				return step;
		for (double step : new double[] { 3600, 7200, 10800, 14400, 21600, 43200 })
			if (fits(range, step))
				return step;
		for (double step : new double[] { 86400, 172800, 604800, 1209600, 2592000, 5184000, 7776000, 31536000 })
			if (fits(range, step))
				return step;
		return Math.ceil(range / 10.0);
	}

	private static boolean fits(double range, double interval) {
		return range / interval <= 10;
	}

	/**
	 * A value on a value axis, or on a point label: 0.80 is written 0.8, as the
	 * automatic range gives ticks like 0, 0.8, 1.6 ...
	 */
	public static String formatValue(double value) {
		if (Math.abs(value) < 0.01 && value != 0)
			return formatScientific(value);
		if (value == (long) value)
			return String.format(Locale.ROOT, "%d", (long) value);
		return String.format(Locale.ROOT, "%.2f", value).replaceAll("0+$", "");
	}

	// A value on a numeric h-axis: one decimal at most
	private static String formatNumericValue(double value) {
		if (Math.abs(value) < 0.01 && value != 0)
			return formatScientific(value);
		if (value == (long) value)
			return String.format(Locale.ROOT, "%d", (long) value);
		return String.format(Locale.ROOT, "%.1f", value);
	}

	/**
	 * The text of {@code formatScientific(value)} for a finite value:
	 * three significant digits and a signed exponent of at least two digits (1.25e-03,
	 * 4.90e-324). The String.format of TeaVM (C, JS and Wasm builds) has no {@code %e},
	 * so the digits are taken from Double.toString and rounded half up, as the JVM's
	 * Formatter does.
	 */
	public static String formatScientific(double value) {
		final StringBuilder sb = new StringBuilder();
		if (value < 0)
			sb.append('-');
		// "0.00125", "1.25E-4", "4.9E-324", "123.0"
		final String text = Double.toString(Math.abs(value));
		final int e = text.indexOf('E');
		final String mantissa = e < 0 ? text : text.substring(0, e);
		int exponent = e < 0 ? 0 : Integer.parseInt(text.substring(e + 1));
		final int dot = mantissa.indexOf('.');
		exponent += (dot < 0 ? mantissa.length() : dot) - 1;
		String digits = mantissa.replace(".", "");
		int lead = 0;
		while (lead < digits.length() - 1 && digits.charAt(lead) == '0') {
			lead++;
			exponent--;
		}
		digits = digits.substring(lead);

		final int[] kept = new int[3];
		for (int i = 0; i < kept.length; i++)
			kept[i] = i < digits.length() ? digits.charAt(i) - '0' : 0;
		if (digits.length() > kept.length && digits.charAt(kept.length) >= '5') {
			int i = kept.length - 1;
			while (i >= 0) {
				kept[i]++;
				if (kept[i] < 10)
					break;
				kept[i] = 0;
				i--;
			}
			if (i < 0) {
				// 9.995 -> 10.0: one more power of ten
				kept[0] = 1;
				exponent++;
			}
		}

		sb.append(kept[0]).append('.').append(kept[1]).append(kept[2]).append('e');
		sb.append(exponent < 0 ? '-' : '+');
		final int abs = Math.abs(exponent);
		if (abs < 10)
			sb.append('0');
		sb.append(abs);
		return sb.toString();
	}
}
