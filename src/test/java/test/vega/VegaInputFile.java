package test.vega;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.opentest4j.TestAbortedException;

import net.sourceforge.plantuml.BlockUml;
import net.sourceforge.plantuml.ErrorUml;
import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.cli.GlobalConfig;
import net.sourceforge.plantuml.cli.GlobalConfigKey;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.core.DiagramDescription;
import net.sourceforge.plantuml.core.ImageData;
import net.sourceforge.plantuml.error.PSystemError;
import net.sourceforge.plantuml.error.messages.MessageSelector;
import net.sourceforge.plantuml.preproc.Defines;
import net.sourceforge.plantuml.json.JsonObject;
import net.sourceforge.plantuml.security.SFile;
import net.sourceforge.plantuml.yaml.parser.Monomorph;
import net.sourceforge.plantuml.yaml.parser.MonomorphType;
import net.sourceforge.plantuml.yaml.parser.YamlParser;

/**
 * Couples the YAML header (parsed as a Monomorph) with the PlantUML source
 * extracted from a single {@code .puml} test file.
 *
 * <p>
 * The expected file format is:
 * 
 * <pre>
 * ----
 * output: svg
 * ----
 * &#64;startuml
 * ...
 * &#64;enduml
 * </pre>
 *
 * <p>
 * The YAML block between the two {@code ----} delimiters holds expected values
 * for assertions. The {@code output} key controls which {@link FileFormat} is
 * used for generation.
 */
public class VegaInputFile {

	private static final String YAML_DELIMITER = "---";

	private final static Map<FileFormat, VegaChecker> CHECKERS = new EnumMap<>(FileFormat.class);

	static {
		CHECKERS.put(FileFormat.DEBUG, new VegaCheckerDebug());
		CHECKERS.put(FileFormat.LATEX_DETERMINISTIC, new VegaCheckerLatex());
		CHECKERS.put(FileFormat.SVG_DETERMINISTIC, new VegaCheckerSvg());
		CHECKERS.put(FileFormat.SCXML, new VegaCheckerScxml());
		CHECKERS.put(FileFormat.GRAPHML, new VegaCheckerGraphml());
		CHECKERS.put(FileFormat.PREPROC, new VegaCheckerPreproc());
		CHECKERS.put(FileFormat.XMI_STANDARD, new VegaCheckerXmi());
		CHECKERS.put(FileFormat.XMI_STAR, new VegaCheckerXmi());
		CHECKERS.put(FileFormat.XMI_ARGO, new VegaCheckerXmi());
		CHECKERS.put(FileFormat.XMI_CUSTOM, new VegaCheckerXmi());
		CHECKERS.put(FileFormat.XMI_SCRIPT, new VegaCheckerXmi());
		CHECKERS.put(FileFormat.ATXT, new VegaCheckerAtxt());
		CHECKERS.put(FileFormat.UTXT, new VegaCheckerUtxt());
		CHECKERS.put(FileFormat.PDF_DETERMINISTIC, new VegaCheckerPdf());
		CHECKERS.put(FileFormat.EPS_DETERMINISTIC, new VegaCheckerEps());
	}

	private final Path path;
	private final Monomorph yaml;
	private final List<String> pumlSource;
	private final boolean hasYamlHeader;
	private Class<?> diagramClass;
	private Throwable rootCause;
	private String description;
	private String lastStderr = "";

	static public VegaInputFile parse(Path path) throws IOException {
		final List<String> allLines = Files.readAllLines(path);

		final List<String> yamlLines = new ArrayList<>();
		final List<String> pumlLines = new ArrayList<>();

		boolean insideYaml = false;
		boolean yamlDone = false;

		for (final String line : allLines) {
			if (yamlDone == false && line.trim().equals(YAML_DELIMITER)) {
				if (insideYaml == false) {
					insideYaml = true;
					continue;
				} else {
					insideYaml = false;
					yamlDone = true;
					continue;
				}
			}

			if (insideYaml)
				yamlLines.add(line);
			else if (yamlDone)
				pumlLines.add(line);
			else
				pumlLines.add(line);

		}

		final Monomorph yaml;
		final boolean hasYamlHeader;
		if (yamlLines.isEmpty()) {
			yaml = new Monomorph();
			yaml.putInMap("allow-failure", Monomorph.scalar("true"));
			yaml.putInMap("output", Monomorph.scalar("svg"));
			yaml.putInMap("tag", Monomorph.scalar("specification"));
			hasYamlHeader = false;
		} else {
			yaml = new YamlParser().parse(yamlLines);
			hasYamlHeader = true;
		}
		return new VegaInputFile(path, yaml, pumlLines, hasYamlHeader);
	}

