# Include-sub behavior — Vega test plan

## Objective

Provide requirement-based non-regression tests for the include-sub expansion and its preprocessor outputs.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Includesub | 4 |
| R02 | Repro | 2 |
| R03 | Subfile | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Includesub | `R01.01` | `R01.01-includesub-basic-with-include.puml` | Regression case for Includesub Basic With Include. | preprocessor output | — |
|  | `R01.02` | `R01.02-includesub-basic.puml` | Regression case for Includesub Basic. | preprocessor output | — |
|  | `R01.03` | `R01.03-includesub-minimal.puml` | Regression case for Includesub Minimal. | preprocessor output | — |
|  | `R01.04` | `R01.04-includesub-same-file.puml` | Regression case for Includesub Same File. | preprocessor output | — |
| R02 — Repro | `R02.01` | `R02.01-repro1.puml` | Regression case for Repro1. | preprocessor output | — |
|  | `R02.02` | `R02.02-repro2.puml` | Regression case for Repro2. | preprocessor output | — |
| R03 — Subfile | `R03.01` | `R03.01-subfile.puml` | Regression case for Subfile. | preprocessor output | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
