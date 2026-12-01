# `tools/vega-js` — the Vega tests on the browser engine

`run_vega_js.py` runs the Vega tests (`src/test/resources/vega/**`) on the engine that runs in
the browser: `plantuml.js` (TeaVM JavaScript), or `plantuml-wasm.js` (TeaVM Wasm GC). It is the
counterpart of [`tools/vega-c/run_vega_c.py`](../vega-c/run_vega_c.py) for the C build, and
reuses its parsing of the YAML header and its normalisation of the SVG.

## How it works

- `engine-host.js` starts headless Chromium (the Playwright pre-installed for
  `tools/browser-test`) on a page that imports the engine, served over http from
  `build/generated/teavm/js`, exactly as a real page: the stdlib bundles, `themes.js`,
  `sprites.js`... are fetched from there on demand. The files a test includes with a relative
  path are delivered by `PLANTUML_FILE_LOADER` from the folder of the test.
- `run_vega_js.py` sends it the diagrams, one at a time, and compares the output with the
  reference files of the JVM tests.
- An SVG is produced by `renderToString(lines, ..., {format: "svg-vega", smetana: true})`:
  the same deterministic SVG as the JVM tests (`VegaInputFile`) and the C build
  (`--svg-vega`): text measured with `StringBounderFromWidthTable`, not with the fonts of the
  browser, Smetana layout (`TitledDiagram.FORCE_SMETANA`) and the exporter
  `TextBlockExporter.exportSvgTo`. `dark: true` and `decimal: N` are passed on. The text
  formats `utxt`, `atxt` and `preproc` use the existing formats of `renderToString`.

## Choosing the tests: the `engines:` key

A test lists, in its YAML header, the engines on which it **must** pass:

```
---
output: svg
engines: js, wasm
---
@startuml
...
```

By default only these tests are run, and any failure among them makes the exit code non-zero
(except with `allow-failure: true`): the run can gate a build. `--all` runs every test with a
YAML header, to see where the engine stands; only the flagged tests change the exit code.

## Usage

```bash
gradle teavm                                   # build/generated/teavm/js
gradle teavmWasm                               # adds plantuml-wasm.js, for --engine wasm
python3 tools/vega-js/run_vega_js.py           # the tests flagged with engines: js
python3 tools/vega-js/run_vega_js.py --engine wasm
python3 tools/vega-js/run_vega_js.py --all archimate -v --diff
```

Results go to `build/vega-js/<engine>/`: `summary.txt`, `report.json`, `output/` (what the
engine produced, in the folders of the tests) and, with `--diff`, `diff/`.

## Known differences with the JVM

- The `<lib>.min.js` bundles of plantuml-stdlib leave out the comment lines of the library, so
  the line numbers inside it (`data-source-line`) differ from the `.spm` files of the JVM. They
  are not compared for a diagram that uses the standard library or a theme
  (`--keep-source-lines` compares them anyway).
- The engine is not given the file name of the test: `%filename()` and friends differ.
- Only the first diagram of the file is rendered, and the other expectations of the header
  (`expected-description`, `expected-stderr`, errors...) are not checked: such tests are
  reported as skipped.
