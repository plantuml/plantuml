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
package net.sourceforge.plantuml.utils;

/**
 * Reads numbers without throwing: every method returns a value the caller tests
 * (a default value, <code>null</code>, or a boolean), so that no caller needs a
 * <code>try</code>/<code>catch (NumberFormatException)</code>.
 * <p>
 * Why: TeaVM C turns every <code>try</code> into <code>setjmp</code>, which is
 * expensive on WebAssembly targets without exception handling, even when no
 * exception is thrown; and on the JVM, building an exception and its stack trace
 * is expensive when one is. This class has no <code>try</code> at all, and calls no
 * method that could throw on the inputs it lets through.
 * <p>
 * <b>Integers</b> (<code>int</code> and <code>long</code>, any radix from 2 to 36)
 * follow exactly the grammar of {@link Integer#parseInt(String, int)} and
 * {@link Long#parseLong(String, int)}, and give the same value:
 * <ul>
 * <li>an optional <code>+</code> or <code>-</code>, then at least one digit;</li>
 * <li>a digit is anything {@link Character#digit(char, int)} accepts, so non
 * ASCII digits (<code>"\u0661\u0662"</code>, Arabic-Indic) are read, as the JDK
 * does;</li>
 * <li>no space anywhere: callers that trimmed before still trim;</li>
 * <li>a value out of range is invalid (no wrap-around), and so is
 * <code>null</code>, the empty string, a lone sign, or a radix outside 2..36.</li>
 * </ul>
 * <p>
 * <b>Doubles</b> follow the grammar of {@link Double#parseDouble(String)},
 * with one deliberate exception:
 * <ul>
 * <li>leading and trailing characters up to <code>' '</code> are ignored, as
 * {@link String#trim()} does;</li>
 * <li>an optional sign, then digits with an optional point (<code>"1"</code>,
 * <code>"1."</code>, <code>".5"</code>, but not <code>"."</code>), then an
 * optional exponent (<code>"1e3"</code>, <code>"1E-3"</code>, but not
 * <code>"1e"</code>), then an optional <code>f</code>, <code>F</code>,
 * <code>d</code> or <code>D</code> suffix; only ASCII digits;</li>
 * <li><code>"NaN"</code> and <code>"Infinity"</code>, with an optional sign;</li>
 * <li>a literal too large is Infinity (<code>"1e309"</code>), one too small is a
 * zero, signs kept, as the JDK does;</li>
 * <li><b>hexadecimal floating point literals (<code>"0x1p3"</code>) are
 * invalid</b>, though the JDK reads them: the TeaVM implementation of
 * <code>Double.parseDouble</code> throws on them, so letting them through would
 * bring back an exception there. No PlantUML input relies on them.</li>
 * </ul>
 * For a valid input, the result is bit for bit the one of
 * <code>Double.parseDouble</code>: a short literal is computed here (an exact
 * integer of at most 53 bits, times or divided by an exact power of ten, which
 * IEEE 754 rounds correctly), anything else is handed to
 * <code>Double.parseDouble</code>, which can no longer throw since the syntax was
 * checked first. <code>null</code> is invalid (the JDK throws a
 * NullPointerException).
 * <p>
 * The variants taking <code>start</code> and <code>end</code> read
 * <code>s.subSequence(start, end)</code> without creating it.
 */
public final class NumberParser {

	private NumberParser() {
	}

	// ------------------------------------------------------------------ int

	/**
	 * Whether {@link Integer#parseInt(String)} would accept <code>s</code>.
	 */
	public static boolean isInt(CharSequence s) {
		// A valid input gives the same value whatever the default: an invalid one
		// is the only way to get each default back.
		return parseInt(s, 0) != 0 || parseInt(s, 1) != 1;
	}

	/**
	 * <code>Integer.parseInt(s)</code>, or <code>defaultValue</code> where it would
	 * throw.
	 */
	public static int parseInt(CharSequence s, int defaultValue) {
		if (s == null)
			return defaultValue;
		return parseInt(s, 0, s.length(), 10, defaultValue);
	}

	/**
	 * <code>Integer.parseInt(s)</code>, or <code>null</code> where it would throw.
	 */
	public static Integer parseIntOrNull(CharSequence s) {
		final int value = parseInt(s, 0);
		if (value != 0)
			return Integer.valueOf(value);
		if (parseInt(s, 1) == 0)
			return Integer.valueOf(0);
		return null;
	}

	/**
	 * <code>Integer.parseInt(s, 16)</code>, or <code>defaultValue</code> where it
	 * would throw. Upper and lower case digits are both read; there is no
	 * <code>0x</code> or <code>#</code> prefix.
	 */
	public static int parseHex(CharSequence s, int defaultValue) {
		if (s == null)
			return defaultValue;
		return parseInt(s, 0, s.length(), 16, defaultValue);
	}

