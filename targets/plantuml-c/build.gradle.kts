// plantuml-c
//
// PlantUML compiled to C by TeaVM, then to a native executable by CMake.
// See README.md in this folder.
//
// The Java code is the one of the root project (src/main/java, implementation(project(":"))):
// only the C-specific parts live here:
//   CMakeLists.txt, native/       the hand-written C the generated code links with
//   src/teavm/                    the source set of the TeaVM plugin, read by the TeaVM
//                                 compiler only: a compiler plugin (EmfTeaVMPlugin, for ELK/EMF)
//                                 and class library replacements (TLock, TReentrantReadWriteLock)
//
// Tasks (group "c"):
//   gradle :plantuml-c:cGenerate     Java -> C sources, with CMakeLists.txt and native/ (build/generated/teavm/c)
//   gradle :plantuml-c:cConfigure    configures CMake (build/c-build)
//   gradle :plantuml-c:cBuild        builds the executable (build/generated/teavm/c/bin)
//
// Options:
//   -PteavmCMainClass=PngDemoC      another entry point (a simple name is looked up in the teavm.c packages)
//   -PcPlatform=ARM64               Windows only: the platform given to CMake (-A), default: the one of the machine
//   CMAKE_EXE=<path>                the cmake to use, when it is not on the PATH
//
// Release builds: run `gradle patchCompilationInfo` first, in its own invocation (see
// .github/workflows/teavm-c.yml), so that the executable reports a real version.
//
// Requires Java 11+ to configure (enforced in settings.gradle.kts), and Java 17+ to run TeaVM.

plugins {
	java
	alias(libs.plugins.teavm)
}

group = "net.sourceforge.plantuml"
description = "PlantUML compiled to C by TeaVM (native executable)"

repositories {
	mavenLocal()
	mavenCentral()
}

dependencies {
	// The C executable is compiled from the exact same code as the main jar.
	implementation(project(":"))
	teavm(teavm.libs.jsoApis)
	// The TeaVM compiler plugin of src/teavm/java (net.sourceforge.plantuml.teavm.emf)
	// is written against the TeaVM compiler API.
	"teavmCompileOnly"("org.teavm:teavm-core:${libs.versions.teavm.get()}")
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
}

// teavm-classlib 0.15+ is published for JVM 17+ only, and the TeaVM plugin adds it to
// compileClasspath. Same rule as in the root build.gradle.kts.
configurations.compileClasspath {
	exclude(group = "org.teavm", module = "teavm-classlib")
}

val rootSources = rootProject.layout.projectDirectory

teavm {
	// Compile in a JVM of its own, not in the Gradle daemon: see teavmProcessMemory in the
	// root build.gradle.kts.
	all {
		outOfProcess.set(true)
		processMemory.set(rootProject.extra["teavmProcessMemory"] as Int)
	}
	c {
		// The entry point is the one of the JVM (net.sourceforge.plantuml.Run), so that the
		// C executable has the same help and the same flags (what the C build cannot do is
		// guarded by TeaVM.isC(), see README.md).
		// -PteavmCMainClass=PngDemoC generates another entry point (see README.md).
		// A simple name is looked up in the teavm.c packages: PowerShell splits an
		// unquoted argument at its first dot, so a full name needs quotes there.
		mainClass.set(providers.gradleProperty("teavmCMainClass").map { name ->
			if (name.contains('.'))
				name
			else
				listOf("net.sourceforge.plantuml.teavm.c.", "net.sourceforge.plantuml.teavm.c.demo.")
					.map { it + name }
					.firstOrNull { rootSources.file("src/main/java/" + it.replace('.', '/') + ".java").asFile.exists() }
					?: throw GradleException("teavmCMainClass: no class $name in the teavm.c packages")
		}.orElse("net.sourceforge.plantuml.Run"))
		// Easier to read while experimenting
		obfuscated.set(false)
		shortFileNames.set(false)
		// TeaVM C defaults to AGGRESSIVE (heavy inlining), which makes the coroutine
		// transformation of async methods fail with an ArrayIndexOutOfBoundsException
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
		// Heap size in MB (TeaVM default: 1 to 16). The heap starts at its maximum size, so that
		// it is never resized: with a smaller start (1 MB), plantuml.exe crashed with an access
		// violation (0xC0000005) on Windows ARM64, for instance on a diagram made of a single class.
		minHeapSize.set(64)
		maxHeapSize.set(64)
		// outputDir defaults to build/generated/teavm/c
	}
}

