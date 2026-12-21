#!/usr/bin/env python3
r"""
Runs the browser engine (plantuml.js, or the Wasm GC build plantuml-wasm.js) on the Vega tests.

Vega is the regression harness of PlantUML (src/test/java/test/vega/VegaTest.java): every
.puml file under src/test/resources/vega/ is rendered, and the output is compared with the
reference file stored next to it. run_vega_c.py does the same with the C build; this script
does it with the engine that runs in the browser, hosted in headless Chromium by
engine-host.js (one browser for the whole run).

Every test with a YAML header is run, unless its header lists the engine in `skip-engines:`
(`skip-engines: js, wasm`). Any FAIL, ERROR or TIMEOUT (without `allow-failure: true`) makes
the exit code 1, unless --report-only is given.

What is checked, per test file (the YAML header gives the formats, as for the JVM):
  * output: svg      -> renderToString(..., {format: "svg-vega", smetana: true}): the same
                        deterministic SVG as the JVM tests (StringBounderFromWidthTable, Smetana,
                        TextBlockExporter.exportSvgTo), compared after the same XML normalisation
                        as run_vega_c.py with <name>.svg / <name>-N.svg. `dark: true` and
                        `decimal: N` are passed on.
  * output: utxt, atxt, preproc -> the text formats of renderToString, compared with
                        <name>.utxt / <name>.atxt / <name>.preproc
  * any other format, or a test that expects an error: reported as "skipped".
The other expectations of the YAML header (expected-description, expected-stderr...) are not
checked. Unlike the JVM tests, the engine is not given the file name of the test
(%filename() and friends differ).

Usually started by Gradle (gradle vegaJs, gradle vegaWasm build the engine first). By hand,
after `gradle :plantuml-js:jsBuild` (or `gradle :plantuml-js:wasmBuild` for --engine wasm):
    python3 tools/vega-engines/run_vega_js.py
    python3 tools/vega-engines/run_vega_js.py --engine wasm
    python3 tools/vega-engines/run_vega_js.py archimate -v --diff   # paths containing "archimate"

Results go to <repo>/build/vega-engines/<engine>/ (git-ignored): report.json, summary.txt, with
--diff one .diff file per failed test, and output/ with what the engine produced.
"""

import argparse
import json
import re
import subprocess
import sys
import threading
import time
import xml.etree.ElementTree as ET
from pathlib import Path

sys.dont_write_bytecode = True  # no __pycache__ in tools/vega-engines
import vega_common as vc  # noqa: E402  (shared parsing and normalisation)

REPO_ROOT = vc.REPO_ROOT
VEGA_DIR = vc.VEGA_DIR
HOST_JS = Path(__file__).resolve().parent / "engine-host.js"
DEFAULT_ENGINE_DIR = REPO_ROOT / "targets" / "plantuml-js" / "build" / "generated" / "teavm" / "js"

# output format of the YAML header -> (renderToString format, extension of the reference file)
SUPPORTED_FORMATS = {
    "svg": ("svg-vega", ".svg"),
    "utxt": ("utxt", ".utxt"),
    "atxt": ("atxt", ".atxt"),
    "preproc": ("preproc", ".preproc"),
}

PASS, FAIL, ERROR, TIMEOUT, SKIPPED = vc.PASS, vc.FAIL, vc.ERROR, vc.TIMEOUT, vc.SKIPPED

# A diagram that uses the standard library (or a bundled theme). The browser engine reads the
# library from the <lib>.min.js bundles of plantuml-stdlib, which leave out the comment lines:
# the line numbers inside the library (data-source-line) are not those of the .spm files of the
# JVM, so they are not compared for such a diagram (unless --keep-source-lines).
USES_STDLIB = re.compile(r"^\s*(!include(_many|_once)?\s*<|!import\s*<|!theme\b)", re.MULTILINE)
SOURCE_LINE = re.compile(r' data-source-line="[^"]*"')