	/**
	 * <code>Integer.parseInt(s.subSequence(start, end).toString(), radix)</code>, or
	 * <code>defaultValue</code> where it would throw.
	 */
	public static int parseInt(CharSequence s, int start, int end, int radix, int defaultValue) {
		if (s == null || start >= end || radix < Character.MIN_RADIX || radix > Character.MAX_RADIX)
			return defaultValue;

		// The algorithm of Integer.parseInt: accumulate negatively, so that
		// Integer.MIN_VALUE needs no special case.
		int i = start;
		boolean negative = false;
		int limit = -Integer.MAX_VALUE;
		final char first = s.charAt(i);
		if (first < '0') {
			if (first == '-') {
				negative = true;
				limit = Integer.MIN_VALUE;
			} else if (first != '+') {
				return defaultValue;
			}
			i++;
			if (i == end)
				return defaultValue;
		}
		final int multmin = limit / radix;
		int result = 0;
		while (i < end) {
			final int digit = digit(s.charAt(i++), radix);
			if (digit < 0 || result < multmin)
				return defaultValue;
			result *= radix;
			if (result < limit + digit)
				return defaultValue;
			result -= digit;
		}
		return negative ? result : -result;
	}

	// ----------------------------------------------------------------- long

	/**
	 * Whether {@link Long#parseLong(String)} would accept <code>s</code>.
	 */
	public static boolean isLong(CharSequence s) {
		return parseLong(s, 0L) != 0L || parseLong(s, 1L) != 1L;
	}

	/**
	 * <code>Long.parseLong(s)</code>, or <code>defaultValue</code> where it would
	 * throw.
	 */
	public static long parseLong(CharSequence s, long defaultValue) {
		if (s == null)
			return defaultValue;
		return parseLong(s, 0, s.length(), 10, defaultValue);
	}

	/**
	 * <code>Long.parseLong(s, radix)</code>, or <code>null</code> where it would
	 * throw.
	 */
	public static Long parseLongOrNull(CharSequence s, int radix) {
		if (s == null)
			return null;
		final long value = parseLong(s, 0, s.length(), radix, 0L);
		if (value != 0L)
			return Long.valueOf(value);
		if (parseLong(s, 0, s.length(), radix, 1L) == 0L)
			return Long.valueOf(0L);
		return null;
	}

	/**
	 * <code>Long.parseLong(s.subSequence(start, end).toString(), radix)</code>, or
	 * <code>defaultValue</code> where it would throw.
	 */
	public static long parseLong(CharSequence s, int start, int end, int radix, long defaultValue) {
		if (s == null || start >= end || radix < Character.MIN_RADIX || radix > Character.MAX_RADIX)
			return defaultValue;

		int i = start;
		boolean negative = false;
		long limit = -Long.MAX_VALUE;
		final char first = s.charAt(i);
		if (first < '0') {
			if (first == '-') {
				negative = true;
				limit = Long.MIN_VALUE;
			} else if (first != '+') {
				return defaultValue;
			}
			i++;
			if (i == end)
				return defaultValue;
		}
		final long multmin = limit / radix;
		long result = 0;
		while (i < end) {
			final int digit = digit(s.charAt(i++), radix);
			if (digit < 0 || result < multmin)
				return defaultValue;
			result *= radix;
			if (result < limit + digit)
				return defaultValue;
			result -= digit;
		}
		return negative ? result : -result;
	}

	/**
	 * {@link Character#digit(char, int)}, without its lookup for ASCII.
	 */
	private static int digit(char c, int radix) {
		final int value;
		if (c >= '0' && c <= '9')
			value = c - '0';
		else if (c >= 'a' && c <= 'z')
			value = c - 'a' + 10;
		else if (c >= 'A' && c <= 'Z')
			value = c - 'A' + 10;
		else if (c < 128)
			return -1;
		else
			return Character.digit(c, radix);
		return value < radix ? value : -1;
	}

	// --------------------------------------------------------------- double

	/** 2^53: every long up to it is exactly a double. */
	private static final long EXACT_MANTISSA = 1L << 53;

	/** The powers of ten that are exact doubles. */
	private static final double[] SMALL_TEN_POWERS = { 1e0, 1e1, 1e2, 1e3, 1e4, 1e5, 1e6, 1e7, 1e8, 1e9, 1e10,
			1e11, 1e12, 1e13, 1e14, 1e15, 1e16, 1e17, 1e18, 1e19, 1e20, 1e21, 1e22 };

	/**
	 * Whether {@link Double#parseDouble(String)} would accept <code>s</code>
	 * (hexadecimal literals excepted, see the class documentation).
	 */
	public static boolean isDouble(CharSequence s) {
		if (s == null)
			return false;
		return scanDouble(s, 0, s.length(), 0.0, true) == 1.0;
	}

	/**
	 * Whether {@link Double#parseDouble(String)} would accept
	 * <code>s.subSequence(start, end)</code> (hexadecimal literals excepted).
	 */
	public static boolean isDouble(CharSequence s, int start, int end) {
		if (s == null)
			return false;
		return scanDouble(s, start, end, 0.0, true) == 1.0;
	}

