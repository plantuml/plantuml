# Component diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the component-diagram node styling and edge-label behavior.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Node-style edge-label rendering | 3 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Node-style edge-label rendering | `node-style-edge-label-decorations` | `node-style-edge-label-decorations.puml` | Regression case for Node Style Edge Label Decorations. | SVG | — |
| T01 — Node-style edge-label rendering | `node-style-edge-label-per-link` | `node-style-edge-label-per-link.puml` | Regression case for Node Style Edge Label Per Link. | SVG | — |
| T01 — Node-style edge-label rendering | `node-style-edge-label-skinparam` | `node-style-edge-label-skinparam.puml` | Regression case for Node Style Edge Label Skinparam. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
