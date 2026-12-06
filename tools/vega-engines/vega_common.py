#!/usr/bin/env python3
"""
What the Vega runners of the other engines share: run_vega_c.py (the C build) and
run_vega_js.py (the browser engine, JS and Wasm GC).

  * the reading of the YAML header of a test, as VegaInputFile does it;
  * the `skip-engines:` key, which leaves a test out on some engines;
  * the normalisation of the outputs (port of test.vega.SvgCleaner for the SVG), so that two
    outputs differ only when the drawing differs;
  * the names of the reference files and the statuses of a result.

Every test with a YAML header runs on every engine, unless its header says otherwise:

    ---
    output: svg
    skip-engines: c, wasm      # not run on these engines (any of: c, js, wasm)
    ---
"""

import base64
import difflib
import hashlib
import re
import struct
import zlib
import xml.etree.ElementTree as ET
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
VEGA_DIR = REPO_ROOT / "src" / "test" / "resources" / "vega"

YAML_DELIMITER = "---"

# The engines a test can leave out with `skip-engines:`
ENGINES = ("c", "js", "wasm")

# Keys of the YAML header that make a test expect an error: the other engines do not
# check them, so these tests are skipped.
ERROR_EXPECTATION_KEYS = (
    "expected-exception",
    "expected-error-line",
    "expected-error-message",
    "expected-status",
)

PASS, FAIL, ERROR, TIMEOUT, SKIPPED = "pass", "fail", "error", "timeout", "skipped"
FAILURES = (FAIL, ERROR, TIMEOUT)

# Prefix of the temporary copy of a test without its YAML header (run_vega_c.py): such a
# file is not a test
COPY_PREFIX = "~vega-c-"


# ---------------------------------------------------------------------------
# Test file parsing
# ---------------------------------------------------------------------------

def read_header(path):
    """Returns the top-level `key: value` pairs of the YAML header, or None if the
    file has no header (the Java tests then run it with the defaults and write its
    reference files themselves: such a test has nothing to check).

    Same delimiting rule as VegaInputFile.parse: the first two lines that are
    `---` enclose the header. PlantUML ignores everything outside @startuml /
    @enduml, so the .puml file can be given as is to the executable.
    """
    lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
    header = []
    inside = False
    for line in lines:
        if line.strip() == YAML_DELIMITER:
            if not inside:
                inside = True
                continue
            break
        if inside:
            header.append(line)
    else:  # no closing delimiter: not a header
        return None
    if not header:  # as VegaInputFile: an empty header is no header
        return None

    result = {}
    for line in header:
        match = re.match(r"^([A-Za-z0-9_-]+)\s*:\s*(.*?)\s*$", line)
        if match:
            value = re.sub(r"\s+#.*$", "", match.group(2))
            result[match.group(1)] = value
    return result


def source_lines(path):
    """The lines of the test after its YAML header, as VegaInputFile.parse gives them to
    PlantUML (so that the line numbers of the output, data-source-line, start at 1)."""
    lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
    kept = []
    inside = False
    done = False
    for line in lines:
        if not done and line.strip() == YAML_DELIMITER:
            if inside:
                done = True
            inside = not done
            continue
        if not inside:
            kept.append(line)
    return kept


def output_formats(header):
    value = header.get("output")
    if value is None:
        return ["svg"]
    return [token.strip().lower() for token in value.split(",") if token.strip()]


def skip_engines(header):
    """The engines listed by the `skip-engines:` key: "c, wasm" or "[c, wasm]".
    Raises ValueError for a name that is not an engine (a typo would silently run the test)."""
    value = (header or {}).get("skip-engines", "").strip().strip("[]")
    names = {token.strip().lower() for token in value.split(",") if token.strip()}
    unknown = sorted(names - set(ENGINES))
    if unknown:
        raise ValueError("unknown engine in skip-engines: %s (expected: %s)"
                         % (", ".join(unknown), ", ".join(ENGINES)))
    return names


def list_tests(filters=(), vega_dir=None):
    """The .puml files of the Vega folder, sorted; with filters, only those whose path
    (relative to the Vega folder) contains one of them."""
    vega_dir = vega_dir or VEGA_DIR
    tests = sorted(p for p in vega_dir.rglob("*.puml") if not p.name.startswith(COPY_PREFIX))
    if filters:
        tests = [p for p in tests if any(f in p.relative_to(vega_dir).as_posix() for f in filters)]
    return tests


def check_header(puml, engine, supported_formats, vega_dir=None):
    """The checks every engine does before running a test. Returns (result, header, formats):
    result is a SKIPPED result when the test is not run (header is then None), and formats the
    output formats of the header that the engine supports."""
    vega_dir = vega_dir or VEGA_DIR
    relative = puml.relative_to(vega_dir).as_posix()
    result = {"file": relative, "status": SKIPPED, "message": "", "duration_ms": 0, "allow_failure": False}
    header = read_header(puml)
    if header is None:
        result["message"] = "no YAML header: not checked"
        result["allow_failure"] = True  # nothing is asserted either on the JVM
        return result, None, []
    result["allow_failure"] = header.get("allow-failure") == "true"
    try:
        if engine in skip_engines(header):
            result["message"] = "skip-engines: %s" % header["skip-engines"]
            return result, None, []
    except ValueError as e:
        result.update(status=ERROR, message=str(e))
        return result, None, []
    formats = output_formats(header)
    supported = [f for f in formats if f in supported_formats]
    if not supported:
        result["message"] = "output format not available on this engine: " + ", ".join(formats)
        return result, None, []
    for key in ERROR_EXPECTATION_KEYS:
        if key in header:
            result["message"] = "test expects an error (%s): not checked" % key
            return result, None, []
    return result, header, supported


