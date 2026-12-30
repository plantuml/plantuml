# Timing diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the analog and digital signals, aliases, axes, ticks, and time/clock conversions.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Axis |
| T02 | Clock and binary message conversion |
| T03 | Basic analog and digital signals |
| T04 | Time-axis units and breaks |
| T05 | Time labels, offsets and unknown labels |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Axis | `T01.01` | `T01.01-axis-break.puml` | (Timing Diagram) | SVG, text | — |
| T02 — Clock and binary message conversion | `T02.01` | `T02.01-clock-decimal-period-offset.puml` | (Timing Diagram) | SVG, text | — |
|  | `T02.02` | `T02.02-clock-message-from-binary.puml` | (Timing Diagram) | SVG, text | — |
|  | `T02.03` | `T02.03-clock-message-to-binary.puml` | (Timing Diagram) | SVG, text | — |
| T03 — Basic analog and digital signals | `T03.01` | `T03.01-simple-analog-alias-at-end.puml` | (Timing Diagram) | SVG | — |
|  | `T03.02` | `T03.02-simple-analog-alias-near-name.puml` | (Timing Diagram) | SVG | — |
|  | `T03.03` | `T03.03-simple-analog-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
|  | `T03.04` | `T03.04-simple-analog-alias.puml` | (Timing Diagram) | SVG | — |
|  | `T03.05` | `T03.05-simple-analog.puml` | (Timing Diagram) | SVG | — |
|  | `T03.06` | `T03.06-simple-digital-alias-ticks-every.puml` | (Timing Diagram) | SVG | — |
|  | `T03.07` | `T03.07-simple-digital-alias.puml` | (Timing Diagram) | SVG | — |
|  | `T03.08` | `T03.08-simple-digital.puml` | (Timing Diagram) | SVG | — |
| T04 — Time-axis units and breaks | `T04.01` | `T04.01-time-axis-unit-break.puml` | (Timing Diagram) | SVG, text | — |
|  | `T04.02` | `T04.02-time-axis-unit-long.puml` | (Timing Diagram) | SVG, text | — |
|  | `T04.03` | `T04.03-time-axis-unit-manual.puml` | (Timing Diagram) | SVG, text | — |
|  | `T04.04` | `T04.04-time-axis-unit-scale.puml` | (Timing Diagram) | SVG, text | — |
|  | `T04.05` | `T04.05-time-axis-unit.puml` | (Timing Diagram) | SVG, text | — |
| T05 — Time labels, offsets and unknown labels | `T05.01` | `T05.01-unknown-time-label-break.puml` | (Error) | Error status 400 on line 7 | — |
|  | `T05.02` | `T05.02-time-label-offset.puml` | (Timing Diagram) | SVG, text | — |
|  | `T05.03` | `T05.03-unknown-time-label-message.puml` | (Error) | Error status 400 on line 8 | — |
|  | `T05.04` | `T05.04-unknown-time-label-state.puml` | (Error) | Error status 400 on line 7 | — |
|  | `T05.05` | `T05.05-use-date-format.puml` | (Timing Diagram) | SVG, text | — |
