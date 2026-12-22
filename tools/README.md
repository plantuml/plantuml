# tools

Scripts and configuration used to build, check and maintain PlantUML. None of it is
shipped. The build targets themselves are in [`targets/`](../targets/README.md).

Folder and file names are in kebab-case.

| Folder | What it is for | Run by |
|---|---|---|
| [`browser/`](browser/) | everything that drives the browser engine (`plantuml.js`) in headless Chromium, with Node.js and Playwright | |
| [`browser/checks/`](browser/checks/README.md) | functional checks of the browser engine: they fail the build when a behaviour is wrong | `browser-test.yml` |
| [`browser/perf-bench/`](browser/perf-bench/README.md) | render-performance benchmark against a reference engine; it never fails a build | `perf-bench.yml` |
| [`browser/lib/`](browser/lib/) | the code shared by `checks/` and `perf-bench/` (HTTP server, page, command line) | |
| [`vega-engines/`](vega-engines/README.md) | the Vega regression tests on the JavaScript, Wasm and C engines | `gradle vegaJs`, `vegaWasm`, `vegaC`, `vega-engines.yml` |
| [`teavm-checks/`](teavm-checks/README.md) | checks run on the output of the TeaVM compiler (no coroutines) | `browser-test.yml`, `teavm-c.yml` |
| [`generators/`](generators/) | programs that write files committed elsewhere in the repository, run by hand when their input changes | by hand |
| [`generators/viz-nowasm/`](generators/viz-nowasm/README.md) | `targets/plantuml-js/nowasm/viz-global-nowasm.js`, Viz.js without WebAssembly | by hand (Node.js) |
| [`generators/font-metrics/`](generators/font-metrics/) | the font metrics tables of the C build (`LiberationSansMetrics`), see [`targets/plantuml-c/README.md`](../targets/plantuml-c/README.md) | by hand (`java File.java`) |
| [`generators/jlatexmath-glyphs/`](generators/jlatexmath-glyphs/) | the glyph outlines of the JLaTeXMath fonts (`glyphs.bin`) and their check | by hand (`java File.java`) |
| [`generators/messages-signature/`](generators/messages-signature/) | the signature of `messages.yaml` | by hand (`java File.java`) |
| [`generators/char-width-table.html`](generators/char-width-table.html) | measures character widths in a browser | by hand (open it in a browser) |
| [`generators/create-sprites.sh`](generators/create-sprites.sh) | turns a folder of SVG or PNG images into PlantUML sprite files | by hand |
| [`clide/lua/`](clide/lua/README.md) | Lua scripts for [clide](https://github.com/plantuml/clide) | by hand, in clide |
| [`clide/stubs/`](clide/stubs/) | sources of the compile-only stubs committed in [`.clide/`](../.clide/README.md) | by hand (`ant`) |
| [`linters/`](linters/README.md) | Super-Linter and Checkstyle configuration | `super-linter.yml`, Gradle |
| [`jdepend/`](jdepend/) | XSL files that turn the JDepend report into HTML and PlantUML | Gradle |
| [`run-all-tests.py`](run-all-tests.py) | runs every test on this machine: JUnit and Checkstyle, Vega on every engine, the browser checks, the TeaVM checks; see [`targets/README.md`](../targets/README.md) | by hand (`python3 tools/run-all-tests.py`) |
| [`dump-ast.py`](dump-ast.py) | dumps CPython's syntax tree, compared with `PyParser`'s | `PyParserTest` |
