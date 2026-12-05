package nonreg.svg;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MinimumGraphvizVersionConditionTest {

	@Test
	void readsTheVersionPrintedByDot() {
		assertArrayEquals(new int[] { 2, 43, 0 },
				MinimumGraphvizVersionCondition.parse("dot - graphviz version 2.43.0 (0)"));
		assertArrayEquals(new int[] { 12, 1, 2 },
				MinimumGraphvizVersionCondition.parse("dot - graphviz version 12.1.2 (20240928.0832)"));
		assertArrayEquals(new int[] { 2, 38, 0 }, MinimumGraphvizVersionCondition.parse("2.38"));
		assertNull(MinimumGraphvizVersionCondition.parse("?"));
	}

	@Test
	void comparesNumbersNotText() {
		assertTrue(compare("2.38.0", "12.1.2") < 0);
		assertTrue(compare("2.43.0", "12.1.2") < 0);
		assertTrue(compare("12.1.2", "12.1.2") == 0);
		assertTrue(compare("12.2.0", "12.1.2") > 0);
		assertTrue(compare("12.1.10", "12.1.2") > 0);
	}

	private static int compare(String a, String b) {
		return MinimumGraphvizVersionCondition.compare(MinimumGraphvizVersionCondition.parse(a),
				MinimumGraphvizVersionCondition.parse(b));
	}

}
