package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * 72 classes in 12 nested packages with 109 links, laid out by Smetana.
 * <p>
 * Like Graphviz, Smetana reports "trouble in init_rank" on this graph: some
 * edges were left without a spline (then {@code SmetanaEdge} failed with a
 * {@code NullPointerException}) and several packages were squeezed, with their
 * classes outside of them. The layout is now retried with {@code newrank=true}
 * ({@code dot2_rank}), which lays out the whole graph.
 */
class NestedPackagesSmetanaTest {

	@Test
	void everyClassAndEveryLinkIsDrawn() throws IOException {
		final String svg = render(readResource("NestedPackagesSmetana.puml"));
		assertFalse(svg.contains("Exception"), "the diagram must not crash");
		assertEquals(72, count(svg, "<g class=\"entity\""), "classes drawn");
		assertEquals(109, count(svg, "<g class=\"link\""), "links drawn");
		int withPath = 0;
		final Matcher m = Pattern.compile("<g class=\"link\".*?</g>", Pattern.DOTALL).matcher(svg);
		while (m.find())
			if (m.group().contains("<path "))
				withPath++;
		assertEquals(109, withPath, "links with a path");
	}

	@Test
	void everyClassStaysInsideItsPackage() throws IOException {
		final String svg = render(readResource("NestedPackagesSmetana.puml"));
		final Map<String, double[]> packages = new HashMap<>();
		final Matcher m = Pattern.compile(
				"<g class=\"cluster\"[^>]*data-qualified-name=\"([^\"]+)\"[^>]*>\\s*<path d=\"([^\"]+)\"").matcher(svg);
		while (m.find())
			packages.put(m.group(1), bounds(m.group(2)));
		assertEquals(18, packages.size(), "packages drawn");

		final Matcher e = Pattern.compile(
				"<g class=\"entity\"[^>]*data-qualified-name=\"([^\"]+)\"[^>]*>\\s*<rect ([^>]*)>").matcher(svg);
		int checked = 0;
		while (e.find()) {
			final String name = e.group(1);
			final double x = attribute(e.group(2), "x");
			final double y = attribute(e.group(2), "y");
			final double[] p = packages.get(name.substring(0, name.lastIndexOf('.')));
			assertTrue(p[0] < x && x < p[2] && p[1] < y && y < p[3], name + " must be inside its package");
			checked++;
		}
		assertEquals(72, checked, "classes checked");
	}

	// min x, min y, max x, max y of the points of a path
	private static double[] bounds(String path) {
		final double[] result = { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE };
		final Matcher m = Pattern.compile("[ML]\\s*(-?[0-9.]+),(-?[0-9.]+)").matcher(path);
		while (m.find()) {
			final double x = Double.parseDouble(m.group(1));
			final double y = Double.parseDouble(m.group(2));
			result[0] = Math.min(result[0], x);
			result[1] = Math.min(result[1], y);
			result[2] = Math.max(result[2], x);
			result[3] = Math.max(result[3], y);
		}
		return result;
	}

	private static double attribute(String attributes, String name) {
		final Matcher m = Pattern.compile("\\b" + name + "=\"(-?[0-9.]+)\"").matcher(attributes);
		assertTrue(m.find(), name + " not found in " + attributes);
		return Double.parseDouble(m.group(1));
	}

	private static int count(String svg, String what) {
		final Matcher m = Pattern.compile(Pattern.quote(what)).matcher(svg);
		int result = 0;
		while (m.find())
			result++;
		return result;
	}

	private static String readResource(String name) throws IOException {
		try (InputStream is = NestedPackagesSmetanaTest.class.getResourceAsStream(name)) {
			final ByteArrayOutputStream os = new ByteArrayOutputStream();
			final byte[] buffer = new byte[8192];
			int n;
			while ((n = is.read(buffer)) != -1)
				os.write(buffer, 0, n);
			return new String(os.toByteArray(), UTF_8);
		}
	}

	private static String render(String source) throws IOException {
		final ByteArrayOutputStream os = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(os, new FileFormatOption(FileFormat.SVG));
		return new String(os.toByteArray(), UTF_8);
	}
}
