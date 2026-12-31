# Preprocessor — Vega test plan

## Objective

Provide requirement-based non-regression tests for the preprocessor expansion and error handling, including conditionals, variables, includes, and unclosed blocks.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Eval |
| T02 | If |
| T03 | Unclosed preprocessor blocks |
| T04 | Upper |
| T05 | Variable |
| T06 | Bad arguments to builtin functions and number literals |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Eval | `T01.01` | `T01.01-eval.puml` | Regression case for Eval. | preprocessor output | — |
| T02 — If | `T02.01` | `T02.01-if-around-include.puml` | Regression case for If Around Include. | SVG, preprocessor output | include file |
| T03 — Unclosed preprocessor blocks | `T03.01` | `T03.01-unclosed-foreach.puml` | (Error) (expected status 400) | — | — |
|  | `T03.02` | `T03.02-unclosed-if.puml` | (Error) (expected status 400) | — | — |
|  | `T03.03` | `T03.03-unclosed-ifdef-in-procedure.puml` | (Error) (expected status 400) | — | — |
|  | `T03.04` | `T03.04-unclosed-while.puml` | (Error) (expected status 400) | — | — |
| T04 — Upper | `T04.01` | `T04.01-upper.puml` | Regression case for Upper. | preprocessor output | — |
| T05 — Variable | `T05.01` | `T05.01-variable-dollar-alias.puml` | Regression case for Variable Dollar Alias. | preprocessor output | — |
| T06 — Bad arguments to builtin functions and number literals | `T06.01` | `T06.01-error-substr-negative-position.puml` | (Error) (expected status 400) | — | — |
|  | `T06.02` | `T06.02-error-substr-negative-length.puml` | (Error) (expected status 400) | — | — |
|  | `T06.03` | `T06.03-error-random-bound-zero.puml` | (Error) (expected status 400) | — | — |
|  | `T06.04` | `T06.04-error-random-empty-range.puml` | (Error) (expected status 400) | — | — |
|  | `T06.05` | `T06.05-error-random-range-too-large.puml` | (Error) (expected status 400) | — | — |
|  | `T06.06` | `T06.06-error-splitstr-regex-bad-regex.puml` | (Error) (expected status 400) | — | — |
|  | `T06.07` | `T06.07-error-number-too-large.puml` | (Error) (expected status 400) | — | — |
