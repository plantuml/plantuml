#!/usr/bin/env python3
"""Lists every setjmp/longjmp of the C that TeaVM generated, back to the Java source.

TeaVM C turns every exception handler of the bytecode (catch, finally,
try-with-resources, synchronized) into a setjmp (macro TEAVM_TRY of its
exceptions.h), and every throw that reaches a handler into a longjmp
(TEAVM_JUMP_TO_FRAME). They are what the WebAssembly builds without the
exception handling proposal (the Typst plugin, see src/teavm-c/typst) pay for:
the goal of this audit is to find them, so that the Java sources can do
without them. See README.md next to this script.

usage:
  audit_setjmp.py [--out DIR] [--summary FILE] [--top N] [--max N] <C output directory>

The C output directory is the one TeaVM writes to (build/generated/teavm/c, or
plantuml-typst/build/generated/teavm/c). Only the files listed in its all.txt
are read: TeaVM does not delete the .c files of an earlier generation.

Each TEAVM_TRY is traced back to a Java method and line through callsites.c,
the table TeaVM builds for its stack traces: the call sites in the try block
and in its handlers give the method that holds the try, even when TeaVM
inlined it into another one.

Writes, in --out (default: build/reports/teavm-setjmp):
  setjmp.tsv   one line per TEAVM_TRY (the full list)
  report.md    totals, then the full list grouped by Java class
and appends a short Markdown summary to --summary (default: $GITHUB_STEP_SUMMARY
when it is set). Exit status: 0, or 1 when --max is given and exceeded, 2 on
bad usage or when the directory is not a TeaVM C output.
"""

import argparse
import os
import re
import sys
from collections import Counter, OrderedDict, defaultdict

STRING_RE = re.compile(r'^\s*TEAVM_STRING\(\d+,\s*-?\d+,\s*u"(.*)"\),\s*// string #(\d+)\s*$')
STRING_ANY_RE = re.compile(r'// string #(\d+)\s*$')
METHOD_LOC_RE = re.compile(
    r"\.fileName = (?:TEAVM_GET_STRING_ADDRESS\((\d+)\)|NULL), "
    r"\.className = (?:TEAVM_GET_STRING_ADDRESS\((\d+)\)|NULL), "
    r"\.methodName = (?:TEAVM_GET_STRING_ADDRESS\((\d+)\)|NULL)")
CALL_SITE_LOC_RE = re.compile(
    r"\.method = (?:methodLocations_teavm_callSites \+ (\d+)|NULL), \.lineNumber = (-?\d+)"
    r"(?:, \.next = callSiteLocations_teavm_callSites \+ (\d+))?")
CALL_SITE_RE = re.compile(r"\.location = (?:callSiteLocations_teavm_callSites \+ (\d+)|NULL)")

C_FUNCTION_RE = re.compile(r"^[A-Za-z_][\w\s\*]*?\b(\w+)\s*\([^;]*\)\s*\{\s*$")
CALL_SITE_ID_RE = re.compile(r"TEAVM_WITH_CALL_SITE_ID\((\d+),")
THROW_RE = re.compile(r"\bmeth_otr_ExceptionHandling_throwException\(")
CATCH_COMMENT_RE = re.compile(r"^\s*// CATCH (.+?)\s*$")
RAW_JUMP_RE = re.compile(r"\b(\w*(?:setjmp|longjmp))\s*\(")
JAVA_JUMP_RE = re.compile(r"\b(meth_\w*_(?:setjmp|longjmp))\(")

CLASSLIB_PREFIXES = ("java.", "javax.", "org.teavm.")


def unescape(s):
    return re.sub(r"\\(u[0-9a-fA-F]{4}|.)",
                  lambda m: chr(int(m.group(1)[1:], 16)) if m.group(1)[0] == "u" and len(m.group(1)) == 5
                  else {"n": "\n", "t": "\t", "r": "\r", "0": "\0"}.get(m.group(1), m.group(1)),
                  s)


