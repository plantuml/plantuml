# Work Breakdown Structure — Vega test plan

## Objective

Provide requirement-based non-regression tests for [WBS](../../../../main/java/net/sourceforge/plantuml/wbs/) sizing,
pseudo-node behavior, and the syntax documented on <https://plantuml.com/wbs-diagram>, in pixels and as text.

See the [Vega README](../README.md) for the test harness and execution notes.

T03 to T13 follow the sections of the documentation page, in order; T14 holds what only the text output has to say.
Every test is rendered as SVG, UTXT and ATXT. The text output is drawn by
[`WbsTxt`](../../../../main/java/net/sourceforge/plantuml/wbs/txt/WbsTxt.java): the layout of the pixel rendering
(`Fork`, `ITFComposed`, `ITFLeaf`) in characters, on the box-drawing canvas shared with MindMap
([`ACanvas`](../../../../main/java/net/sourceforge/plantuml/asciiverse/ACanvas.java)). Colors, sprites, OpenIconic
and the arrows between nodes are left out of it; a `RoundCorner` above 0 rounds the boxes in UTXT, and the
`HorizontalAlignment` of the style places the lines in them. ATXT draws as the sequence diagrams do: ``, . ` '`` for
every corner, of a box as of a line, and `+` where a line meets a border or another line; it is also
airier, with a space between the text and the border of a box, and a blank row between two stacked siblings, as
between a box and its first children.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Autowidth |
| T02 | Pseudo (the documentation's "Skipping a layer") |
| T03 | OrgMode syntax |
| T04 | Change direction (`<` and `>`) |
| T05 | Arithmetic notation |
| T06 | Multilines |
| T07 | Removing box |
| T09 | Colors |
| T10 | Using style |
| T11 | Word wrap |
| T12 | Arrows between WBS elements |
| T13 | Creole |
| T14 | Text output |

T08 is left free: "Skipping a layer" is T02.

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Autowidth | `T01.01` | `T01.01-autowidth.puml` | `width auto`: the boxes of the siblings are as wide as the widest one | SVG, UTXT, ATXT | — |
| T02 — Pseudo | `T02.01` | `T02.01-pseudo-node-multiple.puml` | Two pseudo nodes (`**_` without a label): the line from the bus goes straight on to their children | SVG, UTXT, ATXT | — |
|  | `T02.02` | `T02.02-pseudo-node.puml` | One pseudo node beside a regular one | SVG, UTXT, ATXT | — |
| T03 — OrgMode | `T03.01` | `T03.01-orgmode-syntax.puml` | `*` levels | SVG, UTXT, ATXT | — |
| T04 — Direction | `T04.01` | `T04.01-direction-left-right.puml` | `***<` and `****>`: children on both sides of the line, on the same rows | SVG, UTXT, ATXT | — |
| T05 — Arithmetic | `T05.01` | `T05.01-arithmetic-notation.puml` | `+` and `-` levels, `-` on the left | SVG, UTXT, ATXT | — |
| T06 — Multilines | `T06.01` | `T06.01-multilines.puml` | `:...;` labels: the line leaves from the middle of the box | SVG, UTXT, ATXT | — |
| T07 — Removing box | `T07.01` | `T07.01-boxless-arithmetic-several.puml` | `++_`: some nodes without a box | SVG, UTXT, ATXT | — |
|  | `T07.02` | `T07.02-boxless-arithmetic-all.puml` | Every node without a box, the root included | SVG, UTXT, ATXT | — |
|  | `T07.03` | `T07.03-boxless-orgmode-several.puml` | `**_`: some nodes without a box | SVG, UTXT, ATXT | — |
|  | `T07.04` | `T07.04-boxless-orgmode-all.puml` | Every node without a box, the root included | SVG, UTXT, ATXT | — |
| T09 — Colors | `T09.01` | `T09.01-colors-inline-orgmode.puml` | `*[#color]` | SVG, UTXT, ATXT | — |
|  | `T09.02` | `T09.02-colors-inline-arithmetic.puml` | `+[#color]` | SVG, UTXT, ATXT | — |
|  | `T09.03` | `T09.03-colors-style-orgmode.puml` | `<<style>>` with `*` | SVG, UTXT, ATXT | — |
|  | `T09.04` | `T09.04-colors-style-arithmetic.puml` | `<<style>>` with `+` | SVG, UTXT, ATXT | — |
| T10 — Style | `T10.01` | `T10.01-style-depth-arrow-boxless.puml` | `:depth()`, `arrow`, `boxless`; `RoundCorner` on the root | SVG, UTXT, ATXT | — |
| T11 — Word wrap | `T11.01` | `T11.01-word-wrap.puml` | `MaximumWidth`, `HorizontalAlignment center`, `\n` (the text output does not wrap) | SVG, UTXT, ATXT | — |
| T12 — Arrows | `T12.01` | `T12.01-arrows-alias-as.puml` | `"label" as alias`, `->` and `..>` (not in the text output) | SVG, UTXT, ATXT | — |
|  | `T12.02` | `T12.02-arrows-alias-parentheses.puml` | `**(alias)` (not in the text output) | SVG, UTXT, ATXT | — |
| T13 — Creole | `T13.01` | `T13.01-creole.puml` | Creole and HTML markup (kept as written in the text output), `<U+221E>`, `<&icon>` | SVG, UTXT, ATXT | — |
| T14 — Text output | `T14.01` | `T14.01-text-title-single-child.puml` | The title above the tree; a root wider than its only child, the line straight | SVG, UTXT, ATXT | — |
|  | `T14.02` | `T14.02-text-boxless-root-left-children.puml` | A root and a child without a box, left children wider than their parent | SVG, UTXT, ATXT | — |

## Notes

> - The examples of T03 to T13 are written after those of the documentation page, section by section; the image of
>   the Creole example (`<img:...>`) is left out, so that the tests need no network.
