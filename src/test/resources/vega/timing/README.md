# Timing diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the analog and digital signals, aliases, axes, ticks, and time/clock conversions.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Axis | 1 |
| T02 | Clock and binary message conversion | 3 |
| T03 | Basic analog and digital signals | 8 |
| T04 | Time-axis units and breaks | 5 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Axis | `axis-break` | `axis-break.puml` | (Timing Diagram) | SVG, text | — |
| T02 — Clock and binary message conversion | `clock-decimal-period-offset` | `clock-decimal-period-offset.puml` | (Timing Diagram) | SVG, text | — |
| T02 — Clock and binary message conversion | `clock-message-from-binary` | `clock-message-from-binary.puml` | (Timing Diagram) | SVG, text | — |
| T02 — Clock and binary message conversion | `clock-message-to-binary` | `clock-message-to-binary.puml` | (Timing Diagram) | SVG, text | — |
| T03 — Basic analog and digital signals | `simple-analog-alias-at-end` | `simple-analog-alias-at-end.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-analog-alias-near-name` | `simple-analog-alias-near-name.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-analog-alias-ticks-every` | `simple-analog-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-analog-alias` | `simple-analog-alias.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-analog` | `simple-analog.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-digital-alias-ticks-every` | `simple-digital-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-digital-alias` | `simple-digital-alias.puml` | (Timing Diagram) | SVG | — |
| T03 — Basic analog and digital signals | `simple-digital` | `simple-digital.puml` | (Timing Diagram) | SVG | — |
| T04 — Time-axis units and breaks | `time-axis-unit-break` | `time-axis-unit-break.puml` | (Timing Diagram) | SVG, text | — |
| T04 — Time-axis units and breaks | `time-axis-unit-long` | `time-axis-unit-long.puml` | (Timing Diagram) | SVG, text | — |
| T04 — Time-axis units and breaks | `time-axis-unit-manual` | `time-axis-unit-manual.puml` | (Timing Diagram) | SVG, text | — |
| T04 — Time-axis units and breaks | `time-axis-unit-scale` | `time-axis-unit-scale.puml` | (Timing Diagram) | SVG, text | — |
| T04 — Time-axis units and breaks | `time-axis-unit` | `time-axis-unit.puml` | (Timing Diagram) | SVG, text | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
