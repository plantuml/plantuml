# `tools/vega-engines`: the Vega tests on every engine

The Vega tests (`src/test/resources/vega/**`) are the regression harness of the JVM
(`gradle vegaJvm`, _see [`CLAUDE.md`](../../CLAUDE.md)_).

The scripts of this folder run the **same tests, against the same reference files**,
on the engines that TeaVM builds from the same Java code:

| Engine | What runs | Gradle task |
|---|---|---|
| `jvm` | `plantuml.jar`, on the JVM | `gradle vegaJvm` |
| `c` | the native executable of the C build (TeaVM Java -> C, then CMake) | `gradle vegaC` |
| `js` | `plantuml.js`, the browser engine, in headless Chromium | `gradle vegaJs` |
| `wasm` | `plantuml-wasm.js`, the Wasm GC build of the browser engine, in headless Chromium | `gradle vegaWasm` |

> [!NOTE]
> This folder holds the runners for the three (c, js, wasm) engines only.

## With Gradle

```bash
gradle vegaJvm                    # runs the tests on the JVM
gradle vegaCheckPrerequisites     # what is installed, and which tasks can run
gradle vegaJs                     # builds the engine first (gradle :plantuml-js:jsBuild), then runs the tests
gradle vegaWasm                   # same, with gradle :plantuml-js:wasmBuild
gradle vegaC                      # gradle :plantuml-c:cBuild (TeaVM, then CMake), then the tests
gradle vegaEngines --continue     # the three, even when one of them fails
gradle vegaAll --continue         # the three and the JVM also, even when one of them fails
```

Options:

```bash
gradle vegaJs -Pvega.filter=archimate,mindmap   # only the tests whose path contains one of these
gradle vegaJs -Pvega.ignoreFailures             # report, but do not fail the task
gradle vegaJs -Pvega.args="--diff -v"           # more options for the runner (see below)
gradle vegaJs -Pvega.requirePrerequisites      # fail, instead of skipping, when a prerequisite is missing (CI)
```

None of these tasks is part of `gradle build` or `gradle test`: someone who only works on the
Java code needs nothing more than a JDK.

### Prerequisites

