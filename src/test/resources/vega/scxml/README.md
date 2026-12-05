# SCXML export — Vega test plan

## Objective

Provide requirement-based non-regression tests for the state-diagram inputs paired with SCXML export fixtures.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Junction | 1 |
| R02 | State diagram SCXML export | 5 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Junction | `R01.01` | `R01.01-junction-pseudostate.puml` | (4 entities) | SCXML | — |
| R02 — State diagram SCXML export | `R02.01` | `R02.01-state1.puml` | (3 entities) | SCXML | — |
|  | `R02.02` | `R02.02-state2.puml` | (7 entities) | SCXML | — |
|  | `R02.03` | `R02.03-state3.puml` | (18 entities) | SCXML | — |
|  | `R02.04` | `R02.04-state4.puml` | (5 entities) | SCXML | — |
|  | `R02.05` | `R02.05-state5.puml` | (1 entities) | SCXML | — |