	private VegaInputFile(Path path, Monomorph yaml, List<String> pumlSource, boolean hasYamlHeader) {
		this.path = path;
		this.yaml = yaml;
		this.pumlSource = pumlSource;
		this.hasYamlHeader = hasYamlHeader;
	}

	public Path getPath() {
		return path;
	}

	/**
	 * The path as written in failure messages: always with '/', whatever the
	 * platform. Path.toString() gives '\\' on Windows, and a message that
	 * carries it differs from the same message produced on Linux, so vega.json
	 * and the summaries would change depending on who ran the tests.
	 */
	public String getDisplayPath() {
		return path.toString().replace('\\', '/');
	}

	public List<String> getPumlSource() {
		return pumlSource;
	}

	/**
	 * Returns the full PlantUML source as a single string (lines joined with
	 * newlines).
	 */
	public String getPumlSourceAsString() {
		return String.join("\n", pumlSource);
	}

	/**
	 * Returns the scalar value for the given key in the YAML header, or
	 * {@code null} if the key is absent or the header is not a map.
	 */
	public String getYamlString(String key) {
		if (yaml.getType() != MonomorphType.MAP)
			return null;

		final Monomorph value = yaml.getMapValue(key);
		if (value == null || value.getType() != MonomorphType.SCALAR)
			return null;

		return value.getValue();
	}

	public List<String> getYamlList(String key) {
		if (yaml.getType() != MonomorphType.MAP)
			return new ArrayList<>();

		final Monomorph value = yaml.getMapValue(key);
		return monomorphToList(value);
	}

	/**
	 * Returns the values for a sub-key inside a YAML map entry. For example, with:
	 * 
	 * <pre>
	 * expected-debug:
	 *   contains:
	 *     - Alice
	 *     - Bob
	 *   not-contains: ERROR
	 * </pre>
	 * 
	 * calling {@code getYamlSubList("expected-debug", "contains")} returns
	 * {@code ["Alice", "Bob"]}.
	 */
	protected List<String> getYamlSubList(String key, String subKey) {
		if (yaml.getType() != MonomorphType.MAP)
			return new ArrayList<>();

		final Monomorph mapValue = yaml.getMapValue(key);
		if (mapValue == null || mapValue.getType() != MonomorphType.MAP)
			return new ArrayList<>();

		final Monomorph subValue = mapValue.getMapValue(subKey);
		return monomorphToList(subValue);
	}

	private static List<String> monomorphToList(Monomorph value) {
		if (value == null)
			return new ArrayList<>();

		if (value.getType() == MonomorphType.SCALAR) {
			final List<String> result = new ArrayList<>();
			result.add(value.getValue());
			return result;
		}

		if (value.getType() == MonomorphType.LIST) {
			final List<String> result = new ArrayList<>();
			for (int i = 0; i < value.size(); i++)
				result.add(value.getElementAt(i).getValue());
			return result;
		}

		return new ArrayList<>();
	}

	/**
	 * Returns all {@link FileFormat}s specified by the {@code output} key in the
	 * YAML header. The value can be a single format (e.g. {@code svg}) or a
	 * comma-separated list (e.g. {@code svg, debug}).
	 *
	 * @return a non-empty list, or an empty list if {@code output} is absent.
	 */
	private List<FileFormat> getFileFormats() {
		final String value = getYamlString("output");
		if (value == null)
			return Collections.singletonList(FileFormat.SVG_DETERMINISTIC);

		final List<FileFormat> result = new ArrayList<>();
		for (final String token : value.split(",")) {
			final String trimmed = token.trim().toUpperCase();
			if (trimmed.equals("SVG"))
				result.add(FileFormat.SVG_DETERMINISTIC);
			else if (trimmed.equals("LATEX"))
				result.add(FileFormat.LATEX_DETERMINISTIC);
			else if (trimmed.equals("UTXT"))
				result.add(FileFormat.UTXT);
			else if (trimmed.equals("ATXT"))
				result.add(FileFormat.ATXT);
			else if (trimmed.equals("PDF"))
				result.add(FileFormat.PDF_DETERMINISTIC);
			else if (trimmed.equals("EPS"))
				result.add(FileFormat.EPS_DETERMINISTIC);
			else
				result.add(FileFormat.valueOf(trimmed));
		}
		return result;
	}

