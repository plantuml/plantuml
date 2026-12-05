package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * Issue #1825: a horizontal link (one dash) must keep its tail on the left of its
 * head when the two ends live in different clusters of a container.
 * <p>
 * graphviz keeps the order of a flat edge only between nodes of the same cluster,
 * so inside a container the actor used to come out on the right of the usecase,
 * and the arrow drawn from it pointed backwards.
 * <p>
 * The fix does not work with older graphviz versions: 7 of these cases fail
 * with 2.38 and 8 with 2.43. 12.1.2 is the version it was checked with.
 */
@MinimumGraphvizVersion("12.1.2")
class HorizontalLinkInContainerTest extends SvekSvgTest {

	@Test
	void rightArrowInsideRectangle() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -right-> U", //
				"}", //
				"@enduml");
	}

	@Test
	void oneDashArrowInsideRectangle() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -> U", //
				"}", //
				"@enduml");
	}

	@Test
	void leftArrowInsideFrame() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"frame R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  U -left-> A", //
				"}", //
				"@enduml");
	}

	@Test
	void tailInsideTheSubCluster() throws IOException {
		assertLeftOf("U", "A", "@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  U -right-> A", //
				"}", //
				"@enduml");
	}

	@Test
	void twoTailsTowardsOneHead() throws IOException {
		final String svg = render("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  actor B", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -> U", //
				"  B -> U", //
				"}", //
				"@enduml");
		assertLeftOf(svg, "A", "U");
		assertLeftOf(svg, "B", "U");
	}

	@Test
	void headDeclaredFirstInNestedPackages() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"rectangle R {", //
				"  package P {", //
				"    package Q {", //
				"      usecase U", //
				"    }", //
				"  }", //
				"  package S {", //
				"    actor A", //
				"  }", //
				"  A -right-> U", //
				"}", //
				"@enduml");
	}

	@Test
	void classDiagram() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"package R {", //
				"  class A", //
				"  package P {", //
				"    class U", //
				"  }", //
				"  A -> U", //
				"}", //
				"@enduml");
	}

	@Test
	void verticalLinkIsKept() throws IOException {
		final String svg = render("@startuml", //
				"rectangle R {", //
				"  actor A", //
				"  usecase X", //
				"  package P {", //
				"    usecase U", //
				"  }", //
				"  A -right-> U", //
				"  A --> X", //
				"}", //
				"@enduml");
		assertLeftOf(svg, "A", "U");
		assertTrue(box(svg, "A")[1] < box(svg, "X")[1], "X must stay below A");
	}

	@Test
	void withoutContainer() throws IOException {
		assertLeftOf("A", "U", "@startuml", //
				"actor A", //
				"package P {", //
				"  usecase U", //
				"}", //
				"A -right-> U", //
				"@enduml");
	}

	private static void assertLeftOf(String left, String right, String... source) throws IOException {
		assertLeftOf(render(source), left, right);
	}

	private static void assertLeftOf(String svg, String left, String right) {
		final double[] a = box(svg, left);
		final double[] b = box(svg, right);
		assertTrue(a[0] < b[0], left + " must be on the left of " + right + ": x=" + a[0] + " against x=" + b[0]);
	}

	private static String render(String... source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(String.join("\n", source)).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}

	// The smallest x and y found in the drawing of the entity: an actor is a circle
	// and paths, a usecase an ellipse, a class a rectangle.
	private static double[] box(String svg, String name) {
		final Matcher m = Pattern.compile(
				"<g class=\"entity\"[^>]*data-qualified-name=\"([^\"]*\\.)?" + Pattern.quote(name) + "\"[^>]*>([\\s\\S]*?)</g>")
				.matcher(svg);
		assertTrue(m.find(), "entity " + name + " not found");
		double x = Double.MAX_VALUE;
		double y = Double.MAX_VALUE;
		final Matcher c = Pattern.compile("\\b(c?x|c?y)=\"([0-9.-]+)\"").matcher(m.group(2));
		while (c.find()) {
			final double v = Double.parseDouble(c.group(2));
			if (c.group(1).endsWith("x"))
				x = Math.min(x, v);
			else
				y = Math.min(y, v);
		}
		assertTrue(x < Double.MAX_VALUE, "no coordinate inside " + name);
		return new double[] { x, y };
	}
}
