# Vega tests of the formulas (`@startmath`, `@startlatex`, `<math>`, `<latex>`)

See the [Vega README](../README.md) for the test harness and execution notes.

Everything is drawn by the renderer of this repository
(JLaTeXMath as paths on a `UGraphic`), so these references need no external
jar. The SVG references have `decimal: 1`.

| Directory | What it checks |
|-----------|----------------|
| (here) | the first corpus of phase 0: one formula per file, the PNG baselines of the original renderer are in `../../jlatexmath-corpus` |
| `asciimath/` | the AsciiMath syntax (`@startmath`): fractions, roots, sums, integrals, limits, matrices, cases, Greek, relations, sets, logic, arrows, accents, fonts, text, functions, brackets, symbols, colors |
| `latex/` | the LaTeX of JLaTeXMath, by theme: one file has several constructs on a line, so that a regression shows on a family of symbols |
| `inline/` | `<math>` and `<latex>` in Creole, in the diagrams: where a label can be, with colors, styles, skinparams (`monochrome`, `handwritten`, `dpi`), `scale`, several pages |
| `options/` | `color`, `backgroundcolor`, `scale`, `dpi` of `@startmath` and `@startlatex`, also wrong values |
| `errors/` | a formula that cannot be made: its source is shown as it is |
| `cjk/` | text that no TeX font can draw (Chinese, Japanese, Korean, Arabic, emoji): drawn with the font of the diagram |
| `formats/` | PDF, TikZ (`output: latex`) and text outputs of a formula |

A test must give the same result whatever ran before it: Vega runs all the tests
in one JVM, in the order of the paths, and a formula that changes the next ones
makes a reference true only in one order (this happened: `\sum\nolimits` changed
every later `\sum`, see `latex/limits-do-not-leak` and `StateLeakTest`). So a test
defines what it uses (`\newcommand`, `\definecolor` are global in the library, a
later formula could use them without defining them). The references were made in
five different orders (normal, reverse, three shuffles) with identical results.

When reviewing a reference, a quick way to inspect it is to render the same
file to PNG (`java -jar plantuml.jar -tpng *.puml`).

Known behaviours of the library, kept in the references: in `cases`, the text
after `&` is not separated from the preceding formula; `\cancel`, `\color`
(as a switch), `\xleftrightarrow`, `\framebox`, `\hrule`, `\hskip`, `\textsl`,
`\emph`, `\dotsm` and a few others do not exist in JLaTeXMath 1.0.7; `%` and
`&` in a quoted AsciiMath text are TeX characters.
