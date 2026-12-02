package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * 72 classes in 12 nested packages with 109 links, laid out by Smetana.
 * <p>
 * Like Graphviz, Smetana reports "trouble in init_rank" on this graph. Routing
 * then reached a branch of {@code checkpath} that was not ported yet, and the
 * edges left without a spline made {@code SmetanaEdge} fail with a
 * {@code NullPointerException}. Those edges, and their labels, are now skipped,
 * as Graphviz does.
 */
class NestedPackagesSmetanaTest {

	@Test
	void layoutDoesNotCrash() throws IOException {
		final String svg = render(readResource("NestedPackagesSmetana.puml"));
		assertFalse(svg.contains("Exception"), "the diagram must not crash");
		assertEquals(72, count(svg, "<g class=\"entity\""), "classes drawn");
		// The layout still drops a few of the 109 links, as Graphviz does without newrank.
		final int links = count(svg, "<g class=\"link\"");
		assertTrue(links >= 100 && links <= 109, "links drawn: " + links);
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
