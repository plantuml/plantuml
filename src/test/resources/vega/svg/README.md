# SVG rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the SVG-specific regressions grouped by generated IDs, interactivity, and rendering options.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Id | 13 |
| T02 | Interactive | 3 |
| T03 | Option | 3 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Id | `T01.01` | `id/T01.01-commons-01.puml` | Regression case for Commons 01. | SVG | — |
|  | `T01.02` | `id/T01.02-component-01.puml` | Regression case for Component 01. | SVG | — |
|  | `T01.03` | `id/T01.03-component-02.puml` | Regression case for Component 02. | SVG | — |
|  | `T01.04` | `id/T01.04-component-03.puml` | Regression case for Component 03. | SVG | — |
|  | `T01.05` | `id/T01.05-mindmap-01.puml` | Regression case for Mindmap 01. | SVG | — |
|  | `T01.06` | `id/T01.06-mindmap-02-horizontal-alignment.puml` | Regression case for Mindmap 02 Horizontal Alignment. | SVG | — |
|  | `T01.07` | `id/T01.07-sequence-01.puml` | Regression case for Sequence 01. | SVG | — |
|  | `T01.08` | `id/T01.08-sequence-02.puml` | Regression case for Sequence 02. | SVG | — |
|  | `T01.09` | `id/T01.09-state-01.puml` | Regression case for State 01. | SVG | — |
|  | `T01.10` | `id/T01.10-state-02.puml` | Regression case for State 02. | SVG | — |
|  | `T01.11` | `id/T01.11-state-03.puml` | Regression case for State 03. | SVG | — |
|  | `T01.12` | `id/T01.12-state-04.puml` | Regression case for State 04. | SVG | — |
|  | `T01.13` | `id/T01.13-state-05.puml` | Regression case for State 05. | SVG | — |
| T02 — Interactive | `T02.01` | `interactive/T02.01-svg0004-svek.puml` | (1 entities) | SVG | — |
|  | `T02.02` | `interactive/T02.02-svg0005-svek.puml` | (2 entities) | SVG | — |
|  | `T02.03` | `interactive/T02.03-svg0006-svek.puml` | (4 entities) | SVG | — |
| T03 — Option | `T03.01` | `option/T03.01-sequence-desc.puml` | Regression case for Sequence Desc. | SVG | — |
|  | `T03.02` | `option/T03.02-sequence-title.puml` | Regression case for Sequence Title. | SVG | — |
|  | `T03.03` | `option/T03.03-sequence-title-title.puml` | Regression case for Sequence Title Title. | SVG | — |
