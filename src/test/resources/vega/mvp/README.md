# Minimum viable product (MVP) tests — Vega test plan

## Objective

Provide requirement-based non-regression tests for the small end-to-end SVG and text-output examples, including debug and skipped cases.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Hello | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Hello | `T01.01` | `T01.01-hello-both.puml` | (2 participants) | SVG, text | — |
|  | `T01.02` | `T01.02-hello-debug-skipped.puml` | Regression case for Hello Debug Skipped. | text | — |
|  | `T01.03` | `T01.03-hello-debug.puml` | Regression case for Hello Debug. (expected status 0) | text | — |
|  | `T01.04` | `T01.04-hello-svg.puml` | (2 participants) | SVG | — |
