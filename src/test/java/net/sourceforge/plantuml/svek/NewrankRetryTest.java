package net.sourceforge.plantuml.svek;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

/**
 * 72 classes in 12 nested packages with 107 links.
 * <p>
 * On this graph the default ranking of Graphviz reports "trouble in init_rank"
 * in every version: it silently drops edges, since Graphviz 11 also a node, and
 * builds with assertions abort in {@code mincross.c}. The layout is then retried
 * with {@code newrank=true}, which lays out the whole graph.
 * <p>
 * What Graphviz does with the graph is not tested here: only that PlantUML
 * gives it the whole graph, decides to retry when the layout is missing, and
 * asks for {@code newrank} in the retry.
 */
class NewrankRetryTest {

	@Test
	void everyClassAndEveryLinkIsGivenToGraphviz() throws Exception {
		final SvekDot dot = SvekDot.of(readResource("NestedPackagesInitRank.puml"));
		assertEquals(72, dot.count("(?m)^sh\\d+ \\["), "class nodes");
		assertEquals(107, dot.count("(?m)^sh\\d+(?::\\w+)?->sh\\d+(?::\\w+)?\\[arrowtail"), "links");
		assertFalse(dot.text().contains("newrank"), "the first layout uses the default ranking:\n" + dot);
	}

	@Test
	void theRetryAsksForNewrank() throws Exception {
		final SvekDot dot = SvekDot.withNewrank(readResource("NestedPackagesInitRank.puml"));
		assertTrue(dot.text().contains("\nnewrank=true;\n"), "newrank=true expected:\n" + dot);
	}

	@Test
	void noLayoutAtAllIsRetried() throws Exception {
		final SvekDot dot = SvekDot.of(readResource("NestedPackagesInitRank.puml"));
		assertTrue(dot.dotStringFactory().needsNewrankRetry(null), "Graphviz failed");
		assertTrue(dot.dotStringFactory().needsNewrankRetry(""), "Graphviz gave an empty output");
	}

	private static String readResource(String name) throws IOException {
		try (InputStream is = NewrankRetryTest.class.getResourceAsStream(name)) {
			final ByteArrayOutputStream os = new ByteArrayOutputStream();
			final byte[] buffer = new byte[8192];
			int n;
			while ((n = is.read(buffer)) != -1)
				os.write(buffer, 0, n);
			return new String(os.toByteArray(), UTF_8);
		}
	}
}
