# Experimental: towards a PlantUML plugin for Typst

This folder holds the first steps towards a [Typst](https://typst.app) plugin
that renders PlantUML diagrams with the real PlantUML engine, offline, in the
Typst CLI as well as in the Typst web app.

Nothing here is a deliverable yet: the goal of this stage is to find out
whether the TeaVM C build of PlantUML can become a WebAssembly module that
Typst accepts, and what it costs.

## Why a new plugin

Other teams already publish PlantUML packages for Typst, in three families:

- **Through a PlantUML server**: `@preview/plantuml` (HSGamer/typst-plantuml)
  and `@preview/pre-plantuml` (prequery). The rendering is exact, but it needs
  a server or a step before the Typst compilation: it works neither offline
  nor in the Typst web app.
- **Re-implementations in Rust, as WebAssembly plugins**: unimola, umlaut,
  typstuml. They work offline, but they cover a subset of the language (no
  preprocessor, partial skin parameters) and drift from PlantUML.
- **A Go translation of PlantUML** (gopuml), which also builds to
  WebAssembly, but is not packaged for Typst.

None of them embeds the real engine. Graphviz (`diagraph`), Mermaid (`merman`)
and D2 (`tiago`) all have such a plugin on Typst Universe.

## The constraints of a Typst plugin

A Typst plugin is a 32-bit WebAssembly module, loaded with `plugin("x.wasm")`:

- each exported function takes byte buffers and returns one (the PlantUML
  source in, the SVG out), through the two functions of the
  `wasm-minimal-protocol` (module `typst_env`), the only imports allowed;
  WASI imports must be stubbed (`wasi-stub`);
- the functions must be pure: Typst caches their results and may run several
  instances on several threads;
- the module runs on **wasmi**, which supports neither the GC proposal nor
  the exception handling proposal (both are only "planned" in its
  documentation).

So the Wasm GC build of PlantUML (`gradlew teavmWasm`) cannot be used: it
needs WebAssembly GC and a JavaScript runtime.

## The route: TeaVM C, then WebAssembly

The TeaVM C build (`src/teavm-c/README.md`) already renders almost every
diagram type with no JVM, no AWT and no Graphviz (Smetana computes the
layout). Its runtime and garbage collector live in linear memory, so it does
not need WebAssembly GC. The planned chain is:

```
Java --TeaVM--> C --clang/wasi-sdk (wasm32)--> wasi-stub --> plantuml.wasm
                         + a small shim for the wasm-minimal-protocol
```

The blocking point is the exceptions. TeaVM C translates every exception
handler of the bytecode (`catch`, `finally`, `synchronized`, try-with-resources)
into `setjmp`/`longjmp` (macros `TEAVM_TRY`, `TEAVM_CATCH`, `TEAVM_END_TRY` of
its `exceptions.h`). In WebAssembly, `setjmp`/`longjmp` needs the exception
handling proposal, which wasmi does not have. A `throw` with no handler at all
is not a problem: it ends the call, and Typst reports an error.

Hence the question of this stage: how many exception handlers does the C of
the plugin really contain, and can we get rid of them?

## What has been done so far

The measure is the number of `TEAVM_TRY` in the generated C, counted by
`count_try.py` (next to this file) over the files listed in `all.txt`:

| Step | `TEAVM_TRY` |
|---|---|
| TeaVM C build of the CLI (`net.sourceforge.plantuml.Run`) | 2067 |
| Smetana: the no-op `try { ... } finally { LEAVING(...); }` blocks of `gen/` removed | 933 |
| Entry point `TypstPluginC` instead of `Run` (no command line, no file output) | 832 |
| SJPP define `TYPST`: no ELK, no PDF, no PNG, no `<math>`/`<latex>` commands | 539 |
| `TYPST` also cuts the `<latex>` creole block and the license/version diagrams | not measured yet |
| The SJPP define replaced by `TeaVM.isTypst()` and a TeaVM compiler plugin (same cuts) | not measured yet |

1. **Smetana** (`gen/`): 584 of its 591 `try` were
   `try { ... } finally { LEAVING(...); }`, where `LEAVING` is the empty method
   of `SmetanaDebug`. javac copies a `finally` before every `return`, so they
   made more than half of the handlers. They are removed (lines deleted only);
   `ENTERING` is kept.
2. **`TypstPluginC`** (`net.sourceforge.plantuml.teavm.c`): the PlantUML source
   on the standard input, the SVG on the standard output, and no `try` in the
   class itself. TeaVM only compiles what is reachable from the entry point, so
   the command line, the file outputs and the GUI disappear from the C.
3. **The profile switch `TeaVM.isTypst()`**: TeaVM platform markers only know
   the target (C, JavaScript...), and the plugin is a C build like the CLI. A
   first version used SJPP, the source preprocessor of the Java 8 build and the
   license variants, with a define `TYPST`; it is now a plain Java condition
   resolved by TeaVM itself. `TeaVM.isTypst()` returns `false` on the JVM, and the
   TeaVM compiler plugin `TypstTeaVMPlugin` (`src/teavm/java`, next to the EMF one)
   replaces every call with a constant: `true` when TeaVM compiles with the
   property `plantuml.typst=true`, as this subproject does, `false` otherwise.
   Its transformer, `TypstMarkerSupport`, does what TeaVM's `PlatformMarkerSupport`
   does for `@PlatformMarker`: it folds the condition and removes the unreachable
   blocks before the dependency analysis, so the classes only used by the cut
   branch are never reached. As with the platform markers, `TeaVM.isTypst()` must
   appear in the condition itself, not behind a helper method.

   | Condition | Where | What it cuts |
   |---|---|---|
   | `&& TeaVM.isTypst() == false` on the ELK choice | `net.atmp.CucaDiagram` | ELK and EMF |
   | `TeaVM.isTypst() == false &&` | `FileFormat`, `TextBlockExporter.exportToC` | PDF (OpenPDF) and PNG (plutovg) |
   | `if (TeaVM.isTypst() == false)` | `CommandCreoleBuilder`, `CreoleParser` | `<math>`, `<latex>` (JLaTeXMath) |
   | `if (TeaVM.isTypst() == false)` | `PSystemBuilderC` | `@startmath`, `@startlatex`, license and version diagrams |

   Compared with SJPP, the sources compile as they are (no preprocessing step,
   no `JAVA8` block split around a `TYPST` one), and an IDE sees both branches.

## Building and measuring

```
gradlew :plantuml-typst:generateC
python plantuml-typst/count_try.py plantuml-typst/build/generated/teavm/c
```

This subproject compiles `src/main/java` as it is, and compiles `TypstPluginC`
with TeaVM C and the property `plantuml.typst=true` (same settings as the root project's
`c` block). The C lands in `plantuml-typst/build/generated/teavm/c/`, with the
`CMakeLists.txt` and the native files of `src/teavm-c` (without the resources
of OpenPDF and JLaTeXMath), so the native executable builds as described in
`src/teavm-c/README.md`, and reads the source on its standard input:

```
cmd /c "plantuml-typst\build\generated\teavm\c\bin\plantuml.exe < mindmap.puml > test.svg"
```

(On Windows, go through `cmd /c`: PowerShell has no `<` and re-encodes what
goes through a pipe.)

`count_try.py` reads `all.txt`: TeaVM does not delete the `.c` files of an
earlier generation, so counting every `.c` file of the folder also counts the
classes of another entry point.

`gradlew :generateC -PteavmCMainClass=TypstPluginC` compiles the same entry
point without the property (`TeaVM.isTypst()` is `false`, nothing is cut), in
the root project's output.

## What remains

After the last measure (539), the handlers left were roughly:

| Area | About |
|---|---|
| Preprocessor (`tim`, `preproc`): `Stdlib` (sprites, images, JSON), `TContext.executeInclude*`, themes | 135 |
| Files and decompression (`nio`, `security`, `ZipReaderIo`, jzlib, `Decompressor`) | 50 |
| TeaVM classlib (`java.util`, `java.net.URI`, `java.util.regex`, time zones) | 50 |
| Parsing and drawing (`command`, `chart`, `yaml`, `svek`, `sdot`, `sanskrit`, `gantt`...) | 245 |

Removing them from the Java sources has a floor: the handlers of the TeaVM
classlib cannot be removed from PlantUML, only avoided. The options are:

1. **Keep cutting with `TeaVM.isTypst()`**: local files and `!include` of local files
   make little sense in a plugin; the standard library could be kept, read
   from the embedded resources only.
2. **Rewrite the exception handling in the source**: replace the exceptions
   used as control flow (`NumberFormatException`, `NoSuchColorException`,
   `StyleParsingException`, `EaterException`...) by return values. Long, and
   a risk for the JVM build.
3. **Rewrite the bytecode** before TeaVM (ASM): every `throw` sets a pending
   exception and returns, every call is followed by a check. No change to the
   sources, and it covers the classlib.
4. **Patch the C generator of TeaVM** to emit the same "check after each
   call" instead of `setjmp`: the runtime already has call site tables and a
   `TEAVM_JUMP_SUPPORTED=0` mode (untested), and the legacy (non-GC) Wasm
   backend of TeaVM worked without `setjmp`. The cleanest, and a contribution
   that could go upstream, but it means a fork of TeaVM.

## Next steps

1. Measure again after the last cuts (and check that `TeaVM.isTypst()` cuts as
   much as the SJPP define did: 539 before the last cuts).
2. Choose between options 1 to 4 above, or a mix (`TeaVM.isTypst()` cuts first, then a
   TeaVM patch for what is left).
3. Compile the C to `wasm32` (clang or wasi-sdk), stub WASI, check the size of
   the module and its memory (the heap of the C build is fixed at 64 MB).
4. Add the exported `render` function (wasm-minimal-protocol) and a Typst
   package around it.
