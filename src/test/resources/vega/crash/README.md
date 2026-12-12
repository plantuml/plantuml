# Crash regressions — Vega test plan

## Objective

Provide requirement-based non-regression tests for the inputs that exercise parsing, drawing, and finalization paths that must not crash.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Crash | 4 |
| T02 | Regex parse errors | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Crash | `T01.01` | `T01.01-crash-not-crashing.puml` | Crash Diagram (expected status 0) | SVG | — |
|  | `T01.02` | `T01.02-crash-when-drawing.puml` | Crash Diagram (expected status 503); expects IllegalStateException - This is a normal crash when DRAWING | — | — |
|  | `T01.03` | `T01.03-crash-when-finalizing.puml` | (Error) (expected status 400); expects IllegalStateException - This is a normal crash when FINALIZING | — | — |
|  | `T01.04` | `T01.04-crash-when-parsing.puml` | (Error) (expected status 400); expects IllegalStateException - This is a normal crash when PARSING | — | — |
| T02 — Regex parse errors | `T02.01` | `T02.01-regex-empty-group.puml` | Regex: an empty group draws nothing, so it is a parse error, not a crash (expected status 400) | SVG | — |
|  | `T02.02` | `T02.02-regex-empty-negated-class.puml` | Regex: an empty negated class [^] is a parse error, not a crash (expected status 400) | SVG | — |
