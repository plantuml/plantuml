# Crash regressions — Vega test plan

## Objective

Provide requirement-based non-regression tests for the inputs that exercise parsing, drawing, and finalization paths that must not crash.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Crash | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Crash | `R01.01` | `R01.01-crash-not-crashing.puml` | Crash Diagram (expected status 0) | SVG | — |
|  | `R01.02` | `R01.02-crash-when-drawing.puml` | Crash Diagram (expected status 503); expects IllegalStateException - This is a normal crash when DRAWING | — | — |
|  | `R01.03` | `R01.03-crash-when-finalizing.puml` | (Error) (expected status 400); expects IllegalStateException - This is a normal crash when FINALIZING | — | — |
|  | `R01.04` | `R01.04-crash-when-parsing.puml` | (Error) (expected status 400); expects IllegalStateException - This is a normal crash when PARSING | — | — |
