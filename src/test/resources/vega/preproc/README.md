# Preprocessor — Vega test plan

## Objective

Provide requirement-based non-regression tests for the preprocessor expansion and error handling, including conditionals, variables, includes, and unclosed blocks.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Eval | 1 |
| T02 | If | 1 |
| T03 | Unclosed preprocessor blocks | 4 |
| T04 | Upper | 1 |
| T05 | Variable | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Eval | `eval` | `eval.puml` | Regression case for Eval. | preprocessor output | — |
| T02 — If | `if_around_include` | `if_around_include.puml` | Regression case for If Around Include. | SVG, preprocessor output | include file |
| T03 — Unclosed preprocessor blocks | `unclosed_foreach` | `unclosed_foreach.puml` | (Error) (expected status 400) | — | — |
| T03 — Unclosed preprocessor blocks | `unclosed_if` | `unclosed_if.puml` | (Error) (expected status 400) | — | — |
| T03 — Unclosed preprocessor blocks | `unclosed_ifdef_in_procedure` | `unclosed_ifdef_in_procedure.puml` | (Error) (expected status 400) | — | — |
| T03 — Unclosed preprocessor blocks | `unclosed_while` | `unclosed_while.puml` | (Error) (expected status 400) | — | — |
| T04 — Upper | `upper` | `upper.puml` | Regression case for Upper. | preprocessor output | — |
| T05 — Variable | `variable_dollar_alias` | `variable_dollar_alias.puml` | Regression case for Variable Dollar Alias. | preprocessor output | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
