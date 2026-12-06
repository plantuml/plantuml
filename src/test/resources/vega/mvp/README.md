# Minimum viable product (MVP) tests — Vega test plan

## Objective

Provide requirement-based non-regression tests for the small end-to-end SVG and text-output examples, including debug and skipped cases.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Hello | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Hello | `R01.01` | `R01.01-hello-both.puml` | (2 participants) | SVG, text | — |
|  | `R01.02` | `R01.02-hello-debug-skipped.puml` | Regression case for Hello Debug Skipped. | text | — |
|  | `R01.03` | `R01.03-hello-debug.puml` | Regression case for Hello Debug. (expected status 0) | text | — |
|  | `R01.04` | `R01.04-hello-svg.puml` | (2 participants) | SVG | — |
