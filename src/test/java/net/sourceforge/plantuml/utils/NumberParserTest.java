package net.sourceforge.plantuml.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Random;

import org.junit.jupiter.api.Test;

class NumberParserTest {

	// ------------------------------------------------------------ references

	private static Integer jdkInt(String s, int radix) {
		try {
			return Integer.parseInt(s, radix);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Long jdkLong(String s, int radix) {
		try {
			return Long.parseLong(s, radix);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Double jdkDouble(String s) {
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static boolean isHexFloat(String s) {
		final String t = s.trim();
		final int i = t.startsWith("+") || t.startsWith("-") ? 1 : 0;
		return t.regionMatches(true, i, "0x", 0, 2);
	}

	private static void checkInt(String s) {
		final Integer expected = jdkInt(s, 10);
		assertEquals(expected != null, NumberParser.isInt(s), s);
		assertEquals(expected, NumberParser.parseIntOrNull(s), s);
		assertEquals(expected == null ? 42 : expected.intValue(), NumberParser.parseInt(s, 42), s);
		// The same text inside a larger one
		final String wrapped = "ab" + s + "cd";
		assertEquals(expected == null ? -7 : expected.intValue(),
				NumberParser.parseInt(wrapped, 2, 2 + s.length(), 10, -7), s);
	}

	private static void checkIntRadix(String s, int radix) {
		final Integer expected = jdkInt(s, radix);
		assertEquals(expected == null ? 42 : expected.intValue(), NumberParser.parseInt(s, 0, s.length(), radix, 42),
				s + " radix " + radix);
		if (radix == 16)
			assertEquals(expected == null ? 42 : expected.intValue(), NumberParser.parseHex(s, 42), s);
	}

	private static void checkLong(String s, int radix) {
		final Long expected = jdkLong(s, radix);
		assertEquals(expected, NumberParser.parseLongOrNull(s, radix), s + " radix " + radix);
		assertEquals(expected == null ? 42L : expected.longValue(),
				NumberParser.parseLong(s, 0, s.length(), radix, 42L), s);
		if (radix == 10) {
			assertEquals(expected != null, NumberParser.isLong(s), s);
			assertEquals(expected == null ? 42L : expected.longValue(), NumberParser.parseLong(s, 42L), s);
		}
	}

	private static void checkDouble(String s) {
		final Double expected = isHexFloat(s) ? null : jdkDouble(s);
		assertEquals(expected != null, NumberParser.isDouble(s), s);
		final double sentinel = 123.25;
		final double actual = NumberParser.parseDouble(s, sentinel);
		final double wanted = expected == null ? sentinel : expected.doubleValue();
		assertEquals(Double.doubleToRawLongBits(wanted), Double.doubleToRawLongBits(actual),
				s + " expected " + wanted + " got " + actual);
		final String wrapped = "x" + s + "y";
		assertEquals(expected != null, NumberParser.isDouble(wrapped, 1, 1 + s.length()), s);
		final double actual2 = NumberParser.parseDouble(wrapped, 1, 1 + s.length(), sentinel);
		assertEquals(Double.doubleToRawLongBits(wanted), Double.doubleToRawLongBits(actual2), s);
		// A CharSequence that is not a String
		final double actual3 = NumberParser.parseDouble(new StringBuilder(s), sentinel);
		assertEquals(Double.doubleToRawLongBits(wanted), Double.doubleToRawLongBits(actual3), s);
	}

	// ----------------------------------------------------------------- int

	@Test
	void intEdgeCases() {
		final String[] cases = { "", "-", "+", "0", "-0", "+0", "00", "007", "1", "-1", "+1", "123", "2147483647",
				"2147483648", "-2147483648", "-2147483649", "2147483646", "-2147483647", "99999999999",
				"-99999999999", "000000000000002147483647", " 1", "1 ", " ", "1 2", "1.0", "1e3", "0x10", "--1", "+-1",
				"-+1", "++1", "1-", "\u0661\u0662\u0663", "-\u0661", "\uff11\uff12", "a", "\u00b2", "12a",
				"\u0000", "1\u0000" };
		for (String s : cases)
			checkInt(s);
		assertFalse(NumberParser.isInt(null));
		assertEquals(5, NumberParser.parseInt(null, 5));
		assertNull(NumberParser.parseIntOrNull(null));
		assertEquals(Integer.MIN_VALUE, NumberParser.parseInt("-2147483648", 0));
		assertEquals(Integer.MAX_VALUE, NumberParser.parseInt("2147483647", 0));
		assertEquals(123, NumberParser.parseInt("\u0661\u0662\u0663", 0));
	}

	@Test
	void hex() {
		final String[] cases = { "0", "f", "F", "ff", "FF", "fF", "7fffffff", "80000000", "-80000000", "-80000001",
				"ffffffff", "+1a", "g", "", "-", "0x1f", "#ff", "\uff21", "\uff41", "12345678", "123456789" };
		for (String s : cases)
			checkIntRadix(s, 16);
		assertEquals(255, NumberParser.parseHex("ff", -1));
		assertEquals(255, NumberParser.parseHex("FF", -1));
		assertEquals(-1, NumberParser.parseHex("fg", -1));
		assertEquals(-1, NumberParser.parseHex(null, -1));
	}

	@Test
	void radixOutOfRange() {
		assertEquals(9, NumberParser.parseInt("1", 0, 1, 1, 9));
		assertEquals(9, NumberParser.parseInt("1", 0, 1, 37, 9));
		assertEquals(1, NumberParser.parseInt("1", 0, 1, 36, 9));
		assertEquals(35, NumberParser.parseInt("z", 0, 1, 36, 9));
	}

	@Test
	void intRandomAgainstJdk() {
		final Random random = new Random(42);
		final String alphabet = "0123456789-+ a\u0661";
		for (int n = 0; n < 200000; n++) {
			final String s;
			switch (n % 4) {
			case 0:
				s = Integer.toString(random.nextInt());
				break;
			case 1:
				s = Long.toString(random.nextLong() >> random.nextInt(64));
				break;
			case 2:
				s = randomString(random, alphabet, 12);
				break;
			default:
				s = randomString(random, "0123456789", 11);
			}
			checkInt(s);
		}
		final String hexAlphabet = "0123456789abcdefABCDEFgG-+";
		for (int n = 0; n < 100000; n++) {
			final int radix = 2 + random.nextInt(35);
			final String s = n % 2 == 0 ? Integer.toString(random.nextInt(), radix)
					: randomString(random, hexAlphabet, 10);
			checkIntRadix(s, radix);
			checkIntRadix(s, 16);
		}
	}

	// ---------------------------------------------------------------- long

	@Test
	void longEdgeCases() {
		final String[] cases = { "", "-", "+", "0", "-0", "9223372036854775807", "9223372036854775808",
				"-9223372036854775808", "-9223372036854775809", "99999999999999999999", " 1", "1 ",
				"\u0661\u0662", "12a" };
		for (String s : cases) {
			checkLong(s, 10);
			checkLong(s, 16);
		}
		checkLong("7fffffffffffffff", 16);
		checkLong("8000000000000000", 16);
		checkLong("-8000000000000000", 16);
		checkLong("101", 2);
		checkLong("777", 8);
		checkLong("8", 8);
		assertNull(NumberParser.parseLongOrNull(null, 10));
		assertFalse(NumberParser.isLong(null));
	}

	@Test
	void longRandomAgainstJdk() {
		final Random random = new Random(7);
		for (int n = 0; n < 100000; n++) {
			final int radix = n % 3 == 0 ? 10 : 2 + random.nextInt(35);
			final String s;
			if (n % 2 == 0)
				s = Long.toString(random.nextLong() >> random.nextInt(64), radix);
			else
				s = randomString(random, "0123456789abcdefz-+ ", 22);
			checkLong(s, radix);
		}
	}

	// -------------------------------------------------------------- double

	@Test
	void doubleEdgeCases() {
		final String[] cases = { "", " ", "-", "+", ".", "-.", "+.", "1.", ".1", "-.1", "1", "-1", "+1", "0",
				"-0", "-0.0", "+0.0", "0.0", "00.00", "1e", "1e+", "1e-", "1e3", "1E3", "1e+3", "1e-3", "1.e3",
				".e3", "e3", "1e3.5", "1.5e", "1..5", "1.5.", "NaN", "-NaN", "+NaN", "nan", "NaNd", "Infinity",
				"-Infinity", "+Infinity", "infinity", "Infinityf", "Inf", "1e309", "-1e309", "1e-400", "-1e-400",
				"4.9e-324", "2.4703282292062327e-324", "2.4703282292062328e-324", "1.7976931348623157e308",
				"1.7976931348623158e308", "1.7976931348623159e308", "1f", "1d", "1F", "1D", "1.5f", "1e3d", "1fd",
				"1 f", "f", "d", ".f", "1e5f", " 1.5 ", "\t1.5\n", "1 .5", "- 1", "0x1p3", "-0x1p3", "0X1P3", "0x",
				"0x1", "0x1.8p1", "1,5", "1_000", "\u0661", "1\u0000", "\u00001", "0.1", "0.2", "0.3",
				"9007199254740993", "9007199254740992", "9007199254740991", "90071992547409930",
				"123456789012345678", "1234567890123456789", "12345678901234567890", "0.000000000000000000001",
				"1e22", "1e23", "1e-22", "1e-23", "123456789e22", "1e99999999999", "1e-99999999999",
				"0e99999999999", "-0e5", "1e0001", "000000000000000000000000001", "3.141592653589793",
				"2.718281828459045", "0.1e1", "100", "12.5", "50%", "1e+0", "1.0E-5", "-.0" };
		for (String s : cases)
			checkDouble(s);
		assertFalse(NumberParser.isDouble(null));
		assertEquals(3.0, NumberParser.parseDouble(null, 3.0));
		assertEquals(Double.doubleToRawLongBits(-0.0), Double.doubleToRawLongBits(NumberParser.parseDouble("-0.0", 1)));
		assertTrue(Double.isNaN(NumberParser.parseDouble("NaN", 1)));
		assertEquals(Double.POSITIVE_INFINITY, NumberParser.parseDouble("1e309", 1));
	}

	@Test
	void doubleRandomAgainstJdk() {
		final Random random = new Random(1234);
		final String alphabet = "0123456789.eE+-fd xNaIn";
		for (int n = 0; n < 300000; n++) {
			final String s;
			switch (n % 6) {
			case 0:
				s = Double.toString(Double.longBitsToDouble(random.nextLong()));
				break;
			case 1:
				s = Double.toString(random.nextDouble() * Math.pow(10, random.nextInt(40) - 20));
				break;
			case 2:
				s = String.format(Locale.ROOT, "%." + random.nextInt(20) + "f", random.nextDouble() * 1000);
				break;
			case 3:
				s = randomString(random, alphabet, 10);
				break;
			case 4:
				s = randomDecimal(random);
				break;
			default:
				s = randomString(random, "0123456789.", 25);
			}
			checkDouble(s);
		}
	}

	private static String randomDecimal(Random random) {
		final StringBuilder sb = new StringBuilder();
		if (random.nextInt(4) == 0)
			sb.append(random.nextBoolean() ? '-' : '+');
		final int intDigits = random.nextInt(20);
		for (int i = 0; i < intDigits; i++)
			sb.append((char) ('0' + random.nextInt(10)));
		if (random.nextBoolean()) {
			sb.append('.');
			final int fracDigits = random.nextInt(20);
			for (int i = 0; i < fracDigits; i++)
				sb.append((char) ('0' + random.nextInt(10)));
		}
		if (random.nextInt(3) == 0) {
			sb.append(random.nextBoolean() ? 'e' : 'E');
			if (random.nextBoolean())
				sb.append(random.nextBoolean() ? '-' : '+');
			sb.append(random.nextInt(random.nextBoolean() ? 30 : 400));
		}
		if (random.nextInt(8) == 0)
			sb.append("fFdD".charAt(random.nextInt(4)));
		return sb.toString();
	}

	private static String randomString(Random random, String alphabet, int maxLength) {
		final int length = random.nextInt(maxLength + 1);
		final StringBuilder sb = new StringBuilder(length);
		for (int i = 0; i < length; i++)
			sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
		return sb.toString();
	}

}
