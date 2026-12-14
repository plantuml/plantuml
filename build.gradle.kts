// Remove-Item -Recurse -Force */build

import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.util.jar.JarFile
import java.util.Base64
import java.util.Properties

println("Running build.gradle.kts")
println(project.version)

val javacRelease = (project.findProperty("javacRelease") ?: "11") as String

// When -Pfast is set, skip expensive steps (tests, javadoc, etc.)
val fastBuild = project.hasProperty("fast")

plugins {
	java
	`maven-publish`
	signing
	eclipse
	jacoco
	alias(libs.plugins.gorylenko.gradle.git.properties)
//	alias(libs.plugins.adarshr.test.logger)
	alias(libs.plugins.teavm)
	alias(libs.plugins.sonarqube)
}

group = "net.sourceforge.plantuml"
description = "PlantUML"

java {
    if (!fastBuild) {
        withSourcesJar()
        withJavadocJar()
    }
}

val jdependConfig by configurations.creating

dependencies {
	compileOnly(libs.ant)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

	testImplementation(libs.xmlunit.core)
	testImplementation(libs.junit.pioneer)
    implementation(libs.elk.core)
    implementation(libs.elk.alg.layered)
    implementation(libs.elk.alg.mrtree)
    implementation(libs.xtext.xbase.lib)

	// JDepend for package metrics
	jdependConfig(libs.jdepend)

	// TeaVM JSO APIs for browser interop (provided to the teavm source set by the plugin)
	teavm(teavm.libs.jsoApis)

}

repositories {
	mavenLocal()
	mavenCentral()
}

// ============================================
// TeaVM Configuration - Java to JavaScript
// ============================================

