#!/usr/bin/env python3
"""Runs the Typst plugin outside Typst, with wasmtime (pip install wasmtime):
the two functions of the protocol of Typst plugins are emulated here.

    python3 run_plugin.py plantuml.wasm -tsvg < diagram.puml > diagram.svg
    python3 run_plugin.py plantuml.wasm --batch OUTDIR -tsvg FILE.puml...

The first form renders the standard input. The second renders every file with
the same instance, as Typst does (one call per diagram), and writes OUTDIR/<name>.svg
(or the extension of the format); a failure is written to OUTDIR/<name>.err.
Exit code: 0 when every diagram rendered.
"""

import sys
from pathlib import Path

import wasmtime


class Plugin:

	def __init__(self, wasm):
		self.engine = wasmtime.Engine()
		self.store = wasmtime.Store(self.engine)
		module = wasmtime.Module.from_file(self.engine, wasm)
		self.args = b""
		self.result = b""
		linker = wasmtime.Linker(self.engine)
		i32 = wasmtime.ValType.i32()

		def write_args(caller, ptr):
			self.memory.write(caller, self.args, ptr)

		def send_result(caller, ptr, length):
			self.result = bytes(self.memory.read(caller, ptr, ptr + length))

		linker.define_func("typst_env", "wasm_minimal_protocol_write_args_to_buffer",
			wasmtime.FuncType([i32], []), write_args, access_caller=True)
		linker.define_func("typst_env", "wasm_minimal_protocol_send_result_to_host",
			wasmtime.FuncType([i32, i32], []), send_result, access_caller=True)
		instance = linker.instantiate(self.store, module)
		exports = instance.exports(self.store)
		self.memory = exports["memory"]
		self.render_function = exports["render"]

	def render(self, source, options):
		"""Returns (ok, bytes): the image, or the error message."""
		options = "\n".join(options).encode("utf-8")
		self.args = source + options
		self.result = b""
		status = self.render_function(self.store, len(source), len(options))
		return status == 0, self.result


def main():
	argv = sys.argv[1:]
	if not argv:
		sys.exit(__doc__)
	plugin = Plugin(argv[0])
	if len(argv) > 2 and argv[1] == "--batch":
		out = Path(argv[2])
		out.mkdir(parents=True, exist_ok=True)
		options = [a for a in argv[3:] if a.startswith("-")]
		files = [a for a in argv[3:] if a.startswith("-") is False]
		extension = next((o[2:] for o in options if o.startswith("-t")), "svg")
		failures = 0
		for name in files:
			ok, data = plugin.render(Path(name).read_bytes(), options)
			stem = Path(name).stem
			(out / (stem + ("." + extension if ok else ".err"))).write_bytes(data)
			if ok is False:
				failures += 1
				print(f"FAIL {name}: {data[:300].decode('utf-8', 'replace')}", file=sys.stderr)
		print(f"{len(files) - failures}/{len(files)} rendered", file=sys.stderr)
		sys.exit(1 if failures else 0)
	ok, data = plugin.render(sys.stdin.buffer.read(), argv[1:])
	(sys.stdout if ok else sys.stderr).buffer.write(data)
	sys.exit(0 if ok else 1)


if __name__ == "__main__":
	main()
