# Preprocessor — Vega test plan

## Objective

Provide requirement-based non-regression tests for the preprocessor expansion and error handling, including conditionals, variables, includes, and unclosed blocks.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Eval | 1 |
| R02 | If | 1 |
| R03 | Unclosed preprocessor blocks | 4 |
| R04 | Upper | 1 |
| R05 | Variable | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Eval | `R01.01` | `R01.01-eval.puml` | Regression case for Eval. | preprocessor output | — |
| R02 — If | `R02.01` | `R02.01-if-around-include.puml` | Regression case for If Around Include. | SVG, preprocessor output | include file |
| R03 — Unclosed preprocessor blocks | `R03.01` | `R03.01-unclosed-foreach.puml` | (Error) (expected status 400) | — | — |
|  | `R03.02` | `R03.02-unclosed-if.puml` | (Error) (expected status 400) | — | — |
|  | `R03.03` | `R03.03-unclosed-ifdef-in-procedure.puml` | (Error) (expected status 400) | — | — |
|  | `R03.04` | `R03.04-unclosed-while.puml` | (Error) (expected status 400) | — | — |
| R04 — Upper | `R04.01` | `R04.01-upper.puml` | Regression case for Upper. | preprocessor output | — |
| R05 — Variable | `R05.01` | `R05.01-variable-dollar-alias.puml` | Regression case for Variable Dollar Alias. | preprocessor output | — |