teavm {
	js {
		mainClass.set("net.sourceforge.plantuml.teavm.js.browser.PlantUMLBrowser")
		moduleType.set(org.teavm.gradle.api.JSModuleType.ES2015)
		// Diagnostic switch: -PjsStrict=true makes the JS build check nulls, array
		// bounds and casts like the JVM (and like the Wasm GC build, which is strict
		// by default), with readable names. Default: false, unchanged behavior.
		val jsStrict = providers.gradleProperty("jsStrict").map { it.toBoolean() }.getOrElse(false)
		strict.set(jsStrict)
		obfuscated.set(!jsStrict)
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
		// obfuscated.set(false)
		// optimization.set(org.teavm.gradle.api.OptimizationLevel.NONE)
		// outputDir defaults to build/generated/teavm/js
	}
	// Experimental: Java to C (gradlew generateC), see src/teavm-c/README.md
	c {
		// The entry point is the one of the JVM (net.sourceforge.plantuml.Run), so that the
		// C executable has the same help and the same flags (what the C build cannot do is
		// guarded by TeaVM.isC(), see src/teavm-c/README.md).
		// -PteavmCMainClass=PngDemoC generates another entry point (see src/teavm-c/README.md).
		// A simple name is looked up in the teavm.c packages: PowerShell splits an
		// unquoted argument at its first dot, so a full name needs quotes there.
		mainClass.set(providers.gradleProperty("teavmCMainClass").map { name ->
			if (name.contains('.'))
				name
			else
				listOf("net.sourceforge.plantuml.teavm.c.", "net.sourceforge.plantuml.teavm.c.demo.")
					.map { it + name }
					.firstOrNull { project.file("src/main/java/" + it.replace('.', '/') + ".java").exists() }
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

	// Experimental WebAssembly (Wasm GC) build of the very same browser entry
	// point, shipped NEXT TO the JS build, never instead of it: Wasm GC needs a
	// recent runtime (Chrome 119+, Firefox 120+, Safari 18.2+, Node 22+) and is
	// not available in every sandbox (e.g. GitHub's rendering pipeline).
	// Build with: gradlew teavmWasm   (see the 'teavmWasm' task below)
	wasmGC {
		mainClass.set("net.sourceforge.plantuml.teavm.js.browser.PlantUMLBrowser")
		targetFileName.set("plantuml.wasm")
		// Diagnostic switch: -PwasmDebug=true keeps class names (obfuscated=false)
		// and emits plantuml.wasm.teadbg + plantuml.wasm-deobfuscator.wasm, so that
		// Java stack traces can be mapped back to classes/methods/lines when the
		// page opts in ('?wasmdebug' in the page URL, see plantuml-wasm.js).
		// Default: production build (obfuscated, no debug files).
		val wasmDebug = providers.gradleProperty("wasmDebug").map { it.toBoolean() }.getOrElse(false)
		obfuscated.set(!wasmDebug)
		debugInformation.set(wasmDebug)
		// BALANCED, like the JS build. AGGRESSIVE (the Wasm GC default) crashes
		// TeaVM 0.16.0 while inlining UBrexNamed.<init> (super(create(...)), i.e. a
		// static call with two branches as argument of the super constructor) into
		// UBrexCommandPartition.executeArg:
		//   AssertionError: Variable used before definition: @149 at $26
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
		// Keep Java semantics (bounds checks, NPE, ClassCastException). Setting
		// this to false is faster, but must be validated before being used.
		// -PwasmStrict=false to compare with the JS build, which is not strict.
		strict.set(providers.gradleProperty("wasmStrict").map { it.toBoolean() }.getOrElse(true))
		// Emit plantuml.wasm-runtime.js as an ES module exporting load(), so
		// that plantuml-wasm.js can import it like plantuml.js is imported.
		copyRuntime.set(true)
		modularRuntime.set(true)
		// outputDir defaults to build/generated/teavm/wasm-gc
	}
}

// TeaVM only writes the C sources: add a CMakeLists.txt next to them so the
// native build is just "cmake + build" (Windows: MSVC or clang-cl, see README),
// and the hand-written C they link with (plutovg, PNG facade, fonts) in native/
val copyNativeSources = tasks.register<Copy>("copyNativeSources") {
	from("src/teavm-c/CMakeLists.txt")
	from("src/teavm-c/native") {
		into("native")
	}
	// Files that Java reads at run time (EmbeddedFiles), embedded by CMake
	from("src/main/resources/themes") {
		include("*.puml")
		into("native/resources/themes")
	}
	// The CSS and JavaScript of the interactive SVG (!pragma svginteractive)
	from("src/main/resources/svg") {
		include("*.min.css", "*.min.js")
		into("native/resources/svg")
	}
	// The SVG sprites of the stereotypes (archimate)
	from("src/main/resources/sprites") {
		include("**/*.svg")
		into("native/resources/sprites")
	}
	// The OpenIconic icons (<&name>), and their list (listopeniconic)
	from("src/main/resources/openiconic") {
		include("*.svg", "all.txt")
		into("native/resources/openiconic")
	}
	// The emoji (<:name:>): the list and one SVG file per emoji
	from("src/main/resources/net/sourceforge/plantuml/emoji/data") {
		include("emoji.txt", "*.svg")
		into("native/resources/emoji")
	}
	// The standard library: its list, and for each library its description, its
	// puml, json, sprite and svg files; image.spm (raster images)
	from("src/main/resources/stdlib") {
		include("home.spm", "*/info.spm", "*/puml.spm", "*/json.spm", "*/sprite.spm", "*/svg.spm",
				"*/image.spm")
		into("native/resources/stdlib")
	}
	// The resources JLaTeXMath reads (the XML files of the font metrics, the symbols and the
	// macros, and the glyph outlines): there is no class loader in the C build, see JlatexmathResources
	from("src/main/resources/org/scilab/forge/jlatexmath") {
		include("**/*.xml", "**/glyphs.bin")
		into("native/resources/jlatexmath")
	}
	// The resources OpenPDF reads (AFM font metrics, glyph list, messages): there is no
	// class loader in the C build, see OpenPdfResources
	from("src/main/resources") {
		include("org/openpdf/text/pdf/fonts/*.afm", "org/openpdf/text/pdf/fonts/glyphlist.txt",
				"org/openpdf/text/error_messages/en.lng")
		includeEmptyDirs = false
		into("native/resources/openpdf")
	}
	into(layout.buildDirectory.dir("generated/teavm/c"))
}
tasks.matching { it.name == "generateC" }.configureEach {
	finalizedBy(copyNativeSources)
}
copyNativeSources.configure {
	mustRunAfter("generateC")
	// TeaVM 0.17.1 C bug: core.h defines teavm_initNewInstance without "static inline"
	// once Class.newInstance() is reachable (it is with ELK), so every .c file that
	// includes core.h defines it again and the link fails ("multiple definition").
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

tasks.compileJava {
	options.release.set(Integer.parseInt(javacRelease))
}

// Buildship/Eclipse imports the TeaVM output directories as required libraries,
// even before anything has generated them. Keep them present after `gradlew eclipse`
// so Eclipse does not report build path errors on a fresh checkout or after clean.
tasks.named("eclipse") {
	doLast {
		layout.buildDirectory.dir("classes/java/teavm").get().asFile.mkdirs()
		layout.buildDirectory.dir("resources/teavm").get().asFile.mkdirs()
	}
}

// Local Super-Linter (same as the CI workflow): gradlew superLinter
apply(from = "tools/linters/superlinter.gradle.kts")

// teavm-classlib 0.15+ is published for JVM 17+ only, and the TeaVM plugin adds it
// to compileClasspath: with -PjavacRelease=11 Gradle refuses to resolve it. The Java
// sources never need the classlib (only the TeaVM compiler does, on its own classpath).
configurations.compileClasspath {
	exclude(group = "org.teavm", module = "teavm-classlib")
}

// teavm-classlib 0.15+ is published for JVM 17+ only: with --release 21 (see
// javacRelease above), Gradle resolves it on the compile classpath without trouble.
// The Java sources only need the JSO/interop APIs, never the classlib.

// TeaVM 0.15+ must RUN on Java 17+: the JavaScript / WebAssembly / C generation
// needs a JDK 17+ running Gradle.
tasks.matching { it.name == "generateJavaScript" || it.name == "generateWasmGC" || it.name == "generateC" }.configureEach {
	doFirst {
		check(JavaVersion.current() >= JavaVersion.VERSION_17) {
			"TeaVM requires running Gradle on JDK 17+ (current: ${JavaVersion.current()}). " +
				"The Java bytecode itself is --release $javacRelease."
		}
	}
}

tasks.withType<Jar>().configureEach {
    manifest {
        attributes["Main-Class"] = "net.sourceforge.plantuml.Run"
        attributes["Implementation-Version"] = archiveVersion
        attributes["Build-Jdk-Spec"] = System.getProperty("java.specification.version")
        from("manifest.txt")
    }

    // Add dependencies to the JAR
    val runtimeClasspath = configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
    from(runtimeClasspath) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA") // Avoid conflict on signature
    }

    // Exclude TeaVM resources (JS stdlib, HTML demo pages) from the Java JAR
    exclude("teavm/**")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}



val checkJarEntries = tasks.register("checkJarEntries") {
    dependsOn(tasks.named("jar"))
    doLast {
        val jarFile = tasks.named<Jar>("jar").get().archiveFile.get().asFile
        JarFile(jarFile).use { jar ->
            val required = listOf(
                "net/sourceforge/plantuml/Run.class",
                "sprites/archimate/access.png",
                "skin/plantuml.skin"
            )
            val missing = required.filter { jar.getEntry(it) == null }
            if (missing.isNotEmpty()) {
                throw GradleException("Missing entries in JAR: $missing")
            }
        }
        println("All required entries found in ${jarFile.name}")
    }
}

// Prints the latest TeaVM release (Maven Central) and dev build (teavm.org) with
// their publication dates, next to the version used by this build. Informative
// only: it has no inputs/outputs (so it runs on every build), has short
// timeouts and never fails the build (offline gives "?").
val teavmVersions = tasks.register("teavmVersions") {
	group = "help"
	description = "Shows the latest TeaVM release and dev versions, with dates"
	val used = libs.versions.teavm.get()
	doLast {
		fun versions(base: String): List<String> = try {
			val xml = URI("$base/maven-metadata.xml").toURL().openConnection().apply {
				connectTimeout = 5000
				readTimeout = 5000
			}.getInputStream().bufferedReader().use { it.readText() }
			Regex("<version>([^<]+)</version>").findAll(xml).map { it.groupValues[1] }.toList()
		} catch (e: Exception) {
			emptyList()
		}
		fun key(v: String) = Regex("\\d+").findAll(v).map { it.value.toInt() }.toList()
		fun highest(l: List<String>) = l.maxWithOrNull { a, b ->
			val x = key(a)
			val y = key(b)
			var r = 0
			for (i in 0 until maxOf(x.size, y.size)) {
				r = (x.getOrElse(i) { 0 }).compareTo(y.getOrElse(i) { 0 })
				if (r != 0) break
			}
			r
		}
		fun date(base: String, v: String?): String {
			if (v == null) return "?"
			return try {
				val c = URI("$base/$v/teavm-core-$v.pom").toURL().openConnection() as HttpURLConnection
				c.requestMethod = "HEAD"
				c.connectTimeout = 5000
				c.readTimeout = 5000
				val lm = c.getHeaderField("Last-Modified") ?: return "?"
				DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").format(
					ZonedDateTime.parse(lm, DateTimeFormatter.RFC_1123_DATE_TIME)
						.withZoneSameInstant(ZoneOffset.UTC))
			} catch (e: Exception) {
				"?"
			}
		}
		val central = "https://repo1.maven.org/maven2/org/teavm/teavm-core"
		val dev = "https://teavm.org/maven/repository/org/teavm/teavm-core"
		val releases = versions(central).filter { Regex("\\d+\\.\\d+\\.\\d+").matches(it) }
		val devs = versions(dev).filter { it.contains("-dev-") }
		val rows = listOf(
			Triple("Used by this build", used, ""),
			Triple("Latest release (Maven Central)", highest(releases) ?: "?", date(central, highest(releases))),
			Triple("Highest dev build (teavm.org)", highest(devs) ?: "?", date(dev, highest(devs))),
			Triple("Last uploaded dev build (teavm.org)", devs.lastOrNull() ?: "?", date(dev, devs.lastOrNull()))
		)
		rows.forEach { println("TeaVM | %-36s | %-14s | %s".format(it.first, it.second, it.third)) }
		System.getenv("GITHUB_STEP_SUMMARY")?.let { f ->
			File(f).appendText("## TeaVM versions\n\n| TeaVM | Version | Published |\n|---|---|---|\n" +
				rows.joinToString("") { "| ${it.first} | ${it.second} | ${it.third} |\n" } + "\n")
		}
	}
}

tasks.named<Jar>("jar") {
	dependsOn(teavmVersions)
}

tasks.named<Jar>("jar") {
    finalizedBy(checkJarEntries)
}

tasks.named("check") {
    dependsOn(checkJarEntries)
    // Checkstyle (tools/linters/checkstyle.xml, same as the CI), no Docker needed
    dependsOn("checkstyleLint")
}


publishing {
	publications.create<MavenPublication>("maven") {
		from(components["java"])
		pom {
			name.set("PlantUML")
            description.set("PlantUML is a component that allows to quickly write diagrams from text.")
			groupId = project.group as String
			artifactId = project.name
			version = project.version as String
			url.set("https://plantuml.com/")
			licenses {
				license {
					name.set("The GNU General Public License")
					url.set("http://www.gnu.org/licenses/gpl.txt")
				}
			}
			developers {
				developer {
					id.set("arnaud.roques")
					name.set("Arnaud Roques")
					email.set("plantuml@gmail.com")
				}
			}
			scm {
				connection.set("scm:git:git://github.com:plantuml/plantuml.git")
				developerConnection.set("scm:git:ssh://git@github.com:plantuml/plantuml.git")
				url.set("https://github.com/plantuml/plantuml")
			}
		}
	}
	repositories {
	    maven {
            name = "CentralPortal"
            val releasesRepoUrl = "https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/"
            val snapshotsRepoUrl = "https://central.sonatype.com/repository/maven-snapshots/"
            url = uri(
                if (version.toString().endsWith("SNAPSHOT")) snapshotsRepoUrl else releasesRepoUrl
            )
            credentials {
                username = System.getenv("CENTRAL_USERNAME")
                password = System.getenv("CENTRAL_PASSWORD")
            }
        }
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
}

tasks.withType<Javadoc>().configureEach {
	options {
		this as StandardJavadocDocletOptions
		addBooleanOption("Xdoclint:none", true)
		addStringOption("Xmaxwarns", "50")
		// Fail the build on any javadoc warning (e.g. a broken {@link}) instead of
		// silently generating docs with dead references. See CI jobs "CI" and
		// "CI other", which both now run the javadoc task on every build.
		addBooleanOption("Werror", true)
		encoding = "UTF-8"
		isUse = true
	}
}

tasks.test {
	doFirst {
		println("Java Home:" + System.getProperty("java.home"));
		println("Java Version: " + System.getProperty("java.version"));
	}
	useJUnitPlatform()
	testLogging.showStandardStreams = true
	jvmArgs("-ea")
	maxHeapSize = "1g"

	doLast {
		val vegaSummary = file("src/test/resources/vega/vega-summary.txt")
		if (vegaSummary.exists()) {
			println("")
			println(vegaSummary.readText().trim())
		}
	}

	val failedTests = mutableListOf<String>()
	val skippedTests = mutableListOf<String>()

	addTestListener(object : TestListener {
		override fun beforeSuite(suite: TestDescriptor) {}
		override fun afterSuite(suite: TestDescriptor, result: TestResult) {
			if (suite.parent == null) {
				val passed = result.successfulTestCount
				val failed = result.failedTestCount
				val skipped = result.skippedTestCount
				val total = result.testCount
				println("\n===========================================")
				println(" TEST SUMMARY")
				println("===========================================")
				println(" Total:    $total")
				println(" Passed:   $passed")
				println(" Failed:   $failed")
				println(" Skipped:  $skipped")
				println(" Result:   ${result.resultType}")
				println("===========================================")
				if (failedTests.isNotEmpty()) {
					println(" Failed tests:")
					for (name in failedTests)
						println("   - $name")
					println("===========================================")
				}
				if (skippedTests.isNotEmpty()) {
					println(" Skipped tests:")
					for (name in skippedTests)
						println("   - $name")
					println("===========================================")
				}
			}
		}
		override fun beforeTest(testDescriptor: TestDescriptor) {}
		override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {
			val label = if (testDescriptor.displayName != testDescriptor.name)
				"${testDescriptor.className}.${testDescriptor.name} [${testDescriptor.displayName}]"
			else
				"${testDescriptor.className}.${testDescriptor.name}"
			if (result.resultType == TestResult.ResultType.FAILURE)
				failedTests.add(label)
			if (result.resultType == TestResult.ResultType.SKIPPED)
				skippedTests.add(label)
		}
	})
}

tasks.register<Test>("runIntermediateTest") {
    description = "Runs the 'IntermediateTest'"
    group = "dev"
    useJUnitPlatform()
    jvmArgs("-ea")
	testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    filter {
        includeTestsMatching("IntermediateTest*")
    }
}

tasks.register<Test>("runVegaTest") {
    description = "Runs the 'VegaTest'"
    group = "dev"
    useJUnitPlatform()
    jvmArgs("-ea")
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    filter {
        includeTestsMatching("VegaTest")
    }
	doLast {
		val vegaSummary = file("src/test/resources/vega/vega-summary.txt")
		if (vegaSummary.exists()) {
			println("")
			println(vegaSummary.readText().trim())
		}
	}
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    val mainClasses = sourceSets.main.get().output.classesDirs

    classDirectories.setFrom(
        files(mainClasses).asFileTree.matching {
            include("**/*.class")
        }
    )

    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }
}

tasks.register<JavaExec>("jdepend") {
    description = "Generates JDepend package dependency reports (text and HTML)"
    group = "documentation"
    
    dependsOn(tasks.classes)
    
    mainClass.set("jdepend.textui.JDepend")
    classpath = jdependConfig
    
    val outputDir = layout.buildDirectory.dir("reports/jdepend").get().asFile
    val textReport = file("$outputDir/jdepend-report.txt")
    
    doFirst {
        outputDir.mkdirs()
    }
    
    args = listOf(
        "-file", textReport.absolutePath,
        sourceSets.main.get().output.classesDirs.asPath
    )
    
    // Filter noisy stderr from old JDepend ("Unknown constant: 18" warnings)
    val rawErr = ByteArrayOutputStream()
    errorOutput = rawErr
    
    doLast {
        val filtered = rawErr.toString(Charsets.UTF_8).lineSequence()
            .filterNot { it.trim().startsWith("Unknown constant:") }
            .joinToString("\n")
            .trim()
        if (filtered.isNotEmpty()) {
            logger.warn(filtered)
        }
        println("JDepend reports generated:")
        println("  Text: ${textReport.absolutePath}")
    }
}

abstract class JdependHtmlTask @Inject constructor(
    private val execOperations: ExecOperations
) : DefaultTask() {

    @get:InputFiles
    abstract val classesDir: ConfigurableFileCollection

    @get:InputFiles
    abstract val jdependClasspath: ConfigurableFileCollection

    @get:OutputFile
    abstract val xmlReport: RegularFileProperty

    // XSLT -> HTML
	@get:InputFile
    abstract val xsltFile: RegularFileProperty

	// output.html
    @get:OutputFile
    abstract val htmlReport: RegularFileProperty

    // XSLT -> PUML
    @get:InputFile
    abstract val pumlXsltFile: RegularFileProperty

    // output.puml
    @get:OutputFile
    abstract val pumlReport: RegularFileProperty
    
    @TaskAction
    fun generate() {
        htmlReport.get().asFile.parentFile.mkdirs()
        pumlReport.get().asFile.parentFile.mkdirs()
        
        // Generate XML report (with stderr filtering for "Unknown constant:" warnings)
        val rawErr = ByteArrayOutputStream()
        execOperations.javaexec {
            mainClass.set("jdepend.xmlui.JDepend")
            classpath = jdependClasspath
            args("-file", xmlReport.get().asFile.absolutePath, classesDir.asPath)
            errorOutput = rawErr
        }
        val filtered = rawErr.toString(Charsets.UTF_8).lineSequence()
            .filterNot { it.trim().startsWith("Unknown constant:") }
            .joinToString("\n")
            .trim()
        if (filtered.isNotEmpty()) {
            logger.warn(filtered)
        }
        
        // Convert XML to HTML + PUML using XSLT
        if (xmlReport.get().asFile.exists()) {
            val factory = javax.xml.transform.TransformerFactory.newInstance()

            // XML -> HTML
            run {
                val transformer = factory.newTransformer(
                    javax.xml.transform.stream.StreamSource(xsltFile.get().asFile)
                )
                transformer.transform(
                    javax.xml.transform.stream.StreamSource(xmlReport.get().asFile),
                    javax.xml.transform.stream.StreamResult(htmlReport.get().asFile)
                )
            }

            // XML -> PUML
            run {
                val transformer = factory.newTransformer(
                    javax.xml.transform.stream.StreamSource(pumlXsltFile.get().asFile)
                )
                transformer.transform(
                    javax.xml.transform.stream.StreamSource(xmlReport.get().asFile),
                    javax.xml.transform.stream.StreamResult(pumlReport.get().asFile)
                )
            }
            
            println("JDepend reports generated:")
            println("  XML : ${xmlReport.get().asFile.absolutePath}")
            println("  HTML: ${htmlReport.get().asFile.absolutePath}")
            println("  PUML: ${pumlReport.get().asFile.absolutePath}")
        }
    }
}

tasks.register<JdependHtmlTask>("jdependHtml") {
    description = "Generates JDepend HTML/PUML report"
    group = "documentation"
    
    dependsOn(tasks.classes)
    
    val outputDir = layout.buildDirectory.dir("reports/jdepend").get().asFile
    classesDir.from(sourceSets.main.get().output.classesDirs)
    jdependClasspath.from(jdependConfig)
	xmlReport.set(file("$outputDir/jdepend-report.xml"))

    xsltFile.set(file("tools/jdepend/jdepend-report.xsl"))
    htmlReport.set(file("$outputDir/jdepend-report.html"))
    
    pumlXsltFile.set(file("tools/jdepend/jdepend2puml.xsl"))
    pumlReport.set(file("$outputDir/jdepend-report.puml"))
}

tasks.register<JavaExec>("renderJdependPuml") {
    description = "Renders jdepend-report.puml with PlantUML"
    group = "documentation"

    dependsOn("jdependHtml", tasks.classes)

    val pumlInput = layout.buildDirectory.file("reports/jdepend/jdepend-report.puml")
    inputs.file(pumlInput)

    val outDir = layout.buildDirectory.dir("reports/jdepend")
    outputs.dir(outDir)

    mainClass.set("net.sourceforge.plantuml.Run")
    classpath = sourceSets.main.get().runtimeClasspath

    args(
        "-tsvg",
        pumlInput.get().asFile.absolutePath
    )
}

signing {
	if (hasProperty("signing.gnupg.keyName") && hasProperty("signing.gnupg.passphrase")) {
		useGpgCmd()
	} else if (hasProperty("signingKey") && hasProperty("signingPassword")) {
		val signingKey: String? by project
		val signingPassword: String? by project
		useInMemoryPgpKeys(signingKey, signingPassword)
	}
	if (hasProperty("signing.gnupg.passphrase") || hasProperty("signingPassword")) {
		sign(publishing.publications["maven"])
	}
}

// TeaVM output directory (set by the official plugin, defaults to build/generated/teavm)
val teavmJsOutputDir = layout.buildDirectory.dir("generated/teavm/js")

// Site assembly task - creates the site from pre-existing build outputs
// Use 'site' for a full build (including TeaVM), or 'siteAssemble' if
// TeaVM JS files are already present (e.g. from CI artifact)
tasks.register("siteAssemble") {
	description = "Assembles project site from pre-existing build outputs (no TeaVM build)."
	group = "documentation"
	
	val siteDir = layout.buildDirectory.dir("site").get().asFile
	
	dependsOn(
		// Doc.
		tasks.javadoc,
		tasks.test,
		tasks.jacocoTestReport,
		"jdepend",
		"jdependHtml"
		// "renderJdependPuml"
	)
	
	doLast {
		println("::group::[SITE]")
		println("[SITE] Starting site generation...")
		println("[SITE] siteDir = ${siteDir.absolutePath}")
		siteDir.mkdirs()

		// Check TeaVM output
		val teavmDir = teavmJsOutputDir.get().asFile
		println("[SITE] teavmDir = ${teavmDir.absolutePath}")
		println("[SITE] teavmDir.exists() = ${teavmDir.exists()}")
		if (teavmDir.exists()) {
			println("[SITE] teavmDir contents:")
			teavmDir.listFiles()?.forEach { println("[SITE]   - ${it.name} (${it.length()} bytes)") }
		} else {
			println("[SITE] WARNING: teavmDir does not exist!")
		}

		// Generate timestamp
		val timestamp = LocalDateTime.now().toString().replace('T', ' ').substring(0, 19)

		// Read template and perform substitutions
		val templateFile = file("site/index.template.html")
		var htmlContent = templateFile.readText()
		
		htmlContent = htmlContent
			.replace("{{VERSION}}", project.version.toString())
			.replace("{{TIMESTAMP}}", timestamp)
			.replace("{{JAVA_RELEASE}}", javacRelease)
			.replace("{{GROUP}}", project.group.toString())
			.replace("{{DESCRIPTION}}", project.description ?: "")
			.replace("{{GRADLE_VERSION}}", gradle.gradleVersion)

		// Write the index.html file
		val indexHtml = file("$siteDir/index.html")
		indexHtml.writeText(htmlContent)
		
		// Copy CSS file to site directory
		copy {
			from("site/css/main-site.css")
			into("$siteDir/css")
		}

		// Copy all reports to site directory
		copy {
			from(layout.buildDirectory.dir("docs/javadoc"))
			into("$siteDir/javadoc")
		}
		
		copy {
			from(layout.buildDirectory.dir("reports/tests"))
			into("$siteDir/tests")
		}

		copy {
			from(layout.buildDirectory.dir("reports/problems"))
			into("$siteDir/problems")
		}
		
		copy {
			from(layout.buildDirectory.dir("reports/jacoco"))
			into("$siteDir/jacoco")
		}
		
		copy {
			from(layout.buildDirectory.dir("reports/jdepend"))
			into("$siteDir/jdepend")
		}

		println("[SITE] Copying TeaVM JS output to js-plantuml...")
		copy {
			from(teavmJsOutputDir)
			into("$siteDir/js-plantuml")
		}
		
		// Verify copy result
		val jsPlantUmlDir = file("$siteDir/js-plantuml")
		println("[SITE] js-plantuml dir exists: ${jsPlantUmlDir.exists()}")
		if (jsPlantUmlDir.exists()) {
			println("[SITE] js-plantuml contents:")
			jsPlantUmlDir.listFiles()?.forEach { println("[SITE]   - ${it.name} (${it.length()} bytes)") }
		}
		
		// Check for the generated JS file
		val plantumlJs = file("$siteDir/js-plantuml/plantuml.js")
		println("[SITE] plantuml.js exists: ${plantumlJs.exists()}")
		if (plantumlJs.exists()) {
			println("[SITE] plantuml.js size: ${plantumlJs.length()} bytes")
		}
		println("::endgroup::")

		println("========================================")
		println("Project site generated successfully!")
		println("========================================")
		println("Location: ${siteDir.absolutePath}")
		println("Open: ${siteDir.absolutePath}/index.html")
		println("========================================")
		println("Contents:")
		println("  - API Documentation (Javadoc)")
		println("  - Test Results Report")
		println("  - Code Coverage Report (JaCoCo)")
		println("  - Package Dependencies (JDepend)")
		println("  - JavaScript Demo (js-plantuml)")
		println("========================================")
	}
}

// Full site generation task (builds TeaVM + assembles site)
tasks.register("site") {
	description = "Generates complete project site including TeaVM JS build."
	group = "documentation"
	
	dependsOn("teavm", "siteAssemble")
}

// Ensure siteAssemble runs AFTER teavm so JS files are available for copying
tasks.named("siteAssemble") {
	mustRunAfter("teavm")
}

// ============================================
// CompilationInfo - Git commit & timestamp injection
// ============================================

// Resolve the git.properties produced by gradle-git-properties from the
// generateGitProperties task's own output, so downstream tasks read it from
// wherever the plugin writes it (no hard-coded path).
val gitPropertiesFile = tasks.named<com.gorylenko.GenerateGitPropertiesTask>("generateGitProperties")
	.flatMap { it.output }

gitProperties {
	dateFormat = "yyyy-MM-dd'T'HH:mm:ssX"
}

// gradle-git-properties adds its output dir to the main resources, so every Jar
// task (jar, sourcesJar, javadocJar) consumes git.properties. Declare the
// producer dependency explicitly, as required by Gradle's task validation.
tasks.withType<Jar>().configureEach {
	dependsOn("generateGitProperties")
}

tasks.named("generateGitProperties") {
	doLast {
		val propsFile = gitPropertiesFile.get().asFile
		if (propsFile.exists()) {
      println("::group::[Git Properties]")
			println("----- git.properties -----")
			propsFile.readLines()
				.sorted()
				.forEach { println(it) }
			println("--------------------------")
      println("::endgroup::")
		} else {
			println("git.properties not found")
      println("::warning file=git.properties,title=File not found::")
		}
	}
}

// `patchCompilationInfo` injects build metadata (version, git commit id, compile timestamp)
// directly into src/main/java/.../CompilationInfo.java.
//
// IMPORTANT: this task is intentionally NOT wired as a dependency of `compileJava`,
// `jar` or any other build task. It must be invoked EXPLICITLY (typically from CI,
// before `gradle build` / `gradle teavm`).
//
// Rationale: keeping the main source set pointing to plain `src/main/java` (no
// generated/filtered copy) avoids a lot of IDE-side problems for contributors.
// As a side effect, local builds produce a jar in which `CompilationInfo` keeps
// its placeholder values ("$version$", "$git.commit.id$", 0L). This is fine for
// dev builds; official artifacts are built by GitHub Actions, which calls
// `patchCompilationInfo` first.
//
// The task modifies a tracked source file in place. After running it, the working
// tree contains uncommitted changes -- this is expected in CI (ephemeral runner),
// but if you ever need to run it locally, remember to `git restore` the file
// afterwards, or use `-PpatchCompilationInfo` workflows carefully.
val patchCompilationInfo = tasks.register("patchCompilationInfo") {
	group = "build"
	description = "Patches src/main/java/.../CompilationInfo.java in place with version, git commit id and compile timestamp. NOT wired automatically -- call explicitly (typically from CI)."

	dependsOn("generateGitProperties")

	doLast {
		// 1) Read git.properties
		val propsFile = gitPropertiesFile.get().asFile
		val props = Properties().apply { propsFile.inputStream().use { load(it) } }
		val commitId = props.getProperty("git.commit.id.abbrev")
			?: error("git.commit.id.abbrev not found in ${propsFile.absolutePath}")

		// 2) Compute compile timestamp (epoch millis)
		val compileTs = System.currentTimeMillis().toString()

		// 3) Locate the target file directly in src/main/java
		val targetFile = file("src/main/java/net/sourceforge/plantuml/version/CompilationInfo.java")
		if (!targetFile.exists()) {
			error("Target file not found: ${targetFile.absolutePath}")
		}

		// 4) Get project version
		val projectVersion = project.version.toString()

		// 5) Ant replace in place
		ant.withGroovyBuilder {
			// version replacement
			"replace"(
				"file" to targetFile.absolutePath,
				"token" to "\$version\$",
				"value" to projectVersion
			)

			// commit token replacement
			"replace"(
				"file" to targetFile.absolutePath,
				"token" to "\$git.commit.id\$",
				"value" to commitId
			)

			// timestamp replacement
			"replace"(
				"file" to targetFile.absolutePath,
				"token" to "COMPILE_TIMESTAMP = 000L",
				"value" to "COMPILE_TIMESTAMP = ${compileTs}L"
			)
		}

		println("Patched version into ${targetFile.name}: $projectVersion")
		println("Patched git.commit.id into ${targetFile.name}: $commitId")
		println("Patched compile timestamp into ${targetFile.name}: $compileTs")
	}
}

// ============================================
// TeaVM tasks - build JS version with HTML file
// ============================================

// Sources of the files shipped next to plantuml.js (issue #2870):
//   web/        hand-written (HTML pages, main.js, CSS, preview/...)
//   generated/  generated by PlantUML itself (ThemesJsGenerator, Emoji, OpenIconic)
//   stdlib/     <lib>.min.js generated by plantuml-stdlib
//   vendor/     third-party code (Viz.js, fflate)
// Kept outside src/main/resources so that none of it lands on the Java
// classpath or is copied by processResources.
val teavmSrcDir = layout.projectDirectory.dir("src/main/teavm")

// Custom task to prepare TeaVM JS version with HTML file
tasks.register("teavm") {
	description = "Prepares TeaVM JS version with HTML file"
	group = "teavm"
	
	// The official plugin provides the 'generateJavaScript' task
	dependsOn("generateJavaScript")
	
	val outputDir = teavmJsOutputDir.get().asFile
	
	doLast {
		// Assemble the companion files next to plantuml.js (without erasing
		// existing files). The sources are split by origin under src/main/teavm
		// (see its README.md and issue #2870), but the deployed layout stays
		// FLAT: <lib>.min.js, themes.js, viz-global.js... sit next to
		// plantuml.js, which is what ScriptLoaderJs, PLANTUML_STDLIB_BASE,
		// PLANTUML_STDLIB_LOADER hooks and the integration docs rely on.
		copy {
			from(teavmSrcDir.dir("web"))        // hand-written pages/scripts (keeps preview/)
			from(teavmSrcDir.dir("generated"))  // themes.js, emoji.js, openiconic.js, sprites.js, jlatexmath.js (GPL: not in the other license variants)
			from(teavmSrcDir.dir("stdlib"))     // <lib>.min.js from plantuml-stdlib
			from(teavmSrcDir.dir("vendor")) {   // third-party code
				// viz-global.js is historically loaded from the root
				// (<script src="viz-global.js">); the rest stays under vendor/.
				include("viz-global.js")
			}
			from(teavmSrcDir.dir("vendor")) {
				exclude("viz-global.js")
				into("vendor")
			}
			into(outputDir)
		}

		// List all produced .js files with human-readable sizes
		fun sizeInMB(bytes: Long): String {
			return "%.2f MB".format(bytes.toDouble() / (1024.0 * 1024.0))
		}

		val jsFiles = outputDir.listFiles { f -> f.isFile && f.name.endsWith(".js") }
			?.sortedBy { it.name.lowercase() }
		if (jsFiles != null && jsFiles.isNotEmpty()) {
			val nameWidth = maxOf(jsFiles.maxOf { it.name.length }, "TOTAL".length)
			val totalSize = jsFiles.sumOf { it.length() }
			val sizeWidth = sizeInMB(totalSize).length

			println("")
			println("TeaVM JS files:")
			for (f in jsFiles) {
				println("  %-${nameWidth}s  %${sizeWidth}s".format(f.name, sizeInMB(f.length())))
			}
			println("  %-${nameWidth}s  %${sizeWidth}s".format("TOTAL", sizeInMB(totalSize)))
		}

		println("")
		println("======================")
		println("TeaVM Ready!  --> ${outputDir.absolutePath}/index.html")
		println("======================")
		println("")
	}
}

// ============================================
// TeaVM Wasm GC (experimental) - same engine, compiled to WebAssembly
// ============================================
//
// Assembles the Wasm GC build INTO the JS output directory, so that a single
// deployment folder offers both engines side by side, sharing the same
// companion files (viz-global.js, themes.js, <lib>.min.js...):
//
//   build/generated/teavm/js/
//     plantuml.js                 <- JS engine (unchanged)
//     plantuml.wasm               <- Wasm GC engine
//     plantuml.wasm-runtime.js    <- TeaVM Wasm GC runtime (ES module)
//     plantuml-wasm.js            <- same API as plantuml.js (render, renderToString)
//     index-wasm.html, bench.html <- demo page and JS-vs-Wasm benchmark
//
// Usage:
//   gradlew teavmWasm
//   cd build/generated/teavm/js && python3 -m http.server 8080
//   open http://localhost:8080/bench.html
val teavmWasmGcOutputDir = layout.buildDirectory.dir("generated/teavm/wasm-gc")

// TeaVM 0.17.1 Wasm GC bug: the runtime creates a JavaScript WeakRef for each
// java.lang.ref.WeakReference, and "new WeakRef(null)" throws ("WeakRef: invalid
// target") where "new WeakReference(null)" is legal Java. EMF (under ELK) does it
// for the sentinel entry of its interning pools. A null referent now gets a
// reference that is already cleared, which is what the JVM gives.
tasks.matching { it.name == "generateWasmGC" }.configureEach {
	doLast {
		val runtime = teavmWasmGcOutputDir.get().file("plantuml.wasm-runtime.js").asFile
		if (runtime.isFile) {
			val text = runtime.readText()
			val pattern = Regex("""createWeakRef\((\w+),(\w+),(\w+)\)\{(?!if\()""")
			val fixed = pattern.replace(text) { m ->
				"createWeakRef(${m.groupValues[1]},${m.groupValues[2]},${m.groupValues[3]}){if(${m.groupValues[1]}===null)return{deref(){}};"
			}
			if (fixed != text)
				runtime.writeText(fixed)
			else if (text.contains("createWeakRef(") && text.contains("===null)return{deref(){}}") == false)
				logger.warn("plantuml.wasm-runtime.js: createWeakRef not patched, a null WeakReference will crash")
		}
	}
}

tasks.register("teavmWasm") {
	description = "Builds the experimental Wasm GC engine next to the TeaVM JS version"
	group = "teavm"

	dependsOn("teavm", "buildWasmGC")

	val outputDir = teavmJsOutputDir.get().asFile
	val wasmDir = teavmWasmGcOutputDir.get().asFile

	doLast {
		copy {
			from(wasmDir) {
				include("plantuml.wasm", "plantuml.wasm-runtime.js", "plantuml.wasm-deobfuscator.wasm",
					"plantuml.wasm.teadbg")
			}
			from(teavmSrcDir.dir("web-wasm"))
			into(outputDir)
		}

		fun sizeInMB(bytes: Long): String = "%.2f MB".format(bytes.toDouble() / (1024.0 * 1024.0))
		val js = File(outputDir, "plantuml.js")
		val wasm = File(outputDir, "plantuml.wasm")
		println("")
		println("======================")
		if (js.exists())
			println("plantuml.js   : ${sizeInMB(js.length())}")
		if (wasm.exists())
			println("plantuml.wasm : ${sizeInMB(wasm.length())}")
		else
			println("WARNING: plantuml.wasm not found in ${wasmDir.absolutePath}")
		println("TeaVM Wasm Ready!  --> ${outputDir.absolutePath}/bench.html")
		println("======================")
		println("")
	}
}

// Task to create a ZIP archive of the TeaVM JS version
tasks.register<Zip>("teavmZip") {
	description = "Creates a ZIP archive of the TeaVM JS version"
	group = "teavm"
	
	dependsOn("teavm")
	
	// Use lazy evaluation to ensure files are read after teavm task completes
	from(teavmJsOutputDir) {
		include("*.js", "*.html", "*.css", "*.svg", "*.ico", "*.wasm", "preview/**", "vendor/**")
	}
	
	destinationDirectory.set(layout.buildDirectory.dir("libs"))
	archiveBaseName.set("js-plantuml")
	archiveVersion.set(project.version.toString())
	
	doLast {
		println("")
		println("======================")
		println("TeaVM ZIP created: ${archiveFile.get().asFile.absolutePath}")
		println("======================")
		println("")
	}
}

// ============================================
// npm package - assemble a publishable npm package for the JS engine
// ============================================
//
// Produces build/npm-plantuml/, a self-contained npm package exposing the
// TeaVM-compiled PlantUML engine (issue #2715: publish js-plantuml on npm so
// it can be imported from a CDN such as unpkg / jsdelivr).
//
// The package ships the engine (plantuml.js), the Graphviz layout engine
// (viz-global.js) and the demo/playground pages, but NOT the heavy optional
// stdlib sprite bundles (ibm/tupadr3/material*/awslib*...), which would push
// the tarball above 100 MB. Those remain available from the project site.
//
// Usage:
//   gradlew npmPackage           # assemble build/npm-plantuml
//   cd build/npm-plantuml
//   npm publish --access public  # done manually by the maintainer
//
tasks.register("npmPackage") {
	description = "Assembles a publishable npm package for the TeaVM JS engine (issue #2715)."
	group = "teavm"

	dependsOn("teavm")

	val outputDir = layout.buildDirectory.dir("npm-plantuml")

	doLast {
		val pkgDir = outputDir.get().asFile
		pkgDir.deleteRecursively()
		pkgDir.mkdirs()

		// Determine the npm version (must be valid semver).
		//
		// By default it is derived from the Gradle project version
		// (e.g. "1.2026.5beta1" -> "1.2026.5-beta.1"). This can be overridden
		// with -PnpmVersion=... so the npm package can be released as stable
		// (e.g. "1.2026.5") even while the project itself is still a beta:
		//
		//   gradlew npmPackage -PnpmVersion=1.2026.5
		//
		val gradleVersion = project.version.toString()
		val npmVersion = (project.findProperty("npmVersion") as String?)?.trim()?.takeIf { it.isNotEmpty() }
			?: Regex("^(\\d+\\.\\d+\\.\\d+)([A-Za-z]+)(\\d+)$")
				.matchEntire(gradleVersion)
				?.let { m -> "${m.groupValues[1]}-${m.groupValues[2].lowercase()}.${m.groupValues[3]}" }
			?: gradleVersion
		val isPrerelease = npmVersion.contains("-")

		// npm package name. Defaults to the scoped name on the 'plantuml' org
		// (the unscoped "plantuml" name is owned by a third party). Override with
		// -PnpmName=... if needed.
		val npmName = (project.findProperty("npmName") as String?)?.trim()?.takeIf { it.isNotEmpty() }
			?: "@plantuml/core"

		// Files that make up the package. Everything the demo pages reference,
		// minus the heavy stdlib bundles. main.js imports plantuml-codec.js and
		// zoom.js, and index.html loads vendor/fflate-*.min.js: without them the
		// playground cannot start when opened from the package (e.g. via unpkg).
		val include = listOf(
			"plantuml.js",
			"viz-global.js",
			"emoji.js",
			"jlatexmath.js",
			"openiconic.js",
			"sprites.js",
			"themes.js",
			"main.js",
			"plantuml-codec.js",
			"zoom.js",
			"vendor/**",
			"main.css",
			"favicon.svg",
			"favicon.ico",
			"index.html",
			"index-basic.html",
			"index-basic-dark.html",
			"index-collection.html",
			"github-integration-poc.html",
			"github-integration-web-worker-poc.html",
			"GITHUB_INTEGRATION.md"
		)

		copy {
			from(teavmJsOutputDir) {
				include(*include.toTypedArray())
			}
			into(pkgDir)
		}

		// package.json
		val packageJson = """
			{
			  "name": "$npmName",
			  "version": "$npmVersion",
			  "description": "PlantUML diagram rendering engine compiled to JavaScript with TeaVM. Renders UML and many other diagrams entirely in the browser, with no server and no Java.",
			  "type": "module",
			  "main": "plantuml.js",
			  "module": "plantuml.js",
			  "exports": {
			    ".": "./plantuml.js",
			    "./plantuml.js": "./plantuml.js",
			    "./viz-global.js": "./viz-global.js",
			    "./emoji.js": "./emoji.js",
			    "./jlatexmath.js": "./jlatexmath.js",
			    "./openiconic.js": "./openiconic.js",
			    "./sprites.js": "./sprites.js",
			    "./themes.js": "./themes.js",
			    "./package.json": "./package.json"
			  },
			  "files": [
			    "plantuml.js",
			    "viz-global.js",
			    "emoji.js",
			    "jlatexmath.js",
			    "openiconic.js",
			    "sprites.js",
			    "themes.js",
			    "main.js",
			    "plantuml-codec.js",
			    "zoom.js",
			    "vendor/",
			    "main.css",
			    "favicon.svg",
			    "favicon.ico",
			    "index.html",
			    "index-basic.html",
			    "index-basic-dark.html",
			    "index-collection.html",
			    "github-integration-poc.html",
			    "github-integration-web-worker-poc.html",
			    "GITHUB_INTEGRATION.md",
			    "README.md"
			  ],
			  "keywords": [
			    "plantuml",
			    "uml",
			    "diagram",
			    "teavm",
			    "svg",
			    "graphviz",
			    "sequence-diagram",
			    "browser"
			  ],
			  "homepage": "https://plantuml.com/",
			  "repository": {
			    "type": "git",
			    "url": "git+https://github.com/plantuml/plantuml.git"
			  },
			  "bugs": {
			    "url": "https://github.com/plantuml/plantuml/issues"
			  },
			  "author": "Arnaud Roques",
			  "license": "GPL-3.0-or-later",
			  "sideEffects": ["./viz-global.js", "./emoji.js", "./jlatexmath.js", "./openiconic.js", "./sprites.js", "./themes.js"]
			}
		""".trimIndent()
		file("$pkgDir/package.json").writeText(packageJson + "\n")

		// README.md (shown on npmjs.com)
		val cdnInstall = if (isPrerelease) "npm install $npmName@beta" else "npm install $npmName"
		val readme = """
			# $npmName

			The [PlantUML](https://plantuml.com/) diagram engine, compiled to JavaScript
			with [TeaVM](https://github.com/konsoletyper/teavm). It renders UML and many
			other diagrams **entirely in the browser** -- no server, no Java, no Graphviz
			binary required.

			This package is generated from the official PlantUML build (issue
			[#2715](https://github.com/plantuml/plantuml/issues/2715)).

			## Install

			```sh
			$cdnInstall
			```

			Or import straight from a CDN:

			```html
			<script src="https://unpkg.com/$npmName@$npmVersion/viz-global.js"></script>
			<script type="module">
			  import { render } from "https://unpkg.com/$npmName@$npmVersion/plantuml.js";
			  render("@startuml\nAlice -> Bob : Hello\n@enduml".split("\n"), "out");
			</script>
			<div id="out"></div>
			```

			## API

			The public surface is two functions exported from the `plantuml.js`
			ES2015 module. `viz-global.js` (the Graphviz layout engine) must be loaded
			as a classic script beforehand.

			- `render(lines, targetId)` -- render into the DOM element with that `id`.
			  `lines` is an `Array<string>`.
			- `render(lines, targetId, { dark: true })` -- same, in dark mode.
			- `renderToString(lines, onSuccess, onError)` -- deliver the SVG as a string
			  to `onSuccess(svg)`; errors go to `onError(message)`.

			Rendering is asynchronous: `render()` returns immediately and writes the SVG
			into the target element later. See
			[GITHUB_INTEGRATION.md](./GITHUB_INTEGRATION.md) for details and a full
			GitHub-style integration example.

			## What's included

			- `plantuml.js` -- the engine
			- `viz-global.js` -- Graphviz / Viz.js layout engine (required)
			- `themes.js` -- the bundled `!theme` definitions, fetched on demand from the
			  same directory as the page; serve it next to the engine, or register
			  `globalThis.PLANTUML_THEMES` yourself, e.g. inside a Web Worker. Without it,
			  `!theme` renders the diagram unthemed and warns on the console; an unknown
			  theme name in a loaded themes.js still reports "Cannot load theme"
			- `sprites.js` -- the built-in SVG sprites, such as the ArchiMate icons of
			  `!include <archimate/Archimate>`, fetched on demand like `themes.js` (or
			  register `globalThis.PLANTUML_SPRITES`). Without it, ArchiMate elements
			  show their stereotype text instead of their icon
			- demo pages: `index.html` (playground, with its `main.js`,
			  `plantuml-codec.js`, `zoom.js` and `vendor/fflate`), `index-basic.html`,
			  `index-basic-dark.html`, `index-collection.html`, and two GitHub
			  integration proofs of concept

			Heavy optional sprite libraries (IBM, tupadr3, material, AWS...) are **not**
			bundled here to keep the package small. To use them (and the rest of the
			standard library: `!include <C4/C4_Context>`, azure, kubernetes, ...), point
			the engine at wherever the bundles are hosted before rendering; they are
			fetched lazily, one bundle per library, only when a diagram includes it:

			```html
			<script>
			  window.PLANTUML_STDLIB_BASE = "https://plantuml.github.io/plantuml/js-plantuml/";
			</script>
			```

			(Note the trailing slash: the value is a plain URL prefix.) For production,
			self-host the bundles your diagrams use and point the base at your own
			assets. Hosts that cannot load scripts at all (Web Workers, browser
			extensions) set a `PLANTUML_STDLIB_LOADER` callback instead -- see
			[GITHUB_INTEGRATION.md](./GITHUB_INTEGRATION.md).

			## License

			[GPL-3.0-or-later](https://www.gnu.org/licenses/gpl-3.0.txt). Images you
			generate with PlantUML are **not** covered by the GPL -- see the project
			[license](https://github.com/plantuml/plantuml/blob/master/license.txt).
		""".trimIndent()
		file("$pkgDir/README.md").writeText(readme + "\n")

		println("")
		println("======================")
		println("npm package assembled:")
		println("  dir     : ${pkgDir.absolutePath}")
		println("  name    : $npmName")
		println("  version : $npmVersion  (from gradle '$gradleVersion')")
		if (isPrerelease) {
			println("  NOTE    : prerelease -> publish with:  npm publish --tag beta --access public")
		} else {
			println("  publish : npm publish --access public")
		}
		println("======================")
		println("")
	}
}



if (fastBuild) {
    // -Pfast: build only the GPL jar, skip everything else.
    // Tests are NOT disabled here so that `./gradlew test -Pfast` still works
    // (useful in CI to compile fast then run tests).

    // 1) Skip javadoc (both generation and jar)
    tasks.withType<Javadoc>().configureEach {
        enabled = false
    }
    tasks.matching { it.name == "javadocJar" }.configureEach {
        enabled = false
    }
    tasks.matching { it.name == "sourcesJar" }.configureEach {
        enabled = false
    }

    // 2) Skip jacoco
    tasks.matching { it.name.startsWith("jacoco") }.configureEach {
        enabled = false
    }

    // 4) Key point: build only produces the GPL jar (no check)
    tasks.named("build") {
        setDependsOn(listOf(tasks.named("jar")))
    }

    // 5) Skip check when invoked via build (tests can still be run explicitly)
    tasks.named("check") {
        enabled = false
    }
}

// ===============
// Sonar analysis (CI: .github/workflows/build-for-sonar.yml runs `gradle build`, then `gradle sonar`, with -PjavacRelease=21)
// ===============
sonar {
	properties {
		property("sonar.projectKey", "plantuml_plantuml")
		property("sonar.organization", "plantuml")
		property("sonar.coverage.jacoco.xmlReportPaths",
			layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile.path)
	}
}

// `build` does not generate the JaCoCo XML report that Sonar reads
tasks.sonar {
	dependsOn(tasks.jacocoTestReport)
}

// The Vega tests on the C, JS and Wasm engines (gradle vegaCheckPrerequisites, vegaJs, vegaWasm,
// vegaC, vegaEngines): see the comment at the top of the file
apply(from = "gradle/vega-engines.gradle.kts")

// The TeaVM compiler plugin of src/teavm/java (net.sourceforge.plantuml.teavm.emf)
// is written against the TeaVM compiler API.
dependencies {
	"teavmCompileOnly"("org.teavm:teavm-core:${libs.versions.teavm.get()}")
}
