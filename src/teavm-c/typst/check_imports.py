#!/usr/bin/env python3
"""Fails unless the only imports of the module are the two functions of the
protocol of Typst plugins (a WASI import left would make Typst refuse it), and
the module uses no instruction of the exceptions proposal.

Usage: python3 check_imports.py plantuml.wasm"""

import sys

ALLOWED = {
	("typst_env", "wasm_minimal_protocol_send_result_to_host"),
	("typst_env", "wasm_minimal_protocol_write_args_to_buffer"),
}


def leb(data, pos):
	result = shift = 0
	while True:
		byte = data[pos]
		pos += 1
		result |= (byte & 0x7F) << shift
		shift += 7
		if byte < 0x80:
			return result, pos


def name(data, pos):
	length, pos = leb(data, pos)
	return data[pos:pos + length].decode("utf-8"), pos + length


def main():
	data = open(sys.argv[1], "rb").read()
	if data[:4] != b"\0asm":
		sys.exit("not a WebAssembly module")
	pos = 8
	imports = []
	tags = False
	while pos < len(data):
		section = data[pos]
		size, pos = leb(data, pos + 1)
		end = pos + size
		if section == 13:
			tags = True
		if section == 2:
			count, p = leb(data, pos)
			for _ in range(count):
				module, p = name(data, p)
				field, p = name(data, p)
				kind = data[p]
				p += 1
				if kind == 0:
					_, p = leb(data, p)
				elif kind == 1:
					p += 1
					flags, p = leb(data, p)
					_, p = leb(data, p)
					if flags & 1:
						_, p = leb(data, p)
				elif kind == 2:
					flags, p = leb(data, p)
					_, p = leb(data, p)
					if flags & 1:
						_, p = leb(data, p)
				elif kind == 3:
					p += 2
				else:
					sys.exit(f"unknown import kind {kind}")
				imports.append((module, field))
		pos = end
	wrong = [i for i in imports if i not in ALLOWED]
	for module, field in imports:
		print(f"  import {module}.{field}")
	if wrong:
		sys.exit(f"Imports that Typst cannot provide: {wrong}")
	if tags:
		sys.exit("The module declares exception tags: Typst refuses the exceptions proposal")
	print("OK: only the protocol of Typst is imported, no exception")


if __name__ == "__main__":
	main()
