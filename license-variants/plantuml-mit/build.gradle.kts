// PlantUML under the MIT License.
// Everything shared by the license variants lives in the convention plugin:
// license-variants/build-logic/src/main/kotlin/plantuml.license-variant.gradle.kts

plugins {
	id("plantuml.license-variant")
	alias(libs.plugins.teavm)
}

licenseVariant {
	id = "mit"
	pomLicenseName = "MIT License"
	pomLicenseUrl = "https://opensource.org/license/mit/"
}

// ============================================
// TeaVM - JavaScript engine (MIT flavor)
// ============================================

dependencies {
	teavm(teavm.libs.jsoApis)
}

teavm {
	// Compile in a JVM of its own, not in the Gradle daemon: see teavmProcessMemory in the
	// root build.gradle.kts.
	all {
		outOfProcess.set(true)
		processMemory.set(rootProject.extra["teavmProcessMemory"] as Int)
	}
	js {
		mainClass.set("net.sourceforge.plantuml.teavm.js.browser.PlantUMLBrowser")
		moduleType.set(org.teavm.gradle.api.JSModuleType.ES2015)
		obfuscated.set(true)
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
	}

	// Experimental WebAssembly (Wasm GC) build of the very same entry point,
	// published next to plantuml.js (never instead of it): same API, see
	// targets/plantuml-js/web-wasm/plantuml-wasm.js. Same settings as :plantuml-js.
	wasmGC {
		mainClass.set("net.sourceforge.plantuml.teavm.js.browser.PlantUMLBrowser")
		targetFileName.set("plantuml.wasm")
		obfuscated.set(true)
		// BALANCED, like the JS build: AGGRESSIVE crashes TeaVM 0.16.0 (see the root
		// build.gradle.kts).
		optimization.set(org.teavm.gradle.api.OptimizationLevel.BALANCED)
		// Keep Java semantics (bounds checks, NPE, ClassCastException).
		strict.set(true)
		// Emit plantuml.wasm-runtime.js as an ES module exporting load().
		copyRuntime.set(true)
		modularRuntime.set(true)
	}
}

// One TeaVM compilation at a time (org.gradle.parallel would run the ones of the other
// targets at the same time): see TeaVMCompilerSlot in the root build.gradle.kts
val teavmCompiler = gradle.sharedServices.registrations.getByName("teavmCompiler").service
tasks.matching { it.name in setOf("generateJavaScript", "generateWasmGC", "generateC") }.configureEach {
	usesService(teavmCompiler)
}

// ============================================
// npm package - assemble a publishable npm package for the MIT JS engine
// ============================================
//
// Produces license-variants/plantuml-mit/build/npm-plantuml/, a self-contained npm package
// exposing the MIT-licensed TeaVM-compiled PlantUML engine (issue #2715).
//
// The engine is the MIT flavor of the one :plantuml-js builds (same entry point,
// same companion files); this is the package published as @plantuml/core.
//
// The TeaVM plugin names its output after the subproject artifact, so the
// engine file produced here is `plantuml-mit.js`. It is copied into the
// package renamed to `plantuml.js` so that:
//   - the demo pages and main.js (which `import` "./plantuml.js") keep working
//     unchanged -- they are copied verbatim from targets/plantuml-js;
//   - existing CDN URLs (unpkg/jsdelivr .../plantuml.js) keep resolving.
// All references to the engine in the bundle are relative imports from the
// HTML/JS files, never a self-reference baked into the .js, so renaming at
// copy time is sufficient.
//
// Like the root task, the heavy optional stdlib sprite bundles
// (ibm/tupadr3/material*/awslib*...) are deliberately excluded to keep the
// tarball small.
//
// The package also ships the experimental Wasm GC engine (plantuml.wasm, its
// ES module runtime plantuml.wasm-runtime.js, and the plantuml-wasm.js wrapper
// with the same API as plantuml.js). Building it takes a while: pass
// -PnpmWasm=false to skip it (CI jobs which only need plantuml.js). A package
// assembled that way must not be published: its package.json and README still
// describe the Wasm files.
//
// Usage:
//   gradlew :plantuml-mit:npmPackage           # assemble build/npm-plantuml
//   cd license-variants/plantuml-mit/build/npm-plantuml
//   npm publish --access public                # done manually by the maintainer
//
val teavmJsOutputDir = layout.buildDirectory.dir("generated/teavm/js")
val teavmWasmOutputDir = layout.buildDirectory.dir("generated/teavm/wasm-gc")
val npmWasm = (project.findProperty("npmWasm") as String?)?.trim() != "false"

