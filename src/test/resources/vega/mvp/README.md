# Minimal Vega examples — Vega test plan

## Objective

Provide requirement-based non-regression tests for the small end-to-end SVG and text-output examples, including debug and skipped cases.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Hello | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Hello | `hello-both` | `hello-both.puml` | (2 participants) | SVG, text | — |
| T01 — Hello | `hello-debug-skipped` | `hello-debug-skipped.puml` | Regression case for Hello Debug Skipped. | text | — |
| T01 — Hello | `hello-debug` | `hello-debug.puml` | Regression case for Hello Debug. (expected status 0) | text | — |
| T01 — Hello | `hello-svg` | `hello-svg.puml` | (2 participants) | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
