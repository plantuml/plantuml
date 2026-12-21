// https://docs.gradle.org/current/javadoc/org/gradle/api/initialization/Settings.html

pluginManagement {
    // Convention plugin "plantuml.license-variant" shared by license-variants/plantuml-*.
    // Only included when the license variants are part of the build (same condition as
    // below): building it pulls the whole Kotlin Gradle plugin from Maven Central, which
    // CI runners get rate-limited on (HTTP 429), so builds that do not need it skip it.
    // (pluginManagement {} is evaluated on its own, so it cannot use the vals below.)
    val withLicenseVariants = !settings.providers.gradleProperty("fast").isPresent
        && (System.getenv("CI") != null || settings.providers.gradleProperty("ci").isPresent)
        && System.getenv("GPL_ONLY") == null
    if (withLicenseVariants)
        includeBuild("license-variants/build-logic")
}

rootProject.name = "plantuml"

val isCiBuild = System.getenv("CI") != null || settings.providers.gradleProperty("ci").isPresent
val isGPLOnly = System.getenv("GPL_ONLY") != null
val version: String by settings

println("Running settings.gradle.kts")
println("Version is " + version)

// Check Java version
val javaVersion = JavaVersion.current()
println("Current Java version is " + javaVersion)

// License variants (same sources, re-licensed via SJPP) live under license-variants/.
// Gradle project paths stay ":plantuml-xxx" so task names and published
// artifactIds are unchanged; only the physical directory moves.
fun includeLicenseVariant(name: String) {
    include(name)
    project(":$name").projectDir = file("license-variants/$name")
}

val fastBuild = settings.providers.gradleProperty("fast").isPresent

if (fastBuild) {
    println("-Pfast: only GPL will be built (skipping licence subprojects)")
} else if (isCiBuild && !isGPLOnly) {
    includeLicenseVariant("plantuml-asl")
    includeLicenseVariant("plantuml-bsd")
    includeLicenseVariant("plantuml-epl")
    includeLicenseVariant("plantuml-lgpl")
    includeLicenseVariant("plantuml-mit")
    includeLicenseVariant("plantuml-mit-light")

    // Only include plantuml-gplv2 if Java version is 11 or higher
    if (javaVersion.isCompatibleWith(JavaVersion.VERSION_11)) {
        includeLicenseVariant("plantuml-gplv2")
    } else {
        println("Skipping plantuml-gplv2 as it requires Java 11 or higher")
    }
} else {
    println("Not a CI [without DevTest] build: only GPL will be generated")
}

// The targets built from the same Java code (by TeaVM, or by GraalVM native-image)
// live under targets/. Like the license variants, only the physical directory moves:
// the Gradle project path stays ":plantuml-xxx".
fun includeTarget(name: String) {
	include(name)
	project(":$name").projectDir = file("targets/$name")
}

// TeaVM JavaScript and Wasm GC build: the browser engine (targets/plantuml-js).
// Included even with -Pfast (./gradlew :plantuml-js:jsBuild -Pfast is the quick way to try it).
if (javaVersion.isCompatibleWith(JavaVersion.VERSION_11) && !isGPLOnly) {
    includeTarget("plantuml-js")
} else {
    println("Skipping plantuml-js (as it requires Java 11 or higher)")
}

// TeaVM C build: the native executable (targets/plantuml-c). Requires Java 11+ to
// configure, like the other TeaVM-related tooling (Java 17+ to run TeaVM).
if (javaVersion.isCompatibleWith(JavaVersion.VERSION_11) && !isGPLOnly) {
    includeTarget("plantuml-c")
} else {
    println("Skipping plantuml-c (as it requires Java 11 or higher)")
}

// TeaVM headless JS build powering the Node-based PlantUML MCP server
// (targets/plantuml-mcp-js). Like the other TeaVM-related tooling, it requires Java 11+.
if (javaVersion.isCompatibleWith(JavaVersion.VERSION_11) && !isGPLOnly) {
    includeTarget("plantuml-mcp-js")
} else {
    println("Skipping plantuml-mcp-js (as it requires Java 11 or higher)")
}

// Native image (GraalVM, targets/plantuml-native). Independent of the CI/licence logic
// above: the native binary is a deliverable that we also want to build locally.
// Requires Java 11 or higher (GraalVM native-image / buildtools plugin).
if (javaVersion.isCompatibleWith(JavaVersion.VERSION_11) && !isGPLOnly) {
    includeTarget("plantuml-native")
} else {
    println("Skipping plantuml-native (as it requires Java 11 or higher)")
}
