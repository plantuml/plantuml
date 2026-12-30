package org.scilab.forge.jlatexmath;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The \longdiv macro rejects a negative dividend and a non-positive divisor:
 * a negative quotient would make LongdivAtom loop forever
 * (see https://github.com/opencollab/jlatexmath/issues/66, fixed in 1.1).
 */
class LongdivTest {

	@BeforeAll
	static void resources() {
		LibraryResources.install();
	}

	@Test
	void testLongdiv() {
		assertDoesNotThrow(() -> new TeXFormula("\\longdiv{125}{5}"));
	}

	@Test
	void testInvalidArgumentsAreRejected() {
		String[] bad = {"\\longdiv{10}{}", "\\longdiv{10}{0}", "\\longdiv{-10}{3}",
				"\\longdiv{10}{-3}", "\\longdiv{-10}{-3}"};
		for (String latex : bad) {
			assertThrows(ParseException.class, () -> new TeXFormula(latex));
		}
	}
}
