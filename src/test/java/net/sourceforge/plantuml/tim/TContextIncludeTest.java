package net.sourceforge.plantuml.tim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.nio.NFolderRegular;
import net.sourceforge.plantuml.nio.PathSystem;
import net.sourceforge.plantuml.preproc.Defines;
import net.sourceforge.plantuml.text.StringLocated;
import net.sourceforge.plantuml.utils.LineLocationImpl;

/**
 * Pins the behaviour of {@code TContext.executeInclude}: duplicate handling,
 * directory restoration, error messages, YAML header and stdlib includes.
 */
class TContextIncludeTest {

	@TempDir
	Path directory;

	private TContext context() {
		return new TContext(PathSystem.fetch().withCurrentDir(new NFolderRegular(directory)),
				Defines.createEmpty().getEnvironment(), StandardCharsets.UTF_8, null);
	}

	private void write(String name, String content) throws IOException {
		final Path file = directory.resolve(name);
		Files.createDirectories(file.getParent());
		Files.write(file, content.getBytes(StandardCharsets.UTF_8));
	}

	private void execute(TContext context, String... lines) throws EaterException {
		final List<StringLocated> body = new ArrayList<>();
		for (String line : lines)
			body.add(new StringLocated(line, new LineLocationImpl("test", null)));
		context.executeLines(new TMemoryGlobal(), body, null, false);
	}

	private List<String> output(TContext context) {
		return context.getResultList().stream().map(StringLocated::getString).collect(Collectors.toList());
	}

	@Test
	void defaultSkipsDuplicatesWhileManyExecutesAgain() throws Exception {
		write("common.puml", "alice -> bob\n");
		final TContext context = context();
		execute(context, "!include common.puml", "!include common.puml", "!include_many common.puml", "finished");
		assertEquals(Arrays.asList("alice -> bob", "alice -> bob", "finished"), output(context));
	}

	@Test
	void onceRejectsDuplicatesWithOriginalMessage() throws Exception {
		write("common.puml", "alice -> bob\n");
		final TContext context = context();
		final EaterException error = assertThrows(EaterException.class,
				() -> execute(context, "!include common.puml", "!include_once common.puml"));
		assertEquals("This file has already been included", error.getMessage());
		assertEquals(Arrays.asList("alice -> bob"), output(context));
	}

	@Test
	void nestedIncludesRestoreTheParentDirectory() throws Exception {
		write("child/first.puml", "!include second.puml\nchild\n");
		write("child/second.puml", "nested\n");
		write("second.puml", "parent\n");
		final TContext context = context();
		execute(context, "!include child/first.puml", "!include second.puml");
		assertEquals(Arrays.asList("nested", "child", "parent"), output(context));
	}

	@Test
	void executionErrorRestoresTheDirectory() throws Exception {
		write("child/broken.puml", "!include missing.puml\n");
		write("after.puml", "after\n");
		final TContext context = context();
		assertThrows(EaterException.class, () -> execute(context, "!include child/broken.puml"));
		execute(context, "!include after.puml");
		assertEquals(Arrays.asList("after"), output(context));
	}

	@Test
	void stripsYamlHeaderBeforeExecutingContent() throws Exception {
		write("header.puml", "---\ntitle: ignored\n---\nalice -> bob\n");
		final TContext context = context();
		execute(context, "!include header.puml");
		assertEquals(Arrays.asList("alice -> bob"), output(context));
	}

	@Test
	void missingFileKeepsTheOriginalError() {
		final EaterException error = assertThrows(EaterException.class,
				() -> execute(context(), "!include missing.puml"));
		assertEquals("cannot include missing.puml", error.getMessage());
	}

	@Test
	void unknownDiagramSuffixKeepsTheOriginalError() throws Exception {
		write("two.puml", "@startuml\nfirst\n@enduml\n@startuml\nsecond\n@enduml\n");
		final EaterException error = assertThrows(EaterException.class,
				() -> execute(context(), "!include two.puml!nothere"));
		assertEquals("cannot include two.puml!nothere", error.getMessage());
	}

	// Windows cannot delete a file that is still open: the @TempDir cleanup then
	// failed after every selector that names no diagram of the file.
	@ParameterizedTest
	@ValueSource(strings = { "nothere", "2", "" })
	void unknownDiagramSuffixClosesTheFile(String selector) throws Exception {
		final Path openFiles = Paths.get("/proc/self/fd");
		assumeTrue(Files.isDirectory(openFiles), "needs /proc to list the open files");
		write("two.puml", "@startuml\nfirst\n@enduml\n@startuml\nsecond\n@enduml\n");
		final Path two = directory.resolve("two.puml").toRealPath();
		assertThrows(EaterException.class, () -> execute(context(), "!include two.puml!" + selector));
		assertTrue(openDescriptors(openFiles, two).isEmpty(), "two.puml is still open");
	}

	private static List<Path> openDescriptors(Path openFiles, Path target) throws IOException {
		final List<Path> result = new ArrayList<>();
		try (Stream<Path> fds = Files.list(openFiles)) {
			for (Path fd : fds.collect(Collectors.toList()))
				try {
					if (target.equals(Files.readSymbolicLink(fd)))
						result.add(fd);
				} catch (IOException e) {
					// closed while listing
				}
		}
		return result;
	}

	@Test
	void diagramSuffixSelectsOneDiagram() throws Exception {
		write("two.puml", "@startuml\nfirst\n@enduml\n@startuml\nsecond\n@enduml\n");
		final TContext context = context();
		execute(context, "!include two.puml!1");
		assertEquals(Arrays.asList("second"), output(context));
	}

	@Test
	void standardLibraryIncludeReturnsToTheFollowingLines() throws Exception {
		final TContext context = context();
		execute(context, "!include <C4/C4>", "finished");
		final List<String> result = output(context);
		assertEquals("finished", result.get(result.size() - 1));
	}
}
