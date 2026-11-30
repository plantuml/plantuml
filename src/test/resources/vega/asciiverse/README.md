# ASCII rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the text-based diagram rendering, including alternate sequences and ASCII/Unicode output.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Alternative and parallel sequence fragments | 8 |
| T02 | Basic | 3 |
| T03 | Divider | 3 |
| T04 | Group | 1 |
| T05 | Hello | 2 |
| T06 | Layout | 4 |
| T07 | Leftmsg | 3 |
| T08 | Multiline | 1 |
| T09 | Nested | 1 |
| T10 | Note | 4 |
| T11 | Partition | 1 |
| T12 | Self | 1 |
| T13 | Selfnote | 5 |
| T14 | Timeline | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Alternative and parallel sequence fragments | `altpar_001` | `altpar_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_002` | `altpar_002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_003` | `altpar_003.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_004` | `altpar_004.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_005` | `altpar_005.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_006` | `altpar_006.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_007` | `altpar_007.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T01 — Alternative and parallel sequence fragments | `altpar_008` | `altpar_008.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
| T02 — Basic | `basic_001` | `basic_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T02 — Basic | `basic_002` | `basic_002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T02 — Basic | `basic_003` | `basic_003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T03 — Divider | `divider_001` | `divider_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T03 — Divider | `divider_002` | `divider_002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T03 — Divider | `divider_003` | `divider_003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T04 — Group | `group_001` | `group_001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T05 — Hello | `hello_001` | `hello_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T05 — Hello | `hello_002` | `hello_002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T06 — Layout | `layout_001` | `layout_001.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
| T06 — Layout | `layout_002` | `layout_002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T06 — Layout | `layout_002b` | `layout_002b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T06 — Layout | `layout_003` | `layout_003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T07 — Leftmsg | `leftmsg_001` | `leftmsg_001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T07 — Leftmsg | `leftmsg_002` | `leftmsg_002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T07 — Leftmsg | `leftmsg_003` | `leftmsg_003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T08 — Multiline | `multiline_001` | `multiline_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T09 — Nested | `nested_001` | `nested_001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T10 — Note | `note_001` | `note_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T10 — Note | `note_002` | `note_002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T10 — Note | `note_003` | `note_003.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T10 — Note | `note_004` | `note_004.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T11 — Partition | `partition_001` | `partition_001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T12 — Self | `self_001` | `self_001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T13 — Selfnote | `selfnote_001` | `selfnote_001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T13 — Selfnote | `selfnote_001b` | `selfnote_001b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T13 — Selfnote | `selfnote_001c` | `selfnote_001c.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T13 — Selfnote | `selfnote_002` | `selfnote_002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T13 — Selfnote | `selfnote_003` | `selfnote_003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T14 — Timeline | `timeline_001` | `timeline_001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T14 — Timeline | `timeline_002` | `timeline_002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
