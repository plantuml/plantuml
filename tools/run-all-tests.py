#!/usr/bin/env python3
"""Run every test of PlantUML on this machine, one step after the other, and sum up.

Usage, from anywhere (the script finds the repository root from its own place):

    python3 tools/run-all-tests.py                 # everything
    python3 tools/run-all-tests.py --quick         # Vega on the engines: mindmap tests only
    python3 tools/run-all-tests.py --only vega-engines,browser
    python3 tools/run-all-tests.py --skip java
    python3 tools/run-all-tests.py --install       # also install what npm can (Playwright...)
    python3 tools/run-all-tests.py --list          # the steps, and stop

On Windows, `python` instead of `python3`. Python 3.9+, standard library only.

The steps (see targets/README.md):

    java          gradlew check: every JUnit test (Vega on the JVM included) and Checkstyle
    vega-engines  gradlew vegaEngines --continue: Vega on the JS, Wasm and C engines
    browser       the checks of the browser engine in headless Chromium (tools/browser/checks),
                  on the MIT npm package (gradlew :plantuml-mit:npmPackage)
    teavm-checks  no coroutines in the output of TeaVM (tools/teavm-checks), JS and C

A step whose prerequisites are missing is SKIPPED and says what to install: it does not
fail the run. Every step runs even if an earlier one failed; the exit code is 1 when at
least one failed. The output of each step is also written to build/run-all-tests/<step>.log.

The Vega tests rewrite vega.json, vega-summary.txt and vega-summary.md: when they had no
local change before the run, they are restored at the end (--keep-vega-files to keep them).
"""

import argparse
import os
import shutil
import subprocess
import sys
import time
from pathlib import Path

sys.dont_write_bytecode = True

ROOT = Path(__file__).resolve().parent.parent
IS_WINDOWS = os.name == "nt"
LOG_DIR = ROOT / "build" / "run-all-tests"
CHECKS_DIR = ROOT / "tools" / "browser" / "checks"
NPM_PACKAGE = ROOT / "license-variants" / "plantuml-mit" / "build" / "npm-plantuml"
JS_ENGINE = ROOT / "targets" / "plantuml-js" / "build" / "generated" / "teavm" / "js" / "plantuml.js"
C_SOURCES = ROOT / "targets" / "plantuml-c" / "build" / "generated" / "teavm" / "c"
VEGA_FILES = [
    "src/test/resources/vega/vega.json",
    "src/test/resources/vega/vega-summary.txt",
    "src/test/resources/vega/vega-summary.md",
]

PASSED, FAILED, SKIPPED = "PASSED", "FAILED", "SKIPPED"


class Skip(Exception):
    """A prerequisite is missing: the step is skipped, with this reason."""


def gradlew():
    name = "gradlew.bat" if IS_WINDOWS else "gradlew"
    return [str(ROOT / name)]


def tool(name):
    """The full path of a command (npm is npm.cmd on Windows), or None."""
    return shutil.which(name)


def run(command, log, cwd=ROOT):
    """Runs a command, its output both on the console and in the log. Returns the exit code."""
    log.write("$ " + " ".join(command) + "\n")
    log.flush()
    print("$ " + " ".join(command), flush=True)
    process = subprocess.Popen(command, cwd=str(cwd), stdout=subprocess.PIPE,
                               stderr=subprocess.STDOUT, bufsize=1,
                               universal_newlines=True, errors="replace")
    for line in process.stdout:
        sys.stdout.write(line)
        log.write(line)
    process.wait()
    log.write("exit %d\n\n" % process.returncode)
    log.flush()
    return process.returncode


def run_all(commands, log, cwd=ROOT):
    """Runs the commands one after the other, all of them; the first non-zero code, or 0."""
    code = 0
    for command in commands:
        result = run(command, log, cwd)
        if result != 0 and code == 0:
            code = result
    return code


def step_java(args, log):
    return run(gradlew() + ["check"], log)


def step_vega_engines(args, log):
    command = gradlew() + ["vegaEngines", "--continue"]
    if args.filter:
        command.append("-Pvega.filter=" + args.filter)
    return run(command, log)


def playwright_ready(args, log):
    node = tool("node")
    if node is None:
        raise Skip("Node.js 18+ is not installed")
    if args.install and not (CHECKS_DIR / "node_modules").is_dir():
        npm = tool("npm")
        if npm is None:
            raise Skip("npm is not installed")
        if run([npm, "ci"], log, CHECKS_DIR) != 0:
            raise Skip("npm ci failed in tools/browser/checks")
    if not (CHECKS_DIR / "node_modules").is_dir():
        raise Skip("the npm packages of tools/browser/checks are not installed: "
                   "cd tools/browser/checks && npm ci && npx playwright install chromium "
                   "(or run this script with --install)")
    probe = [node, str(ROOT / "tools" / "vega-engines" / "check-playwright.js")]
    if run(probe, log) == 0:
        return node
    if args.install:
        npx = tool("npx")
        if npx is not None and run([npx, "playwright", "install", "chromium"], log, CHECKS_DIR) == 0 \
                and run(probe, log) == 0:
            return node
    raise Skip("Playwright or its Chromium is missing: "
               "cd tools/browser/checks && npx playwright install chromium "
               "(or run this script with --install)")