def decimal_of(header):
    """The `decimal: N` key (number of decimals of the SVG), or None. ValueError if bad."""
    if "decimal" not in header:
        return None
    value = int(header["decimal"].strip())
    if value < 0:
        raise ValueError(value)
    return value


def is_dark(header):
    return header.get("dark", "").strip() == "true"


# ---------------------------------------------------------------------------
# Normalisation of the SVG (port of test.vega.SvgCleaner)
# ---------------------------------------------------------------------------

ET.register_namespace("", "http://www.w3.org/2000/svg")
ET.register_namespace("xlink", "http://www.w3.org/1999/xlink")


def _tidy(element):
    """Drops the whitespace-only text nodes and sorts the attributes."""
    if element.text is not None and not element.text.strip():
        element.text = None
    if element.tail is not None and not element.tail.strip():
        element.tail = None
    if isinstance(element.tag, str):
        element.attrib = dict(sorted(element.attrib.items()))
    for child in element:
        _tidy(child)


PNG_HREF = re.compile(r"data:image/png;base64,([A-Za-z0-9+/=\s]+)")


def png_fingerprint(base64_text):
    """Width, height and a hash of the RGBA pixels of a PNG (8 bits per channel,
    not interlaced): two encoders write different bytes for the same image, only
    the pixels are compared. Anything else is kept as it is."""
    try:
        data = base64.b64decode(base64_text)
        if data[:8] != b"\x89PNG\r\n\x1a\n":
            return None
        position = 8
        palette = None
        transparency = None
        idat = b""
        header = None
        while position + 8 <= len(data):
            length, kind = struct.unpack(">I4s", data[position:position + 8])
            body = data[position + 8:position + 8 + length]
            position += 12 + length
            if kind == b"IHDR":
                header = struct.unpack(">IIBBBBB", body)
            elif kind == b"PLTE":
                palette = body
            elif kind == b"tRNS":
                transparency = body
            elif kind == b"IDAT":
                idat += body
        width, height, depth, color_type, _, _, interlace = header
        channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[color_type]
        if depth != 8 or interlace != 0:
            return None
        raw = zlib.decompress(idat)
        stride = width * channels
        rows = []
        previous = bytearray(stride)
        offset = 0
        for _ in range(height):
            filter_type = raw[offset]
            line = bytearray(raw[offset + 1:offset + 1 + stride])
            offset += 1 + stride
            for i in range(stride):
                left = line[i - channels] if i >= channels else 0
                up = previous[i]
                upper_left = previous[i - channels] if i >= channels else 0
                if filter_type == 1:
                    line[i] = (line[i] + left) & 255
                elif filter_type == 2:
                    line[i] = (line[i] + up) & 255
                elif filter_type == 3:
                    line[i] = (line[i] + ((left + up) >> 1)) & 255
                elif filter_type == 4:
                    p = left + up - upper_left
                    pa, pb, pc = abs(p - left), abs(p - up), abs(p - upper_left)
                    predictor = left if pa <= pb and pa <= pc else up if pb <= pc else upper_left
                    line[i] = (line[i] + predictor) & 255
            rows.append(line)
            previous = line
        rgba = bytearray()
        for line in rows:
            for x in range(width):
                if color_type == 6:
                    rgba += line[4 * x:4 * x + 4]
                elif color_type == 2:
                    rgba += line[3 * x:3 * x + 3] + b"\xff"
                elif color_type == 0:
                    rgba += bytes([line[x]] * 3) + b"\xff"
                elif color_type == 4:
                    rgba += bytes([line[2 * x]] * 3) + line[2 * x + 1:2 * x + 2]
                else:
                    index = line[x]
                    alpha = transparency[index] if transparency and index < len(transparency) else 255
                    rgba += palette[3 * index:3 * index + 3] + bytes([alpha])
        # The hash tells whether two images are the same; the most frequent
        # colors help to see why they are not
        counts = {}
        for i in range(0, len(rgba), 4):
            key = bytes(rgba[i:i + 4]).hex()
            counts[key] = counts.get(key, 0) + 1
        top = sorted(counts.items(), key=lambda item: (-item[1], item[0]))[:4]
        return "png:%dx%d:%s:%d colors:%s" % (width, height, hashlib.sha1(bytes(rgba)).hexdigest(),
                                              len(counts), ",".join("%s*%d" % item for item in top))
    except Exception:
        return None


