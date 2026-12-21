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

// TeaVM compiles in a JVM of its own (outOfProcess in the teavm block of each target), with
// this heap in MB, not in the Gradle daemon. In the daemon (org.gradle.jvmargs, 1 GB), a
// compilation of the C target ran out of memory once the daemon had done other builds,
// and only `gradle --stop` fixed it.
extra["teavmProcessMemory"] = 2048

// One TeaVM compilation at a time. The targets are subprojects (targets/plantuml-js,
// targets/plantuml-c, targets/plantuml-mcp-js) and org.gradle.parallel runs the tasks of different
// projects at the same time: two TeaVM compilations side by side would need twice the memory,
// for instance in `gradle vegaEngines`. Each TeaVM task of the targets declares that it uses
// this service (see their build.gradle.kts).
abstract class TeaVMCompilerSlot : BuildService<BuildServiceParameters.None>
gradle.sharedServices.registerIfAbsent("teavmCompiler", TeaVMCompilerSlot::class) {
	maxParallelUsages.set(1)
}

plugins {
	java
	`maven-publish`
	signing
	eclipse
	jacoco
	alias(libs.plugins.gorylenko.gradle.git.properties)
//	alias(libs.plugins.adarshr.test.logger)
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

	// TeaVM JSO and interop APIs: the browser and C entry points (net.sourceforge.plantuml.teavm)
	// are compiled with the rest of the code, and by TeaVM in targets/plantuml-js and targets/plantuml-c
	compileOnly(libs.teavm.jso.apis)

}

repositories {
	mavenLocal()
	mavenCentral()
}

tasks.compileJava {
	options.release.set(Integer.parseInt(javacRelease))
}

// Local Super-Linter (same as the CI workflow): gradlew superLinter
apply(from = "tools/linters/superlinter.gradle.kts")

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

tasks.register<Test>("vegaJvm") {
    description = "Runs the Vega tests on the JVM"
    group = "vega"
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

tasks.register("vegaAll") {
	description = "Runs the Vega tests on the JVM and all TeaVM engines"
	group = "vega"
	dependsOn("vegaJvm", "vegaEngines")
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

// The browser engine, built by the subproject :plantuml-js (targets/plantuml-js)
val teavmJsOutputDir = layout.projectDirectory.dir("targets/plantuml-js/build/generated/teavm/js")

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
		val teavmDir = teavmJsOutputDir.asFile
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
	
	dependsOn(":plantuml-js:jsBuild", "siteAssemble")
}

// Ensure siteAssemble runs AFTER jsBuild so JS files are available for copying
tasks.named("siteAssemble") {
	mustRunAfter(":plantuml-js:jsBuild")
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
	// The keys of the plugin, except the two email addresses (git.build.user.email, the git
	// address of whoever builds, and git.commit.user.email): git.properties goes into the jar
	// and next to what the TeaVM targets build, so a build made on someone's machine would
	// carry their address. Only git.commit.id.abbrev is read (patchCompilationInfo).
	keys = listOf(
		"git.branch", "git.build.host", "git.build.user.name", "git.build.version",
		"git.closest.tag.commit.count", "git.closest.tag.name", "git.commit.id",
		"git.commit.id.abbrev", "git.commit.id.describe", "git.commit.message.full",
		"git.commit.message.short", "git.commit.time", "git.commit.user.name", "git.dirty",
		"git.remote.origin.url", "git.tags", "git.total.commit.count"
	)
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
// before `gradle build` / `gradle :plantuml-js:jsBuild`).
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