	@Override
	public String toString() {
		return path.getFileName().toString();
	}

	/**
	 * The time a single file may take, in seconds: 60 by default, or the
	 * VEGA_TIMEOUT_SECONDS environment variable; 0 disables the limit (to debug
	 * a test in the IDE, for instance).
	 */
	public static final long TIMEOUT_SECONDS = timeoutSeconds();

	private static long timeoutSeconds() {
		final String value = System.getenv("VEGA_TIMEOUT_SECONDS");
		if (value == null || value.trim().isEmpty())
			return 30;
		return Long.parseLong(value.trim());
	}

	public void runSingleFile() throws IOException {
		final boolean allowFailure = "true".equals(this.getYamlString("allow-failure"));
		final long startTime = System.currentTimeMillis();

		try {
			doRunSingleFileWithTimeout();
			recordResult(VegaStatus.PASS, System.currentTimeMillis() - startTime, null, allowFailure);
		} catch (TestAbortedException e) {
			recordResult(VegaStatus.SKIPPED, System.currentTimeMillis() - startTime, e, allowFailure);
			throw e;
		} catch (Throwable e) {
			final Throwable root = rootCause;
			printRootCause(System.err, getDisplayPath(), e, root);
			if (allowFailure) {
				recordResult(VegaStatus.SKIPPED, System.currentTimeMillis() - startTime, e, allowFailure);
				throw newKnownFailure(getDisplayPath(), e, root);
			} else {
				recordResult(VegaStatus.FAIL, System.currentTimeMillis() - startTime, e, allowFailure);
				addRootCauseAsSuppressed(e, root);
				throw e;
			}
		}
	}

	/**
	 * The diagram catches its own internal errors (the image shows them), so the
	 * root cause never reaches JUnit by itself: print it on stderr. Without a
	 * root cause, the exception of the test itself is printed.
	 */
	static void printRootCause(PrintStream out, String displayPath, Throwable e, Throwable root) {
		out.println("[Vega] Root cause for " + displayPath + ":");
		(root != null ? root : e).printStackTrace(out);
	}

	/**
	 * The abort of a known failure (allow-failure: true). The real error (the root
	 * cause, if any) is its cause, so that the JUnit report shows it instead of a
	 * bare "Assumption failed".
	 */
	static TestAbortedException newKnownFailure(String displayPath, Throwable e, Throwable root) {
		final String message = "Known failure (allow-failure: true): " + displayPath + " - " + e.getMessage();
		return new TestAbortedException(message, root != null ? root : e);
	}

	/** Makes the JUnit report of a failure show the root cause, under "Suppressed". */
	static void addRootCauseAsSuppressed(Throwable e, Throwable root) {
		if (root != null && root != e)
			e.addSuppressed(root);
	}

	/**
	 * Runs the file in another thread, stopped after {@link #TIMEOUT_SECONDS}: a
	 * test that takes too long fails with a message that names its file,
	 * instead of blocking the whole run. A diagram stuck in a loop may go on
	 * running in the background (a daemon thread), the next tests run anyway.
	 */
	private void doRunSingleFileWithTimeout() throws IOException {
		if (TIMEOUT_SECONDS <= 0) {
			doRunSingleFile();
			return;
		}
		assertTimeoutPreemptively(Duration.ofSeconds(TIMEOUT_SECONDS), () -> doRunSingleFile(),
				() -> "Vega timeout: " + getDisplayPath() + " took more than " + TIMEOUT_SECONDS
						+ " s (VEGA_TIMEOUT_SECONDS to change the limit)");
	}

