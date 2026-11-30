package net.sourceforge.plantuml.ngdot.html;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HtmlLabelTest {

	private static String parse(String content) throws HtmlSyntaxException {
		return HtmlLabel.parse(content).toString();
	}

	@Test
	void text() throws HtmlSyntaxException {
		assertEquals("'hello'", parse("hello"));
		assertEquals("'{B}bold and {BI}both{B} bold'", parse("<b>bold and <I>both</I> bold</b>"));
		assertEquals("'a\\l / b\\r / c'", parse("a<br align=\"left\"/>b<BR ALIGN='RIGHT'/>c"));
		assertEquals("'{color=red size=20.0}big{color=red} red'",
				parse("<font color=\"red\"><font point-size=\"20\">big</font> red</font>"));
		// Control characters are dropped, spaces are kept
		assertEquals("'  a  b'", parse("  a\n  b"));
	}

	@Test
	void entities() throws HtmlSyntaxException {
		assertEquals("'a < b & c > d © é → &unknown;'",
				parse("a &lt; b &amp; c &gt; d &copy; &#233; &#x2192; &unknown;"));
	}

	@Test
	void table() throws HtmlSyntaxException {
		final String label = "<TABLE BORDER=\"0\" CELLBORDER=\"1\" CELLSPACING=\"0\">\n"
				+ "    <TR><TD BGCOLOR=\"lightblue\"><B>User</B></TD></TR>\n"
				+ "    <TR><TD ALIGN=\"LEFT\">id: int</TD></TR>\n" + "  </TABLE>";
		assertEquals("TABLE[[TD('{B}User')] [TD('id: int')]]", parse(label));
		final HtmlTable table = HtmlLabel.parse(label).getTable();
		assertEquals("0", table.getAttributes().get("BORDER"));
		assertEquals("LEFT", table.getRows().get(1).get(0).getAttributes().getKeyword("ALIGN"));
	}

	@Test
	void rulesSpansAndNesting() throws HtmlSyntaxException {
		assertEquals("TABLE[[TD('a'), | TD('b')] -- [TD(TABLE[[TD('x')]])]]",
				parse("<table><tr><td>a</td><vr/><td>b</td></tr><hr/><tr><td><table><tr><td>x</td></tr></table></td></tr></table>"));
		final HtmlCell cell = HtmlLabel.parse("<table><tr><td colspan='2' rowspan=\"3\">a</td></tr></table>")
				.getTable().getCells().get(0);
		assertEquals(2, cell.getColspan());
		assertEquals(3, cell.getRowspan());
	}

	@Test
	void tableInsideFontAndIgnoredText() throws HtmlSyntaxException {
		assertEquals("TABLE[[TD('{B}x'), TD()]]", parse(" <b> <table> junk <tr><td>x</td><td></td></tr></table> </b> "));
		assertEquals("B", HtmlLabel.parse("<b><table><tr><td>x</td></tr></table></b>").getTable().getFont()
				.toString());
		// An image is not supported: the cell is empty
		assertEquals("TABLE[[TD()]]", parse("<table><tr><td><img src=\"a.png\"/></td></tr></table>"));
		assertEquals("'a'", parse("<!-- comment -->a"));
	}

	@Test
	void errors() {
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<b>a"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<b>a</i>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<table></table>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<table><tr></tr></table>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<table><td>a</td></table>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("a<table><tr><td>x</td></tr></table>b<i>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<unknown>a</unknown>"));
		assertThrows(HtmlSyntaxException.class, () -> HtmlLabel.parse("<b"));
	}

}
