// ============================================
// Vega tests on the other engines: the C build, the browser engine (JS and Wasm GC)
// ============================================
//
// The Vega tests (src/test/resources/vega) are the regression harness of the JVM
// (gradle vegaJvm). The tasks below run the same tests, with the same reference files,
// on the engines built by TeaVM:
//
//   gradle vegaCheckPrerequisites   what is installed, and which tasks can run
//   gradle vegaJs                   builds plantuml.js, runs the tests in headless Chromium
//   gradle vegaWasm                 builds plantuml-wasm.js, same
//   gradle vegaC                    generates the C sources, builds the executable with CMake, runs it
//   gradle vegaEngines              the three (add --continue to run all of them even if one fails)
//   gradle vegaAll                  the three and the JVM also
//
// They need more than a JDK: Python 3.9+ (the runners, tools/vega-engines), Node.js 18+ and
// Playwright with its Chromium (JS and Wasm), CMake and a C compiler (C). A task whose
// prerequisites are missing says so and is SKIPPED, together with the TeaVM build it needs:
// nothing fails, and none of these tasks is part of `gradle build` or `gradle test`.
//
// Every test with a YAML header runs on every engine, unless it lists the engine in its
// header: `skip-engines: c, js, wasm`. A failure (without `allow-failure: true`) makes the
// task fail. Options:
//
//   -Pvega.filter=archimate,mindmap   only the tests whose path contains one of these
//   -Pvega.ignoreFailures             report, but do not fail the task
//   -Pvega.args="--diff -v"           more options for the runner (see tools/vega-engines/README.md)
//
// Reports: build/vega-engines/<engine>/summary.txt, report.json, output/ (and diff/ with --diff).

import java.util.concurrent.TimeUnit

val vegaToolsDir = rootDir.resolve("tools/vega-engines")
val vegaIsWindows = System.getProperty("os.name").lowercase().contains("windows")
val vegaCSourcesDir = layout.buildDirectory.dir("generated/teavm/c").get().asFile
// The same build folder as compilec.bat: a build made by one is reused by the other
val vegaCBuildDir = layout.buildDirectory.dir("c-build").get().asFile

/** One prerequisite: what was found (null when missing), and how to get it. */
class VegaProbe(val label: String, val command: List<String>?, val found: String?, val hint: String) {
	val ok: Boolean
		get() = found != null
}

/** Runs a command; its exit code and its output, or null when it cannot be started. */
fun vegaRun(command: List<String>, timeoutSeconds: Long = 120): Pair<Int, String>? {
	return try {
		val process = ProcessBuilder(command).directory(rootDir).redirectErrorStream(true).start()
		process.outputStream.close()
		val output = process.inputStream.bufferedReader().readText()
		if (process.waitFor(timeoutSeconds, TimeUnit.SECONDS) == false) {
			process.destroyForcibly()
			null
		} else {
			Pair(process.exitValue(), output.trim())
		}
	} catch (e: Exception) {
		null
	}
}

fun vegaFirstLine(text: String): String = text.lineSequence().firstOrNull { it.isNotBlank() }?.trim() ?: ""

fun vegaProbePython(): VegaProbe {
	val hint = "install Python 3.9 or later (https://www.python.org/downloads/) and put it on the PATH"
	val check = "import sys; print('%d.%d.%d' % sys.version_info[:3]); sys.exit(0 if sys.version_info >= (3, 9) else 1)"
	val candidates = if (vegaIsWindows)
		listOf(listOf("python"), listOf("py", "-3"), listOf("python3"))
	else
		listOf(listOf("python3"), listOf("python"))
	var tooOld: String? = null
	for (candidate in candidates) {
		val result = vegaRun(candidate + listOf("-c", check), 30) ?: continue
		val version = vegaFirstLine(result.second)
		if (result.first == 0)
			return VegaProbe("Python 3.9+", candidate, "${candidate.joinToString(" ")} $version", hint)
		if (Regex("""\d+\.\d+\.\d+""").matches(version))
			tooOld = "${candidate.joinToString(" ")} $version is too old"
	}
	return VegaProbe("Python 3.9+", null, null, (tooOld?.let { "$it: " } ?: "") + hint)
}

