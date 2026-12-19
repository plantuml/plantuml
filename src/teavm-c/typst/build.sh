#!/usr/bin/env bash
# Builds the Typst plugin build/typst/plantuml.wasm from the C sources generated
# by TeaVM. See README.md.
#
#   ./gradlew :generateC
#   WASI_SDK_PATH=/opt/wasi-sdk src/teavm-c/typst/build.sh
#
# Needs: wasi-sdk (WASI_SDK_PATH), CMake, a C compiler for the host (cc), Python 3,
# and Binaryen's wasm-opt (WASM_OPT, else wasm-opt from the PATH).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../../.." && pwd)"
TYPST="$ROOT/src/teavm-c/typst"
C="$ROOT/build/generated/teavm/c"
OUT="$ROOT/build/typst"
WASM_OPT="${WASM_OPT:-wasm-opt}"
: "${WASI_SDK_PATH:?WASI_SDK_PATH must point to wasi-sdk}"

test -f "$C/all.txt" || { echo "No C sources in $C: run ./gradlew :generateC first" >&2; exit 1; }
mkdir -p "$OUT"

echo "== Runtime of TeaVM adapted to WASI"
python3 "$TYPST/patch_runtime.py" "$C"
rm -rf "$C/typst"
# -p: unchanged files keep their date, so that make rebuilds only what changed
# (every generated file includes typst/include/setjmp.h)
cp -rp "$TYPST" "$C/typst"
# The build files as they are now (generateC copied them when it ran)
cp -p "$ROOT/src/teavm-c/CMakeLists.txt" "$C/"
cp -p "$ROOT/src/teavm-c/native/"*.cmake "$C/native/"

echo "== Host tool that embeds the resources"
cc -O2 -o "$OUT/embed_tool" "$C/native/embed_tool.c"

echo "== C to wasm32-wasi"
cmake -S "$C" -B "$OUT/cmake" \
	-DCMAKE_TOOLCHAIN_FILE="$WASI_SDK_PATH/share/cmake/wasi-sdk-p1.cmake" \
	-DWASI_SDK_PREFIX="$WASI_SDK_PATH" \
	-DCMAKE_BUILD_TYPE=Release \
	-DPLANTUML_TYPST=ON \
	-DPLANTUML_EMBED_TOOL="$OUT/embed_tool"
cmake --build "$OUT/cmake" --parallel "$(nproc 2>/dev/null || echo 4)"

echo "== Asyncify (setjmp/longjmp without the exceptions proposal)"
# asj_run rebuilds the call stack and render calls it: they must not be
# instrumented. asj_setjmp_internal and asj_longjmp must be (see asyncify_setjmp.c).
"$WASM_OPT" "$C/bin/plantuml.wasm" \
	--asyncify \
	--pass-arg=asyncify-ignore-imports \
	--pass-arg=asyncify-removelist@asj_run,asj_release,render,__wasm_call_ctors \
	-O2 --strip-debug --strip-producers \
	-o "$OUT/plantuml.wasm"

echo "== Check: the only imports are the protocol of Typst"
python3 "$TYPST/check_imports.py" "$OUT/plantuml.wasm"

cp "$TYPST/package/"* "$OUT/"
ls -l "$OUT/plantuml.wasm"
