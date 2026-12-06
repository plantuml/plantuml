#!/bin/sh
# Runs plantuml.wasm (the C build compiled for WASI) with wasmtime, like the native
# executable: same arguments, same files. See "WebAssembly (WASI)" in src/teavm-c/README.md.
#
#   plantuml-wasmtime.sh -tsvg diagram.puml
#   plantuml-wasmtime.sh -tsvg -pipe < diagram.puml > diagram.svg
#   python3 tools/vega-engines/run_vega_c.py --exe src/teavm-c/wasi/plantuml-wasmtime.sh
#
# PLANTUML_WASM: the module (default: build/generated/teavm/c/bin/plantuml.wasm, or a
#                precompiled plantuml.cwasm from `wasmtime compile -W exceptions=y`)
# WASMTIME:      the wasmtime executable (default: wasmtime, found in the PATH)
#
# - exceptions=y: the exceptions of TeaVM are Wasm exceptions (wasmtime 37 or later)
# - max-wasm-stack: the recursions of PlantUML (Smetana, regular expressions, the
#   Python preprocessor) need the 64 MB of stack the native builds have
# - the whole file system is visible (--dir /::/) and the module starts in the current
#   folder ($PWD, see native/plantuml_wasi.c): relative paths and !include work as on
#   the native build. Mount less (--dir <folder>) to sandbox it.
here=$(cd "$(dirname "$0")" && pwd)
module=${PLANTUML_WASM:-$here/../../../build/generated/teavm/c/bin/plantuml.wasm}
case "$module" in
	*.cwasm) precompiled=--allow-precompiled ;;
	*) precompiled= ;;
esac
exec "${WASMTIME:-wasmtime}" run -W exceptions=y,max-wasm-stack=67108864 $precompiled \
	--dir /::/ --env PWD="$PWD" "$module" "$@"