fun vegaProbeNode(): VegaProbe {
	val hint = "install Node.js 18 or later (https://nodejs.org/) and put it on the PATH"
	val result = vegaRun(listOf("node", "--version"), 30)
		?: return VegaProbe("Node.js 18+", null, null, hint)
	val version = vegaFirstLine(result.second)
	val major = Regex("""^v(\d+)""").find(version)?.groupValues?.get(1)?.toIntOrNull() ?: 0
	if (result.first != 0 || major < 18)
		return VegaProbe("Node.js 18+", null, null, "node $version is too old: $hint")
	return VegaProbe("Node.js 18+", listOf("node"), "node $version", hint)
}

fun vegaProbePlaywright(node: VegaProbe): VegaProbe {
	val install = "cd tools/browser-test && npm ci && npx playwright install chromium"
	if (node.ok == false)
		return VegaProbe("Playwright + Chromium", null, null, "needs Node.js first, then: $install")
	val result = vegaRun(listOf("node", vegaToolsDir.resolve("check-playwright.js").path), 120)
		?: return VegaProbe("Playwright + Chromium", null, null, install)
	return when (result.first) {
		0 -> VegaProbe("Playwright + Chromium", null, vegaFirstLine(result.second), install)
		4 -> VegaProbe("Playwright + Chromium", null, null,
			"${vegaFirstLine(result.second)}\n      -> cd tools/browser-test && npx playwright install --with-deps chromium")
		else -> VegaProbe("Playwright + Chromium", null, null, install)
	}
}