tasks.register("npmPackage") {
	description = "Assembles a publishable npm package for the MIT TeaVM JS engine (issue #2715)."
	group = "teavm"

	// generateJavaScript produces plantuml-mit.js in build/generated/teavm/js.
	// processResources is not needed: the bundle's companion files are copied
	// directly from the targets/plantuml-js tree below.
	dependsOn("generateJavaScript")
	// buildWasmGC produces plantuml.wasm and plantuml.wasm-runtime.js in
	// build/generated/teavm/wasm-gc.
	if (npmWasm)
		dependsOn("buildWasmGC")

	val outputDir = layout.buildDirectory.dir("npm-plantuml")

	doLast {
		val pkgDir = outputDir.get().asFile
		pkgDir.deleteRecursively()
		pkgDir.mkdirs()

		// Determine the npm version (must be valid semver).
		//
		// By default it is derived from the Gradle project version
		// (e.g. "1.2026.5beta1" -> "1.2026.5-beta.1"). Override with
		// -PnpmVersion=... to release a stable npm version while the project
		// itself is still a beta:
		//
		//   gradlew :plantuml-mit:npmPackage -PnpmVersion=1.2026.5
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

		// The engine file produced by TeaVM for this subproject, renamed to the
		// canonical "plantuml.js" expected by the bundle and by CDN consumers.
		copy {
			from(teavmJsOutputDir) {
				include("plantuml-mit.js")
				rename { "plantuml.js" }
			}
			into(pkgDir)
		}

		// Companion files that make up the package, copied verbatim from the
		// shared teavm sources. Everything the demo pages reference, minus the
		// heavy stdlib bundles (and minus plantuml.js, supplied above from the
		// MIT build). main.js imports plantuml-codec.js and zoom.js, and
		// index.html loads vendor/fflate-*.min.js (copied below): without them
		// the playground cannot start when opened from the package.
		val include = listOf(
			"viz-global.js",
			"emoji.js",
			"jlatexmath.js",
			"openiconic.js",
			"sprites.js",
			"themes.js",
			"main.js",
			"plantuml-codec.js",
			"zoom.js",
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

		// The companion files are split by origin under the root
		// targets/plantuml-js tree (issue #2870); the package itself stays flat.
		val teavmSrcDir = rootProject.layout.projectDirectory.dir("targets/plantuml-js")
		copy {
			for (sub in listOf("web", "generated", "vendor")) {
				from(teavmSrcDir.dir(sub)) {
					include(*include.toTypedArray())
				}
			}
			// Same rule as :plantuml-js:jsBuild: apart from viz-global.js
			// (loaded from the root), third-party code keeps its vendor/ folder,
			// license included.
			from(teavmSrcDir.dir("vendor")) {
				exclude("viz-global.js")
				into("vendor")
			}
			into(pkgDir)
		}

		// Wasm GC engine: the .wasm and its runtime come from this subproject, the
		// wrapper (same API as plantuml.js) from the shared teavm sources. The
		// wrapper imports "./plantuml.wasm-runtime.js" and fetches "./plantuml.wasm"
		// by relative URL, so the three files must stay side by side.
		if (npmWasm)
			copy {
				from(teavmWasmOutputDir) {
					include("plantuml.wasm", "plantuml.wasm-runtime.js")
				}
				from(teavmSrcDir.dir("web-wasm")) {
					include("plantuml-wasm.js")
				}
				into(pkgDir)
			}

		// LICENSE file. npm auto-includes a file named LICENSE if present in the
		// package dir; since the whole point of this release is the MIT license,
		// ship the full text (copied from mit-license.txt, renamed to LICENSE).
		copy {
			from(layout.projectDirectory) {
				include("mit-license.txt")
				rename { "LICENSE" }
			}
			into(pkgDir)
		}

		// package.json and README.md (shown on npmjs.com) come from templates in
		// npm/; @npmName@, @npmVersion@ and @cdnInstall@ are substituted below.
		val cdnInstall = if (isPrerelease) "npm install $npmName@beta" else "npm install $npmName"
		fun render(template: String): String =
			layout.projectDirectory.file("npm/$template").asFile.readText(Charsets.UTF_8)
				.replace("@npmName@", npmName)
				.replace("@npmVersion@", npmVersion)
				.replace("@cdnInstall@", cdnInstall)
		file("$pkgDir/package.json").writeText(render("package.json.tmpl"))
		file("$pkgDir/README.md").writeText(render("README.md.tmpl"))

		println("")
		println("======================")
		println("npm package assembled (MIT flavor):")
		println("  dir     : ${pkgDir.absolutePath}")
		println("  name    : $npmName")
		println("  version : $npmVersion  (from gradle '$gradleVersion')")
		if (npmWasm) {
			val wasm = File(pkgDir, "plantuml.wasm")
			if (wasm.exists())
				println("  wasm    : plantuml.wasm %.2f MB".format(wasm.length().toDouble() / (1024.0 * 1024.0)))
			else
				println("  WARNING : plantuml.wasm not found in ${pkgDir.absolutePath}")
		} else {
			println("  NOTE    : -PnpmWasm=false: no Wasm files, DO NOT PUBLISH this package")
		}
		if (isPrerelease) {
			println("  NOTE    : prerelease -> publish with:  npm publish --tag beta --access public")
		} else {
			println("  publish : npm publish --access public")
		}
		println("======================")
		println("")
	}
}

// ============================================
// npm package @plantuml/core-nowasm - the same engine, with no WebAssembly at all
// ============================================
//
// Produces license-variants/plantuml-mit/build/npm-plantuml-nowasm/, a package
// independent of @plantuml/core, for hosts where WebAssembly cannot run (a
// Content Security Policy without 'wasm-unsafe-eval', WebAssembly disabled by
// policy, jitless engines). Compared with @plantuml/core:
//   - the very same plantuml.js (MIT, built by this subproject), same version;
//   - viz-global-nowasm.js instead of viz-global.js: the same Viz.js, with its
//     Graphviz module translated from WebAssembly to JavaScript by
//     tools/generators/viz-nowasm (committed in targets/plantuml-js/nowasm/, which no other
//     package copies);
//   - no Wasm GC engine (plantuml-wasm.js, plantuml.wasm...);
//   - the demo pages and GITHUB_INTEGRATION.md load viz-global-nowasm.js.
// The task fails if the result contains a .wasm file or a WebAssembly call,
// so that a package which does not keep that promise cannot be published.
//
// Usage:
//   gradlew :plantuml-mit:npmPackageNowasm -Pci
//   cd license-variants/plantuml-mit/build/npm-plantuml-nowasm
//   npm publish --access public                # done manually by the maintainer
//
tasks.register("npmPackageNowasm") {
	description = "Assembles @plantuml/core-nowasm: the MIT TeaVM JS engine with no WebAssembly at all."
	group = "teavm"

	dependsOn("generateJavaScript")

	val outputDir = layout.buildDirectory.dir("npm-plantuml-nowasm")

	doLast {
		val pkgDir = outputDir.get().asFile
		pkgDir.deleteRecursively()
		pkgDir.mkdirs()

		// Same version rule as npmPackage, so that both packages of one build
		// carry the same version.
		val gradleVersion = project.version.toString()
		val npmVersion = (project.findProperty("npmVersion") as String?)?.trim()?.takeIf { it.isNotEmpty() }
			?: Regex("^(\\d+\\.\\d+\\.\\d+)([A-Za-z]+)(\\d+)$")
				.matchEntire(gradleVersion)
				?.let { m -> "${m.groupValues[1]}-${m.groupValues[2].lowercase()}.${m.groupValues[3]}" }
			?: gradleVersion
		val isPrerelease = npmVersion.contains("-")
		val npmName = (project.findProperty("npmNowasmName") as String?)?.trim()?.takeIf { it.isNotEmpty() }
			?: "@plantuml/core-nowasm"

		copy {
			from(teavmJsOutputDir) {
				include("plantuml-mit.js")
				rename { "plantuml.js" }
			}
			into(pkgDir)
		}

		// The same companion files as npmPackage, minus viz-global.js. The pages
		// and the integration guide are rewritten to load viz-global-nowasm.js.
		val include = listOf(
			"emoji.js",
			"jlatexmath.js",
			"openiconic.js",
			"sprites.js",
			"themes.js",
			"main.js",
			"plantuml-codec.js",
			"zoom.js",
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
		val teavmSrcDir = rootProject.layout.projectDirectory.dir("targets/plantuml-js")
		copy {
			for (sub in listOf("web", "generated")) {
				from(teavmSrcDir.dir(sub)) {
					include(*include.toTypedArray())
				}
			}
			filesMatching(listOf("*.html", "GITHUB_INTEGRATION.md")) {
				filter { line -> line.replace("viz-global.js", "viz-global-nowasm.js") }
			}
			from(teavmSrcDir.dir("vendor")) {
				exclude("viz-global.js")
				into("vendor")
			}
			from(teavmSrcDir.dir("nowasm")) {
				include("viz-global-nowasm.js")
			}
			into(pkgDir)
		}

		copy {
			from(layout.projectDirectory) {
				include("mit-license.txt")
				rename { "LICENSE" }
			}
			into(pkgDir)
		}

		val cdnInstall = if (isPrerelease) "npm install $npmName@beta" else "npm install $npmName"
		fun render(template: String): String =
			layout.projectDirectory.file("npm-nowasm/$template").asFile.readText(Charsets.UTF_8)
				.replace("@npmName@", npmName)
				.replace("@npmVersion@", npmVersion)
				.replace("@cdnInstall@", cdnInstall)
		file("$pkgDir/package.json").writeText(render("package.json.tmpl"))
		file("$pkgDir/README.md").writeText(render("README.md.tmpl"))

		// The promise of this package: no WebAssembly anywhere.
		val wasmCall = Regex("WebAssembly\\s*\\.\\s*(instantiate|instantiateStreaming|compile|compileStreaming|Module|Instance)\\b")
		pkgDir.walkTopDown().filter { it.isFile }.forEach { f ->
			if (f.name.endsWith(".wasm"))
				throw GradleException("npmPackageNowasm: ${f.name} is a WebAssembly file")
			if (f.name.endsWith(".js") && wasmCall.containsMatchIn(f.readText(Charsets.UTF_8)))
				throw GradleException("npmPackageNowasm: ${f.name} uses WebAssembly")
		}

		println("")
		println("======================")
		println("npm package assembled (MIT flavor, no WebAssembly):")
		println("  dir     : ${pkgDir.absolutePath}")
		println("  name    : $npmName")
		println("  version : $npmVersion  (from gradle '$gradleVersion')")
		if (isPrerelease)
			println("  NOTE    : prerelease -> publish with:  npm publish --tag beta --access public")
		else
			println("  publish : npm publish --access public")
		println("======================")
		println("")
	}
}