class Tables:
    """The stack trace tables of callsites.c: call site id -> chain of (method, line)."""

    def __init__(self, root):
        self.strings = {}
        with open(os.path.join(root, "strings.c"), encoding="utf-8", errors="replace") as f:
            for line in f:
                m = STRING_RE.match(line)
                if m:
                    self.strings[int(m.group(2))] = unescape(m.group(1))
                else:
                    m = STRING_ANY_RE.search(line)
                    if m:
                        self.strings[int(m.group(1))] = "?"
        self.methods = []      # (file, class, method)
        self.locations = []    # (method index or None, line, next index or None)
        self.sites = []        # location index or None
        section = None
        with open(os.path.join(root, "callsites.c"), encoding="utf-8", errors="replace") as f:
            for line in f:
                if "methodLocations_teavm_callSites[" in line and "=" in line and "{" in line:
                    section = "m"
                    continue
                if "callSiteLocations_teavm_callSites[" in line and "{" in line:
                    section = "l"
                    continue
                if "teavm_callSites[" in line and "{" in line:
                    section = "s"
                    continue
                if "exceptionHandlers_teavm_callSites[" in line and "{" in line:
                    section = None
                    continue
                if line.startswith("}"):
                    section = None
                    continue
                if section == "m":
                    m = METHOD_LOC_RE.search(line)
                    if m:
                        self.methods.append(tuple(self.strings.get(int(g), "?") if g else None for g in m.groups()))
                elif section == "l":
                    m = CALL_SITE_LOC_RE.search(line)
                    if m:
                        self.locations.append((int(m.group(1)) if m.group(1) else None, int(m.group(2)),
                                               int(m.group(3)) if m.group(3) else None))
                elif section == "s":
                    m = CALL_SITE_RE.search(line)
                    if m:
                        self.sites.append(int(m.group(1)) if m.group(1) else None)

    def chain(self, site_id):
        """Outermost frame first: [(method index, line), ...], [] when unknown."""
        if site_id >= len(self.sites):
            return []
        loc = self.sites[site_id]
        frames = []
        seen = set()
        while loc is not None and loc < len(self.locations) and loc not in seen:
            seen.add(loc)
            method, line, nxt = self.locations[loc]
            frames.append((method, line))
            loc = nxt
        frames.reverse()
        return frames


class Try:
    def __init__(self, c_file, c_function, c_line):
        self.c_file = c_file
        self.c_function = c_function
        self.c_line = c_line
        self.catches = []
        self.sites = []        # call site ids of the try block and of its handlers
        self.body_sites = []   # those of the try block only
        self.in_body = True
        self.near_sites = []   # call sites of the same C function next to the try, when it has none
        self.approximate = False
        # resolved later
        self.java_class = None
        self.java_method = None
        self.java_file = None
        self.java_line = None
        self.inlined_into = None

    @property
    def kind(self):
        if self.catches and all(c == "any" for c in self.catches):
            return "finally"
        return "catch"


def class_of_c_file(rel):
    """classes/net/sourceforge/plantuml/Foo@dBar.c -> net.sourceforge.plantuml.Foo$Bar"""
    rel = rel.replace("\\", "/")
    if rel.startswith("classes/") and rel.endswith(".c"):
        return rel[len("classes/"):-2].replace("/", ".").replace("@d", "$").replace("@@", "@")
    return None


