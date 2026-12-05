# Timing diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the analog and digital signals, aliases, axes, ticks, and time/clock conversions.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Axis | 1 |
| R02 | Clock and binary message conversion | 3 |
| R03 | Basic analog and digital signals | 8 |
| R04 | Time-axis units and breaks | 5 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Axis | `R01.01` | `R01.01-axis-break.puml` | (Timing Diagram) | SVG, text | — |
| R02 — Clock and binary message conversion | `R02.01` | `R02.01-clock-decimal-period-offset.puml` | (Timing Diagram) | SVG, text | — |
|  | `R02.02` | `R02.02-clock-message-from-binary.puml` | (Timing Diagram) | SVG, text | — |
|  | `R02.03` | `R02.03-clock-message-to-binary.puml` | (Timing Diagram) | SVG, text | — |
| R03 — Basic analog and digital signals | `R03.01` | `R03.01-simple-analog-alias-at-end.puml` | (Timing Diagram) | SVG | — |
|  | `R03.02` | `R03.02-simple-analog-alias-near-name.puml` | (Timing Diagram) | SVG | — |
|  | `R03.03` | `R03.03-simple-analog-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
|  | `R03.04` | `R03.04-simple-analog-alias.puml` | (Timing Diagram) | SVG | — |
|  | `R03.05` | `R03.05-simple-analog.puml` | (Timing Diagram) | SVG | — |
|  | `R03.06` | `R03.06-simple-digital-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
|  | `R03.07` | `R03.07-simple-digital-alias.puml` | (Timing Diagram) | SVG | — |
|  | `R03.08` | `R03.08-simple-digital.puml` | (Timing Diagram) | SVG | — |
| R04 — Time-axis units and breaks | `R04.01` | `R04.01-time-axis-unit-break.puml` | (Timing Diagram) | SVG, text | — |
|  | `R04.02` | `R04.02-time-axis-unit-long.puml` | (Timing Diagram) | SVG, text | — |
|  | `R04.03` | `R04.03-time-axis-unit-manual.puml` | (Timing Diagram) | SVG, text | — |
|  | `R04.04` | `R04.04-time-axis-unit-scale.puml` | (Timing Diagram) | SVG, text | — |
|  | `R04.05` | `R04.05-time-axis-unit.puml` | (Timing Diagram) | SVG, text | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
