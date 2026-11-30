# Include-sub behavior — Vega test plan

## Objective

Provide requirement-based non-regression tests for the include-sub expansion and its preprocessor outputs.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Includesub | 4 |
| T02 | Repro | 2 |
| T03 | Subfile | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Includesub | `includesub-basic-with-include` | `includesub-basic-with-include.puml` | Regression case for Includesub Basic With Include. | preprocessor output | — |
| T01 — Includesub | `includesub-basic` | `includesub-basic.puml` | Regression case for Includesub Basic. | preprocessor output | — |
| T01 — Includesub | `includesub-minimal` | `includesub-minimal.puml` | Regression case for Includesub Minimal. | preprocessor output | — |
| T01 — Includesub | `includesub-same-file` | `includesub-same-file.puml` | Regression case for Includesub Same File. | preprocessor output | — |
| T02 — Repro | `repro1` | `repro1.puml` | Regression case for Repro1. | preprocessor output | — |
| T02 — Repro | `repro2` | `repro2.puml` | Regression case for Repro2. | preprocessor output | — |
| T03 — Subfile | `subfile` | `subfile.puml` | Regression case for Subfile. | preprocessor output | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
