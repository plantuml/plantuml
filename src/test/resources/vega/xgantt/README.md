# Gantt diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the gantt chart examples and hour-minute time cases.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Gantt | 12 |
| T02 | Hms | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Gantt | `T01.01` | `T01.01-gantt0.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.02` | `T01.02-gantt1.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.03` | `T01.03-gantt10.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.04` | `T01.04-gantt11.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.05` | `T01.05-gantt2.puml` | (Error) (expected status 400) | — | — |
|  | `T01.06` | `T01.06-gantt3.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.07` | `T01.07-gantt4.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.08` | `T01.08-gantt5.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.09` | `T01.09-gantt6.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.10` | `T01.10-gantt7.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.11` | `T01.11-gantt8.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T01.12` | `T01.12-gantt9.puml` | (Gantt) (expected status 0) | SVG | — |
| T02 — Hms | `T02.01` | `T02.01-hms0.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T02.02` | `T02.02-hms1.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T02.03` | `T02.03-hms2.puml` | (Gantt) (expected status 0) | SVG | — |
|  | `T02.04` | `T02.04-hms3.puml` | (Gantt) (expected status 0) | SVG | — |