class EngineHost:
    """engine-host.js, started once: one request, one answer, in order."""

    def __init__(self, engine, engine_dir, timeout, verbose):
        command = ["node", str(HOST_JS), "dir=" + str(engine_dir), "engine=" + engine,
                   "timeout=%d" % (timeout * 1000)]
        self.proc = subprocess.Popen(command, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                                     stderr=subprocess.PIPE, text=True, encoding="utf-8", bufsize=1)
        self.stderr = []
        self.verbose = verbose
        threading.Thread(target=self._drain_stderr, daemon=True).start()
        self.next_id = 0
        first = self._read()
        if not first or not first.get("ready"):
            raise RuntimeError("the engine host did not start:\n" + "".join(self.stderr[-30:]))

    def _drain_stderr(self):
        for line in self.proc.stderr:
            self.stderr.append(line)
            if self.verbose > 1:
                sys.stderr.write(line)

    def _read(self):
        line = self.proc.stdout.readline()
        return json.loads(line) if line else None

    def render(self, lines, directory, options):
        self.next_id += 1
        request = {"id": self.next_id, "lines": lines, "dir": str(directory), "options": options}
        self.proc.stdin.write(json.dumps(request) + "\n")
        self.proc.stdin.flush()
        answer = self._read()
        if answer is None:
            raise RuntimeError("the engine host stopped:\n" + "".join(self.stderr[-30:]))
        return answer

    def close(self):
        try:
            self.proc.stdin.close()
            self.proc.wait(timeout=30)
        except Exception:
            self.proc.kill()


def run_test(host, puml, engine, out_dir, keep_source_lines=False):
    result, header, supported = vc.check_header(puml, engine, SUPPORTED_FORMATS)
    if header is None:
        return result
    relative = result["file"]

    # freshDiagramType: the tests run one after the other in the same page, and the
    # engine would first try the type of the previous diagram (a source of packages
    # alone is then a description diagram after a description diagram, where the JVM
    # makes it a class diagram)
    options = {"smetana": True, "freshDiagramType": True}
    if vc.is_dark(header):
        options["dark"] = True
    try:
        decimal = vc.decimal_of(header)
    except ValueError:
        result["message"] = "bad decimal option: %r" % header["decimal"]
        return result
    if decimal is not None:
        options["decimal"] = decimal

    lines = vc.source_lines(puml)
    ignore_source_lines = keep_source_lines is False and USES_STDLIB.search("\n".join(lines)) is not None
    if ignore_source_lines:
        result["note"] = "data-source-line not compared (standard library)"
    start = time.time()
    problems, diffs, checked = [], [], 0
    for fmt in supported:
        js_format, extension = SUPPORTED_FORMATS[fmt]
        answer = host.render(lines, puml.parent, dict(options, format=js_format))
        if not answer.get("ok") and "Unsupported diagram type for svg-vega" in answer.get("error", ""):
            # LaTeX and math diagrams: the browser draws them in its own way, there is no
            # deterministic SVG to compare
            result["message"] = "[%s] %s" % (fmt, answer["error"][answer["error"].find("Unsupported"):])
            return result
        if not answer.get("ok"):
            status = TIMEOUT if answer.get("timeout") else ERROR
            result.update(status=status, message="[%s] %s" % (fmt, answer.get("error", "")[:500]),
                          duration_ms=int((time.time() - start) * 1000))
            return result

        if fmt == "svg":
            produced = json.loads(answer["result"])["images"]
            references = vc.expected_files(puml, extension, len(produced))
        else:
            references = vc.text_references(puml, extension)
            produced = [answer["result"]] * len(references)

        target = out_dir / "output" / Path(relative).parent
        target.mkdir(parents=True, exist_ok=True)
        for actual_text, reference in zip(produced, references):
            (target / reference.name).write_text(actual_text, encoding="utf-8", newline="\n")
            if not reference.exists():
                problems.append("[%s] no reference file %s" % (fmt, reference.name))
                continue
            expected_bytes = reference.read_bytes()
            try:
                if fmt == "svg":
                    expected_text = expected_bytes.decode("utf-8", errors="replace")
                    if ignore_source_lines:
                        actual_text = SOURCE_LINE.sub("", actual_text)
                        expected_text = SOURCE_LINE.sub("", expected_text)
                    actual, expected = vc.normalise_svg(actual_text), vc.normalise_svg(expected_text)
                else:
                    actual, expected = vc.normalise_text(actual_text), vc.normalise_text(expected_bytes)
            except ET.ParseError as e:
                problems.append("[%s] XML not well-formed for %s: %s" % (fmt, reference.name, e))
                continue
            checked += 1
            if actual != expected:
                problems.append("[%s] output differs from %s" % (fmt, reference.name))
                diffs.append(vc.unified_diff(expected, actual, reference.name))

    result["duration_ms"] = int((time.time() - start) * 1000)
    if problems:
        result.update(status=FAIL, message="; ".join(problems), diff="\n".join(diffs))
    elif checked:
        result["status"] = PASS
    else:
        result["message"] = "nothing compared"
    return result


