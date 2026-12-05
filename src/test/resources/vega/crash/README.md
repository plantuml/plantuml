# Crash regressions — Vega test plan

## Objective

Provide requirement-based non-regression tests for the inputs that exercise parsing, drawing, and finalization paths that must not crash.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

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
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
