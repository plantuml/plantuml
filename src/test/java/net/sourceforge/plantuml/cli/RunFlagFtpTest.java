package net.sourceforge.plantuml.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.StdErr;
import org.junitpioneer.jupiter.StdIo;

import net.sourceforge.plantuml.Run;

/**
 * The FTP server has been removed: its flags must only print a clear message
 * and fail, never start anything nor be taken as a file name.
 */
class RunFlagFtpTest extends AbstractCliTest {

	@Test
	@StdIo
	void test_ftp_server(StdErr err) throws Exception {
		assertRemoved(err, "--ftp-server");
	}

	@Test
	@StdIo
	void test_ftp_server_with_port(StdErr err) throws Exception {
		assertRemoved(err, "--ftp-server:4242");
	}

	@Test
	@StdIo
	void test_deprecated_ftp(StdErr err) throws Exception {
		assertRemoved(err, "-ftp");
	}

	private void assertRemoved(StdErr err, String flag) throws Exception {
		assertExit(42, () -> {
			Run.main(new String[] { flag });
		});
		final String stderr = err.capturedString();
		assertTrue(stderr.contains("the FTP server has been removed from PlantUML, use --http-server instead"),
				stderr);
	}

}
