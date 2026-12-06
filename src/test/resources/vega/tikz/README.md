# TikZ output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the tikZ/LaTeX output, math labels, scaling, and related SVG output.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | TIKZ | 7 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — TIKZ | `T01.01` | `T01.01-tikz-1926-svg.puml` | activity3 | SVG | — |
|  | `T01.02` | `T01.02-tikz-1926.puml` | activity3 | SVG, TeX | — |
|  | `T01.03` | `T01.03-tikz-math-inline.puml` | (2 entities) | TeX | — |
|  | `T01.04` | `T01.04-tikz-scale-down.puml` | (2 participants) | SVG, TeX | — |
|  | `T01.05` | `T01.05-tikz-scale-nested-scale.puml` | (2 participants) | SVG, TeX | — |
|  | `T01.06` | `T01.06-tikz-scale-up.puml` | (2 participants) | SVG, TeX | — |
|  | `T01.07` | `T01.07-tikz01.puml` | (2 participants) | TeX | — |
