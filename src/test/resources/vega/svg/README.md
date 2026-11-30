# SVG rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the sVG-specific regressions grouped by generated IDs, interactivity, and rendering options.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Id | 13 |
| T02 | Interactive | 3 |
| T03 | Option | 3 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Id | `id/commons_01` | `id/commons_01.puml` | Regression case for Commons 01. | SVG | — |
| T01 — Id | `id/component_01` | `id/component_01.puml` | Regression case for Component 01. | SVG | — |
| T01 — Id | `id/component_02` | `id/component_02.puml` | Regression case for Component 02. | SVG | — |
| T01 — Id | `id/component_03` | `id/component_03.puml` | Regression case for Component 03. | SVG | — |
| T01 — Id | `id/mindmap_01` | `id/mindmap_01.puml` | Regression case for Mindmap 01. | SVG | — |
| T01 — Id | `id/mindmap_02_horizontal_alignment` | `id/mindmap_02_horizontal_alignment.puml` | Regression case for Mindmap 02 Horizontal Alignment. | SVG | — |
| T01 — Id | `id/sequence_01` | `id/sequence_01.puml` | Regression case for Sequence 01. | SVG | — |
| T01 — Id | `id/sequence_02` | `id/sequence_02.puml` | Regression case for Sequence 02. | SVG | — |
| T01 — Id | `id/state_01` | `id/state_01.puml` | Regression case for State 01. | SVG | — |
| T01 — Id | `id/state_02` | `id/state_02.puml` | Regression case for State 02. | SVG | — |
| T01 — Id | `id/state_03` | `id/state_03.puml` | Regression case for State 03. | SVG | — |
| T01 — Id | `id/state_04` | `id/state_04.puml` | Regression case for State 04. | SVG | — |
| T01 — Id | `id/state_05` | `id/state_05.puml` | Regression case for State 05. | SVG | — |
| T02 — Interactive | `interactive/SVG0004_Svek` | `interactive/SVG0004_Svek.puml` | (1 entities) | SVG | — |
| T02 — Interactive | `interactive/SVG0005_Svek` | `interactive/SVG0005_Svek.puml` | (2 entities) | SVG | — |
| T02 — Interactive | `interactive/SVG0006_Svek` | `interactive/SVG0006_Svek.puml` | (4 entities) | SVG | — |
| T03 — Option | `option/sequence_desc` | `option/sequence_desc.puml` | Regression case for Sequence Desc. | SVG | — |
| T03 — Option | `option/sequence_title` | `option/sequence_title.puml` | Regression case for Sequence Title. | SVG | — |
| T03 — Option | `option/sequence_title_title` | `option/sequence_title_title.puml` | Regression case for Sequence Title Title. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
