# TikZ output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the tikZ/LaTeX output, math labels, scaling, and related SVG output.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | TIKZ | 7 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — TIKZ | `tikz-1926-svg` | `tikz-1926-svg.puml` | activity3 | SVG | — |
| T01 — TIKZ | `tikz-1926` | `tikz-1926.puml` | activity3 | SVG, TeX | — |
| T01 — TIKZ | `tikz-math-inline` | `tikz-math-inline.puml` | (2 entities) | TeX | — |
| T01 — TIKZ | `tikz-scale-down` | `tikz-scale-down.puml` | (2 participants) | SVG, TeX | — |
| T01 — TIKZ | `tikz-scale-nested-scale` | `tikz-scale-nested-scale.puml` | (2 participants) | SVG, TeX | — |
| T01 — TIKZ | `tikz-scale-up` | `tikz-scale-up.puml` | (2 participants) | SVG, TeX | — |
| T01 — TIKZ | `tikz01` | `tikz01.puml` | (2 participants) | TeX | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
