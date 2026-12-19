# setjmp/longjmp audit of the TeaVM C output

TeaVM C turns every exception handler of the Java bytecode into a `setjmp`, and
every `throw` that reaches a handler into a `longjmp` (macros `TEAVM_TRY`,
`TEAVM_CATCH`, `TEAVM_END_TRY` and `TEAVM_JUMP_TO_FRAME` of its `exceptions.h`).
That covers `catch`, but also `finally`, try-with-resources and `synchronized`,
which all appear as `// CATCH any` in the C.

They cost little on a native executable, but the WebAssembly runtimes without
the exception handling proposal cannot run them: the Typst plugin
(`src/teavm-c/typst`) rebuilds them on Asyncify, where every `setjmp` copies
the call stack. The fewer handlers, the faster (and the smaller) the plugin.

`audit_setjmp.py` lists them, back to the Java source, so that the Java code
can be changed to do without them.

```
gradlew :generateC
python3 tools/teavm-setjmp/audit_setjmp.py build/generated/teavm/c
```

It works on any TeaVM C output, for instance the one of the Typst profile
(`gradlew :plantuml-typst:generateC`, then
`plantuml-typst/build/generated/teavm/c`).

## What it writes

In `build/reports/teavm-setjmp/` (`--out` to change it):

- `setjmp.tsv`: one line per `TEAVM_TRY`: Java class, method, source file and
  line, kind (`catch`, or `finally` when the handler only catches `any`), the
  caught types, the method it was inlined into, and the place in the C;
- `report.md`: totals by caught type, by package and by method, then the full
  list grouped by Java class.

A short summary is appended to `$GITHUB_STEP_SUMMARY` (`--summary` to choose
another file), with links to the Java lines when it runs in GitHub Actions.

It also lists the other `setjmp`/`longjmp` of the C: those of the TeaVM runtime
itself, those of the native code (the FreeType rasterizer of plutovg), and the
calls of `JUtils.setjmp`, the Java emulation of Graphviz's `setjmp` in Smetana
(no real jump there).

`--max N` makes it fail when there are more than `N` handlers: not used by the
CI yet, it can become a ratchet once the number goes down.

## How a handler is traced back to Java

TeaVM keeps, for its stack traces, a table of every call site with its Java
method and line (`callsites.c`, with the chain of the inlined methods). The
script takes the call sites of the try block and of its handlers, and keeps the
deepest method they share: that is the method holding the `try`, even when
TeaVM inlined it into another one. A try block with no call at all gets the
closest call of the same C function, marked `~` (`approximate` in the TSV).

The line is that of the first call of the try block, not of the `try` keyword.
javac also splits one Java `try` into several handler ranges (a `finally` is
copied on every exit, a `return` inside the block cuts it): several lines of the
list can point to the same `try` of the source.

## In the CI

`ci-other.yml` (branches other than master) and `teavm-c.yml` (master) run it
right after `gradlew :generateC`. It is informational: it never fails the
build. The summary is on the page of the run, the full list in the artifact
`teavm-setjmp-audit`.
