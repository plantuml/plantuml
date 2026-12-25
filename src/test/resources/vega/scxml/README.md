# SCXML export — Vega test plan

## Objective

Provide requirement-based non-regression tests for the state-diagram inputs paired with SCXML export fixtures.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Junction |
| T02 | State diagram SCXML export |
| T03 | Direction of the transitions |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Junction | `T01.01` | `T01.01-junction-pseudostate.puml` | (4 entities) | SCXML | — |
| T02 — State diagram SCXML export | `T02.01` | `T02.01-state1.puml` | (3 entities) | SCXML | — |
|  | `T02.02` | `T02.02-state2.puml` | (7 entities) | SCXML | — |
|  | `T02.03` | `T02.03-state3.puml` | (18 entities) | SCXML | — |
|  | `T02.04` | `T02.04-state4.puml` | (5 entities) | SCXML | — |
|  | `T02.05` | `T02.05-state5.puml` | (1 entities) | SCXML | — |
| T03 — Direction of the transitions | `T03.01` | `T03.01-arrow-directions.puml` | (6 entities) | SCXML | — |
|  | `T03.02` | `T03.02-reversed-arrows.puml` | (5 entities) | SCXML | — |
|  | `T03.03` | `T03.03-nested-arrow-directions.puml` | (4 entities) | SCXML | — |
