# Include-sub behavior — Vega test plan

## Objective

Provide requirement-based non-regression tests for the include-sub expansion and its preprocessor outputs.

See the [Vega README](../README.md) for the test harness and execution notes.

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
