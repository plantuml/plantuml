package net.sourceforge.plantuml.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.Isolated;
import org.junitpioneer.jupiter.StdIo;
import org.junitpioneer.jupiter.StdOut;

import net.sourceforge.plantuml.Run;
import net.sourceforge.plantuml.log.Logme;

@Execution(ExecutionMode.SAME_THREAD)
@Isolated
class RunFlagPipemapTest extends AbstractCliTest {

	@StdIo({ "@startuml", "participant Alice [[http://plantuml.com/sequence]]", "Alice->Bob: hello", "@enduml" })
	@Test
	void test1(StdOut out) throws Exception {
		Run.main(new String[] { "-pipemap" });
		assertTrue(out.capturedString().contains("<map id=\"plantuml_map\" name=\"plantuml_map\">"));
		assertTrue(out.capturedString().contains("href=\"http://plantuml.com/sequence\""));
		assertTrue(out.capturedString().contains("title=\"http://plantuml.com/sequence\""));

	}

	// At some minutes the error diagram shows a message with links (see
	// MessageSelector): Vega mode without a clock shows none
	@StdIo({ "foo" })
	@Test
	void test2(StdOut out) throws Exception {
		final boolean old = Logme.MODE_VEGA;
		Logme.MODE_VEGA = true;
		try {
			assertExit(ExitStatus.ERROR_200_SOME_DIAGRAMS_HAVE_ERROR, () -> {
				Run.main(new String[] { "-pipemap" });
			});
		} finally {
			Logme.MODE_VEGA = old;
		}

		assertFalse(out.capturedString().contains("<map id=\"plantuml_map\" name=\"plantuml_map\">"),
				out.capturedString());

	}

}
