#!/usr/bin/env python3
r"""
Runs the browser engine (plantuml.js, or the Wasm GC build plantuml-wasm.js) on the Vega tests.

Vega is the regression harness of PlantUML (src/test/java/test/vega/VegaTest.java): every
.puml file under src/test/resources/vega/ is rendered, and the output is compared with the
reference file stored next to it. tools/vega-c/run_vega_c.py does the same with the C build;
this script does it with the engine that runs in the browser, hosted in headless Chromium by
engine-host.js (one browser for the whole run).

Which tests:
  * by default, only the tests whose YAML header lists the engine in an `engines:` key:
        engines: js, wasm
    These are the tests that must pass on that engine: any failure makes the exit code
    non-zero (unless `allow-failure: true`), so the run can gate a build.
  * with --all, every test with a YAML header: a report of where the engine stands. Only
    the failures of the tests that list the engine change the exit code.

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

Build the engine first:
    gradle teavm          # build/generated/teavm/js/plantuml.js and its companion files
    gradle teavmWasm      # adds plantuml-wasm.js and plantuml.wasm, for --engine wasm

Usage (from anywhere):
    python3 tools/vega-js/run_vega_js.py                      # the tests flagged for js
    python3 tools/vega-js/run_vega_js.py --engine wasm
    python3 tools/vega-js/run_vega_js.py --all archimate -v   # every test whose path contains "archimate"
    python3 tools/vega-js/run_vega_js.py --all --diff

Results go to <repo>/build/vega-js/<engine>/ (git-ignored): report.json, summary.txt, with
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

sys.dont_write_bytecode = True  # no __pycache__ in tools/vega-c
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "vega-c"))
import run_vega_c as vc  # noqa: E402  (shared parsing and normalisation)

REPO_ROOT = vc.REPO_ROOT
VEGA_DIR = vc.VEGA_DIR
HOST_JS = Path(__file__).resolve().parent / "engine-host.js"
DEFAULT_ENGINE_DIR = REPO_ROOT / "build" / "generated" / "teavm" / "js"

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


def engines_of(header):
    """The engines listed by the `engines:` key: "js, wasm" or "[js, wasm]"."""
    value = header.get("engines", "").strip().strip("[]")
    return {token.strip().lower() for token in value.split(",") if token.strip()}


def source_lines(path):
    """The lines of the test after its YAML header, as VegaInputFile gives them to PlantUML."""
    lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
    kept = []
    inside = False
    done = False
    for line in lines:
        if not done and line.strip() == vc.YAML_DELIMITER:
            if inside:
                done = True
            inside = not done
            continue
        if not inside:
            kept.append(line)
    return kept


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
    relative = puml.relative_to(VEGA_DIR).as_posix()
    result = {"file": relative, "status": SKIPPED, "message": "", "duration_ms": 0, "flagged": False}
    header = vc.read_header(puml)
    if header is None:
        result["message"] = "no YAML header: not checked"
        return result
    result["flagged"] = engine in engines_of(header)
    result["allow_failure"] = header.get("allow-failure") == "true"

    formats = vc.output_formats(header)
    supported = [f for f in formats if f in SUPPORTED_FORMATS]
    if not supported:
        result["message"] = "output format not available in the browser engine: " + ", ".join(formats)
        return result
    for key in vc.ERROR_EXPECTATION_KEYS:
        if key in header:
            result["message"] = "test expects an error (%s): not checked" % key
            return result

    options = {"smetana": True}
    if header.get("dark", "").strip() == "true":
        options["dark"] = True
    if "decimal" in header:
        try:
            options["decimal"] = int(header["decimal"].strip())
        except ValueError:
            result["message"] = "bad decimal option: %r" % header["decimal"]
            return result

    lines = source_lines(puml)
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
        else:
            produced = [answer["result"]]
        references = vc.expected_files(puml, extension, len(produced))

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
    parser.add_argument("--all", action="store_true",
                        help="every test with a YAML header, not only those whose `engines:` lists the engine")
    parser.add_argument("--timeout", type=int, default=60, help="seconds per diagram (default: %(default)s)")
    parser.add_argument("--diff", action="store_true", help="write one .diff file per failed test")
    parser.add_argument("--keep-source-lines", action="store_true",
                        help="compare data-source-line even for the diagrams that use the standard library")
    parser.add_argument("-v", "--verbose", action="count", default=0,
                        help="list every test (-vv: also the console of the page)")
    args = parser.parse_args(argv)

    out_dir = REPO_ROOT / "build" / "vega-js" / args.engine
    if out_dir.exists():
        import shutil
        shutil.rmtree(out_dir)
    out_dir.mkdir(parents=True)

    tests = sorted(p for p in VEGA_DIR.rglob("*.puml") if not p.name.startswith(vc.COPY_PREFIX))
    if args.filters:
        tests = [p for p in tests if any(f in p.relative_to(VEGA_DIR).as_posix() for f in args.filters)]
    if not args.all:
        tests = [p for p in tests if args.engine in engines_of(vc.read_header(p) or {})]
    if not tests:
        print("No test to run" + ("" if args.all else
              " (no test lists `%s` in its `engines:` key; --all runs every test)" % args.engine))
        return 0

    print("Engine : %s (%s)" % (args.engine, args.engine_dir))
    print("Tests  : %d%s\n" % (len(tests), "" if args.all else " flagged with engines: %s" % args.engine))
    start = time.time()
    host = EngineHost(args.engine, args.engine_dir, args.timeout, args.verbose)
    results = []
    try:
        for puml in tests:
            result = run_test(host, puml, args.engine, out_dir, args.keep_source_lines)
            results.append(result)
            status = result["status"]
            if args.verbose or (status not in (PASS, SKIPPED)):
                mark = "*" if result["flagged"] else " "
                print("%-8s%s %s %s" % (status.upper(), mark, result["file"], result["message"][:200]))
    finally:
        host.close()

    counts = {}
    for r in results:
        counts[r["status"]] = counts.get(r["status"], 0) + 1
    blocking = [r for r in results if r["flagged"] and not r.get("allow_failure")
                and r["status"] in (FAIL, ERROR, TIMEOUT)]
    summary = ["Engine: %s, %d tests in %.1f s" % (args.engine, len(results), time.time() - start),
               "  " + ", ".join("%s: %d" % (k, counts[k]) for k in sorted(counts)),
               "  flagged tests that fail: %d" % len(blocking)]
    summary += ["    " + r["file"] for r in blocking]
    print("\n" + "\n".join(summary))
    print("\n(* = the test lists this engine in `engines:`)")

    (out_dir / "summary.txt").write_text("\n".join(summary) + "\n", encoding="utf-8")
    (out_dir / "report.json").write_text(json.dumps(
        [{k: v for k, v in r.items() if k != "diff"} for r in results], indent=1), encoding="utf-8")
    if args.diff:
        for r in results:
            if r.get("diff"):
                target = out_dir / "diff" / (r["file"] + ".diff")
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(r["diff"], encoding="utf-8")
    print("Report : %s" % out_dir)
    return 1 if blocking else 0


if __name__ == "__main__":
    sys.exit(main())
