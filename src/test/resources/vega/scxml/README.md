# SCXML export — Vega test plan

## Objective

Provide requirement-based non-regression tests for the state-diagram inputs paired with SCXML export fixtures.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Junction | 1 |
| R02 | State diagram SCXML export | 5 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Junction | `R01.01` | `R01.01-junction-pseudostate.puml` | (4 entities) | SCXML | — |
| R02 — State diagram SCXML export | `R02.01` | `R02.01-state1.puml` | (3 entities) | SCXML | — |
|  | `R02.02` | `R02.02-state2.puml` | (7 entities) | SCXML | — |
|  | `R02.03` | `R02.03-state3.puml` | (18 entities) | SCXML | — |
|  | `R02.04` | `R02.04-state4.puml` | (5 entities) | SCXML | — |
|  | `R02.05` | `R02.05-state5.puml` | (1 entities) | SCXML | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