// One TeaVM compilation at a time (org.gradle.parallel would run the ones of the other
// targets at the same time): see TeaVMCompilerSlot in the root build.gradle.kts
val teavmCompiler = gradle.sharedServices.registrations.getByName("teavmCompiler").service
tasks.matching { it.name in setOf("generateJavaScript", "generateWasmGC", "generateC") }.configureEach {
	usesService(teavmCompiler)
}

// The tasks the TeaVM plugin creates for the other backends: this project has no
// JavaScript or WebAssembly entry point.
val otherBackendTasks = setOf(
	"generateJavaScript", "javaScriptDevServer", "stopDevServer",
	"generateWasmGC", "buildWasmGC", "copyWasmGCRuntime", "disasmWasmGC",
	"emscriptenStubWasmGC", "emscriptenWasmGC", "wasmGCDevServer"
)
tasks.matching { it.name in otherBackendTasks }.configureEach {
	enabled = false
	group = null
}

val cSourcesDir = layout.buildDirectory.dir("generated/teavm/c")
val cBuildDir = layout.buildDirectory.dir("c-build")

tasks.named("generateC") {
	group = "c"
	description = "Generates the C sources with TeaVM (prefer cGenerate, which adds CMakeLists.txt and native/)"
	// TeaVM 0.15+ must RUN on Java 17+
	doFirst {
		check(JavaVersion.current() >= JavaVersion.VERSION_17) {
			"TeaVM requires running Gradle on JDK 17+ (current: ${JavaVersion.current()})."
		}
	}
}

// TeaVM only writes the C sources: add a CMakeLists.txt next to them so the
// native build is just "cmake + build" (Windows: MSVC or clang-cl, see README),
// and the hand-written C they link with (plutovg, PNG facade, fonts) in native/
tasks.register<Copy>("cGenerate") {
	description = "Generates the C sources with TeaVM, with CMakeLists.txt and native/ (build/generated/teavm/c)"
	group = "c"
	dependsOn("generateC")
	from("CMakeLists.txt")
	from("native") {
		into("native")
	}
	// Files that Java reads at run time (EmbeddedFiles), embedded by CMake
	from(rootSources.dir("src/main/resources/themes")) {
		include("*.puml")
		into("native/resources/themes")
	}
	// The CSS and JavaScript of the interactive SVG (!pragma svginteractive)
	from(rootSources.dir("src/main/resources/svg")) {
		include("*.min.css", "*.min.js")
		into("native/resources/svg")
	}
	// The SVG sprites of the stereotypes (archimate)
	from(rootSources.dir("src/main/resources/sprites")) {
		include("**/*.svg")
		into("native/resources/sprites")
	}
	// The OpenIconic icons (<&name>), and their list (listopeniconic)
	from(rootSources.dir("src/main/resources/openiconic")) {
		include("*.svg", "all.txt")
		into("native/resources/openiconic")
	}
	// The emoji (<:name:>): the list and one SVG file per emoji
	from(rootSources.dir("src/main/resources/net/sourceforge/plantuml/emoji/data")) {
		include("emoji.txt", "*.svg")
		into("native/resources/emoji")
	}
	// The standard library: its list, and for each library its description, its
	// puml, json, sprite and svg files; image.spm (raster images)
	from(rootSources.dir("src/main/resources/stdlib")) {
		include("home.spm", "*/info.spm", "*/puml.spm", "*/json.spm", "*/sprite.spm", "*/svg.spm",
				"*/image.spm")
		into("native/resources/stdlib")
	}
	// The resources JLaTeXMath reads (the XML files of the font metrics, the symbols and the
	// macros, and the glyph outlines): there is no class loader in the C build, see JlatexmathResources
	from(rootSources.dir("src/main/resources/org/scilab/forge/jlatexmath")) {
		include("**/*.xml", "**/glyphs.bin")
		into("native/resources/jlatexmath")
	}
	// The resources OpenPDF reads (AFM font metrics, glyph list, messages): there is no
	// class loader in the C build, see OpenPdfResources
	from(rootSources.dir("src/main/resources")) {
		include("org/openpdf/text/pdf/fonts/*.afm", "org/openpdf/text/pdf/fonts/glyphlist.txt",
				"org/openpdf/text/error_messages/en.lng")
		includeEmptyDirs = false
		into("native/resources/openpdf")
	}
	into(cSourcesDir)
	// TeaVM 0.17.1 C bug: core.h defines teavm_initNewInstance without "static inline"
	// once Class.newInstance() is reachable (it is with ELK), so every .c file that
	// includes core.h defines it again and the link fails ("multiple definition").
	doLast {
		val coreH = cSourcesDir.get().file("core.h").asFile
		if (coreH.isFile) {
			val text = coreH.readText()
			val fixed = text.replace("    int32_t teavm_initNewInstance(", "    static inline int32_t teavm_initNewInstance(")
			if (fixed != text)
				coreH.writeText(fixed)
		}
	}
}

