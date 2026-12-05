# Work Breakdown Structure — Vega test plan

## Objective

Provide requirement-based non-regression tests for the wBS sizing and pseudo-node behavior.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Autowidth | 1 |
| R02 | Pseudo | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Autowidth | `R01.01` | `R01.01-autowidth.puml` | Work Breakdown Structure | SVG | — |
| R02 — Pseudo | `R02.01` | `R02.01-pseudo-node-multiple.puml` | Work Breakdown Structure | SVG | — |
|  | `R02.02` | `R02.02-pseudo-node.puml` | Work Breakdown Structure | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