def scan(root, files):
    tries = []
    raw_jumps = []           # (file, line, text): setjmp/longjmp called directly in C
    java_jumps = Counter()   # Java methods named setjmp/longjmp (Smetana's emulation of Graphviz)
    java_jump_callers = defaultdict(Counter)
    throws_per_class = Counter()
    for path in files:
        rel = os.path.relpath(path, root).replace("\\", "/")
        stack = []
        current = "?"
        last_site = None
        waiting = []           # tries of the current function still waiting for a call site after them
        try:
            f = open(path, encoding="utf-8", errors="replace")
        except OSError:
            continue
        with f:
            for number, line in enumerate(f, 1):
                m = C_FUNCTION_RE.match(line)
                if m:
                    current = m.group(1)
                    last_site = None
                    waiting = []
                stripped = line.strip()
                if stripped == "TEAVM_TRY":
                    t = Try(rel, current, number)
                    if last_site is not None:
                        t.near_sites.append(last_site)
                    waiting.append(t)
                    stack.append(t)
                    tries.append(t)
                    continue
                if stripped == "TEAVM_CATCH" and stack:
                    stack[-1].in_body = False
                    continue
                if stripped == "TEAVM_END_TRY" and stack:
                    stack.pop()
                    continue
                ids = [int(s) for s in CALL_SITE_ID_RE.findall(line)]
                if ids:
                    last_site = ids[-1]
                    for t in waiting:
                        if t not in stack:
                            t.near_sites.insert(0, ids[0])
                    waiting = [t for t in waiting if t in stack]
                if stack:
                    m = CATCH_COMMENT_RE.match(line)
                    if m and stack[-1].in_body is False:
                        stack[-1].catches.append(m.group(1))
                    for t in stack:
                        for s in ids:
                            t.sites.append(s)
                            if t.in_body:
                                t.body_sites.append(s)
                if THROW_RE.search(line):
                    throws_per_class[class_of_c_file(rel) or rel] += 1
                for m in JAVA_JUMP_RE.finditer(line):
                    if not C_FUNCTION_RE.match(line):
                        java_jumps[m.group(1)] += 1
                        java_jump_callers[m.group(1)][(class_of_c_file(rel) or rel, current)] += 1
                if rel.startswith("classes/") is False and RAW_JUMP_RE.search(line):
                    if stripped.startswith(("//", "*", "/*", "#define", "#include")) is False:
                        raw_jumps.append((rel, number, stripped))
    return tries, raw_jumps, java_jumps, java_jump_callers, throws_per_class


def resolve(tries, tables):
    for t in tries:
        chains = [c for c in (tables.chain(s) for s in t.sites) if c]
        if not chains:
            # No call in the try block nor in its handlers: the closest call of the
            # same C function (the first one after the try, else the last one before)
            for s in t.near_sites:
                c = tables.chain(s)
                if c:
                    chains = [c]
                    t.body_sites = [s]
                    t.approximate = True
                    break
        own_class = class_of_c_file(t.c_file)
        if chains:
            # The method that holds the try: the deepest frame shared by every call
            # site of the try block and of its handlers.
            depth = 0
            while all(len(c) > depth for c in chains) and len(set(c[depth][0] for c in chains)) == 1:
                depth += 1
            if depth == 0:
                depth = 1
                chains = [chains[0]]
            method_index = chains[0][depth - 1][0]
            lines = [c[depth - 1][1] for c in chains if c[depth - 1][0] == method_index and c[depth - 1][1] >= 0]
            body = [tables.chain(s) for s in t.body_sites]
            body_lines = [c[depth - 1][1] for c in body
                          if len(c) >= depth and c[depth - 1][0] == method_index and c[depth - 1][1] >= 0]
            t.java_line = min(body_lines or lines) if (body_lines or lines) else None
            if method_index is not None and method_index < len(tables.methods):
                t.java_file, t.java_class, t.java_method = tables.methods[method_index]
            if depth > 1:
                outer = chains[0][0][0]
                if outer is not None and outer < len(tables.methods):
                    t.inlined_into = "%s.%s" % (tables.methods[outer][1], tables.methods[outer][2])
        if t.java_class is None:
            t.java_class = own_class or t.c_file
            t.java_method = t.c_function


def source_path(t):
    """src/main/java/... when the file is part of this repository, else None."""
    if t.java_class is None or t.java_file is None:
        return None
    package = t.java_class.rsplit(".", 1)[0].replace(".", "/") if "." in t.java_class else ""
    for base in ("src/main/java", "src/teavm/java"):
        candidate = "%s/%s/%s" % (base, package, t.java_file) if package else "%s/%s" % (base, t.java_file)
        if os.path.isfile(candidate):
            return candidate
    return None


def origin(t):
    return "TeaVM classlib" if (t.java_class or "").startswith(CLASSLIB_PREFIXES) else "PlantUML"


def package_of(t, levels):
    parts = (t.java_class or "?").split(".")[:-1]
    return ".".join(parts[:levels]) or "(default)"


def where(t, link_base):
    if t.java_line is None:
        return "%s (%s)" % (t.java_file or "?", t.c_file)
    text = "%s:%s%d" % (t.java_file or "?", "~" if t.approximate else "", t.java_line)
    path = source_path(t)
    if path and link_base:
        return "[%s](%s/%s#L%d)" % (text, link_base, path, t.java_line)
    return text