def main(argv=None):
    parser = argparse.ArgumentParser(description="Runs the browser engine on the Vega tests.")
    parser.add_argument("filters", nargs="*", help="only the tests whose path contains one of these")
    parser.add_argument("--engine", choices=("js", "wasm"), default="js")
    parser.add_argument("--engine-dir", type=Path, default=DEFAULT_ENGINE_DIR,
                        help="folder of plantuml.js and its companion files (default: %(default)s)")
    parser.add_argument("--timeout", type=int, default=60, help="seconds per diagram (default: %(default)s)")
    parser.add_argument("--diff", action="store_true", help="write one .diff file per failed test")
    parser.add_argument("--report-only", action="store_true",
                        help="exit code 0 even when tests fail (default: 1 on any FAIL, ERROR or TIMEOUT)")
    parser.add_argument("--keep-source-lines", action="store_true",
                        help="compare data-source-line even for the diagrams that use the standard library")
    parser.add_argument("-v", "--verbose", action="count", default=0,
                        help="list every test (-vv: also the console of the page)")
    args = parser.parse_args(argv)

    out_dir = REPO_ROOT / "build" / "vega-engines" / args.engine
    if out_dir.exists():
        import shutil
        shutil.rmtree(out_dir)
    out_dir.mkdir(parents=True)

    tests = vc.list_tests(args.filters)
    if not tests:
        print("No test to run")
        return 0

    print("Engine : %s (%s)" % (args.engine, args.engine_dir))
    print("Tests  : %d\n" % len(tests))
    start = time.time()
    host = EngineHost(args.engine, args.engine_dir, args.timeout, args.verbose)
    results = []
    try:
        for done, puml in enumerate(tests, 1):
            try:
                result = run_test(host, puml, args.engine, out_dir, args.keep_source_lines)
            except Exception as e:  # the host died: report the test, and go on with a fresh host
                result = {"file": puml.relative_to(VEGA_DIR).as_posix(), "status": ERROR,
                          "message": "engine host: %s" % str(e).strip()[:500], "duration_ms": 0}
                host.close()
                host = EngineHost(args.engine, args.engine_dir, args.timeout, args.verbose)
            results.append(result)
            status = result["status"]
            if args.verbose or (status not in (PASS, SKIPPED)):
                print("%-8s %s %s" % (status.upper(), result["file"], result["message"][:200]))
            if done % 200 == 0:
                print("... %d / %d" % (done, len(tests)))
    finally:
        host.close()

    blocking = [r for r in results if vc.is_blocking(r)]
    title = "VEGA (%s build) SUMMARY" % ("JS" if args.engine == "js" else "Wasm")
    summary = vc.summary_head(title, results)
    summary += vc.summary_tail(vc.count_generated_files(out_dir / "output"), blocking, args.report_only,
                               time.time() - start)
    summary += [""] + vc.failure_lines(results)
    print("\n" + "\n".join(summary))

    (out_dir / "summary.txt").write_text("\n".join(summary), encoding="utf-8")
    (out_dir / "report.json").write_text(json.dumps(
        [{k: v for k, v in r.items() if k != "diff"} for r in results], indent=1), encoding="utf-8")
    if args.diff:
        for r in results:
            if r.get("diff"):
                target = out_dir / "diff" / (r["file"] + ".diff")
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(r["diff"], encoding="utf-8")
    print("Report : %s" % out_dir)
    return 1 if blocking and not args.report_only else 0


if __name__ == "__main__":
    sys.exit(main())
