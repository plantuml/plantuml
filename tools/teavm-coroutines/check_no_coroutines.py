#!/usr/bin/env python3
"""Fails when TeaVM generated code still contains coroutines.

PlantUML must not rely on TeaVM coroutines (threads, Object.wait(), Thread.sleep(),
@Async methods, java.net.URL in JavaScript...): a single suspending method turns
every method that can reach it into a state machine ("async" code), in the
JavaScript and in the C output alike. See README.md next to this script.

usage:
  check_no_coroutines.py <plantuml.js | C output directory> [...]

Works on the obfuscated and on the readable JavaScript output, and on the
directory TeaVM writes the C sources to (targets/plantuml-c/build/generated/teavm/c).
Exit status: 0 when every target is clean, 1 otherwise, 2 on bad usage.
"""

import os
import re
import sys

# Since TeaVM 0.17, async support is disabled by default (asyncEnabled): the
# compiler refuses any reachable @Async method ("Method ... is async, but async
# support is disabled") and no longer emits its own Object.monitorEnter() as a
# coroutine. That is now the real guarantee; this script is a second line of
# defence, in case asyncEnabled gets switched on. Exactly nothing is expected.
#
# Up to TeaVM 0.16, the runtime coroutine of Object.monitorEnter() was always
# there and proved that the patterns below still matched what TeaVM writes.
# There is no such proof any more: if a TeaVM upgrade renames what they look
# for, they find nothing and the check passes. The compiler check above is what
# makes that acceptable; keep asyncEnabled off (see README.md).
EXPECTED_JS_STATE_MACHINES = 0
EXPECTED_JS_SUSPENSIONS = 0

# Readable output: "switch ($ptr)"; obfuscated output: "switch($p)".
JS_STATE_MACHINE = re.compile(r"switch\s*\(\s*\$p(?:tr)?\s*\)")
JS_SUSPENSION = re.compile(r"\bthread\.suspend\(")
# Readable output only: the name of the function holding a state machine.
JS_FUNCTION = re.compile(r"^(?:let |const |function )?\s*([A-Za-z0-9_$]+)\s*=\s*(?:\(|[A-Za-z0-9_$]+\s*=>)|^function ([A-Za-z0-9_$]+)\(")

C_FUNCTION = re.compile(r"^[A-Za-z_][A-Za-z0-9_\s\*]*?\b(meth_[A-Za-z0-9_]+)\([^;]*\)\s*\{\s*$")
C_COROUTINE = re.compile(r"\bmeth_otr_Fiber_isResuming\(")


def check_js(path):
    with open(path, encoding="utf-8", errors="replace") as f:
        text = f.read()
    machines = len(JS_STATE_MACHINE.findall(text))
    suspensions = len(JS_SUSPENSION.findall(text))
    names = []
    current = None
    for line in text.splitlines():
        m = JS_FUNCTION.match(line)
        if m:
            current = m.group(1) or m.group(2)
        if JS_STATE_MACHINE.search(line) and current and current not in names and len(names) < 40:
            names.append(current)
    ok = machines == EXPECTED_JS_STATE_MACHINES and suspensions == EXPECTED_JS_SUSPENSIONS
    print("%s %s: %d coroutine(s), %d suspension point(s) (expected %d and %d)"
          % ("OK  " if ok else "FAIL", path, machines, suspensions,
             EXPECTED_JS_STATE_MACHINES, EXPECTED_JS_SUSPENSIONS))
    if not ok and names:
        print("     coroutines (first ones, readable output only): " + ", ".join(names))
    return ok


def check_c(directory):
    classes = os.path.join(directory, "classes")
    if not os.path.isdir(classes):
        print("FAIL %s: no classes/ directory (not a TeaVM C output?)" % directory)
        return False
    found = []
    for root, _, files in os.walk(classes):
        for name in files:
            if not name.endswith(".c"):
                continue
            path = os.path.join(root, name)
            current = None
            with open(path, encoding="utf-8", errors="replace") as f:
                for line in f:
                    m = C_FUNCTION.match(line)
                    if m:
                        current = m.group(1)
                    elif C_COROUTINE.search(line) and current is not None:
                        rel = os.path.relpath(path, classes)
                        if not rel.startswith("org" + os.sep + "teavm" + os.sep + "runtime"):
                            found.append("%s (%s)" % (current, rel))
                        current = None
    ok = not found
    print("%s %s: %d coroutine(s) outside the TeaVM runtime" % ("OK  " if ok else "FAIL", directory, len(found)))
    for entry in sorted(found)[:40]:
        print("     " + entry)
    return ok


def main(args):
    if not args:
        print(__doc__.strip())
        return 2
    ok = True
    for target in args:
        if os.path.isdir(target):
            ok = check_c(target) and ok
        elif os.path.isfile(target):
            ok = check_js(target) and ok
        else:
            print("FAIL %s: no such file or directory" % target)
            ok = False
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
