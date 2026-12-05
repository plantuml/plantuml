package net.sourceforge.plantuml.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.Isolated;
import org.junitpioneer.jupiter.StdIo;
import org.junitpioneer.jupiter.StdOut;

import net.sourceforge.plantuml.Run;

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

	@StdIo({ "foo" })
	@Test
	void test2(StdOut out) throws Exception {
		assertExit(ExitStatus.ERROR_200_SOME_DIAGRAMS_HAVE_ERROR, () -> {
			Run.main(new String[] { "-pipemap" });
		});

		assertFalse(out.capturedString().contains("<map id=\"plantuml_map\" name=\"plantuml_map\">"),
				out.capturedString());

	}

	// The error diagram carries, at some minutes of the hour, a message of
	// messages.yaml with a link (the GitHub Sponsors one on every multiple of ten):
	// it must not turn into a map. The time zone is shifted to land on such a minute.
	@StdIo({ "foo" })
	@Test
	void test3_errorWithMessageLink(StdOut out) throws Exception {
		final TimeZone saved = TimeZone.getDefault();
		try {
			final int minute = new GregorianCalendar(TimeZone.getTimeZone("GMT")).get(Calendar.MINUTE);
			final int shift = (60 - minute) % 60;
			TimeZone.setDefault(TimeZone.getTimeZone(String.format("GMT+00:%02d", shift)));
			assertExit(ExitStatus.ERROR_200_SOME_DIAGRAMS_HAVE_ERROR, () -> {
				Run.main(new String[] { "-pipemap" });
			});
		} finally {
			TimeZone.setDefault(saved);
		}

		assertFalse(out.capturedString().contains("<map "), out.capturedString());

	}

}
