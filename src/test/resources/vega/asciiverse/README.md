# ASCII rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the text-based diagram rendering, including alternate sequences and ASCII/Unicode output.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Alternative and parallel sequence fragments | 8 |
| R02 | Basic | 3 |
| R03 | Divider | 3 |
| R04 | Group | 1 |
| R05 | Hello | 2 |
| R06 | Layout | 4 |
| R07 | Leftmsg | 3 |
| R08 | Multiline | 1 |
| R09 | Nested | 1 |
| R10 | Note | 4 |
| R11 | Partition | 1 |
| R12 | Self | 1 |
| R13 | Selfnote | 5 |
| R14 | Timeline | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Alternative and parallel sequence fragments | `R01.01` | `R01.01-altpar-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.02` | `R01.02-altpar-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.03` | `R01.03-altpar-003.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.04` | `R01.04-altpar-004.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.05` | `R01.05-altpar-005.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.06` | `R01.06-altpar-006.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.07` | `R01.07-altpar-007.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R01.08` | `R01.08-altpar-008.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
| R02 — Basic | `R02.01` | `R02.01-basic-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R02.02` | `R02.02-basic-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R02.03` | `R02.03-basic-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R03 — Divider | `R03.01` | `R03.01-divider-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R03.02` | `R03.02-divider-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R03.03` | `R03.03-divider-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R04 — Group | `R04.01` | `R04.01-group-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| R05 — Hello | `R05.01` | `R05.01-hello-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R05.02` | `R05.02-hello-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R06 — Layout | `R06.01` | `R06.01-layout-001.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R06.02` | `R06.02-layout-002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R06.03` | `R06.03-layout-002b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R06.04` | `R06.04-layout-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R07 — Leftmsg | `R07.01` | `R07.01-leftmsg-001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R07.02` | `R07.02-leftmsg-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R07.03` | `R07.03-leftmsg-003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| R08 — Multiline | `R08.01` | `R08.01-multiline-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R09 — Nested | `R09.01` | `R09.01-nested-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| R10 — Note | `R10.01` | `R10.01-note-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R10.02` | `R10.02-note-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R10.03` | `R10.03-note-003.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R10.04` | `R10.04-note-004.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R11 — Partition | `R11.01` | `R11.01-partition-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| R12 — Self | `R12.01` | `R12.01-self-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| R13 — Selfnote | `R13.01` | `R13.01-selfnote-001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R13.02` | `R13.02-selfnote-001b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R13.03` | `R13.03-selfnote-001c.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R13.04` | `R13.04-selfnote-002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R13.05` | `R13.05-selfnote-003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| R14 — Timeline | `R14.01` | `R14.01-timeline-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `R14.02` | `R14.02-timeline-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