	private void recordResult(VegaStatus status, long durationMs, Throwable e, boolean allowFailure) {
		final Path relativePath = VegaTest.VEGA_RESOURCES.relativize(path);
		final String tag = getYamlString("tag");

		final JsonObject json = new VegaResult(relativePath, status, durationMs, diagramClass,
				rootCause == null ? e : rootCause, tag, allowFailure, description).toJsonObject();

		synchronized (VegaTest.results) {
			VegaTest.results.add(json);
		}
	}

	// The same file name as the C build, which reads a file (see Defines.VEGA_FILENAME)
	private SourceStringReader newSourceStringReader(String source) {
		final Defines defines = Defines.createEmpty();
		defines.overrideFilename(Defines.VEGA_FILENAME);
		return new SourceStringReader(defines, source, UTF_8, java.util.Collections.<String>emptyList(),
				getCurrentDir());
	}

	private SFile getCurrentDir() {
		final Path parent = path.toAbsolutePath().getParent();
		return new SFile(parent.toString());
	}

	/**
	 * Parses and renders the diagram while capturing everything written to
	 * {@link System#err} during the call, so that tests can assert on console
	 * output (e.g. {@code !log}) via {@code expected-stderr} in the YAML header.
	 *
	 * <p>
	 * The {@link SourceStringReader} is deliberately constructed <em>inside</em>
	 * this method, under the redirected {@code System.err} : its constructor
	 * eagerly parses the source (running the TIM preprocessor, so {@code !log}
	 * and friends already fire there), so building it before redirecting would
	 * let that first pass leak onto the real console, uncaptured.
	 *
	 * <p>
	 * When the YAML header sets {@code verbose: true}, {@link GlobalConfigKey#VERBOSE}
	 * is temporarily forced to {@code true} for the duration of this single
	 * render, then restored, so that {@code -verbose}-gated output
	 * (like {@code !dump_memory}) can also be pinned.
	 */
	private DiagramDescription renderCapturingStderr(String source, ByteArrayOutputStream baos, int imageIndex,
			FileFormatOption fileFormatOption, boolean verbose) throws IOException {
		final PrintStream originalErr = System.err;
		final Object previousVerbose = GlobalConfig.getInstance().value(GlobalConfigKey.VERBOSE);
		final ByteArrayOutputStream errCapture = new ByteArrayOutputStream();
		try {
			if (verbose)
				GlobalConfig.getInstance().put(GlobalConfigKey.VERBOSE, true);
			System.setErr(newPrintStream(errCapture));
			final SourceStringReader ssrForFormat = newSourceStringReader(source);
			return ssrForFormat.outputImage(baos, imageIndex, fileFormatOption);
		} finally {
			System.setErr(originalErr);
			if (verbose)
				GlobalConfig.getInstance().put(GlobalConfigKey.VERBOSE, previousVerbose);
			this.lastStderr = normalizeLineEndings(new String(errCapture.toByteArray(), UTF_8));
		}
	}