def md_escape(s):
    return s.replace("|", "\\|")


def table(rows, headers):
    out = ["| " + " | ".join(headers) + " |", "|" + "|".join("---:" if h == "#" else "---" for h in headers) + "|"]
    for r in rows:
        out.append("| " + " | ".join(str(x) for x in r) + " |")
    return out


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("directory", help="TeaVM C output directory (build/generated/teavm/c)")
    parser.add_argument("--out", default=os.path.join("build", "reports", "teavm-setjmp"))
    parser.add_argument("--summary", default=os.environ.get("GITHUB_STEP_SUMMARY"),
                        help="Markdown file the short summary is appended to")
    parser.add_argument("--title", default="setjmp/longjmp audit (TeaVM C)")
    parser.add_argument("--top", type=int, default=30, help="lines of the tables of the summary")
    parser.add_argument("--max", type=int, default=None, help="fail when there are more TEAVM_TRY")
    args = parser.parse_args()

    root = args.directory
    if not os.path.isfile(os.path.join(root, "callsites.c")) or not os.path.isdir(os.path.join(root, "classes")):
        print("%s: not a TeaVM C output (no callsites.c or classes/)" % root, file=sys.stderr)
        return 2
    listing = os.path.join(root, "all.txt")
    if os.path.isfile(listing):
        with open(listing, encoding="utf-8") as f:
            files = [l.strip() for l in f if l.strip()]
        files = [p if os.path.isabs(p) else os.path.join(root, p) for p in files]
    else:
        files = [os.path.join(d, n) for d, _, ns in os.walk(root) for n in ns if n.endswith(".c")]
    # The runtime headers hold TeaVM's own setjmp/longjmp (exceptions.h, stack.h)
    headers = [os.path.join(root, n) for n in ("exceptions.h", "stack.h") if os.path.isfile(os.path.join(root, n))]
    # The native C copied from src/teavm-c/native (plutovg...) is not in all.txt
    native = sorted(os.path.join(d, n) for d, _, ns in os.walk(os.path.join(root, "native"))
                    for n in ns if n.endswith((".c", ".h")))
    headers += [p for p in native if p not in files]

    tables = Tables(root)
    tries, raw_jumps, java_jumps, java_jump_callers, throws_per_class = scan(root, files + headers)
    resolve(tries, tables)

    server = os.environ.get("GITHUB_SERVER_URL")
    repo = os.environ.get("GITHUB_REPOSITORY")
    sha = os.environ.get("GITHUB_SHA")
    link_base = "%s/%s/blob/%s" % (server, repo, sha) if server and repo and sha else None

    tries.sort(key=lambda t: (origin(t) != "PlantUML", t.java_class or "", t.java_line or 0, t.c_line))
    total = len(tries)
    plantuml = [t for t in tries if origin(t) == "PlantUML"]
    by_origin = Counter(origin(t) for t in tries)
    by_kind = Counter(t.kind for t in tries)
    by_catch = Counter(c for t in tries for c in (t.catches or ["?"]))
    by_package = Counter(package_of(t, 4) for t in tries)
    by_method = Counter("%s.%s" % (t.java_class, t.java_method) for t in tries)
    by_class = OrderedDict()
    for t in tries:
        by_class.setdefault(t.java_class, []).append(t)
    throws = sum(throws_per_class.values())

    os.makedirs(args.out, exist_ok=True)
    with open(os.path.join(args.out, "setjmp.tsv"), "w", encoding="utf-8", newline="\n") as f:
        f.write("origin\tjava_class\tjava_method\tsource\tline\tapproximate\tkind\tcatch\tinlined_into\tc_file\tc_line\tc_function\n")
        for t in tries:
            f.write("\t".join(str(x) for x in (
                origin(t), t.java_class, t.java_method, source_path(t) or t.java_file or "",
                t.java_line if t.java_line is not None else "", "yes" if t.approximate else "", t.kind, ", ".join(t.catches),
                t.inlined_into or "", t.c_file, t.c_line, t.c_function)) + "\n")

    summary = ["## " + args.title, ""]
    summary.append("`%s`: **%d** `TEAVM_TRY` (one `setjmp` each), %d in PlantUML code, %d in the TeaVM classlib; "
                   "%d `catch`, %d `finally`/try-with-resources/`synchronized` (`CATCH any`). "
                   "%d throw sites (`longjmp` when a handler catches them)."
                   % (root, total, by_origin["PlantUML"], by_origin["TeaVM classlib"],
                      by_kind["catch"], by_kind["finally"], throws))
    summary.append("")
    summary.append("### By caught type")
    summary.append("")
    summary += table([(n, "`%s`" % md_escape(k)) for k, n in by_catch.most_common(args.top)], ["#", "Caught"])
    summary.append("")
    summary.append("### By package (4 levels)")
    summary.append("")
    summary += table([(n, "`%s`" % k) for k, n in by_package.most_common(args.top)], ["#", "Package"])
    summary.append("")
    summary.append("### By method")
    summary.append("")
    first = {}
    for t in tries:
        first.setdefault("%s.%s" % (t.java_class, t.java_method), t)
    summary += table([(n, "`%s`" % md_escape(k), where(first[k], link_base)) for k, n in by_method.most_common(args.top)],
                     ["#", "Method", "First try"])
    summary.append("")

    other = ["### Other setjmp/longjmp", ""]
    if raw_jumps:
        other.append("Called directly in the C (TeaVM runtime and native code, not generated from Java):")
        other.append("")
        other += table([("`%s:%d`" % (p, n), "`%s`" % md_escape(s[:100])) for p, n, s in raw_jumps], ["Where", "Code"])
        other.append("")
    if java_jumps:
        other.append("Java methods named `setjmp`/`longjmp` (Smetana's emulation of Graphviz, no real jump):")
        other.append("")
        rows = []
        for name, n in java_jumps.most_common():
            for (cls, fn), k in java_jump_callers[name].most_common():
                rows.append((k, "`%s`" % name, "`%s`" % cls, "`%s`" % fn))
        other += table(rows, ["#", "Called", "From class", "C function"])
        other.append("")

    report = list(summary) + other
    report.append("### Every TEAVM_TRY, by Java class")
    report.append("")
    for cls, items in by_class.items():
        report.append("#### `%s` (%d, %s)" % (cls, len(items), origin(items[0])))
        report.append("")
        rows = []
        for t in items:
            rows.append(("`%s`" % md_escape(t.java_method or "?"), where(t, link_base), t.kind,
                         md_escape(", ".join(t.catches)) or "?",
                         "`%s`" % md_escape(t.inlined_into) if t.inlined_into else "",
                         "`%s:%d`" % (t.c_file, t.c_line)))
        report += table(rows, ["Method", "Source", "Kind", "Catch", "Inlined into", "C"])
        report.append("")
    with open(os.path.join(args.out, "report.md"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(report) + "\n")

    if args.summary:
        with open(args.summary, "a", encoding="utf-8") as f:
            f.write("\n".join(summary + other) + "\n")
            f.write("The full list (%d lines) is in the `report.md` and `setjmp.tsv` of the artifact.\n\n" % total)

    unresolved = sum(1 for t in tries if t.java_line is None)
    print("%s: %d TEAVM_TRY (%d PlantUML, %d TeaVM classlib), %d catch, %d finally; %d throw sites"
          % (root, total, by_origin["PlantUML"], by_origin["TeaVM classlib"], by_kind["catch"], by_kind["finally"], throws))
    print("  %d without Java line, %d with an approximate one (~: no call in the try block)"
          % (unresolved, sum(1 for t in tries if t.approximate)))
    print("  %d direct setjmp/longjmp in runtime/native C, %d calls of Java setjmp/longjmp (Smetana)"
          % (len(raw_jumps), sum(java_jumps.values())))
    print("  top packages: " + ", ".join("%s %d" % (k, n) for k, n in by_package.most_common(8)))
    print("  report: %s" % os.path.join(args.out, "report.md"))
    if args.max is not None and total > args.max:
        print("FAIL: %d TEAVM_TRY, more than the maximum of %d" % (total, args.max))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
