package net.sourceforge.plantuml.ngdot.attr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class RecordLabelTest {

	private static String parse(String label) {
		final RecordLabel result = RecordLabel.parse(label, true);
		return result == null ? null : result.toString();
	}

	@Test
	void fieldsAndPorts() {
		assertEquals("LR[<f0>'left', <f1>'mid dle', <f2>'right']",
				parse("<f0> left|<f1> mid\\ dle|<f2> right"));
		assertEquals("LR[<f0>'one', <f1>'two']", parse("<f0> one|<f1> two"));
	}

	@Test
	void nestedLists() {
		assertEquals("LR['hello\\nworld', TB['b', LR['c', <here>'d', 'e'], 'f'], 'g', 'h']",
				parse("hello\\nworld |{ b |{c|<here> d|e}| f}| g | h"));
		assertEquals("TB['a', LR['b', 'c']]", RecordLabel.parse("a|{b|c}", false).toString());
	}

	@Test
	void spaces() {
		// Collapsed and trimmed, an empty field is one space
		assertEquals("LR['a b', ' ', 'c']", parse("  a   b  || c "));
		assertEquals("LR[<p q>'x']", parse("< p  q > x"));
		assertEquals("LR[' ']", parse(""));
		// A hard space is kept, even at the end
		assertEquals("LR['a  b ']", parse("a\\ \\ b\\ "));
	}

	@Test
	void escapes() {
		assertEquals("LR['{a|b}', '<c>']", parse("\\{a\\|b\\}|\\<c\\>"));
		assertEquals("LR['a\\lb\\r', 'c\\\\d']", parse("a\\lb\\r|c\\\\d"));
	}

	@Test
	void badLabels() {
		assertNull(parse("a {b}"));
		assertNull(parse("{a|b} c"));
		assertNull(parse("<p> {a}"));
		assertNull(parse("{a|b"));
		assertNull(parse("<p x"));
		assertNull(parse("a>"));
	}

	@Test
	void leaves() {
		assertEquals(5, RecordLabel.parse("a|{b|{c|d}}|e", true).getLeaves().size());
	}

}
