# TikZ output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the tikZ/LaTeX output, math labels, scaling, and related SVG output.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | TIKZ | 7 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — TIKZ | `R01.01` | `R01.01-tikz-1926-svg.puml` | activity3 | SVG | — |
|  | `R01.02` | `R01.02-tikz-1926.puml` | activity3 | SVG, TeX | — |
|  | `R01.03` | `R01.03-tikz-math-inline.puml` | (2 entities) | TeX | — |
|  | `R01.04` | `R01.04-tikz-scale-down.puml` | (2 participants) | SVG, TeX | — |
|  | `R01.05` | `R01.05-tikz-scale-nested-scale.puml` | (2 participants) | SVG, TeX | — |
|  | `R01.06` | `R01.06-tikz-scale-up.puml` | (2 participants) | SVG, TeX | — |
|  | `R01.07` | `R01.07-tikz01.puml` | (2 participants) | TeX | — |
