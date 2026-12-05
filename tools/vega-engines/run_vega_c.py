#!/usr/bin/env python3
r"""
Runs the native executable of the C build (TeaVM Java -> C) on the Vega tests.

Vega is the regression harness of PlantUML (src/test/java/test/vega/VegaTest.java):
every .puml file under src/test/resources/vega/ is rendered, and the output is
compared with the reference file stored next to it (hello.puml -> hello.svg).
This script does the same with the C executable instead of the JVM.

Every test with a YAML header is run, unless its header lists `c` in `skip-engines:`.
Any FAIL, ERROR or TIMEOUT (without `allow-failure: true`), or a PNG problem, makes the
exit code 1, unless --report-only is given.

What is checked, per test file:
  * output: svg      -> `plantuml --svg-vega`, compared (XML-normalised, as SvgCleaner
                        does in the Java tests) with <name>.svg / <name>-N.svg
                        (with a `decimal: N` key, `--decimal N` is added: the number of
                        decimals of the numbers of the SVG, as on the JVM; with a
                        `dark: true` key, `--dark-mode` is added)
  * output: preproc  -> `plantuml --preproc`, compared with <name>.preproc
  * output: pdf      -> `plantuml --pdf-vega` (deterministic PDF: fixed dates and /ID, no
                        compression), compared byte for byte with <name>.pdf / <name>-N.pdf
  * a file without a YAML header, any other output format, or a test that expects an error
    (expected-exception, expected-error-*, expected-status): reported as "skipped".
The other expectations of the YAML header (expected-description, expected-stderr,
expected-image-count...) are not checked.

Every test is also run with `plantuml -tpng`: there is no reference file, it only checks
that the executable does not crash, hang, or write something that is not a PNG file.

Usually started by Gradle (gradle vegaC builds the executable first). By hand:
    python3 tools/vega-engines/run_vega_c.py                     # all the tests
    python3 tools/vega-engines/run_vega_c.py mindmap -v          # paths containing "mindmap"
    python3 tools/vega-engines/run_vega_c.py --exe path/to/plantuml -j 8 --diff

Results go to <repo>/build/vega-engines/c/ (git-ignored): report.json, summary.txt,
with --diff one .diff file per failed test, and output/ with the files the executable
wrote (svg, png...), in the same folders as the tests.
"""

import argparse
import concurrent.futures
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path

sys.dont_write_bytecode = True  # no __pycache__ in tools/vega-engines
import vega_common as vc  # noqa: E402
from vega_common import PASS, FAIL, ERROR, TIMEOUT, SKIPPED  # noqa: E402

REPO_ROOT = vc.REPO_ROOT
VEGA_DIR = vc.VEGA_DIR
OUT_DIR = REPO_ROOT / "build" / "vega-engines" / "c"
ENGINE = "c"

# output format of the YAML header -> (command line flags, extension of the produced
# and of the reference file)
SUPPORTED_FORMATS = {
    "svg": (["--svg-vega"], ".svg"),
    "preproc": (["--preproc"], ".preproc"),
    "pdf": (["--pdf-vega"], ".pdf"),
}

# Result of the PNG run (which only checks that the executable does not crash)
PNG_OK, PNG_CRASH, PNG_TIMEOUT, PNG_NO_OUTPUT, PNG_INVALID = "ok", "crash", "timeout", "no-output", "invalid"
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"


def write_source_copy(path):
    """Writes next to the test a copy without the YAML header, and returns its path.

    The Java tests give PlantUML only the lines after the header (VegaInputFile.parse),
    so the line numbers of the output (data-source-line) start at 1. The copy is in
    the same folder as the test, so that the relative !include keep working.
    """
    copy = path.with_name(vc.COPY_PREFIX + path.name)
    copy.write_text("\n".join(vc.source_lines(path)) + "\n", encoding="utf-8", newline="\n")
    return copy


def produced_files(outdir, puml, extension):
    """The files written by the executable: name.svg, then name_001.svg, ..."""
    stem = puml.stem
    first = outdir / (stem + extension)
    others = sorted(p for p in outdir.glob(stem + "_*" + extension))
    found = ([first] if first.exists() else []) + others
    if found:
        return found
    # "@startuml foo" names the output "foo", not after the file (the %xargs() tests
    # of vega/python/puml): the folder is private to the test, so whatever it holds is its output
    return sorted(p for p in outdir.glob("*" + extension) if p.is_file())



