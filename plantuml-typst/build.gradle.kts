// plantuml-typst
//
// Experimental: the TeaVM C build of a future Typst plugin.
// See README.md (next to this file) for the context and the measures.
//
// A Typst plugin is a WebAssembly module run by wasmi, which has no exception
// handling: the setjmp/longjmp that TeaVM C generates for every exception handler
// cannot run there. This subproject compiles the entry point TypstPluginC (PlantUML
// source on the standard input, SVG on the standard output) from the unchanged
// sources of the root project, with the TeaVM property plantuml.typst=true. The TeaVM
// compiler plugin TypstMarkerSupport (src/teavm/java) then turns every call to
// TeaVM.isTypst() into "true" and prunes what the plugin does not need, so that
// TeaVM drops it (and its exception handlers):
//   - ELK (Smetana computes every layout), see CucaDiagram
//   - the PDF output (OpenPDF), see FileFormat and TextBlockExporter
//   - the PNG output (plutovg), see TextBlockExporter
//   - JLaTeXMath (<math>, <latex>, @startmath, @startlatex), see CommandCreoleBuilder,
//     CreoleParser and PSystemBuilderC
//   - the license and version diagrams, see PSystemBuilderC
// In every other build, TeaVM.isTypst() is false (on the JVM, and in TeaVM without
// the property).
//
// Build with:
//   gradlew :plantuml-typst:generateC
//
// The C lands in plantuml-typst/build/generated/teavm/c/, with all.txt and the
// CMakeLists.txt of src/teavm-c (see src/teavm-c/README.md for the native build).
//
// Requires Java 17+ to run TeaVM, like the root project's generateC.

plugins {
	java
	alias(libs.plugins.teavm)
}

group = "net.sourceforge.plantuml"
description = "PlantUML (TeaVM C build of the Typst plugin, experimental)"

repositories {
	mavenLocal()
	mavenCentral()
}

dependencies {
	compileOnly(libs.ant)
	// ELK stays in the sources (only its use is cut), so it must still compile
	implementation(libs.elk.core)
	implementation(libs.elk.alg.layered)
	implementation(libs.elk.alg.mrtree)
	implementation(libs.xtext.xbase.lib)

	teavm(teavm.libs.jsoApis)
	// The TeaVM compiler plugin and the classlib additions of the root project (src/teavm)
	"teavmCompileOnly"("org.teavm:teavm-core:${libs.versions.teavm.get()}")
}

// ============================================
// The root sources, unchanged
// ============================================

sourceSets {
	main {
		java.setSrcDirs(listOf(rootProject.layout.projectDirectory.dir("src/main/java")))
		resources.setSrcDirs(listOf(rootProject.layout.projectDirectory.dir("src/main/resources")))
	}
	named("teavm") {
		java.setSrcDirs(listOf(rootProject.layout.projectDirectory.dir("src/teavm/java")))
		resources.setSrcDirs(listOf(rootProject.layout.projectDirectory.dir("src/teavm/resources")))
	}
}

tasks.compileJava {
	options.encoding = "UTF-8"
	options.release.set(11)
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
}

// No javadoc here: these are the sources of the root project, whose javadoc task
// documents them with the right options (Xdoclint:none). Run with the defaults of
// javadoc, the strict doclint fails on the HTML of the vendored libraries (jcckit...).
tasks.javadoc {
	enabled = false
}

// Same reason as in the root project: teavm-classlib is published for JVM 17+ only,
// and the Java sources never need it (only the TeaVM compiler does)
configurations.compileClasspath {
	exclude(group = "org.teavm", module = "teavm-classlib")
}

// ============================================
// TeaVM C
// ============================================

teavm {
	c {
		mainClass.set("net.sourceforge.plantuml.teavm.c.TypstPluginC")
		// Same settings as the root project's c block (see its comments)
		obfuscated.set(false)
		shortFileNames.set(false)
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
		minHeapSize.set(64)
		maxHeapSize.set(64)
		// Read by the TeaVM compiler plugin TypstTeaVMPlugin (src/teavm/java): every
		// TeaVM.isTypst() becomes true, and the branches it cuts are pruned
		properties.put("plantuml.typst", "true")
		// outputDir defaults to build/generated/teavm/c
	}
}

// The native files of the C build (see copyNativeSources in the root project), without
// the resources of OpenPDF and JLaTeXMath, which the plugin does not reach
val copyTypstNativeSources = tasks.register<Copy>("copyTypstNativeSources") {
	val root = rootProject.layout.projectDirectory
	from(root.file("src/teavm-c/CMakeLists.txt"))
	from(root.dir("src/teavm-c/native")) {
		into("native")
	}
	from(root.dir("src/main/resources/themes")) {
		include("*.puml")
		into("native/resources/themes")
	}
	from(root.dir("src/main/resources/svg")) {
		include("*.min.css", "*.min.js")
		into("native/resources/svg")
	}
	from(root.dir("src/main/resources/sprites")) {
		include("**/*.svg")
		into("native/resources/sprites")
	}
	from(root.dir("src/main/resources/openiconic")) {
		include("*.svg", "all.txt")
		into("native/resources/openiconic")
	}
	from(root.dir("src/main/resources/net/sourceforge/plantuml/emoji/data")) {
		include("emoji.txt", "*.svg")
		into("native/resources/emoji")
	}
	from(root.dir("src/main/resources/stdlib")) {
		include("home.spm", "*/info.spm", "*/puml.spm", "*/json.spm", "*/sprite.spm", "*/svg.spm",
				"*/image.spm")
		into("native/resources/stdlib")
	}
	into(layout.buildDirectory.dir("generated/teavm/c"))
	mustRunAfter("generateC")
	// TeaVM 0.17.1 C bug, same fix as in the root project (copyNativeSources)
	doLast {
		val coreH = layout.buildDirectory.file("generated/teavm/c/core.h").get().asFile
		if (coreH.isFile) {
			val text = coreH.readText()
			val fixed = text.replace("    int32_t teavm_initNewInstance(", "    static inline int32_t teavm_initNewInstance(")
			if (fixed != text)
				coreH.writeText(fixed)
		}
	}
}

tasks.matching { it.name == "generateC" }.configureEach {
	finalizedBy(copyTypstNativeSources)
	doFirst {
		check(JavaVersion.current() >= JavaVersion.VERSION_17) {
			"TeaVM requires running Gradle on JDK 17+ (current: ${JavaVersion.current()})"
		}
	}
}
