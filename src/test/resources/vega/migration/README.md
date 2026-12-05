# Compatibility and migration — Vega test plan

## Objective

Provide requirement-based non-regression tests for the chen-style entity-relationship diagrams and hide/show behavior kept stable by regression tests.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Chen ER diagrams | 1 |
| R02 | Chen ER diagrams with aliases | 1 |
| R03 | Extended Chen ER diagrams | 1 |
| R04 | Chen ER layout direction | 1 |
| R05 | Hide and show compatibility | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Chen ER diagrams | `R01.01` | `R01.01-chenmovie-test.puml` | (16 entities) | SVG | — |
| R02 — Chen ER diagrams with aliases | `R02.01` | `R02.01-chenmoviealias-test.puml` | (30 entities) | SVG | — |
| R03 — Extended Chen ER diagrams | `R03.01` | `R03.01-chenmovieextended-test.puml` | (30 entities) | SVG | — |
| R04 — Chen ER layout direction | `R04.01` | `R04.01-chenrankdir-test.puml` | (3 entities) | SVG | — |
| R05 — Hide and show compatibility | `R05.01` | `R05.01-hideshow001-test.puml` | (1 entities) | SVG | — |
|  | `R05.02` | `R05.02-hideshow002-test.puml` | (6 entities) | SVG | — |
|  | `R05.03` | `R05.03-hideshow003-test.puml` | (3 entities) | SVG | — |
|  | `R05.04` | `R05.04-hideshow004-test.puml` | (4 entities) | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
