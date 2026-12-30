package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.DefaultTimeZone;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

/**
 * With "use date format", the time axis shows the dates of the source, whatever
 * the time zone of the computer that draws the diagram.
 */
class TimingDateFormatTest {

	@Test
	@DefaultTimeZone("America/New_York")
	void datesAreNotOneDayEarlyWestOfGreenwich() throws IOException {
		assertAxisShows("yyyy-MM-dd", "2027-01-05", "2027-01-10");
	}

	@Test
	@DefaultTimeZone("Asia/Tokyo")
	void datesStartAtMidnightEastOfGreenwich() throws IOException {
		assertAxisShows("yyyy-MM-dd HH:mm", "2027-01-05 00:00", "2027-01-10 00:00");
	}

	private static void assertAxisShows(String format, String first, String second) throws IOException {
		final String svg = toSvg("@startuml\nuse date format \"" + format
				+ "\"\nconcise \"Team\" as T\n@2027/01/05\nT is Work\n@2027/01/10\nT is Rest\n@enduml\n");
		assertTrue(svg.contains(">" + first + "<"), svg);
		assertTrue(svg.contains(">" + second + "<"), svg);
	}

	private static String toSvg(String source) throws IOException {
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		new SourceStringReader(source).outputImage(baos, new FileFormatOption(FileFormat.SVG));
		return baos.toString(StandardCharsets.UTF_8.name());
	}

}