val isWindows = System.getProperty("os.name").lowercase().contains("windows")

/** Runs a command and returns its first output line, or null when it cannot be started or fails. */
fun firstLineOf(command: List<String>): String? {
	return try {
		val process = ProcessBuilder(command).redirectErrorStream(true).start()
		process.outputStream.close()
		val output = process.inputStream.bufferedReader().readText()
		if (process.waitFor() != 0)
			null
		else
			output.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }
	} catch (e: Exception) {
		null
	}
}

/** cmake: CMAKE_EXE, the PATH, else (Windows) the standard folders and the CMake of Visual Studio. */
fun findCMake(): String {
	val candidates = mutableListOf<String>()
	System.getenv("CMAKE_EXE")?.let { candidates.add(it) }
	candidates.add("cmake")
	if (isWindows) {
		listOfNotNull(System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"))
			.forEach { candidates.add("$it\\CMake\\bin\\cmake.exe") }
		System.getenv("LocalAppData")?.let { candidates.add("$it\\Programs\\CMake\\bin\\cmake.exe") }
		val vswhere = System.getenv("ProgramFiles(x86)")
			?.let { File("$it\\Microsoft Visual Studio\\Installer\\vswhere.exe") }
			?.takeIf { it.isFile }
		if (vswhere != null)
			firstLineOf(listOf(vswhere.path, "-latest", "-products", "*", "-find",
				"Common7\\IDE\\CommonExtensions\\Microsoft\\CMake\\CMake\\bin\\cmake.exe"))?.let { candidates.add(it) }
	}
	return candidates.firstOrNull { firstLineOf(listOf(it, "--version")) != null }
		?: throw GradleException("CMake not found: install it (https://cmake.org/download/)" +
			(if (isWindows) " or the Visual Studio component \"C++ CMake tools for Windows\"" else "") +
			", or set CMAKE_EXE to its full path")
}

val cConfigure = tasks.register<Exec>("cConfigure") {
	description = "Configures the CMake build of the C sources (build/c-build)"
	group = "c"
	dependsOn("cGenerate")
	doFirst {
		val options = if (isWindows)
			providers.gradleProperty("cPlatform").map { listOf("-A", it) }.getOrElse(emptyList())
		else
			listOf("-DCMAKE_BUILD_TYPE=Release")
		commandLine(listOf(findCMake(), "-S", cSourcesDir.get().asFile.path, "-B", cBuildDir.get().asFile.path) + options)
	}
}

tasks.register<Exec>("cBuild") {
	description = "Builds the executable of the C engine with CMake (build/generated/teavm/c/bin)"
	group = "c"
	dependsOn(cConfigure)
	doFirst {
		// An explicit number of jobs: a bare --parallel gives make an unlimited -j
		val jobs = Runtime.getRuntime().availableProcessors().toString()
		commandLine(findCMake(), "--build", cBuildDir.get().asFile.path, "--config", "Release", "--parallel", jobs)
	}
}