	private static PrintStream newPrintStream(ByteArrayOutputStream target) {
		try {
			return new PrintStream(target, true, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
	}

	private String normalizeLineEndings(String s) {
		return s.replace("\r\n", "\n").replace("\r", "\n");
	}

	/**
	 * Checks the {@code expected-stderr} (or {@code expected-stderr-N} for
	 * multi-image diagrams) YAML block against the stderr output captured by the
	 * last {@link #renderCapturingStderr} call. Mirrors the {@code contains} /
	 * {@code not-contains} shape used by {@code expected-debug}.
	 */
	private void checkStderrExpectations(int nbImages, int imageIndex) {
		final String yamlKey = nbImages == 1 ? "expected-stderr" : "expected-stderr-" + (imageIndex + 1);
		final String label = getDisplayPath() + " [image " + (imageIndex + 1) + "]";

		for (final String needle : getYamlSubList(yamlKey, "contains"))
			assertTrue(lastStderr.contains(needle), "stderr should contain '" + needle + "' for " + label);

		for (final String needle : getYamlSubList(yamlKey, "not-contains"))
			assertFalse(lastStderr.contains(needle), "stderr should not contain '" + needle + "' for " + label);
	}

	/**
	 * {@code clock: "2026-12-02 10:15"} in the YAML header shows the message of
	 * messages.yaml for that moment in an error diagram, which Vega mode never shows
	 * otherwise. Set here, in the thread that renders (see
	 * {@link #doRunSingleFileWithTimeout}).
	 */
	private void doRunSingleFile() throws IOException {
		final String clock = getYamlString("clock");
		if (clock != null)
			MessageSelector.setVegaClock(clock);
		try {
			doRunSingleFileWithClock();
		} finally {
			MessageSelector.clearVegaClock();
		}
	}

	private void doRunSingleFileWithClock() throws IOException {
		assertFalse(getPumlSource().isEmpty(), "PlantUML source in " + getDisplayPath());

		final String source = getPumlSourceAsString();
		final SourceStringReader ssr = newSourceStringReader(source);
		final Diagram diagram = ssr.getBlocks().get(0).getDiagram();
		this.diagramClass = diagram.getClass();
		this.rootCause = diagram.getRootCause();

		// Render in each requested output format (if any)
		final List<FileFormat> fileFormats = getFileFormats();
		assert !fileFormats.isEmpty();

		final int nbImages = ssr.getBlocks().get(0).getDiagram().getNbImages();
		final List<Path> generatedFiles = new ArrayList<>();
		final boolean verbose = "true".equals(this.getYamlString("verbose"));

		for (final FileFormat fileFormat : fileFormats) {
			for (int imageIndex = 0; imageIndex < nbImages; imageIndex++) {
				final ByteArrayOutputStream baos = new ByteArrayOutputStream();
				FileFormatOption fileFormatOption = new FileFormatOption(fileFormat);
				final String decimal = getYamlString("decimal");
				if (decimal != null)
					fileFormatOption = fileFormatOption.withDecimal(Integer.parseInt(decimal.trim()));
				// dark: true renders as "--dark-mode" does (ColorMapper.DARK_MODE)
				if ("true".equals(getYamlString("dark")))
					fileFormatOption = fileFormatOption.withColorMapper(ColorMapper.DARK_MODE);
				final DiagramDescription description = renderCapturingStderr(source, baos, imageIndex,
						fileFormatOption, verbose);
				checkStderrExpectations(nbImages, imageIndex);

				this.description = description.getDescription();

				if (description.getImageData() != null && description.getImageData().getRootCause() != null)
					this.rootCause = description.getImageData().getRootCause();

				assertNotNull(description,
						"No diagram generated for " + getDisplayPath() + " [" + fileFormat + " image " + (imageIndex + 1) + "]");
				assertFalse(baos.size() == 0,
						"Empty output for " + getDisplayPath() + " [" + fileFormat + " image " + (imageIndex + 1) + "]");

				if (getActualStringException() != null)
					assertNotNull(getExpectedException(),
							"No expected-exception declared in " + getDisplayPath() + " " + getActualStringException());

				if (getExpectedException() != null || getActualStringException() != null)
					assertEquals(getExpectedException(), getActualStringException(),
							"Exception mismatch for " + getDisplayPath() + " [" + fileFormat + " image " + (imageIndex + 1) + "]");

				if (fileFormat != FileFormat.PREPROC) {
					final ImageData imageData = description.getImageData();
					assertNotNull(imageData);
					final int status = imageData.getStatus();

					assertEquals(getExpectedStatus(), status, "Bad status for " + getDisplayPath());

					if (status != 0 && imageData.getRootCause() != null) {
						assertNotNull(getExpectedException(), "Rendering failed with status " + status
								+ " but no expected-exception declared in " + getDisplayPath());
//					} else if (expectedException != null) {
//						throw new AssertionError(
//								"Expected exception " + expectedException + " but rendering succeeded for " + path);
					}

//					if (status != 0 || getActualStringException() != null) {
//						assertEquals(expectedException, getActualStringException(), "Exception mismatch for " + path
//								+ " [" + fileFormat + " image " + (imageIndex + 1) + "]");
//					} else if (expectedException != null) {
//						throw new AssertionError(
//								"Expected exception " + expectedException + " but rendering succeeded for " + path);
//					}
				}

				if (hasYamlHeader == false || (getExpectedException() == null && getExpectedErrorLine() == null
						&& getExpectedErrorMessage() == null)) {
					final String suffix = nbImages == 1 ? "" : "-" + (imageIndex + 1);
					final Path newFile = CHECKERS.get(fileFormat).checkOutput(this, baos, suffix, nbImages, imageIndex);
					if (newFile != null)
						generatedFiles.add(newFile);

				}
			}
		}

		// Check expectations on the parsed diagram
		checkErrorExpectations(ssr);
		checkDescriptionExpectation(ssr);
		checkImageCountExpectation(ssr);

		if (getExpectedException() != null && generatedFiles.isEmpty() == false)
			assumeTrue(false, "Expected files created: " + generatedFiles + " - please review and re-run");

	}

	// ----------------------------------------------------------
	// Description checking
	// ----------------------------------------------------------

	private void checkDescriptionExpectation(SourceStringReader ssr) {
		final String expectedDescription = getYamlString("expected-description");
		if (expectedDescription == null)
			return;

		final List<BlockUml> blocks = ssr.getBlocks();
		assertFalse(blocks.isEmpty(), "No blocks found in " + getDisplayPath());

		final Diagram diagram = blocks.get(0).getDiagram();
		assertEquals(expectedDescription, diagram.getDescription().getDescription(), "Bad description for " + getDisplayPath());
	}

	// ----------------------------------------------------------
	// Image count checking
	// ----------------------------------------------------------

	private void checkImageCountExpectation(SourceStringReader ssr) {
		String expectedImageCount = getYamlString("expected-image-count");
		if (expectedImageCount == null)
			expectedImageCount = "1";

		final List<BlockUml> blocks = ssr.getBlocks();
		assertFalse(blocks.isEmpty(), "No blocks found in " + getDisplayPath());

		final Diagram diagram = blocks.get(0).getDiagram();
		assertEquals(Integer.parseInt(expectedImageCount), diagram.getNbImages(), "Image count mismatch for " + getDisplayPath());
	}

	private String getExpectedException() {
		return getYamlString("expected-exception");
	}

	private String getExpectedErrorMessage() {
		return getYamlString("expected-error-message");
	}

	private String getExpectedErrorLine() {
		return getYamlString("expected-error-line");
	}

	private int getExpectedStatus() {
		final String value = getYamlString("expected-status");
		if (value == null)
			return 0;
		return Integer.parseInt(value);
	}

	private void checkErrorExpectations(SourceStringReader ssr) {

		if (getExpectedException() != null)
			assertEquals(getExpectedException(), getActualStringException(), "Error in expected exception for " + getDisplayPath());

		if (getExpectedErrorLine() == null && getExpectedErrorMessage() == null)
			return;

//		if (expectedException != null) {
//			// final String exception = imageData.getRootCause().getClass().getSimpleName();
//			assertEquals(expectedException, getActualStringException(), "Exception mismatch for " + path);
//		}

		final List<BlockUml> blocks = ssr.getBlocks();
		assertFalse(blocks.isEmpty(), "No blocks found in " + getDisplayPath());

		final Diagram diagram = blocks.get(0).getDiagram();
		if (diagram instanceof PSystemError == false)
			throw new AssertionError(
					"Expected a PSystemError but got " + diagram.getClass().getSimpleName() + " for " + getDisplayPath());

		final PSystemError error = (PSystemError) diagram;
		final ErrorUml firstError = error.getFirstError();
		assertNotNull(firstError, "No error found in PSystemError for " + getDisplayPath());

		if (getExpectedErrorLine() != null)
			assertEquals(Integer.parseInt(getExpectedErrorLine()), firstError.getPosition(),
					"Error line mismatch for " + getDisplayPath());

		if (getExpectedErrorMessage() != null)
			assertEquals(getExpectedErrorMessage(), firstError.getError(), "Error message mismatch for " + getDisplayPath());

	}

	private String getActualStringException() {
		if (this.rootCause == null)
			return null;

		if (this.rootCause.getMessage() == null)
			return this.rootCause.getClass().getSimpleName();

		return this.rootCause.getClass().getSimpleName() + " - " + this.rootCause.getMessage();
	}

	public static final boolean FORCE_WRITE = "true".equals(System.getenv("VEGA_FORCE_WRITE"));

	public boolean forceWrite() {
		return FORCE_WRITE || hasYamlHeader == false;
	}

}
