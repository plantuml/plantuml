"""Counts the exception handlers (TEAVM_TRY) of the C that TeaVM generated.

Each TEAVM_TRY is a setjmp/longjmp in the C, which the WebAssembly runtime of
Typst (wasmi) cannot run: see README.md. Usage, from the repository root:

    python plantuml-typst/count_try.py plantuml-typst/build/generated/teavm/c
"""
import os
import re
import sys
from collections import Counter

root = sys.argv[1] if len(sys.argv) > 1 else os.path.join("build", "generated", "teavm", "c")
# Function definition at column 0: "type name(args) {" (the TeaVM C output is not obfuscated)
func_re = re.compile(r"^[A-Za-z_][\w\s\*]*?\b(\w+)\s*\([^;]*\)\s*\{\s*$")

# Only the files of the last generation: TeaVM does not delete the .c files of an
# earlier one (another main class), and all.txt lists the files CMake compiles.
listing = os.path.join(root, "all.txt")
if os.path.isfile(listing):
    with open(listing, encoding="utf-8") as f:
        files = [line.strip() for line in f if line.strip()]
    files = [p if os.path.isabs(p) else os.path.join(root, p) for p in files]
    print("Files read from all.txt:", len(files))
else:
    files = [os.path.join(d, n) for d, _, ns in os.walk(root) for n in ns if n.endswith(".c")]
    print("No all.txt: every .c file of the folder,", len(files))

total = 0
per_file = Counter()
per_func = Counter()
per_pkg = Counter()
for path in files:
    rel = os.path.relpath(path, root)
    current = "?"
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            m = func_re.match(line)
            if m:
                current = m.group(1)
            n = line.count("TEAVM_TRY")
            if n:
                total += n
                per_file[rel] += n
                per_func[current] += n
                parts = rel.replace("\\", "/").split("/")
                per_pkg["/".join(parts[:-1][:5]) or "."] += n

print("TEAVM_TRY total:", total)
print("\nBy folder (5 levels):")
for k, v in per_pkg.most_common(25):
    print(f"{v:6}  {k}")
print("\nBy file (top 25):")
for k, v in per_file.most_common(25):
    print(f"{v:6}  {k}")
print("\nBy C function (top 40):")
for k, v in per_func.most_common(40):
    print(f"{v:6}  {k}")
