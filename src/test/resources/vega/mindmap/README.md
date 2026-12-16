# MindMap — Vega test plan

## Objective

Provide requirement-based non-regression tests for the [MindMap](../../../../main/java/net/sourceforge/plantuml/mindmap/)
syntax (`@startmindmap` / `@endmindmap`), as documented on <https://plantuml.com/mindmap-diagram>, in pixels and as
text.

See the [Vega README](../README.md) for the test harness and execution notes.

T01 to T13 follow the sections of the documentation page, in order; T14 holds what only the text output has to say.
Every test is rendered as SVG, UTXT and ATXT. The text output is drawn by
[`MindMapTxt`](../../../../main/java/net/sourceforge/plantuml/mindmap/txt/MindMapTxt.java): the layout of the pixel
rendering (`FingerImpl`, `Tetris`) in characters, on the box-drawing canvas shared with WBS
([`ACanvas`](../../../../main/java/net/sourceforge/plantuml/asciiverse/ACanvas.java)). The curves become a bus with
rounded elbows (UTXT); colors, sprites and OpenIconic are left out; a `RoundCorner` above 0 rounds the boxes in UTXT
(the default), and the `HorizontalAlignment` of the style places the lines in them. ATXT draws as the sequence diagrams
do: ``, . ` '`` for every corner, of a box as of a line, and `+` where a line meets a border or another line; it is also
airier, with a space between the text and the border of a box, and a blank row between two stacked siblings.

The other MindMap tests are in [`nonreg/mindmap`](../nonreg/mindmap/) (parsing, SVG only).

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | OrgMode syntax |
| T02 | Markdown syntax |
| T03 | Arithmetic notation |
| T04 | Multilines |
| T05 | Multiroot mindmap |
| T06 | Colors |
| T07 | Removing box |
| T08 | Changing diagram direction (`left side`) |
| T09 | Change (whole) diagram orientation |
| T10 | Complete example |
| T11 | Changing style |
| T12 | Word wrap |
| T13 | Creole |
| T14 | Text output |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — OrgMode | `T01.01` | `T01.01-orgmode-syntax.puml` | `*` levels; a child goes as close to its previous siblings as its box allows | SVG, UTXT, ATXT | — |
| T02 — Markdown | `T02.01` | `T02.01-markdown-header.puml` | `#` levels | SVG, UTXT, ATXT | — |
|  | `T02.02` | `T02.02-markdown-indented-list.puml` | `*` indented with tabs | SVG, UTXT, ATXT | — |
| T03 — Arithmetic | `T03.01` | `T03.01-arithmetic-notation.puml` | `+` on the right, `-` on the left | SVG, UTXT, ATXT | — |
| T04 — Multilines | `T04.01` | `T04.01-multilines-code.puml` | `:...;` labels with `<code>`; `<U+003B>` | SVG, UTXT, ATXT | — |
|  | `T04.02` | `T04.02-multilines-both-sides.puml` | `:...;` labels on both sides | SVG, UTXT, ATXT | — |
| T05 — Multiroot | `T05.01` | `T05.01-multiroot.puml` | Two roots: two mindmaps, one below the other | SVG, UTXT, ATXT | — |
| T06 — Colors | `T06.01` | `T06.01-colors-inline-orgmode.puml` | `*[#color]` | SVG, UTXT, ATXT | — |
|  | `T06.02` | `T06.02-colors-inline-arithmetic.puml` | `+[#color]` and `-[#color]` | SVG, UTXT, ATXT | — |
|  | `T06.03` | `T06.03-colors-style-orgmode.puml` | `<<style>>` | SVG, UTXT, ATXT | — |
|  | `T06.04` | `T06.04-colors-style-branch.puml` | A style applied to a branch (`.myStyle *`) | SVG, UTXT, ATXT | — |
| T07 — Removing box | `T07.01` | `T07.01-boxless-some.puml` | `***_`: some ideas without a box | SVG, UTXT, ATXT | — |
|  | `T07.02` | `T07.02-boxless-all.puml` | Every idea without a box, the root included | SVG, UTXT, ATXT | — |
|  | `T07.03` | `T07.03-boxless-arithmetic-both-sides.puml` | `+++_` and `--_`, on both sides | SVG, UTXT, ATXT | — |
| T08 — Direction | `T08.01` | `T08.01-left-side.puml` | `left side` | SVG, UTXT, ATXT | — |
| T09 — Orientation | `T09.01` | `T09.01-orientation-left-to-right.puml` | The default | SVG, UTXT, ATXT | — |
|  | `T09.02` | `T09.02-orientation-top-to-bottom.puml` | `top to bottom direction` | SVG, UTXT, ATXT | — |
|  | `T09.03` | `T09.03-orientation-right-to-left.puml` | `right to left direction` | SVG, UTXT, ATXT | — |
|  | `T09.04` | `T09.04-orientation-bottom-to-top.puml` | `top to bottom direction` and `left side` | SVG, UTXT, ATXT | — |
| T10 — Complete example | `T10.01` | `T10.01-complete-example.puml` | Title, caption, header, footer, legend, `<&icon>` (the title is the only chrome of the text output) | SVG, UTXT, ATXT | — |
| T11 — Style | `T11.01` | `T11.01-style-node-depth.puml` | `node` and `:depth(1)` | SVG, UTXT, ATXT | — |
|  | `T11.02` | `T11.02-style-boxless.puml` | `boxless` | SVG, UTXT, ATXT | — |
| T12 — Word wrap | `T12.01` | `T12.01-word-wrap.puml` | `MaximumWidth`, `HorizontalAlignment center`, `RoundCorner 0` on the root and the leaves, `\n` (the text output does not wrap) | SVG, UTXT, ATXT | — |
| T13 — Creole | `T13.01` | `T13.01-creole.puml` | Creole and HTML markup (kept as written in the text output), `<U+221E>`, `<&icon>`; `left side` then `right side` | SVG, UTXT, ATXT | — |
| T14 — Text output | `T14.01` | `T14.01-text-packing.puml` | Children packed against a sibling with many children | SVG, UTXT, ATXT | — |
|  | `T14.02` | `T14.02-text-top-to-bottom-both-sides.puml` | Top to bottom, ideas below and above the root | SVG, UTXT, ATXT | — |

## Notes

> - The examples of T01 to T13 are written after those of the documentation page, section by section; the image of
>   the Creole example (`<img:...>`) is left out, so that the tests need no network.
