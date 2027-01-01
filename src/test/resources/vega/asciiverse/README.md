# ASCII rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the text-based diagram rendering, including alternate sequences and ASCII/Unicode output.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Alternative and parallel sequence fragments |
| T02 | Basic |
| T03 | Divider |
| T04 | Group |
| T05 | Hello |
| T06 | Layout |
| T07 | Leftmsg |
| T08 | Multiline |
| T09 | Nested |
| T10 | Note |
| T11 | Partition |
| T12 | Self |
| T13 | Selfnote |
| T14 | Timeline |
| T15 | Ref |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Alternative and parallel sequence fragments | `T01.01` | `T01.01-altpar-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.02` | `T01.02-altpar-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.03` | `T01.03-altpar-003.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.04` | `T01.04-altpar-004.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.05` | `T01.05-altpar-005.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.06` | `T01.06-altpar-006.puml` | (4 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.07` | `T01.07-altpar-007.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T01.08` | `T01.08-altpar-008.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
| T02 — Basic | `T02.01` | `T02.01-basic-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T02.02` | `T02.02-basic-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T02.03` | `T02.03-basic-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T03 — Divider | `T03.01` | `T03.01-divider-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T03.02` | `T03.02-divider-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T03.03` | `T03.03-divider-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T04 — Group | `T04.01` | `T04.01-group-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T05 — Hello | `T05.01` | `T05.01-hello-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T05.02` | `T05.02-hello-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T06 — Layout | `T06.01` | `T06.01-layout-001.puml` | (5 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T06.02` | `T06.02-layout-002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T06.03` | `T06.03-layout-002b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T06.04` | `T06.04-layout-003.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T07 — Leftmsg | `T07.01` | `T07.01-leftmsg-001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T07.02` | `T07.02-leftmsg-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T07.03` | `T07.03-leftmsg-003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T08 — Multiline | `T08.01` | `T08.01-multiline-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T09 — Nested | `T09.01` | `T09.01-nested-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T10 — Note | `T10.01` | `T10.01-note-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T10.02` | `T10.02-note-002.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T10.03` | `T10.03-note-003.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T10.04` | `T10.04-note-004.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T11 — Partition | `T11.01` | `T11.01-partition-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
| T12 — Self | `T12.01` | `T12.01-self-001.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T12.02` | `T12.02-self-002.puml` | (2 participants) | Unicode text, ASCII text | — |
| T13 — Selfnote | `T13.01` | `T13.01-selfnote-001.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T13.02` | `T13.02-selfnote-001b.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T13.03` | `T13.03-selfnote-001c.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T13.04` | `T13.04-selfnote-002.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T13.05` | `T13.05-selfnote-003.puml` | (1 participants) | SVG, Unicode text, ASCII text, text | — |
| T14 — Timeline | `T14.01` | `T14.01-timeline-001.puml` | (3 participants) | SVG, Unicode text, ASCII text, text | — |
|  | `T14.02` | `T14.02-timeline-002.puml` | (2 participants) | SVG, Unicode text, ASCII text, text | — |
| T15 — Ref | `T15.01` | `T15.01-ref-001.puml` | (2 participants) | Unicode text, ASCII text | — |
|  | `T15.02` | `T15.02-ref-002.puml` | (4 participants) | Unicode text, ASCII text | — |
|  | `T15.03` | `T15.03-ref-003.puml` | (2 participants) | Unicode text, ASCII text | — |
|  | `T15.04` | `T15.04-ref-004.puml` | (2 participants) | Unicode text, ASCII text | — |