	/**
	 * <code>Double.parseDouble(s)</code>, or <code>defaultValue</code> where it
	 * would throw (and for hexadecimal literals, see the class documentation).
	 */
	public static double parseDouble(CharSequence s, double defaultValue) {
		if (s == null)
			return defaultValue;
		return scanDouble(s, 0, s.length(), defaultValue, false);
	}

	/**
	 * <code>Double.parseDouble(s.subSequence(start, end).toString())</code>, or
	 * <code>defaultValue</code> where it would throw.
	 */
	public static double parseDouble(CharSequence s, int start, int end, double defaultValue) {
		if (s == null)
			return defaultValue;
		return scanDouble(s, start, end, defaultValue, false);
	}

	/**
	 * Checks the syntax of a double and, unless <code>checkOnly</code>, reads it.
	 *
	 * @return <code>defaultValue</code> when the syntax is wrong; otherwise
	 *         <code>1.0</code> when <code>checkOnly</code>, the value if not
	 */
	private static double scanDouble(CharSequence s, int start, int end, double defaultValue, boolean checkOnly) {
		final boolean wholeString = s instanceof String && start == 0 && end == s.length();
		// String.trim()
		while (start < end && s.charAt(start) <= ' ')
			start++;
		while (end > start && s.charAt(end - 1) <= ' ')
			end--;
		if (start == end)
			return defaultValue;

		int i = start;
		boolean negative = false;
		char c = s.charAt(i);
		if (c == '-' || c == '+') {
			negative = c == '-';
			i++;
			if (i == end)
				return defaultValue;
			c = s.charAt(i);
		}

		if (c == 'N') {
			if (matches(s, i, end, "NaN"))
				return checkOnly ? 1.0 : Double.NaN;
			return defaultValue;
		}
		if (c == 'I') {
			if (matches(s, i, end, "Infinity"))
				return checkOnly ? 1.0 : negative ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
			return defaultValue;
		}
		if (c == '0' && i + 1 < end && (s.charAt(i + 1) == 'x' || s.charAt(i + 1) == 'X'))
			// Hexadecimal: refused on purpose, see the class documentation.
			return defaultValue;

		// The significant digits, from the first non zero one, while they fit.
		long mantissa = 0;
		int significantDigits = 0;
		int fractionDigits = 0;
		boolean anyDigit = false;
		boolean pointSeen = false;
		while (i < end) {
			c = s.charAt(i);
			if (c >= '0' && c <= '9') {
				anyDigit = true;
				if (pointSeen)
					fractionDigits++;
				if (mantissa != 0 || c != '0') {
					significantDigits++;
					if (significantDigits <= 18)
						mantissa = mantissa * 10 + (c - '0');
				}
			} else if (c == '.' && pointSeen == false) {
				pointSeen = true;
			} else {
				break;
			}
			i++;
		}
		if (anyDigit == false)
			return defaultValue;

		int exponent = 0;
		if (i < end && (c == 'e' || c == 'E')) {
			i++;
			boolean negativeExponent = false;
			if (i < end && (s.charAt(i) == '-' || s.charAt(i) == '+')) {
				negativeExponent = s.charAt(i) == '-';
				i++;
			}
			final int exponentStart = i;
			while (i < end) {
				c = s.charAt(i);
				if (c < '0' || c > '9')
					break;
				// Past this, the fast path is out of reach anyway.
				if (exponent < 100000)
					exponent = exponent * 10 + (c - '0');
				i++;
			}
			if (i == exponentStart)
				return defaultValue;
			if (negativeExponent)
				exponent = -exponent;
		}

		if (i < end) {
			// Only a type suffix may remain, as the very last character.
			if (i != end - 1)
				return defaultValue;
			c = s.charAt(i);
			if (c != 'f' && c != 'F' && c != 'd' && c != 'D')
				return defaultValue;
		}

		if (checkOnly)
			return 1.0;

		if (mantissa == 0)
			return negative ? -0.0 : 0.0;

		if (significantDigits <= 18 && mantissa <= EXACT_MANTISSA) {
			final int tenPower = exponent - fractionDigits;
			// Both operands are exact, so the one rounding of the operation is the
			// correctly rounded result, the one Double.parseDouble gives.
			if (tenPower >= 0 && tenPower < SMALL_TEN_POWERS.length) {
				final double value = mantissa * SMALL_TEN_POWERS[tenPower];
				return negative ? -value : value;
			}
			if (tenPower < 0 && -tenPower < SMALL_TEN_POWERS.length) {
				final double value = mantissa / SMALL_TEN_POWERS[-tenPower];
				return negative ? -value : value;
			}
		}

		// The syntax is checked: this cannot throw any more (Double.parseDouble trims
		// the string as we did).
		final String text = wholeString ? (String) s : s.subSequence(start, end).toString();
		return Double.parseDouble(text);
	}

	private static boolean matches(CharSequence s, int start, int end, String expected) {
		if (end - start != expected.length())
			return false;
		for (int i = 0; i < expected.length(); i++)
			if (s.charAt(start + i) != expected.charAt(i))
				return false;
		return true;
	}

}
