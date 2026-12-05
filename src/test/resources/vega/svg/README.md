# SVG rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the sVG-specific regressions grouped by generated IDs, interactivity, and rendering options.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Id | 13 |
| R02 | Interactive | 3 |
| R03 | Option | 3 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Id | `R01.01` | `id/R01.01-commons-01.puml` | Regression case for Commons 01. | SVG | — |
|  | `R01.02` | `id/R01.02-component-01.puml` | Regression case for Component 01. | SVG | — |
|  | `R01.03` | `id/R01.03-component-02.puml` | Regression case for Component 02. | SVG | — |
|  | `R01.04` | `id/R01.04-component-03.puml` | Regression case for Component 03. | SVG | — |
|  | `R01.05` | `id/R01.05-mindmap-01.puml` | Regression case for Mindmap 01. | SVG | — |
|  | `R01.06` | `id/R01.06-mindmap-02-horizontal-alignment.puml` | Regression case for Mindmap 02 Horizontal Alignment. | SVG | — |
|  | `R01.07` | `id/R01.07-sequence-01.puml` | Regression case for Sequence 01. | SVG | — |
|  | `R01.08` | `id/R01.08-sequence-02.puml` | Regression case for Sequence 02. | SVG | — |
|  | `R01.09` | `id/R01.09-state-01.puml` | Regression case for State 01. | SVG | — |
|  | `R01.10` | `id/R01.10-state-02.puml` | Regression case for State 02. | SVG | — |
|  | `R01.11` | `id/R01.11-state-03.puml` | Regression case for State 03. | SVG | — |
|  | `R01.12` | `id/R01.12-state-04.puml` | Regression case for State 04. | SVG | — |
|  | `R01.13` | `id/R01.13-state-05.puml` | Regression case for State 05. | SVG | — |
| R02 — Interactive | `R02.01` | `interactive/R02.01-svg0004-svek.puml` | (1 entities) | SVG | — |
|  | `R02.02` | `interactive/R02.02-svg0005-svek.puml` | (2 entities) | SVG | — |
|  | `R02.03` | `interactive/R02.03-svg0006-svek.puml` | (4 entities) | SVG | — |
| R03 — Option | `R03.01` | `option/R03.01-sequence-desc.puml` | Regression case for Sequence Desc. | SVG | — |
|  | `R03.02` | `option/R03.02-sequence-title.puml` | Regression case for Sequence Title. | SVG | — |
|  | `R03.03` | `option/R03.03-sequence-title-title.puml` | Regression case for Sequence Title Title. | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
