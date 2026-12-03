package net.sourceforge.plantuml.teavm.c.demo;

import java.util.regex.Pattern;

/**
 * bug-macos: smallest program for the crash of the TeaVM C executable on
 * macos-x64, where Pattern.compile throws ArrayIndexOutOfBoundsException in
 * java.util.regex.StateMachineSet.build (TStateMachineSet.java:335).
 * <p>
 * Nothing of PlantUML is used: only java.util.regex. The first pattern is the
 * one AtomTextUtils.java:95 compiles (Splitter openicon | sprite | img | emoji
 * patterns after Pattern2.transform, where %s became \s ). The next ones
 * are smaller and smaller pieces of it, so that a single run tells which
 * construct breaks.
 * <p>
 * Each pattern prints one line, OK or FAIL. The exit code is the number of
 * failures.
 */
public class RegexBugMacos {

	private static final String COLOR = "([\\{,]?(?:(?:scale=|\\*)[0-9.]+)?(?:,?color[= :](?:#[0-9a-fA-F]{1,8}|\\w+))?\\}?)?";

	private static final String OPENICON = "\\<(#\\w+)?&([-\\w]+)" + COLOR + "\\>";
	private static final String SPRITE = "\\<(#\\w+)?\\$([-\\p{L}0-9_/]+)" + COLOR + "\\>";
	private static final String IMG = "\\<img[\\s :]+([^>{}]+)(\\{scale=(?:[0-9.]+)\\})?\\>";
	private static final String EMOJI = "\\<(#\\w+)?:([0-9a-z][0-9_a-z]*):" + COLOR + "\\>";

	private static final String[][] PATTERNS = {
			// The pattern of AtomTextUtils.java:95
			{ "AtomTextUtils", OPENICON + "|" + SPRITE + "|" + IMG + "|" + EMOJI },
			// Each alternative alone
			{ "openicon", OPENICON }, //
			{ "sprite", SPRITE }, //
			{ "img", IMG }, //
			{ "emoji", EMOJI }, //
			{ "color", COLOR }, //
			// img without the non-breaking space, as before commit 268fef2
			{ "img without NBSP", "\\<img[\\s:]+([^>{}]+)(\\{scale=(?:[0-9.]+)\\})?\\>" },
			{ "all without NBSP",
					OPENICON + "|" + SPRITE + "|" + IMG.replace(" ", "") + "|" + EMOJI },
			// Pieces of img
			{ "[\\s NBSP :]+", "[\\s :]+" }, //
			{ "[\\s NBSP]", "[\\s ]" }, //
			{ "[NBSP :]", "[ :]" }, //
			{ "[NBSP]", "[ ]" }, //
			{ "NBSP", " " }, //
			{ "[\\s:]", "[\\s:]" }, //
			{ "\\s", "\\s" }, //
			{ "[^>{}]+", "[^>{}]+" }, //
			// Pieces of sprite and of the color option
			{ "[-\\p{L}0-9_/]+", "[-\\p{L}0-9_/]+" }, //
			{ "\\p{L}", "\\p{L}" }, //
			{ "[0-9a-fA-F]{1,8}", "[0-9a-fA-F]{1,8}" }, //
			{ "\\w+", "\\w+" }, //
			// Other non-ASCII characters inside a class (Pattern2 %q and %g)
			{ "[' LEFT RIGHT]", "['‘’]" }, //
			{ "[a e-acute]", "[aé]" }, //
			// Plain ASCII, as a control
			{ "a|b", "a|b" }, //
			{ "[abc]+", "[abc]+" }, //
	};

	public static void main(String[] args) {
		int failures = 0;
		for (int i = 0; i < PATTERNS.length; i++) {
			final String name = PATTERNS[i][0];
			final String regex = PATTERNS[i][1];
			try {
				final Pattern p = Pattern.compile(regex);
				System.out.println(String.format("%2d OK   %-20s groups=%d", i, name, p.matcher("").groupCount()));
			} catch (Throwable t) {
				failures++;
				System.out.println(String.format("%2d FAIL %-20s %s", i, name, t));
				// The first trace only: the next ones are the same
				if (failures == 1)
					t.printStackTrace(System.out);
			}
		}
		System.out.println(failures + " failure(s) out of " + PATTERNS.length);
		System.exit(failures);
	}

}
