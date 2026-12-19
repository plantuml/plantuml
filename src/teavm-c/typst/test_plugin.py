#!/usr/bin/env python3
"""Tests the Typst plugin with wasmtime (see run_plugin.py), as Typst uses it:
one instance, one call per diagram.

    python3 test_plugin.py plantuml.wasm TEST_DIR OUT_DIR

Every TEST_DIR/*.puml is rendered in SVG, PNG and PDF, and the result must be a
well-formed SVG document with nothing else (an SVG polluted by a message would
be refused by image() in Typst), a PNG or a PDF. A file whose name contains
"error" must give the image of the error. A format that the C build does not
have (EPS) must fail with a message. A file with "!pragma layout elk" must give
another SVG than the same file without it: ELK really computed the layout.
Writes the images and OUT_DIR/report.md; exit code 1 on any failure.
"""

import sys
import time
import xml.etree.ElementTree as ElementTree
from pathlib import Path

sys.dont_write_bytecode = True  # no __pycache__ in the sources
from run_plugin import Plugin  # noqa: E402


ELK = b"!pragma layout elk"


def check_svg(data):
	text = data.decode("utf-8")
	if text.startswith("<svg") is False or text.rstrip().endswith("</svg>") is False:
		return "not only an SVG document"
	ElementTree.fromstring(text)
	return None


def check_png(data):
	if data[:8] != b"\x89PNG\r\n\x1a\n":
		return "not a PNG"
	return None


def check_pdf(data):
	if data[:5] != b"%PDF-" or b"%%EOF" not in data[-32:]:
		return "not a PDF"
	return None


def main():
	if len(sys.argv) != 4:
		sys.exit(__doc__)
	wasm, tests, out = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3])
	out.mkdir(parents=True, exist_ok=True)

	start = time.time()
	plugin = Plugin(str(wasm))
	rows = [f"Instantiation: {time.time() - start:.1f} s", "", "| Diagram | Format | Result | Bytes | Time |", "|---|---|---|---|---|"]
	failures = 0

	for puml in sorted(tests.glob("*.puml")):
		for fmt, check in (("svg", check_svg), ("png", check_png), ("pdf", check_pdf)):
			start = time.time()
			ok, data = plugin.render(puml.read_bytes(), ["-t" + fmt])
			elapsed = time.time() - start
			problem = None
			if ok is False:
				problem = "failed: " + data.decode("utf-8", "replace")[:200]
			else:
				try:
					problem = check(data)
				except Exception as e:
					problem = f"invalid {fmt}: {e}"
				if problem is None and fmt == "svg" and "error" in puml.stem:
					if b"Syntax Error" not in data:
						problem = "the image of the error was expected"
				if problem is None and fmt == "svg" and ELK in puml.read_bytes():
					ok_smetana, smetana = plugin.render(puml.read_bytes().replace(ELK, b""), ["-tsvg"])
					if ok_smetana is False or smetana == data:
						problem = "ELK did not compute the layout (same SVG as Smetana)"
				(out / f"{puml.stem}.{fmt}").write_bytes(data)
			if problem:
				failures += 1
				print(f"FAIL {puml.name} ({fmt}): {problem}")
			else:
				print(f"ok   {puml.name} ({fmt}): {len(data)} bytes, {elapsed:.2f} s")
			rows.append(f"| {puml.name} | {fmt} | {'FAIL: ' + problem if problem else 'ok'} | {len(data)} | {elapsed:.2f} s |")

	# A format that the C build does not have: a failure, with a message
	ok, data = plugin.render(b"@startuml\nA -> B\n@enduml\n", ["-teps"])
	if ok or b"not available" not in data:
		failures += 1
		print("FAIL -teps should fail with a message")
	else:
		print("ok   -teps fails: " + " / ".join(data.decode("utf-8", "replace").splitlines()))

	(out / "report.md").write_text("\n".join(rows) + "\n", encoding="utf-8")
	print(f"{failures} failure(s)")
	sys.exit(1 if failures else 0)


if __name__ == "__main__":
	main()
