package net.sourceforge.plantuml.nio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.preproc.Defines;
import net.sourceforge.plantuml.security.SFile;
import net.sourceforge.plantuml.security.SecurityProfile;
import net.sourceforge.plantuml.security.SecurityUtils;

/**
 * A {@link FileLoader} given to {@link SourceStringReader} delivers every local
 * file a diagram names, and is told where each name is written.
 */
class FileLoaderTest {

	/**
	 * Files kept in memory under absolute names. A name is resolved against the
	 * folder of <code>from</code>, or against the root for the diagram itself.
	 */
	private static final class MemoryLoader implements FileLoader {

		private final Map<String, String> files = new HashMap<>();
		private final List<String> requests = new ArrayList<>();

		MemoryLoader with(String name, String... lines) {
			files.put(name, String.join("\n", lines));
			return this;
		}

		@Override
		public LoadedFile load(String path, String from, String kind) {
			requests.add(path + " | " + from + " | " + kind);
			final String folder = from == null ? "/" : from.substring(0, from.lastIndexOf('/') + 1);
			final String name = normalize(folder + path);
			final String text = files.get(name);
			return text == null ? null : new LoadedFile(name, text);
		}
	}

	private static String normalize(String path) {
		return Paths.get(path).normalize().toString().replace('\\', '/');
	}

	private static String svg(String source, FileLoader loader) throws IOException {
		return svg(source, null, loader);
	}

	private static String svg(String source, SFile currentDir, FileLoader loader) throws IOException {
		final SourceStringReader reader = new SourceStringReader(Defines.createEmpty(), source, StandardCharsets.UTF_8,
				Collections.<String>emptyList(), currentDir, loader);
		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		reader.outputImage(output, 0, new FileFormatOption(FileFormat.SVG));
		return new String(output.toByteArray(), StandardCharsets.UTF_8);
	}

	private static int count(String text, String searched) {
		int result = 0;
		for (int i = text.indexOf(searched); i != -1; i = text.indexOf(searched, i + 1))
			result++;
		return result;
	}

	@Test
	void each_include_is_asked_for_with_the_file_it_is_written_in() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/lib/header.puml", "!include ../shared/actors.puml", "Alice -> Bob : from header") //
				.with("/shared/actors.puml", "actor Alice", "actor Bob", "title from actors");

		final String svg = svg("@startuml\n!include lib/header.puml\nBob -> Alice : back\n@enduml\n", loader);