def keep_files(outdir, relative):
    """Copies what the executable wrote to <out>/output/<folder of the test>/.

    The executable writes in a private folder per test, so that two tests of the
    same folder (foo.puml and foo_bar.puml) cannot be mixed up; the files are
    copied from there once the run is over.
    """
    target = OUT_DIR / "output" / Path(relative).parent
    for produced in outdir.iterdir():
        if produced.is_file():
            target.mkdir(parents=True, exist_ok=True)
            name = produced.name[len(vc.COPY_PREFIX):] if produced.name.startswith(vc.COPY_PREFIX) else produced.name
            shutil.copyfile(produced, target / name)


def run_png(puml, exe, timeout, workdir, relative):
    """Runs `plantuml.exe -tpng`: there is no reference file, the only question is
    whether it crashes, hangs, or writes something that is not a PNG file."""
    outdir = Path(tempfile.mkdtemp(prefix="vega-c-", dir=workdir))
    try:
        command = [str(exe), "-tpng", "-o", str(outdir), str(puml)]
        try:
            proc = subprocess.run(command, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE,
                                  stderr=subprocess.PIPE, timeout=timeout, cwd=str(puml.parent))
        except subprocess.TimeoutExpired:
            return {"status": PNG_TIMEOUT, "message": "no answer after %ss" % timeout}
        stderr = proc.stderr.decode("utf-8", errors="replace").strip()
        if proc.returncode < 0 or proc.returncode > 255:
            return {"status": PNG_CRASH, "message": "exit code %d %s" % (proc.returncode, stderr[:300])}
        produced = produced_files(outdir, puml, ".png")
        if not produced:
            return {"status": PNG_NO_OUTPUT, "message": "exit code %d %s" % (proc.returncode, stderr[:300])}
        for png in produced:
            if not png.read_bytes().startswith(PNG_SIGNATURE):
                return {"status": PNG_INVALID, "message": "%s is not a PNG file" % png.name}
        return {"status": PNG_OK, "message": ""}
    finally:
        keep_files(outdir, relative)
        shutil.rmtree(outdir, ignore_errors=True)


def run_one(puml, exe, timeout, workdir, with_png):
    result = run_checks(puml, exe, timeout, workdir)
    if result["message"].startswith("skip-engines:"):
        return result  # left out on this engine: no PNG either (it may crash or hang)
    if with_png:
        result["png"] = run_png(puml, exe, timeout, workdir, result["file"])
    return result



def run_checks(puml, exe, timeout, workdir):
    result, header, supported = vc.check_header(puml, ENGINE, SUPPORTED_FORMATS, VEGA_DIR)
    if header is None:
        return result
    relative = result["file"]
    svg_flags = []
    try:
        # the number of decimals of the SVG (the "decimal:" key of the JVM tests): --decimal N
        decimal = vc.decimal_of(header)
    except ValueError:
        result["message"] = "bad decimal option: %r" % header["decimal"]
        return result
    if decimal is not None:
        svg_flags = ["--decimal", str(decimal)]
    if vc.is_dark(header):
        # the "dark: true" key of the JVM tests: --dark-mode (ColorMapper.DARK_MODE)
        svg_flags = list(svg_flags) + ["--dark-mode"]

    source = write_source_copy(puml)
    try:
        return check_formats(puml, source, supported, exe, timeout, workdir, relative, result, svg_flags)
    finally:
        source.unlink()


