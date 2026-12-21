# Targets

PlantUML is written once, in Java (`src/main/java`), and built for several targets.
The root project builds the jar, `plantuml.jar`; each folder of `targets/` is a Gradle
subproject that builds the same code for another platform:

| Folder | Gradle project | Platform | Built by |
|---|---|---|---|
| [`plantuml-js/`](plantuml-js/README.md) | `:plantuml-js` | the browser: JavaScript, and WebAssembly GC (experimental) | TeaVM |
| [`plantuml-c/`](plantuml-c/README.md) | `:plantuml-c` | a native executable, through C and CMake (experimental) | TeaVM |
| [`plantuml-mcp-js/`](plantuml-mcp-js/README.md) | `:plantuml-mcp-js` | Node.js with no browser: the MCP server | TeaVM |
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

## Common rules

- **Java.** The Java code stays Java 8 compatible. Configuring these subprojects needs
  Java 11 (`settings.gradle.kts` leaves them out below Java 11, and with `GPL_ONLY`); running TeaVM
  needs a JDK 17+.
- **Platform differences** are guarded in Java by `TeaVM.isTeaVM()`, `TeaVM.isC()`... (see
  `src/main/java/net/sourceforge/plantuml/teavm`): TeaVM resolves them at compile time
  and leaves the unused code out of the output.
- **One TeaVM compilation at a time.** `org.gradle.parallel` runs the tasks of different
  subprojects at the same time, and two TeaVM compilations do not fit in the heap of the
  daemon: every TeaVM task uses the shared build service `teavmCompiler` (root
  `build.gradle.kts`), which lets one run at a time.
- **Build metadata.** `gradle patchCompilationInfo` writes the version and the commit
  into `CompilationInfo.java`. It is not wired to any task: a release build runs it
  first, in its own invocation (see `teavm-c.yml` and `native-image-release.yml`), and
  `:plantuml-mcp-js:npmPackage` runs it and restores the file afterwards.
- **Vega.** `gradle vegaEngines` runs the Vega tests on the JS, Wasm and C engines,
  `gradle vegaAll` adds the JVM: see [`tools/vega-engines/README.md`](../tools/vega-engines/README.md).
