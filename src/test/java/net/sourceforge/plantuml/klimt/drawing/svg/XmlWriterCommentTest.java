package net.sourceforge.plantuml.klimt.drawing.svg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * XmlWriter#comment must never let "--" survive inside a comment: it is illegal
 * XML, and "-->" ends the comment early, so a diagram name could inject live
 * markup such as a script element into the SVG.
 */
class XmlWriterCommentTest {

	private static final String OPEN = "<!--";
	private static final String CLOSE = "-->";

	private static String comment(String value) {
		return new XmlWriter(0).comment(value).getRawXml();
	}

	@Test
	void threeDashesDoNotCloseTheComment() {
		assertEquals("<!--x- - ->-->", comment("x--->"));
	}

	@Test
	void fourDashesAreFullySeparated() {
		assertEquals("<!--- - - - -->", comment("----"));
	}

	@Test
	void trailingDashGetsASpace() {
		assertEquals("<!--a- -->", comment("a-"));
	}

	@Test
	void twoDashesKeepTheirExistingOutput() {
		assertEquals("<!--class a- -b-->", comment("class a--b"));
	}

	@Test
	void plainValueIsUnchanged() {
		assertEquals("<!--class Foo-->", comment("class Foo"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "x---><script>alert(1)</script>", "----", "-----", "a--", "--", "-", "a\n----\nb",
			"p---->q", "-->" })
	void bodyIsAWellFormedComment(String value) {
		final String xml = comment(value);
		assertTrue(xml.startsWith(OPEN), xml);
		assertTrue(xml.endsWith(CLOSE), xml);
		final String body = xml.substring(OPEN.length(), xml.length() - CLOSE.length());
		assertFalse(body.contains("--"), "'--' inside comment: " + xml);
		assertFalse(body.endsWith("-"), "comment body ends with '-': " + xml);
	}

}