def normalise_png_images(text):
    """Replaces each embedded PNG by the fingerprint of its pixels."""
    def replace(match):
        fingerprint = png_fingerprint("".join(match.group(1).split()))
        return fingerprint if fingerprint else match.group(0)
    return PNG_HREF.sub(replace, text)


def normalise_svg(data):
    """Parses and pretty-prints, so that only a real change makes a difference.

    Processing instructions are dropped (the parser ignores them), comments are
    kept, as the Java normaliser does.
    """
    text = data.decode("utf-8", errors="replace") if isinstance(data, bytes) else data
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    text = normalise_png_images(text)
    parser = ET.XMLParser(target=ET.TreeBuilder(insert_comments=True))
    root = ET.fromstring(text.encode("utf-8"), parser=parser)
    _tidy(root)
    tree = ET.ElementTree(root)
    ET.indent(tree, space="  ")
    return ET.tostring(root, encoding="unicode")


def normalise_pdf(data):
    """The bytes of the PDF as ISO-8859-1 text (one character per byte, nothing lost),
    without the carriage returns that a Git checkout may add to a file it takes for
    text. The deterministic PDF is not compressed, so the diff is readable."""
    return data.replace(b"\r", b"").decode("latin-1")


def normalise_text(data):
    text = data.decode("utf-8", errors="replace") if isinstance(data, bytes) else data
    return text.replace("\r\n", "\n").replace("\r", "\n")


# ---------------------------------------------------------------------------
# Reference files, diffs, statuses
# ---------------------------------------------------------------------------

def expected_files(puml, extension, count):
    """hello.puml -> hello.svg ; for several images hello-1.svg, hello-2.svg..."""
    base = puml.with_suffix("")
    if count == 1:
        return [Path(str(base) + extension)]
    return [Path("%s-%d%s" % (base, i + 1, extension)) for i in range(count)]


def text_references(puml, extension):
    """The references of a text output (utxt, atxt, preproc...): hello.utxt, or, for a
    diagram of several images (newpage), hello-1.utxt, hello-2.utxt... The JVM writes
    the same text, the whole diagram, in each of them: the one output of an engine is
    compared with all of them."""
    single = expected_files(puml, extension, 1)
    if single[0].exists():
        return single
    numbered = []
    while True:
        candidate = expected_files(puml, extension, len(numbered) + 2)[len(numbered)]
        if candidate.exists() is False:
            break
        numbered.append(candidate)
    return numbered or single


def unified_diff(expected, actual, name):
    return "".join(difflib.unified_diff(
        expected.splitlines(keepends=True), actual.splitlines(keepends=True),
        fromfile="expected/" + name, tofile="actual/" + name))


def is_blocking(result):
    """A failure that makes the run fail: FAIL, ERROR or TIMEOUT, without allow-failure."""
    return result["status"] in FAILURES and not result.get("allow_failure")


def one_line(message, width=120):
    """A message on one line, for summary.txt: a stack trace keeps its first frames."""
    return " ".join(message.split())[:width]


def failure_lines(results):
    """The lines of summary.txt that list the tests that did not pass, with their message.
    The passed and skipped tests are left out: they are counted above, and listing
    some 1500 of them hides the failures (report.json still has every test)."""
    lines = []
    for label, status in (("Failed", FAIL), ("Errors", ERROR), ("Timeout", TIMEOUT)):
        selected = [r for r in results if r["status"] == status]
        if selected:
            lines.append("%s:" % label)
            for r in selected:
                note = "" if is_blocking(r) else "  (allow-failure)"
                lines.append("  - %s%s  %s" % (r["file"], note, one_line(r.get("message", ""))))
            lines.append("")
    if not lines:
        lines = ["No failed test.", ""]
    return lines


def count_generated_files(output_dir):
    """Number of files written by the engine, by extension (.pdf, .svg, .png...)."""
    counts = {}
    if output_dir.is_dir():
        for produced in output_dir.rglob("*"):
            if produced.is_file():
                extension = produced.suffix.lower() or "(none)"
                counts[extension] = counts.get(extension, 0) + 1
    return dict(sorted(counts.items()))


def summary_head(title, results):
    """The first lines of summary.txt, the same for every engine: the count of each status."""
    counts = {s: sum(1 for r in results if r["status"] == s) for s in (PASS, FAIL, ERROR, TIMEOUT, SKIPPED)}
    return [
        title,
        "  Total:    %d" % len(results),
        "  Passed:   %d" % counts[PASS],
        "  Failed:   %d" % counts[FAIL],
        "  Errors:   %d" % counts[ERROR],
        "  Timeout:  %d" % counts[TIMEOUT],
        "  Skipped:  %d" % counts[SKIPPED],
    ]


def summary_tail(generated, blocking, report_only, seconds, extra=()):
    """The lines of summary.txt after the counts: the files written, the blocking failures
    and the time; extra lines go after the files written."""
    lines = ["", "Files generated: " + (", ".join("%s: %d" % item for item in generated.items()) or "none")]
    lines += list(extra)
    lines += ["", "Blocking failures: %d%s" % (len(blocking), " (--report-only: not counted)" if report_only else "")]
    lines += ["", "Time: %.1fs" % seconds]
    return lines