		assertEquals(Arrays.asList("lib/header.puml | null | include",
				"../shared/actors.puml | /lib/header.puml | include"), loader.requests);
		assertTrue(svg.contains("from header"), svg);
		assertTrue(svg.contains("from actors"), svg);
		assertTrue(svg.contains("back"), svg);
	}

	@Test
	void includesub_theme_and_style_tell_their_kind() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/parts.puml", "!startsub PART", "Alice -> Bob : from sub", "!endsub") //
				.with("/themes/puml-theme-mine.puml", "title from theme") //
				.with("/our.css", "participant { BackgroundColor #ABCDEF }");

		final String svg = svg("@startuml\n!theme mine from themes\n<style file=our.css>\n!includesub parts.puml!PART\n"
				+ "participant Alice\n@enduml\n", loader);

		// The preprocessor reads the theme and the sub before the diagram reads its style
		assertEquals(Arrays.asList("themes/puml-theme-mine.puml | null | theme", "parts.puml | null | includesub",
				"our.css | null | style"), loader.requests);
		assertTrue(svg.contains("from sub"), svg);
		assertTrue(svg.contains("from theme"), svg);
		assertTrue(svg.contains("#ABCDEF"), svg);
	}

	@Test
	void puml_read_asks_for_its_file_as_an_include() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/data.txt", "from data");

		final String svg = svg("@startuml\ntitle !{puml.read(\"data.txt\")}\nAlice -> Bob\n@enduml\n", loader);

		assertEquals(Arrays.asList("data.txt | null | include"), loader.requests);
		assertTrue(svg.contains("from data"), svg);
	}

	@Test
	void a_theme_named_in_an_included_file_is_asked_for_with_that_file() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/lib/header.puml", "!theme mine from themes") //
				.with("/lib/themes/puml-theme-mine.puml", "title from theme");

		final String svg = svg("@startuml\n!include lib/header.puml\nAlice -> Bob\n@enduml\n", loader);

		assertEquals(Arrays.asList("lib/header.puml | null | include",
				"themes/puml-theme-mine.puml | /lib/header.puml | theme"), loader.requests);
		assertTrue(svg.contains("from theme"), svg);
	}

	@Test
	void a_style_file_named_in_an_included_file_is_resolved_against_the_diagram() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/lib/styled.puml", "<style file=styles/our.css>") //
				.with("/styles/our.css", "participant { BackgroundColor #ABCDEF }");

		final String svg = svg("@startuml\n!include lib/styled.puml\nparticipant Alice\n@enduml\n", loader);

		assertEquals(Arrays.asList("lib/styled.puml | null | include", "styles/our.css | null | style"),
				loader.requests);
		assertTrue(svg.contains("#ABCDEF"), svg);
	}

	@Test
	void delivered_text_is_not_decoded_again() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/themes/puml-theme-mine.puml", "title Grüße aus Köln ☃") //
				.with("/our.css", "participant { FontName Ünïcödé }");

		final String svg = svg("@startuml\n!theme mine from themes\n<style file=our.css>\nparticipant Alice\n@enduml\n",
				loader);

		assertTrue(svg.contains("Grüße aus Köln ☃"), svg);
		assertTrue(svg.contains("Ünïcödé"), svg);
	}

	@Test
	void a_style_file_is_asked_for_as_it_is_written() throws IOException {
		final List<String> requests = new ArrayList<>();
		final FileLoader loader = (path, from, kind) -> {
			requests.add(path + " | " + from + " | " + kind);
			return new LoadedFile("odd", "participant { BackgroundColor #ABCDEF }");
		};

		final String svg = svg("@startuml\n<style file=<odd>>\nparticipant Alice\n@enduml\n", loader);

		// Not taken for a standard-library path, which an include would be
		assertEquals(Arrays.asList("<odd> | null | style"), requests);
		assertTrue(svg.contains("#ABCDEF"), svg);
	}

	@Test
	void a_file_is_included_once_by_the_identifier_the_loader_gives_it() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/lib/once.puml", "Alice -> Bob : only once") //
				.with("/lib/twice.puml", "!include once.puml");

		final String svg = svg("@startuml\n!include lib/once.puml\n!include lib/twice.puml\n@enduml\n", loader);

		assertEquals(1, count(svg, "only once"), svg);
	}

	@Test
	void a_file_the_loader_does_not_deliver_is_not_read_from_the_file_system(@TempDir Path folder)
			throws IOException {
		Files.write(folder.resolve("real.puml"), "Alice -> Bob : from disk".getBytes(StandardCharsets.UTF_8));
		final MemoryLoader loader = new MemoryLoader();

		final String svg = svg("@startuml\n!include real.puml\n@enduml\n", SFile.fromFile(folder.toFile()), loader);

		assertEquals(Arrays.asList("real.puml | null | include"), loader.requests);
		assertFalse(svg.contains("from disk"), svg);
		assertTrue(svg.contains("real.puml"), svg);
	}

	@Test
	void the_standard_library_is_not_asked_for() throws IOException {
		final MemoryLoader loader = new MemoryLoader();

		final String svg = svg("@startuml\n!include <C4/C4_Context>\nPerson(user, \"Somebody\")\n@enduml\n", loader);

		assertEquals(Collections.emptyList(), loader.requests);
		assertTrue(svg.contains("Somebody"), svg);
	}

	@Test
	void an_embedded_diagram_asks_the_same_loader() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/inner.puml", "Carol -> Dave : from inner");

		svg("@startuml\nAlice -> Bob\nnote right\n{{\n!include inner.puml\n}}\nend note\n@enduml\n", loader);

		// The embedded diagram is drawn as an image: its text cannot be searched
		assertEquals(Arrays.asList("inner.puml | null | include"), loader.requests);
	}

	@Test
	void an_archive_to_import_is_read_from_the_folder_of_the_diagram(@TempDir Path folder) throws IOException {
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(folder.resolve("lib.zip")))) {
			zip.putNextEntry(new ZipEntry("inner.puml"));
			zip.write("Alice -> Bob : from archive".getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		final MemoryLoader loader = new MemoryLoader();

		final String svg = svg("@startuml\n!import lib.zip\n!include inner.puml\n@enduml\n",
				SFile.fromFile(folder.toFile()), loader);

		// An archive is binary: it is never asked for, but a name the loader does
		// not deliver is still looked up in it
		assertEquals(Arrays.asList("inner.puml | null | include"), loader.requests);
		assertTrue(svg.contains("from archive"), svg);
	}

	@Test
	void an_archive_to_import_named_in_a_delivered_file_is_read_from_the_folder_of_the_diagram(@TempDir Path folder)
			throws IOException {
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(folder.resolve("lib.zip")))) {
			zip.putNextEntry(new ZipEntry("inner.puml"));
			zip.write("Alice -> Bob : from archive".getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		final MemoryLoader loader = new MemoryLoader() //
				.with("/lib/part.puml", "!import lib.zip", "!include inner.puml");

		final String svg = svg("@startuml\n!include lib/part.puml\n@enduml\n", SFile.fromFile(folder.toFile()), loader);

		assertEquals(Arrays.asList("lib/part.puml | null | include", "inner.puml | /lib/part.puml | include"),
				loader.requests);
		assertTrue(svg.contains("from archive"), svg);
	}

	@Test
	void without_a_loader_the_file_system_is_read(@TempDir Path folder) throws IOException {
		Files.write(folder.resolve("real.puml"), "Alice -> Bob : from disk".getBytes(StandardCharsets.UTF_8));

		final String svg = svg("@startuml\n!include real.puml\n@enduml\n", SFile.fromFile(folder.toFile()), null);

		assertTrue(svg.contains("from disk"), svg);
	}

	@Test
	void include_many_includes_a_file_again_and_include_once_refuses_to() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/part.puml", "Alice -> Bob : from part");

		final String many = svg("@startuml\n!include_many part.puml\n!include_many part.puml\n@enduml\n", loader);
		final String once = svg("@startuml\n!include_once part.puml\n!include_once part.puml\n@enduml\n", loader);

		assertEquals(2, count(many, "from part"), many);
		assertTrue(once.contains("This file has already been included"), once);
	}

	@Test
	void a_selector_is_split_off_before_the_loader_is_asked() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/parts.puml", "@startuml", "Alice -> Bob : first", "@enduml", "@startuml(id=SECOND)",
						"Alice -> Bob : second", "@enduml");

		final String byIndex = svg("@startuml\n!include parts.puml!0\n@enduml\n", loader);
		final String byId = svg("@startuml\n!include parts.puml!SECOND\n@enduml\n", loader);

		assertEquals(Arrays.asList("parts.puml | null | include", "parts.puml | null | include"), loader.requests);
		assertTrue(byIndex.contains("first") && !byIndex.contains("second"), byIndex);
		assertTrue(byId.contains("second") && !byId.contains("first"), byId);
	}

	@Test
	void a_failing_loader_is_reported_as_an_error() throws IOException {
		final FileLoader loader = (path, from, kind) -> {
			throw new IOException("disk on fire");
		};

		final String svg = svg("@startuml\n!include broken.puml\n@enduml\n", loader);

		assertTrue(svg.contains("disk on fire"), svg);
	}

	@Test
	void an_unchecked_exception_of_the_loader_is_reported_as_an_error() throws IOException {
		final FileLoader loader = (path, from, kind) -> {
			throw new IllegalStateException("loader bug");
		};

		final String include = svg("@startuml\n!include broken.puml\n@enduml\n", loader);
		final String style = svg("@startuml\n<style file=broken.css>\nAlice -> Bob\n@enduml\n", loader);

		assertTrue(include.contains("loader bug"), include);
		assertTrue(style.contains("Cannot read: broken.css"), style);
	}

	@Test
	void the_security_profile_does_not_restrict_what_the_loader_delivers() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/part.puml", "Alice -> Bob : from part");
		final SecurityProfile previous = SecurityUtils.replaceSecurityProfile(SecurityProfile.SANDBOX);
		try {
			final String svg = svg("@startuml\n!include part.puml\n@enduml\n", loader);

			assertTrue(svg.contains("from part"), svg);
		} finally {
			SecurityUtils.replaceSecurityProfile(previous);
		}
	}

	@Test
	void each_reader_asks_its_own_loader() throws IOException {
		final MemoryLoader first = new MemoryLoader().with("/part.puml", "Alice -> Bob : from first");
		final MemoryLoader second = new MemoryLoader().with("/part.puml", "Alice -> Bob : from second");
		final String source = "@startuml\n!include part.puml\n@enduml\n";

		final String svgOfFirst = svg(source, first);
		final String svgOfSecond = svg(source, second);

		assertTrue(svgOfFirst.contains("from first") && !svgOfFirst.contains("from second"), svgOfFirst);
		assertTrue(svgOfSecond.contains("from second") && !svgOfSecond.contains("from first"), svgOfSecond);
	}

	@Test
	void a_theme_that_is_not_bundled_is_asked_for() throws IOException {
		final MemoryLoader loader = new MemoryLoader() //
				.with("/puml-theme-mine.puml", "title from theme");

		final String svg = svg("@startuml\n!theme mine\nAlice -> Bob\n@enduml\n", loader);
		final String bundled = svg("@startuml\n!theme amiga\nAlice -> Bob\n@enduml\n", loader);

		assertEquals(Arrays.asList("puml-theme-mine.puml | null | theme"), loader.requests);
		assertTrue(svg.contains("from theme"), svg);
		assertFalse(bundled.contains("cannot"), bundled);
	}

	@Test
	void a_style_file_the_loader_does_not_deliver_is_looked_up_among_the_internal_skins() throws IOException {
		final MemoryLoader loader = new MemoryLoader();

		final String svg = svg("@startuml\n<style file=plantuml.skin>\nAlice -> Bob\n@enduml\n", loader);

		assertEquals(Arrays.asList("plantuml.skin | null | style"), loader.requests);
		assertFalse(svg.contains("Cannot read"), svg);
	}

}
