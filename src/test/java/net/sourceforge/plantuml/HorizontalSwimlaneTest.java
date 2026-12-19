package net.sourceforge.plantuml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import net.sourceforge.plantuml.core.DiagramDescription;

class HorizontalSwimlaneTest {

	private String renderSvg(String source) throws IOException {
		final SourceStringReader reader = new SourceStringReader(source);
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		final DiagramDescription desc = reader.outputImage(baos, 0, new FileFormatOption(FileFormat.SVG));
		final String svg = new String(baos.toByteArray(), StandardCharsets.UTF_8);

		assertTrue(baos.size() > 0, "Generated SVG is empty");
		assertTrue(svg.contains("<svg"), "Output is not valid SVG: " + desc.getDescription());
		assertFalse(svg.contains("Syntax Error"), "Diagram failed to render: " + desc.getDescription());
		assertFalse(desc.getDescription().toLowerCase().contains("error"),
						"Error description: " + desc.getDescription());
		return svg;
	}

	private Document parseSvg(String svg) {
		try {
			final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(false);
			// Avoid external DTD/entity lookups during unit tests
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			return factory.newDocumentBuilder()
							.parse(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception e) {
			throw new AssertionError("Failed to parse SVG XML", e);
		}
	}

	private double[] extractTextXY(String svg, String exactText) {
		final Document doc = parseSvg(svg);
		final NodeList texts = doc.getElementsByTagName("text");
		for (int i = 0; i < texts.getLength(); i++) {
			final Element el = (Element) texts.item(i);
			if (exactText.equals(el.getTextContent().trim())) {
				final String xAttr = el.getAttribute("x");
				final String yAttr = el.getAttribute("y");
				assertFalse(xAttr.isEmpty(), "Missing x attribute for text: " + exactText);
				assertFalse(yAttr.isEmpty(), "Missing y attribute for text: " + exactText);
				return new double[] { Double.parseDouble(xAttr), Double.parseDouble(yAttr) };
			}
		}
		throw new AssertionError("Text element not found in SVG: " + exactText);
	}

	private int countTextElements(String svg, String exactText) {
		final Document doc = parseSvg(svg);
		final NodeList texts = doc.getElementsByTagName("text");
		int count = 0;
		for (int i = 0; i < texts.getLength(); i++) {
			if (exactText.equals(texts.item(i).getTextContent().trim())) {
				count++;
			}
		}
		return count;
	}

	private boolean hasConnectorGeometry(String svg) {
		final Document doc = parseSvg(svg);
		return doc.getElementsByTagName("path").getLength() > 0
						|| doc.getElementsByTagName("polyline").getLength() > 0
						|| doc.getElementsByTagName("polygon").getLength() > 0;
	}

	@Test
	void horizontalSwimlanesRenderWithoutError() throws IOException {
		final String svg = renderSvg("@startuml\n"
						+ "|#LightBlue|-Frontend|\n"
						+ ":Render UI;\n"
						+ ":Dispatch Request;\n"
						+ "|#LightGreen|-Backend|\n"
						+ ":Validate Payload;\n"
						+ ":Query Database;\n"
						+ "|#LightYellow|-Frontend|\n"
						+ ":Update State;\n"
						+ "@enduml\n");
		assertEquals(1, countTextElements(svg, "Frontend"));
		assertEquals(1, countTextElements(svg, "Backend"));
		assertEquals(1, countTextElements(svg, "Render UI"));
		assertEquals(1, countTextElements(svg, "Dispatch Request"));
		assertEquals(1, countTextElements(svg, "Validate Payload"));
		assertEquals(1, countTextElements(svg, "Query Database"));
		assertEquals(1, countTextElements(svg, "Update State"));
		assertTrue(hasConnectorGeometry(svg), "Expected connector paths/arrows across swimlanes");
	}

	@Test
	void dashPrefixIsStrippedFromLaneName() throws IOException {
		final String svg = renderSvg("@startuml\n"
						+ "|-LaneA|\n"
						+ ":foo;\n"
						+ "|-LaneB|\n"
						+ ":bar;\n"
						+ "@enduml\n");
		assertEquals(1, countTextElements(svg, "LaneA"));
		assertEquals(1, countTextElements(svg, "LaneB"));
		assertFalse(svg.contains("-LaneA"));
		assertFalse(svg.contains("-LaneB"));
	}

	@Test
	void verticalSwimlanesStillRender() throws IOException {
		// regression: lanes without "-" must keep the classic vertical layout
		final String svg = renderSvg("@startuml\n"
						+ "|LaneA|\n"
						+ ":foo;\n"
						+ "|LaneB|\n"
						+ ":bar;\n"
						+ "@enduml\n");
		assertEquals(1, countTextElements(svg, "LaneA"));
		assertEquals(1, countTextElements(svg, "LaneB"));
		assertTrue(hasConnectorGeometry(svg), "Expected connector geometry in vertical swimlanes");
	}

	@Test
	void horizontalLanesAreStackedVerticallyWithAlignedTitles() throws IOException {
		// In horizontal mode lanes are rows: titles must share roughly the same x
		// and sit at increasing y coordinates.
		final String svg = renderSvg("@startuml\n"
						+ "|-Top|\n"
						+ ":a;\n"
						+ "|-Bottom|\n"
						+ ":b;\n"
						+ "@enduml\n");
		final double[] topXY = extractTextXY(svg, "Top");
		final double[] bottomXY = extractTextXY(svg, "Bottom");
		assertTrue(bottomXY[1] > topXY[1], "lanes not stacked vertically: yTop=" + topXY[1] + " yBottom=" + bottomXY[1]);
		assertTrue(Math.abs(topXY[0] - bottomXY[0]) < 15.0,
						"lane titles not aligned horizontally: xTop=" + topXY[0] + " xBottom=" + bottomXY[0]);
	}

	@Test
	void horizontalNodesFlowLeftToRight() throws IOException {
		final String svg = renderSvg("@startuml\n"
						+ "|-Frontend|\n"
						+ ":First;\n"
						+ "|-Backend|\n"
						+ ":Second;\n"
						+ "|-Frontend|\n"
						+ ":Third;\n"
						+ "@enduml\n");
		final double[] firstXY = extractTextXY(svg, "First");
		final double[] secondXY = extractTextXY(svg, "Second");
		final double[] thirdXY = extractTextXY(svg, "Third");

		assertTrue(secondXY[0] > firstXY[0], "Expected Second to the right of First");
		assertTrue(thirdXY[0] > secondXY[0], "Expected Third to the right of Second");
		assertTrue(hasConnectorGeometry(svg), "Expected cross-lane connectors between nodes");
	}

	@Test
	void reenteringSameHorizontalLaneKeepsSingleLane() throws IOException {
		// |...|-Frontend| twice must reference ONE lane, not create a second
		final String svg = renderSvg("@startuml\n"
						+ "|-Frontend|\n"
						+ ":a;\n"
						+ "|-Backend|\n"
						+ ":b;\n"
						+ "|-Frontend|\n"
						+ ":c;\n"
						+ "@enduml\n");
		assertEquals(1, countTextElements(svg, "Frontend"), "Frontend title rendered more than once");
	}

	@Test
	void singleHorizontalLaneDoesNotCrash() throws IOException {
		// edge case: only one lane — drawWhenSwimlanes is skipped entirely
		renderSvg("@startuml\n|-Only|\n:a;\n@enduml\n");
	}

	@Test
	void horizontalLaneWithStartStop() throws IOException {
		renderSvg("@startuml\n|-A|\nstart\n:x;\nstop\n@enduml\n");
	}
}