def step_browser(args, log):
    node = playwright_ready(args, log)
    if run(gradlew() + [":plantuml-mit:npmPackage"], log) != 0:
        return 1
    return run([node, "run-all-checks.js", "target=" + str(NPM_PACKAGE)], log, CHECKS_DIR)


def step_teavm_checks(args, log):
    if run(gradlew() + [":plantuml-js:jsBuild", ":plantuml-c:cGenerate"], log) != 0:
        return 1
    script = str(ROOT / "tools" / "teavm-checks" / "check_no_coroutines.py")
    return run_all([[sys.executable, "-I", script, str(JS_ENGINE)],
                    [sys.executable, "-I", script, str(C_SOURCES)]], log)


STEPS = [
    ("java", "JUnit tests (Vega on the JVM included) and Checkstyle", step_java),
    ("vega-engines", "Vega on the JS, Wasm and C engines", step_vega_engines),
    ("browser", "checks of the browser engine in headless Chromium", step_browser),
    ("teavm-checks", "no coroutines in the TeaVM output", step_teavm_checks),
]
STEP_NAMES = [name for name, _, _ in STEPS]


def names(value):
    chosen = [n.strip() for n in value.split(",") if n.strip()]
    unknown = [n for n in chosen if n not in STEP_NAMES]
    if unknown:
        raise argparse.ArgumentTypeError("unknown step(s): %s (steps: %s)"
                                         % (", ".join(unknown), ", ".join(STEP_NAMES)))
    return chosen


def git_clean(paths):
    """The paths, among these, that git sees without local change (all of them if no git)."""
    try:
        out = subprocess.run(["git", "status", "--porcelain", "--"] + paths, cwd=str(ROOT),
                             stdout=subprocess.PIPE, stderr=subprocess.DEVNULL,
                             universal_newlines=True, check=True).stdout
    except (OSError, subprocess.CalledProcessError):
        return []
    changed = {line[3:].strip() for line in out.splitlines()}
    return [p for p in paths if p not in changed]


def duration(seconds):
    minutes, seconds = divmod(int(seconds), 60)
    return "%dm%02ds" % (minutes, seconds) if minutes else "%ds" % seconds


def main():
    parser = argparse.ArgumentParser(description="Run every test of PlantUML on this machine.")
    parser.add_argument("--only", type=names, help="the steps to run, comma separated")
    parser.add_argument("--skip", type=names, default=[], help="the steps not to run")
    parser.add_argument("--filter", help="Vega on the engines: only the tests whose path "
                        "contains one of these words, comma separated (-Pvega.filter)")
    parser.add_argument("--quick", action="store_true", help="same as --filter mindmap")
    parser.add_argument("--install", action="store_true",
                        help="install the npm packages and the Chromium of Playwright if missing")
    parser.add_argument("--keep-vega-files", action="store_true",
                        help="keep vega.json and vega-summary.* as the Vega tests wrote them")
    parser.add_argument("--list", action="store_true", help="list the steps and stop")
    args = parser.parse_args()
    if args.quick and not args.filter:
        args.filter = "mindmap"

    if args.list:
        for name, title, _ in STEPS:
            print("%-13s %s" % (name, title))
        return 0

    selected = [s for s in STEPS if (args.only is None or s[0] in args.only) and s[0] not in args.skip]
    runs_vega = any(s[0] in ("java", "vega-engines") for s in selected)
    restore = git_clean(VEGA_FILES) if runs_vega and not args.keep_vega_files else []
    LOG_DIR.mkdir(parents=True, exist_ok=True)

    results = []
    for name, title, function in selected:
        print("\n" + "=" * 78 + "\n== %s: %s\n" % (name, title) + "=" * 78, flush=True)
        start = time.time()
        with open(LOG_DIR / (name + ".log"), "w", encoding="utf-8") as log:
            try:
                status = PASSED if function(args, log) == 0 else FAILED
                reason = ""
            except Skip as skip:
                status, reason = SKIPPED, str(skip)
                log.write("SKIPPED: %s\n" % reason)
                print("SKIPPED: %s" % reason, flush=True)
        results.append((name, status, time.time() - start, reason))

    if restore:
        subprocess.run(["git", "checkout", "--"] + restore, cwd=str(ROOT))

    print("\n" + "=" * 78 + "\n== Summary\n" + "=" * 78)
    for name, status, seconds, reason in results:
        print("  %-13s %-8s %8s  %s" % (name, status, duration(seconds), reason))
    print("\nLogs: %s" % LOG_DIR)
    reports = ROOT / "build" / "vega-engines"
    if any(n == "vega-engines" and s != SKIPPED for n, s, _, _ in results) and reports.is_dir():
        print("Vega reports of the engines: %s" % reports)
    if restore:
        print("Restored (unchanged before the run): %s" % ", ".join(Path(p).name for p in restore))
    return 1 if any(s == FAILED for _, s, _, _ in results) else 0


if __name__ == "__main__":
    sys.exit(main())