def check_formats(puml, source, supported, exe, timeout, workdir, relative, result, svg_flags=()):
    start = time.time()
    problems = []
    diffs = []
    checked = 0
    for fmt in supported:
        flags, extension = SUPPORTED_FORMATS[fmt]
        outdir = Path(tempfile.mkdtemp(prefix="vega-c-", dir=workdir))
        try:
            command = [str(exe)] + flags + (list(svg_flags) if fmt == "svg" else []) + ["-o", str(outdir), str(source)]
            try:
                proc = subprocess.run(command, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE,
                                      stderr=subprocess.PIPE, timeout=timeout, cwd=str(puml.parent))
            except subprocess.TimeoutExpired:
                result["status"] = TIMEOUT
                result["message"] = "[%s] no answer after %ss" % (fmt, timeout)
                result["duration_ms"] = int((time.time() - start) * 1000)
                return result

            produced = produced_files(outdir, source, extension)
            stderr = proc.stderr.decode("utf-8", errors="replace").strip()
            if proc.returncode < 0 or proc.returncode > 255:
                # a crash: a signal, or an NTSTATUS code such as 0xC0000005 on Windows
                result["status"] = ERROR
                result["message"] = "[%s] crashed, exit code %d %s" % (fmt, proc.returncode, stderr[:300])
                result["duration_ms"] = int((time.time() - start) * 1000)
                return result
            if not produced:
                problems.append("[%s] no output file written (exit code %d) %s" % (fmt, proc.returncode, stderr[:300]))
                continue

            references = vc.expected_files(puml, extension, len(produced))
            for actual_file, reference in zip(produced, references):
                if not reference.exists():
                    problems.append("[%s] no reference file %s" % (fmt, reference.name))
                    continue
                actual_bytes = actual_file.read_bytes()
                expected_bytes = reference.read_bytes()
                try:
                    if fmt == "svg":
                        actual = vc.normalise_svg(actual_bytes)
                        expected = vc.normalise_svg(expected_bytes)
                    elif fmt == "pdf":
                        actual = vc.normalise_pdf(actual_bytes)
                        expected = vc.normalise_pdf(expected_bytes)
                    else:
                        actual = vc.normalise_text(actual_bytes)
                        expected = vc.normalise_text(expected_bytes)
                except ET.ParseError as e:
                    problems.append("[%s] XML not well-formed in %s: %s" % (fmt, actual_file.name, e))
                    continue
                checked += 1
                if actual != expected:
                    problems.append("[%s] output differs from %s" % (fmt, reference.name))
                    diffs.append(vc.unified_diff(expected, actual, reference.name))
                    if not actual_bytes:
                        problems[-1] += " (empty file) " + stderr[:200]
                    if fmt == "pdf":  # kept for the zip of the PDF that differ (see write_pdf_zip)
                        result.setdefault("pdf_failures", []).append(
                            {"name": reference.name, "expected": expected_bytes, "actual": actual_bytes,
                             "diff": diffs[-1], "stderr": stderr})
        finally:
            keep_files(outdir, relative)
            shutil.rmtree(outdir, ignore_errors=True)

    result["duration_ms"] = int((time.time() - start) * 1000)
    if problems:
        result["status"] = FAIL
        result["message"] = "; ".join(problems)
        result["diff"] = "\n".join(diffs)
    elif checked:
        result["status"] = PASS
    else:
        result["message"] = "nothing compared"
    return result


# ---------------------------------------------------------------------------
# Zip of the PDF that differ
# ---------------------------------------------------------------------------

def count_generated_files(output_dir):
    """Number of files written by the executable, by extension (.pdf, .svg, .png...)."""
    counts = {}
    if output_dir.is_dir():
        for produced in output_dir.rglob("*"):
            if produced.is_file():
                extension = produced.suffix.lower() or "(none)"
                counts[extension] = counts.get(extension, 0) + 1
    return dict(sorted(counts.items()))


