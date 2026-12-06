# Include-sub behavior — Vega test plan

## Objective

Provide requirement-based non-regression tests for the include-sub expansion and its preprocessor outputs.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Includesub | 4 |
| T02 | Repro | 2 |
| T03 | Subfile | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Includesub | `T01.01` | `T01.01-includesub-basic-with-include.puml` | Regression case for Includesub Basic With Include. | preprocessor output | — |
|  | `T01.02` | `T01.02-includesub-basic.puml` | Regression case for Includesub Basic. | preprocessor output | — |
|  | `T01.03` | `T01.03-includesub-minimal.puml` | Regression case for Includesub Minimal. | preprocessor output | — |
|  | `T01.04` | `T01.04-includesub-same-file.puml` | Regression case for Includesub Same File. | preprocessor output | — |
| T02 — Repro | `T02.01` | `T02.01-repro1.puml` | Regression case for Repro1. | preprocessor output | — |
|  | `T02.02` | `T02.02-repro2.puml` | Regression case for Repro2. | preprocessor output | — |
| T03 — Subfile | `T03.01` | `T03.01-subfile.puml` | Regression case for Subfile. | preprocessor output | — |
