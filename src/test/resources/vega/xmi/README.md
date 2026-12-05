# XMI import — Vega test plan

## Objective

Provide requirement-based non-regression tests for the xMI model inputs organized by class and component diagrams.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Clazz | 4 |
| R02 | Component | 1 |
| R03 | XMI | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Clazz | `R01.01` | `clazz/R01.01-xmi0000-class.puml` | (1 entities) | — | XMI input |
|  | `R01.02` | `clazz/R01.02-xmi0002-class.puml` | (2 entities) | — | XMI input |
|  | `R01.03` | `clazz/R01.03-xmi0003-class.puml` | (3 entities) | — | XMI input |
|  | `R01.04` | `clazz/R01.04-xmi0004-class.puml` | (2 entities) | — | XMI input |
| R02 — Component | `R02.01` | `component/R02.01-xmi0000.puml` | (3 entities) | — | XMI input |
| R03 — XMI | `R03.01` | `R03.01-xmi0000.puml` | (1 entities) | — | XMI input |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
