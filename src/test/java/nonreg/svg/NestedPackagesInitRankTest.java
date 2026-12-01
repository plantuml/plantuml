package nonreg.svg;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
 * 72 classes in 12 nested packages with 107 links.
 * <p>
 * On this graph the default ranking of Graphviz reports "trouble in init_rank"
 * in every version: it silently drops edges, since Graphviz 11 also a node
 * (then PlantUML failed with {@code substring(-1)}), and builds with assertions
 * abort in {@code mincross.c}. The layout must be retried with
 * {@code newrank=true}, which lays out the whole graph.
 */
class NestedPackagesInitRankTest extends SvekSvgTest {

	@Test
	void everyClassAndEveryLinkIsDrawn() throws IOException {
		final String svg = render(readResource("NestedPackagesInitRank.puml"));
		assertEquals(72, count(svg, "<g class=\"entity\""), "classes drawn");
		assertEquals(107, count(svg, "<g class=\"link\""), "links drawn");
	}

	private static int count(String svg, String what) {
		final Matcher m = Pattern.compile(Pattern.quote(what)).matcher(svg);
		int result = 0;
		while (m.find())
			result++;
		return result;
	}

	private static String readResource(String name) throws IOException {
		try (InputStream is = NestedPackagesInitRankTest.class.getResourceAsStream(name)) {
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
