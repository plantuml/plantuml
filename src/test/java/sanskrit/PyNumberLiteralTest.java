package sanskrit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Number literals read by the lexer and by json.loads: valid ones, and the
 * errors given for the invalid ones or the ones too large.
 */
class PyNumberLiteralTest {

	private static String run(String source) {
		final StringBuilder out = new StringBuilder();
		new Interp(out::append).run(source, "numbers.py");
		return out.toString();
	}

	private static String syntaxError(String source) {
		return assertThrows(PySyntaxError.class, () -> Interp.compile(source, "numbers.py")).detail;
	}

	@Test
	void validLiterals() {
		assertEquals("255 8 5 1000 255\n", run("print(0xff, 0o10, 0b101, 1_000, 0xF_F)\n"));
		assertEquals("2147483647\n", run("print(2147483647)\n"));
	}

	@Test
	void invalidLiterals() {
		assertEquals("invalid or too large number literal", syntaxError("x = 0o9\n"));
		assertEquals("invalid or too large number literal", syntaxError("x = 0b2\n"));
		assertEquals("invalid or too large number literal", syntaxError("x = 0x10000000000000000\n"));
		assertEquals("integer literal too large", syntaxError("x = 99999999999999999999\n"));
	}

	@Test
	void jsonIntegers() {
		assertEquals("-2147483648 12\n", run("import json\nprint(json.loads('-2147483648'), json.loads('12'))\n"));
		assertEquals("OverflowError\n", run("import json\ntry:\n    json.loads('2147483648')\n"
				+ "except OverflowError:\n    print('OverflowError')\n"));
	}

	@Test
	void formatIndexTooLarge() {
		assertEquals("IndexError Replacement index 99999999999 out of range for positional args tuple\n",
				run("try:\n    '{99999999999}'.format(1)\nexcept IndexError as e:\n    print('IndexError', e)\n"));
		assertEquals("OverflowError\n", run("try:\n    '{0[99999999999]}'.format([1])\n"
				+ "except OverflowError:\n    print('OverflowError')\n"));
	}

}
