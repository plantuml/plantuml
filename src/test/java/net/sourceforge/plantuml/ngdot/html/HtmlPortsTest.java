package net.sourceforge.plantuml.ngdot.html;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.color.HColors;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.font.UFontFactory;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.ngdot.attr.RecordLabel;

class HtmlPortsTest {

	private static final StringBounder STRING_BOUNDER = FileFormat.SVG.getDefaultStringBounder();

	private static HtmlBlock block(String content) throws HtmlSyntaxException {
		final HtmlBlock result = new HtmlBlock(HtmlLabel.parse(content),
				FontConfiguration.blackBlueTrue(UFontFactory.sansSerif(14)), HColorSet.instance(), HColors.BLACK);
		result.calculateDimension(STRING_BOUNDER);
		return result;
	}

	private static String carrier(String content, boolean leftToRight, List<XDimension2D> sizes)
			throws HtmlSyntaxException {
		final HtmlBlock block = block(content);
		final XDimension2D label = block.calculateDimension(STRING_BOUNDER);
		final XDimension2D node = new XDimension2D(label.getWidth() + 16, label.getHeight() + 8);
		final RecordLabel result = HtmlPorts.carrier(block, node, leftToRight, sizes);
		return result == null ? null : result.toString();
	}

	private static double sum(List<XDimension2D> sizes, boolean widths) {
		double result = 0;
		for (XDimension2D size : sizes)
			result += widths ? size.getWidth() : size.getHeight();
		return result;
	}

	@Test
	void noPort() throws HtmlSyntaxException {
		assertNull(carrier("<table><tr><td>a</td></tr></table>", true, new ArrayList<XDimension2D>()));
		assertNull(carrier("<b>text</b>", true, new ArrayList<XDimension2D>()));
	}

	@Test
	void rows() throws HtmlSyntaxException {
		final List<XDimension2D> sizes = new ArrayList<XDimension2D>();
		final String table = "<table><tr><td>T</td></tr><tr><td port=\"a\">a</td></tr><tr><td port=\"b\">b</td></tr></table>";
		// TB: the top-level fields of a record are side by side, the rows are wrapped
		assertEquals("LR[TB['', <a>'', <b>'']]", carrier(table, true, sizes));
		assertEquals(3, sizes.size());
		final List<XDimension2D> sizes2 = new ArrayList<XDimension2D>();
		assertEquals("TB['', <a>'', <b>'']", carrier(table, false, sizes2));
		// The rows share the height of the node
		final XDimension2D label = block(table).calculateDimension(STRING_BOUNDER);
		assertEquals(label.getHeight() + 8, sum(sizes2, false), 1e-9);
	}

	@Test
	void gridAndNestedTable() throws HtmlSyntaxException {
		final List<XDimension2D> sizes = new ArrayList<XDimension2D>();
		assertEquals("TB[LR['', <p>''], LR[<q>'', '']]",
				carrier("<table><tr><td>a</td><td port='p'>b</td></tr><tr><td port='q'>c</td><td>d</td></tr></table>",
						false, sizes));
		final List<XDimension2D> sizes2 = new ArrayList<XDimension2D>();
		assertEquals("LR['', TB[<x>'', <y>'']]", carrier(
				"<table><tr><td>a</td><td><table><tr><td port='x'>x</td></tr><tr><td port='y'>y</td></tr></table></td></tr></table>",
				true, sizes2));
	}

}
