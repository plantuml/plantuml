package net.sourceforge.plantuml.teavm.c.demo;

import java.util.BitSet;
import java.util.regex.Pattern;

/**
 * bug-macos: smallest program for the crash of the TeaVM C executable on
 * macos-x64, where Pattern.compile throws ArrayIndexOutOfBoundsException in
 * java.util.regex.StateMachineSet.build (TStateMachineSet.java:335).
 * <p>
 * Nothing of PlantUML is used. The first run showed that a negated character
 * class is enough ("[^>{}]+" fails, every non negated class passes). Line 335
 * is "bounds[index++] = (char) i": the array is sized by BitSet.cardinality()
 * and filled by a nextSetBit() loop, so on this machine the two disagree.
 * Both rely on Integer.bitCount / numberOfTrailingZeros / numberOfLeadingZeros,
 * written in Java with shifts that the C translation may turn into undefined
 * behaviour.
 * <p>
 * Three parts, each line OK or FAIL:
 * <ol>
 * <li>Integer bit functions against naive loops, for every single bit and a
 * few other values;</li>
 * <li>BitSet: what StateMachineSet does with a negated class;</li>
 * <li>the smallest patterns.</li>
 * </ol>
 * The last line is the number of failures.
 */
public class RegexBugMacos {

	private static int failures = 0;

	public static void main(String[] args) {
		// Values computed at run time, so that the C compiler cannot fold them
		final int seed = args.length;

		System.out.println("== 1. Integer bit functions");
		checkIntegers(seed);

		System.out.println("== 2. BitSet");
		checkBitSet(seed);

		System.out.println("== 3. Patterns");
		final String[] patterns = { "[^>{}]+", "[^>{}]", "[^>]", "[^a]", "[^\\u0000]", "[^a]+", "[\\u0000-\\uFFFF]",
				"[\\x00-\\x{10FFFF}]", ".", "[a-z]", "a" };
		for (String regex : patterns)
			compile(regex);

		// No System.exit: TeaVM 0.16 does not have it in the C backend. The CI
		// reads this line instead of the exit code.
		System.out.println(failures + " failure(s)");
	}

	private static void checkIntegers(int seed) {
		final int[] values = new int[34 + 6];
		for (int bit = 0; bit < 32; bit++)
			values[bit] = (1 << bit) + seed;
		values[32] = seed;
		values[33] = -1 + seed;
		values[34] = 0xFFFF0000 + seed;
		values[35] = 0x0000FFFF + seed;
		values[36] = 0x80000001 + seed;
		values[37] = 0x7FFFFFFF + seed;
		values[38] = 0xFFFFFFFE + seed;
		values[39] = 0x00010000 + seed;

		int bad = 0;
		for (int v : values) {
			bad += expect("numberOfTrailingZeros", v, Integer.numberOfTrailingZeros(v), naiveTrailingZeros(v));
			bad += expect("numberOfLeadingZeros", v, Integer.numberOfLeadingZeros(v), naiveLeadingZeros(v));
			bad += expect("bitCount", v, Integer.bitCount(v), naiveBitCount(v));
		}
		for (int d = 0; d < 32; d++) {
			final int v = 0xFFFFFFFE + seed;
			final int distance = d + seed;
			bad += expect("rotateLeft(0xFFFFFFFE, " + distance + ")", v, Integer.rotateLeft(v, distance),
					naiveRotateLeft(v, distance));
		}
		result("Integer bit functions", bad == 0, bad + " wrong value(s)");
	}

	// What StateMachineSet.build does with the bits of "[^>{}]": set the bounds
	// of each run of set bits, clear 0 and everything above Character.MAX_VALUE,
	// then size an array with cardinality() and fill it with nextSetBit().
	private static void checkBitSet(int seed) {
		final BitSet chars = new BitSet();
		chars.set(seed, Character.MAX_CODE_POINT + 1);
		chars.clear('>');
		chars.clear('{');
		chars.clear('}');

		final BitSet bounds = new BitSet();
		for (int j = chars.nextSetBit(0); j >= 0 && j <= Character.MAX_VALUE; j = chars.nextSetBit(j)) {
			bounds.set(j);
			j = chars.nextClearBit(j);
			bounds.set(j);
		}
		System.out.println("   bounds before clear: " + describe(bounds));
		bounds.clear(0);
		bounds.clear(Character.MAX_VALUE + 1, Integer.MAX_VALUE);
		System.out.println("   bounds after clear:  " + describe(bounds));

		int iterated = 0;
		for (int i = bounds.nextSetBit(0); i >= 0; i = bounds.nextSetBit(i + 1))
			iterated++;
		final int cardinality = bounds.cardinality();
		result("cardinality() == nextSetBit() count", cardinality == iterated,
				"cardinality=" + cardinality + " iterated=" + iterated);
		result("bounds expected {62, 63, 123, 124, 125, 126}", "{62, 63, 123, 124, 125, 126}".equals(bounds.toString()),
				bounds.toString());
	}

	private static String describe(BitSet set) {
		final String s = set.toString();
		return "length=" + set.length() + " cardinality=" + set.cardinality() + " "
				+ (s.length() > 120 ? s.substring(0, 120) + "..." : s);
	}

	private static void compile(String regex) {
		try {
			Pattern.compile(regex);
			result(regex, true, "");
		} catch (Throwable t) {
			result(regex, false, t.toString());
		}
	}

	private static int expect(String what, int value, int actual, int expected) {
		if (actual == expected)
			return 0;
		System.out.println("   " + what + " of 0x" + Integer.toHexString(value) + ": " + actual + ", expected "
				+ expected);
		return 1;
	}

	private static void result(String name, boolean ok, String detail) {
		if (ok == false)
			failures++;
		System.out.println((ok ? "OK   " : "FAIL ") + name + (ok ? "" : "  " + detail));
	}

	private static int naiveTrailingZeros(int v) {
		for (int i = 0; i < 32; i++)
			if ((v & (1 << i)) != 0)
				return i;
		return 32;
	}

	private static int naiveLeadingZeros(int v) {
		for (int i = 31; i >= 0; i--)
			if ((v & (1 << i)) != 0)
				return 31 - i;
		return 32;
	}

	private static int naiveBitCount(int v) {
		int n = 0;
		for (int i = 0; i < 32; i++)
			if ((v & (1 << i)) != 0)
				n++;
		return n;
	}

	private static int naiveRotateLeft(int v, int distance) {
		int result = 0;
		for (int i = 0; i < 32; i++)
			if ((v & (1 << i)) != 0)
				result |= 1 << ((i + distance) & 31);
		return result;
	}

}