def write_pdf_zip(results, exe, target):
    """Writes a zip with, for every PDF that differs from its reference: the expected and
    the actual PDF, their diff, and the source of the test. Meant to be handed over to
    whoever investigates (the PDF are not compressed, so they are readable as text).
    Returns the number of PDF in the zip (the file is not written if there is none)."""
    failed = [(r, f) for r in results for f in r.get("pdf_failures", [])]
    if not failed:
        return 0
    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as archive:
        archive.writestr("README.txt",
                         "PDF produced by the C build (%s, --pdf-vega) that differ from the reference\n"
                         "files of src/test/resources/vega (made by the JVM tests).\n"
                         "For each one: <name>.expected.pdf (reference), <name>.actual.pdf (C build),\n"
                         "<name>.diff (unified diff, the PDF are not compressed), <name>.stderr.txt (what the\n"
                         "executable wrote on stderr) and the test <name>.puml.\n"
                         % exe.name)
        sources = set()
        for result, failure in failed:
            folder = Path(result["file"]).parent.as_posix()
            stem = failure["name"][:-len(".pdf")]
            base = stem if folder in ("", ".") else folder + "/" + stem
            archive.writestr(base + ".expected.pdf", failure["expected"])
            archive.writestr(base + ".actual.pdf", failure["actual"])
            archive.writestr(base + ".diff", failure["diff"])
            archive.writestr(base + ".stderr.txt", failure["stderr"])
            test = VEGA_DIR / result["file"]
            if result["file"] not in sources and test.is_file():
                sources.add(result["file"])
                archive.write(test, result["file"])
    return len(failed)


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def find_exe(requested):
    """The executable: --exe, else the one CMake wrote in build/generated/teavm/c/bin
    (bin/plantuml with make or Ninja, bin/Release/plantuml.exe with Visual Studio), else
    the one compilec.bat copies to the root of the repository."""
    if requested:
        exe = Path(requested)
        return exe if exe.is_file() else None
    bin_dir = REPO_ROOT / "build" / "generated" / "teavm" / "c" / "bin"
    candidates = [bin_dir / "plantuml", bin_dir / "plantuml.exe", bin_dir / "Release" / "plantuml.exe"]
    candidates += [REPO_ROOT / "plantuml.exe"]
    for candidate in candidates:
        if candidate.is_file():
            return candidate
    return None