/** cmake: on the PATH, else (Windows) where compilec.bat looks for it. */
fun vegaProbeCMake(): VegaProbe {
	val hint = "install CMake (https://cmake.org/download/)" +
		(if (vegaIsWindows) " or the Visual Studio component \"C++ CMake tools for Windows\"" else "") +
		", or set CMAKE_EXE to its full path"
	val candidates = mutableListOf<String>()
	System.getenv("CMAKE_EXE")?.let { candidates.add(it) }
	candidates.add("cmake")
	if (vegaIsWindows) {
		listOfNotNull(System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"))
			.forEach { candidates.add("$it\\CMake\\bin\\cmake.exe") }
		System.getenv("LocalAppData")?.let { candidates.add("$it\\Programs\\CMake\\bin\\cmake.exe") }
		val vswhere = vegaVswhere()
		if (vswhere != null) {
			val found = vegaRun(listOf(vswhere, "-latest", "-products", "*", "-find",
				"Common7\\IDE\\CommonExtensions\\Microsoft\\CMake\\CMake\\bin\\cmake.exe"), 30)
			found?.second?.lineSequence()?.map { it.trim() }?.firstOrNull { it.isNotEmpty() }?.let { candidates.add(it) }
		}
	}
	for (candidate in candidates) {
		val result = vegaRun(listOf(candidate, "--version"), 30) ?: continue
		if (result.first == 0)
			return VegaProbe("CMake", listOf(candidate), vegaFirstLine(result.second), hint)
	}
	return VegaProbe("CMake", null, null, hint)
}

fun vegaVswhere(): String? {
	val programFiles = System.getenv("ProgramFiles(x86)") ?: return null
	val vswhere = File("$programFiles\\Microsoft Visual Studio\\Installer\\vswhere.exe")
	return if (vswhere.isFile) vswhere.path else null
}

/** The C compiler CMake will pick: MSVC on Windows (TeaVM's runtime needs it), cc/gcc/clang elsewhere. */
fun vegaProbeCompiler(): VegaProbe {
	if (vegaIsWindows) {
		val hint = "install Visual Studio (or its Build Tools) with the workload \"Desktop development with C++\""
		val vswhere = vegaVswhere()
		if (vswhere != null) {
			val result = vegaRun(listOf(vswhere, "-latest", "-products", "*", "-property", "installationPath"), 30)
			val path = result?.second?.lineSequence()?.map { it.trim() }?.firstOrNull { it.isNotEmpty() }
			if (path != null && File(path, "VC\\Tools\\MSVC").isDirectory)
				return VegaProbe("C compiler", null, "MSVC ($path)", hint)
		}
		return VegaProbe("C compiler", null, null, hint)
	}
	val hint = "install a C compiler: gcc or clang (Debian/Ubuntu: sudo apt install build-essential; " +
		"macOS: xcode-select --install)"
	val candidates = listOfNotNull(System.getenv("CC"), "cc", "gcc", "clang")
	for (candidate in candidates) {
		val result = vegaRun(listOf(candidate, "--version"), 30) ?: continue
		if (result.first == 0)
			return VegaProbe("C compiler", listOf(candidate), "$candidate: ${vegaFirstLine(result.second)}", hint)
	}
	return VegaProbe("C compiler", null, null, hint)
}

/** Probed once per build, and only when a Vega task is about to run. */
val vegaProbes: Map<String, VegaProbe> by lazy {
	val node = vegaProbeNode()
	linkedMapOf(
		"python" to vegaProbePython(),
		"node" to node,
		"playwright" to vegaProbePlaywright(node),
		"cmake" to vegaProbeCMake(),
		"compiler" to vegaProbeCompiler(),
	)
}

val vegaNeeds = mapOf(
	"js" to listOf("python", "node", "playwright"),
	"wasm" to listOf("python", "node", "playwright"),
	"c" to listOf("python", "cmake", "compiler"),
)

fun vegaMissing(engine: String): List<VegaProbe> = vegaNeeds.getValue(engine).map { vegaProbes.getValue(it) }.filter { it.ok == false }

val vegaWarned = mutableSetOf<String>()

/**
 * -Pvega.requirePrerequisites (used by the CI): a missing prerequisite fails the build
 * instead of skipping the task, so that a broken setup cannot give a green run with no test.
 */
val vegaRequirePrerequisites: Boolean =
	findProperty("vega.requirePrerequisites")?.toString().let { it != null && it != "false" }

/**
 * Whether the tests of an engine can run. When they cannot, says why (once) and what to
 * install: the task is then skipped, and so is the TeaVM build it depends on. With
 * -Pvega.requirePrerequisites, the build fails instead.
 */
fun vegaCanRun(engine: String): Boolean {
	val missing = vegaMissing(engine)
	if (missing.isNotEmpty() && vegaRequirePrerequisites) {
		val lines = mutableListOf("Vega ($engine): missing prerequisites (-Pvega.requirePrerequisites):")
		missing.forEach { lines.add("  - ${it.label}: ${it.hint}") }
		throw GradleException(lines.joinToString("\n"))
	}
	if (missing.isNotEmpty() && vegaWarned.add(engine)) {
		val lines = mutableListOf("Vega ($engine): SKIPPED, missing prerequisites:")
		missing.forEach { lines.add("  - ${it.label}: ${it.hint}") }
		lines.add("  (gradle vegaCheckPrerequisites shows what is installed)")
		logger.warn(lines.joinToString("\n"))
	}
	return missing.isEmpty()
}

fun vegaPython(): List<String> = vegaProbes.getValue("python").command ?: listOf("python3")

/** The options given with -Pvega.filter, -Pvega.ignoreFailures and -Pvega.args. */
fun vegaRunnerOptions(): List<String> {
	val options = mutableListOf<String>()
	val ignoreFailures = findProperty("vega.ignoreFailures")?.toString()
	if (ignoreFailures != null && ignoreFailures != "false")
		options.add("--report-only")
	findProperty("vega.args")?.toString()?.split(Regex("""\s+"""))?.filter { it.isNotEmpty() }?.let { options.addAll(it) }
	findProperty("vega.filter")?.toString()?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.let { options.addAll(it) }
	return options
}

tasks.register("vegaCheckPrerequisites") {
	description = "Shows the tools the Vega tests of the C, JS and Wasm engines need, and which of these tasks can run"
	group = "vega"
	doLast {
		val width = vegaProbes.values.maxOf { it.label.length }
		println("")
		println("Prerequisites of the Vega tests on the other engines:")
		for (probe in vegaProbes.values) {
			val label = probe.label.padEnd(width)
			if (probe.ok)
				println("  [ok]      $label  ${probe.found}")
			else
				println("  [MISSING] $label  -> ${probe.hint}")
		}
		println("")
		for ((engine, task) in listOf("js" to "vegaJs", "wasm" to "vegaWasm", "c" to "vegaC")) {
			val missing = vegaMissing(engine)
			if (missing.isEmpty())
				println("  ${task.padEnd(8)}  can run")
			else
				println("  ${task.padEnd(8)}  will be SKIPPED (missing: ${missing.joinToString(", ") { it.label }})")
		}
		println("")
	}
}

/** vegaJs and vegaWasm: the same runner, on plantuml.js or plantuml-wasm.js. */
fun registerVegaBrowser(taskName: String, engine: String, buildTask: String) = tasks.register<Exec>(taskName) {
	description = "Runs the Vega tests on the browser engine ($engine), in headless Chromium"
	group = "vega"
	dependsOn(provider { if (vegaCanRun(engine)) listOf(buildTask) else emptyList() })
	onlyIf("the prerequisites of the $engine engine are installed") { vegaCanRun(engine) }
	workingDir = rootDir
	isIgnoreExitValue = true
	doFirst {
		commandLine(vegaPython() + listOf(vegaToolsDir.resolve("run_vega_js.py").path, "--engine", engine) + vegaRunnerOptions())
	}
	doLast {
		if (executionResult.get().exitValue != 0)
			throw GradleException("Vega ($engine): some tests fail, see build/vega-engines/$engine/summary.txt")
	}
}

registerVegaBrowser("vegaJs", "js", "teavm")
registerVegaBrowser("vegaWasm", "wasm", "teavmWasm")

val vegaConfigureC = tasks.register<Exec>("vegaConfigureC") {
	description = "Configures the CMake build of the C engine (build/c-build)"
	group = "vega"
	dependsOn(provider { if (vegaCanRun("c")) listOf("generateC", "copyNativeSources") else emptyList() })
	onlyIf("the prerequisites of the C engine are installed") { vegaCanRun("c") }
	workingDir = rootDir
	doFirst {
		val cmake = vegaProbes.getValue("cmake").command!!
		val options = if (vegaIsWindows) emptyList() else listOf("-DCMAKE_BUILD_TYPE=Release")
		commandLine(cmake + listOf("-S", vegaCSourcesDir.path, "-B", vegaCBuildDir.path) + options)
	}
}

val vegaBuildC = tasks.register<Exec>("vegaBuildC") {
	description = "Builds the executable of the C engine with CMake (build/generated/teavm/c/bin)"
	group = "vega"
	dependsOn(vegaConfigureC)
	onlyIf("the prerequisites of the C engine are installed") { vegaCanRun("c") }
	workingDir = rootDir
	doFirst {
		val cmake = vegaProbes.getValue("cmake").command!!
		// An explicit number of jobs: a bare --parallel gives make an unlimited -j
		val jobs = Runtime.getRuntime().availableProcessors().toString()
		commandLine(cmake + listOf("--build", vegaCBuildDir.path, "--config", "Release", "--parallel", jobs))
	}
}

tasks.register<Exec>("vegaC") {
	description = "Runs the Vega tests on the executable of the C engine"
	group = "vega"
	dependsOn(vegaBuildC)
	onlyIf("the prerequisites of the C engine are installed") { vegaCanRun("c") }
	workingDir = rootDir
	isIgnoreExitValue = true
	doFirst {
		// bin/plantuml with make or Ninja, bin/Release/plantuml.exe with Visual Studio
		val bin = File(vegaCSourcesDir, "bin")
		val exe = listOf(File(bin, "plantuml"), File(bin, "plantuml.exe"), File(bin, "Release/plantuml.exe"))
			.firstOrNull { it.isFile }
			?: throw GradleException("The C build wrote no executable in $bin")
		commandLine(vegaPython() + listOf(vegaToolsDir.resolve("run_vega_c.py").path, "--exe", exe.path) + vegaRunnerOptions())
	}
	doLast {
		if (executionResult.get().exitValue != 0)
			throw GradleException("Vega (c): some tests fail, see build/vega-engines/c/summary.txt")
	}
}

tasks.register("vegaEngines") {
	description = "Runs the Vega tests on the C, JS and Wasm engines (those whose prerequisites are installed)"
	group = "vega"
	dependsOn("vegaJs", "vegaWasm", "vegaC")
}
