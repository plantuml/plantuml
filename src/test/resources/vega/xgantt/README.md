# Gantt diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the gantt chart examples and hour-minute time cases.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Gantt | 12 |
| R02 | Hms | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Gantt | `R01.01` | `R01.01-gantt0.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.02` | `R01.02-gantt1.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.03` | `R01.03-gantt10.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.04` | `R01.04-gantt11.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.05` | `R01.05-gantt2.puml` | (Error) (expected status 400) | — | — |
|  | `R01.06` | `R01.06-gantt3.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.07` | `R01.07-gantt4.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.08` | `R01.08-gantt5.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.09` | `R01.09-gantt6.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.10` | `R01.10-gantt7.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.11` | `R01.11-gantt8.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R01.12` | `R01.12-gantt9.puml` | (Gantt) (expected status 0) | SVG | — |
| R02 — Hms | `R02.01` | `R02.01-hms0.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R02.02` | `R02.02-hms1.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R02.03` | `R02.03-hms2.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `R02.04` | `R02.04-hms3.puml` | (Gantt) (expected status 0) | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