| Tool | Needed by | How to get it |
|---|---|---|
| Python 3.9+ | all (the runners) | <https://www.python.org/downloads/> |
| Node.js 18+ | `vegaJs`, `vegaWasm` | <https://nodejs.org/> |
| Playwright and its Chromium | `vegaJs`, `vegaWasm` | `cd tools/browser/checks && npm ci && npx playwright install chromium` |
| CMake | `vegaC` | <https://cmake.org/download/>; on Windows, also the Visual Studio component "C++ CMake tools for Windows" (or set `CMAKE_EXE`) |
| C compiler | `vegaC` | Windows: Visual Studio or its Build Tools, workload "Desktop development with C++" (TeaVM's runtime needs MSVC); Linux: `gcc` or `clang` (`sudo apt install build-essential`); macOS: `xcode-select --install` |

When a prerequisite is missing, the task says which one and how to install it, and is
**skipped**, together with the TeaVM build it depends on: the build does not fail (unless
`-Pvega.requirePrerequisites` is given, as in the CI: see `.github/workflows/vega-engines.yml`).
`gradle vegaCheckPrerequisites` lists them all:

```
Prerequisites of the Vega tests on the other engines:
  [ok]      Python 3.9+            python3 3.13.18
  [ok]      Node.js 18+            node v22.23.5
  [ok]      Playwright + Chromium  playwright 1.63.0, chromium 158.0.8127.88
  [ok]      CMake                  cmake version 3.28.3
  [MISSING] C compiler             -> install a C compiler: gcc or clang (...)

  vegaJs    can run
  vegaWasm  can run
  vegaC     will be SKIPPED (missing: C compiler)
```

The C build is the one of `gradle :plantuml-c:cBuild` (CMake folder `targets/plantuml-c/build/c-build`), which `compilec.bat` also calls.

## Which tests run: the `skip-engines:` key

Every test with a YAML header runs on every engine. A test that cannot pass on some engines
lists them in its header, and is reported as `skipped` there:

```
---
output: svg
skip-engines: c, wasm      # any of: c, js, wasm
---
@startuml
...
```

A name that is not an engine is an `ERROR` (a typo must not silently run the test).
A file without a YAML header is never checked (as on the JVM). The JVM tests ignore this key.

A `FAIL`, `ERROR` or `TIMEOUT` fails the task, unless the test has `allow-failure: true`, or
the run is made with `-Pvega.ignoreFailures` (`--report-only` for the scripts).

## What is checked

| Header | C (`run_vega_c.py`) | JS, Wasm (`run_vega_js.py`) |
|---|---|---|
| `output: svg` | `plantuml --svg-vega` | `renderToString(..., {format: "svg-vega", smetana: true})` |
| `output: pdf` | `plantuml --pdf-vega`, compared byte for byte (ignoring carriage returns) | skipped |
| `output: preproc` | `plantuml --preproc` | `renderToString(..., {format: "preproc"})` |
| `output: utxt`, `atxt` | skipped | the text formats of `renderToString` |
| `dark: true` | `--dark-mode` | `{dark: true}` |
| `decimal: N` | `--decimal N` | `{decimal: N}` |
| other formats, tests that expect an error (`expected-exception`, `expected-error-*`, `expected-status`) | skipped | skipped |

`svg-vega` is the deterministic SVG of the JVM tests (`VegaInputFile`): text measured with
`StringBounderFromWidthTable`, Smetana layout, exporter `TextBlockExporter.exportSvgTo`. The
SVG are compared once both are parsed and pretty-printed, as `SvgCleaner` does for the JVM
(the embedded PNG are compared by their pixels). The other expectations of the header
(`expected-description`, `expected-stderr`...) are not checked.

The C runner also runs every test with `plantuml -tpng`: there is no reference file, it only
checks that the executable does not crash, hang, or write something that is not a PNG
(`png` in `report.json`, "PNG problems" in `summary.txt`). A PNG problem fails the task too.

## The scripts

The Gradle tasks only start them; they also run by hand, from anywhere:

```bash
python3 tools/vega-engines/run_vega_js.py [--engine wasm] [filters...] [-v] [--diff] [--report-only]
python3 tools/vega-engines/run_vega_c.py  [--exe path/to/plantuml] [filters...] [-v] [--diff] [-j 8] [--no-png] [--report-only]
```

- `vega_common.py`: what they share (YAML header, `skip-engines:`, normalisation of the
  outputs, reference file names, statuses).
- `run_vega_c.py`: the C build. Without `--exe`, the executable is looked for in
  `targets/plantuml-c/build/generated/teavm/c/bin` (`plantuml`, or `Release/plantuml.exe`), then at the root of
  the repository (`plantuml.exe`, where `compilec.bat` copies it).
- `run_vega_js.py` and `engine-host.js`: the browser engine. `engine-host.js` starts headless
  Chromium (the Playwright of `tools/browser/checks`) on a page that imports the engine, served
  over http from `targets/plantuml-js/build/generated/teavm/js`, exactly as a real page: the stdlib bundles,
  `themes.js`, `sprites.js`... are fetched from there on demand. The files a test includes with
  a relative path are given by `PLANTUML_FILE_LOADER` from the folder of the test.
- `check-playwright.js`: the check of Playwright and Chromium made by `vegaCheckPrerequisites`.

Everything goes to `build/vega-engines/<engine>/` (emptied at each run, git-ignored), never to
`src/test/resources`, so that it cannot be mixed up with the `vega.json` of the JVM tests:
`summary.txt`, `report.json`, `output/` (what the engine produced, in the folders of the
tests), and with `--diff` one `.diff` per failed test. The C runner also writes
`pdf-diffs.zip` when some PDF differ: the expected and the actual PDF, their diff and the
source of each test, to hand over to whoever investigates.

## Known differences with the JVM (a `FAIL` that is not a bug)

- **Embedded diagrams** (`{{ ... }}`), on every TeaVM engine. On the JVM the inner diagram is
  made apart and put in the SVG of the parent as one
  `<image href="data:image/svg+xml;base64,...">`; in a TeaVM build (`EmbeddedDiagram`, the
  branch of `TeaVM.isTeaVM()`) it is drawn straight into the `UGraphic` of the parent, as
  shapes. The two SVG cannot be the same text. These tests are in `vega/tikz`.
- **Standard library, browser engine.** The `<lib>.min.js` bundles of plantuml-stdlib leave out
  the comment lines of the library, so the line numbers inside it (`data-source-line`) differ
  from the `.spm` files of the JVM. They are not compared for a diagram that uses the standard
  library or a theme (`--keep-source-lines` compares them anyway).
- **File name, browser engine.** The engine is not given the file name of the test:
  `%filename()` and friends differ.
- **Several diagrams, browser engine.** Only the first diagram of the file is rendered.