def main(argv=None):
    global VEGA_DIR, OUT_DIR
    parser = argparse.ArgumentParser(description="Runs the executable of the C build on the Vega tests.")
    parser.add_argument("filters", nargs="*",
                        help="only the tests whose path (relative to the vega folder) contains one of these strings")
    parser.add_argument("--exe", help="path of the executable (default: build/generated/teavm/c/bin, "
                        "then plantuml.exe at the root of the repository, as compilec.bat puts it)")
    parser.add_argument("--vega-dir", default=str(VEGA_DIR), help="folder of the tests (default: %(default)s)")
    parser.add_argument("-j", "--jobs", type=int, default=os.cpu_count() or 1, help="parallel runs (default: %(default)s)")
    parser.add_argument("--timeout", type=float, default=60, help="seconds per test and per format (default: %(default)s)")
    parser.add_argument("--diff", action="store_true", help="write a .diff file for each failed test")
    parser.add_argument("--out", default=str(OUT_DIR), help="folder of the reports (default: %(default)s)")
    parser.add_argument("--no-png", action="store_true", help="do not run the PNG generation")
    parser.add_argument("--report-only", action="store_true",
                        help="exit code 0 even when tests fail (default: 1 on any FAIL, ERROR, TIMEOUT or PNG problem)")
    parser.add_argument("-v", "--verbose", action="store_true",
                        help="also show the PASS and SKIPPED lines (default: only FAIL, ERROR and TIMEOUT)")
    args = parser.parse_args(argv)

    VEGA_DIR = Path(args.vega_dir).resolve()
    OUT_DIR = Path(args.out).resolve()

    exe = find_exe(args.exe)
    if exe is None:
        print("Executable of the C build not found: run `gradle vegaC` (or compilec.bat), or pass --exe <path>",
              file=sys.stderr)
        return 2
    exe = exe.resolve()

    files = vc.list_tests(args.filters, VEGA_DIR)
    if not files:
        print("No .puml file found in %s" % VEGA_DIR, file=sys.stderr)
        return 2

    if OUT_DIR.exists():
        shutil.rmtree(OUT_DIR, ignore_errors=True)
    OUT_DIR.mkdir(parents=True)
    workdir = Path(tempfile.mkdtemp(prefix="vega-c-work-"))

    print("Executable: %s" % exe)
    print("Tests:      %d (in %s), %d parallel" % (len(files), VEGA_DIR, args.jobs))

    results = []
    started = time.time()
    try:
        with concurrent.futures.ThreadPoolExecutor(max_workers=max(1, args.jobs)) as pool:
            futures = {pool.submit(run_one, f, exe, args.timeout, workdir, not args.no_png): f for f in files}
            for done, future in enumerate(concurrent.futures.as_completed(futures), 1):
                try:
                    result = future.result()
                except Exception as e:  # a bug of this script must not stop the whole run
                    puml = futures[future]
                    result = {"file": puml.relative_to(VEGA_DIR).as_posix(), "status": ERROR,
                              "message": "script error: %r" % e, "duration_ms": 0}
                results.append(result)
                if args.verbose or result["status"] not in (PASS, SKIPPED):
                    print("%-8s %s  %s" % (result["status"].upper(), result["file"], result["message"][:160]))
                if done % 100 == 0:
                    print("... %d / %d" % (done, len(files)))
    finally:
        shutil.rmtree(workdir, ignore_errors=True)

    results.sort(key=lambda r: r["file"])
    counts = {s: sum(1 for r in results if r["status"] == s) for s in (PASS, FAIL, ERROR, TIMEOUT, SKIPPED)}

    png_labels = (PNG_OK, PNG_CRASH, PNG_TIMEOUT, PNG_NO_OUTPUT, PNG_INVALID)
    png_counts = {s: sum(1 for r in results if r.get("png", {}).get("status") == s) for s in png_labels}
    png_bad = [r for r in results if r.get("png", {}).get("status", PNG_OK) != PNG_OK]
    blocking = [r for r in results if vc.is_blocking(r)]
    blocking += [r for r in png_bad if r not in blocking and not r.get("allow_failure")]

    if args.diff:
        for r in results:
            if r.get("diff"):
                target = OUT_DIR / "diffs" / (r["file"] + ".diff")
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(r["diff"], encoding="utf-8")
    generated = count_generated_files(OUT_DIR / "output")
    pdf_zip = OUT_DIR / "pdf-diffs.zip"
    pdf_zip_count = write_pdf_zip(results, exe, pdf_zip)
    for r in results:
        r.pop("diff", None)
        r.pop("pdf_failures", None)

    report = {"executable": str(exe), "summary": dict(counts, total=len(results)),
              "png": png_counts, "generated_files": generated, "tests": results}
    (OUT_DIR / "report.json").write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")

    lines = [
        "VEGA (C build) SUMMARY",
        "  Total:    %d" % len(results),
        "  Passed:   %d" % counts[PASS],
        "  Failed:   %d" % counts[FAIL],
        "  Crashed:  %d" % counts[ERROR],
        "  Timeout:  %d" % counts[TIMEOUT],
        "  Skipped:  %d" % counts[SKIPPED],
    ]
    if not args.no_png:
        lines += [
            "PNG (only checks that the executable does not crash):",
            "  Written:   %d" % png_counts[PNG_OK],
            "  Crashed:   %d" % png_counts[PNG_CRASH],
            "  Timeout:   %d" % png_counts[PNG_TIMEOUT],
            "  No output: %d" % png_counts[PNG_NO_OUTPUT],
            "  Not a PNG: %d" % png_counts[PNG_INVALID],
        ]
    lines += ["", "Files generated: " + (", ".join("%s: %d" % item for item in generated.items()) or "none")]
    if pdf_zip_count:
        lines += ["PDF that differ: %d, in %s" % (pdf_zip_count, pdf_zip.name)]
    lines += ["", "Blocking failures: %d%s" % (len(blocking), " (--report-only: not counted)" if args.report_only else "")]
    lines += ["", "Time: %.1fs" % (time.time() - started)]
    head = len(lines)
    lines.append("")
    for label, status in (("Passed", PASS), ("Failed", FAIL), ("Crashed", ERROR), ("Timeout", TIMEOUT)):
        selected = [r for r in results if r["status"] == status]
        if selected:
            lines.append("%s:" % label)
            lines += ["  - %s%s" % (r["file"], "" if status == PASS else "  " + r["message"][:120]) for r in selected]
            lines.append("")
    if png_bad:
        lines.append("PNG problems:")
        lines += ["  - %s  [%s] %s" % (r["file"], r["png"]["status"], r["png"]["message"][:120]) for r in png_bad]
        lines.append("")
    (OUT_DIR / "summary.txt").write_text("\n".join(lines), encoding="utf-8")

    print()
    print("\n".join(lines[:head]))
    print("Reports: %s%s" % (OUT_DIR, "" if args.verbose else "  (-v: also list the PASS and SKIPPED)"))
    if pdf_zip_count:
        print("PDF that differ (%d): %s" % (pdf_zip_count, pdf_zip))
    return 1 if blocking and not args.report_only else 0


if __name__ == "__main__":
    sys.exit(main())
