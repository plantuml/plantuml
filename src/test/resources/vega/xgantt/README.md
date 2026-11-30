# Gantt diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the gantt chart examples and hour-minute time cases.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Gantt | 12 |
| T02 | Hms | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Gantt | `gantt0` | `gantt0.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt1` | `gantt1.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt10` | `gantt10.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt11` | `gantt11.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt2` | `gantt2.puml` | (Error) (expected status 400) | — | — |
| T01 — Gantt | `gantt3` | `gantt3.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt4` | `gantt4.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt5` | `gantt5.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt6` | `gantt6.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt7` | `gantt7.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt8` | `gantt8.puml` | (Gantt) (expected status 0) | SVG | — |
| T01 — Gantt | `gantt9` | `gantt9.puml` | (Gantt) (expected status 0) | SVG | — |
| T02 — Hms | `hms0` | `hms0.puml` | (Gantt) (expected status 0) | SVG | — |
| T02 — Hms | `hms1` | `hms1.puml` | (Gantt) (expected status 0) | SVG | — |
| T02 — Hms | `hms2` | `hms2.puml` | (Gantt) (expected status 0) | SVG | — |
| T02 — Hms | `hms3` | `hms3.puml` | (Gantt) (expected status 0) | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
