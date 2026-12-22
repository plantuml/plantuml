# Targets

PlantUML is written once, in Java (`src/main/java`), and built for several targets.
The root project builds the jar, `plantuml.jar`; each folder of `targets/` is a Gradle
subproject that builds the same code for another platform. These folders hold
sources and build scripts only: what they build goes to the `build/` folder of each
subproject (unlike Maven's `target/`, `targets/` is not an output folder).

| Folder | Gradle project | Platform | Built by |
|---|---|---|---|
| [`plantuml-js/`](plantuml-js/README.md) | `:plantuml-js` | the browser: JavaScript, and WebAssembly GC (experimental) | TeaVM |
| [`plantuml-c/`](plantuml-c/README.md) | `:plantuml-c` | a native executable, through C and CMake (experimental) | TeaVM |
| [`plantuml-mcp-js/`](plantuml-mcp-js/README.md) | `:plantuml-mcp-js` | Node.js with no browser. A product rather than a platform: the MCP server, with its own build of the engine | TeaVM |
| `plantuml-native/` | `:plantuml-native` | a native executable | GraalVM native-image |

TeaVM is the tool, not the product: the tasks and the folders are named after the target.
"teavm" stays only in what really concerns the compiler (the Gradle plugin, its source
set `src/teavm` in `plantuml-c`, the Java packages `net.sourceforge.plantuml.teavm.*`).

## One line per target

| | `plantuml-js` | `plantuml-c` | `plantuml-mcp-js` | `plantuml-native` |
|---|---|---|---|---|
| Java entry point | `teavm.js.browser.PlantUMLBrowser` | `net.sourceforge.plantuml.Run` (the one of the jar) | `teavm.js.headless.PlantUMLHeadless` | `net.sourceforge.plantuml.Run` |
| Gradle tasks | `jsBuild`, `wasmBuild`, `jsZip` (group `js`) | `cGenerate`, `cConfigure`, `cBuild` (group `c`) | `generateJavaScript`, `npmPackage` | `nativeCompile` |
| Output (in the folder) | `build/generated/teavm/js/` (flat: `plantuml.js` and its companion files), `build/libs/js-plantuml-<version>.zip` | `build/generated/teavm/c/` (sources), `build/generated/teavm/c/bin/` (executable), `build/c-build/` (CMake) | `build/generated/teavm/js/plantuml-mcp-js.js`, `build/npm-mcp-js/` | `build/native/nativeCompile/plantuml` |
| Sources in the folder | the files shipped next to `plantuml.js`: `web/`, `web-wasm/`, `generated/`, `stdlib/`, `vendor/`, `nowasm/` | `CMakeLists.txt`, `native/` (hand-written C), `src/teavm/` (TeaVM compiler plugin and class replacements) | `server.js`, `package.json` | none |
| Published as | the `js-plantuml` zip of the releases, the project site; on npm, through the MIT variant (below) | the executables of the snapshot release | npm package `@plantuml/mcp-js` | the native zips of the official releases |
| CI workflow | `ci.yml` (`jsZip`, site), `browser-test.yml`, `perf-bench.yml` | `teavm-c.yml` | `browser-test.yml` (coroutine check) | `native-image-release.yml` |
| Vega tests | `gradle vegaJs`, `gradle vegaWasm` | `gradle vegaC` | none | none |

The npm packages `@plantuml/core` and `@plantuml/core-nowasm` are the browser engine
compiled from the **MIT** sources: they are built by `:plantuml-mit:npmPackage` and
`:plantuml-mit:npmPackageNowasm` (`license-variants/plantuml-mit`), which take their
companion files from `targets/plantuml-js`. See [`docs/releasing-npm.md`](../docs/releasing-npm.md).

## Building

Run Gradle with a JDK 17 or later: the TeaVM targets refuse an older one (the Java code
itself stays Java 8 compatible). The commands are given as `./gradlew`; on Windows, use
`gradlew.bat`, and in PowerShell put each `-P...` option in quotes (`"-Pvega.filter=mindmap"`),
or the dot in its name is misread.

| To build | Command | Output |
|---|---|---|
| the jar | `./gradlew build` (`-Pfast`: the GPL jar only, no license variants, no javadoc) | `build/libs/` |
| the browser engine | `./gradlew :plantuml-js:jsBuild` (also works with `-Pfast`, the quickest way to try it) | `targets/plantuml-js/build/generated/teavm/js/` |
| the browser engine, WebAssembly GC (experimental) | `./gradlew :plantuml-js:wasmBuild` | same folder, `plantuml-wasm.js` |
| the release zip of the browser engine | `./gradlew :plantuml-js:jsZip` | `targets/plantuml-js/build/libs/js-plantuml-<version>.zip` |
| the native executable through C | `./gradlew :plantuml-c:cBuild` (needs CMake and a C compiler); on Windows, `compilec.bat` runs it with Visual Studio and copies `plantuml.exe` to the root | `targets/plantuml-c/build/generated/teavm/c/bin/` |
| the MCP server for Node.js | `./gradlew :plantuml-mcp-js:npmPackage` | `targets/plantuml-mcp-js/build/npm-mcp-js/` |
| the GraalVM native image | `./gradlew :plantuml-native:nativeCompile` (Gradle must run on a GraalVM JDK) | `targets/plantuml-native/build/native/nativeCompile/` |
| the published npm packages (MIT) | `./gradlew :plantuml-mit:npmPackage` and `npmPackageNowasm` (not with `-Pfast`) | `license-variants/plantuml-mit/build/npm-plantuml/` and `npm-plantuml-nowasm/` |

## Running every test

```
python3 tools/run-all-tests.py            # on Windows: python tools\run-all-tests.py
```

It runs, one after the other, and sums up at the end:

| Step | What |
|---|---|
| `java` | `./gradlew check`: every JUnit test, Vega on the JVM included, and Checkstyle |
| `vega-engines` | `./gradlew vegaEngines --continue`: Vega on the JS, Wasm and C engines (below) |
| `browser` | the checks of `tools/browser/checks` in headless Chromium, on the MIT npm package |
| `teavm-checks` | no coroutines in the TeaVM output, JS and C (`tools/teavm-checks`) |

A step whose prerequisites are missing is skipped and says what to install (`--install` installs
the npm packages and the Chromium of Playwright); every step runs even if one failed. Options:
`--quick` (Vega on the engines: the mindmap tests only), `--filter`, `--only`, `--skip`, `--list`.
The logs are in `build/run-all-tests/`, and the Vega files the tests rewrite (`vega.json`,
`vega-summary.*`) are restored when they had no local change. The GraalVM native image and
`perf-bench` are not part of it.

## Running the Vega tests on every engine

The Vega tests (`src/test/resources/vega`) run on the JVM and, with the same reference
files, on the engines of this folder. First check what is installed:

```
./gradlew vegaCheckPrerequisites
```

They need Python 3.9+, Node.js 18+ and Playwright with its Chromium (JS and Wasm), CMake
and a C compiler (C, Visual Studio on Windows). A task whose prerequisites are missing
says so and is skipped: nothing fails. Playwright is installed from `tools/browser/checks`:

```
cd tools/browser/checks
npm ci
npx playwright install chromium
```

Then:

```
./gradlew vegaAll --continue        # the JVM, JS, Wasm and C
./gradlew vegaEngines --continue    # JS, Wasm and C only
./gradlew vegaJvm                   # or vegaJs, vegaWasm, vegaC: one engine
```

Each task builds the engine it needs first. Without `--continue`, Gradle stops at the first
engine that fails and the next ones do not run. Options:

| Option | Effect |
|---|---|
| `-Pvega.filter=mindmap,archimate` | only the tests whose path contains one of these words (a full run is long) |
| `-Pvega.ignoreFailures` | report the failures without failing the task |
| `-Pvega.args="--diff -v"` | write the differences, and say more |

The reports are in `build/vega-engines/<engine>/`: `summary.txt`, `report.json`, `output/`,
and `diff/` with `--diff`. More in [`tools/vega-engines/README.md`](../tools/vega-engines/README.md).

## Common rules

- **Java.** The Java code stays Java 8 compatible. Configuring these subprojects needs
  Java 11 (`settings.gradle.kts` leaves them out below Java 11, and with `GPL_ONLY`); running TeaVM
  needs a JDK 17+.
- **Platform differences** are guarded in Java by `TeaVM.isTeaVM()`, `TeaVM.isC()`... (see
  `src/main/java/net/sourceforge/plantuml/teavm`): TeaVM resolves them at compile time
  and leaves the unused code out of the output.
- **TeaVM runs in a JVM of its own**, not in the Gradle daemon (`outOfProcess` in the `teavm`
  block of each target, with the heap `teavmProcessMemory` of the root `build.gradle.kts`).
  In the daemon, the C target ran out of memory once the daemon had done other builds.
- **One TeaVM compilation at a time.** `org.gradle.parallel` runs the tasks of different
  subprojects at the same time: every TeaVM task uses the shared build service
  `teavmCompiler` (root `build.gradle.kts`), which lets one run at a time, so that two
  compilations never need twice the memory.
- **Build metadata.** `gradle patchCompilationInfo` writes the version and the commit
  into `CompilationInfo.java`. It is not wired to any task: a release build runs it
  first, in its own invocation (see `teavm-c.yml` and `native-image-release.yml`), and
  `:plantuml-mcp-js:npmPackage` runs it and restores the file afterwards.
