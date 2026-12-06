# Compatibility and migration — Vega test plan

## Objective

Provide requirement-based non-regression tests for the chen-style entity-relationship diagrams and hide/show behavior kept stable by regression tests.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Chen ER diagrams | 1 |
| T02 | Chen ER diagrams with aliases | 1 |
| T03 | Extended Chen ER diagrams | 1 |
| T04 | Chen ER layout direction | 1 |
| T05 | Hide and show compatibility | 4 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Chen ER diagrams | `T01.01` | `T01.01-chenmovie-test.puml` | (16 entities) | SVG | — |
| T02 — Chen ER diagrams with aliases | `T02.01` | `T02.01-chenmoviealias-test.puml` | (30 entities) | SVG | — |
| T03 — Extended Chen ER diagrams | `T03.01` | `T03.01-chenmovieextended-test.puml` | (30 entities) | SVG | — |
| T04 — Chen ER layout direction | `T04.01` | `T04.01-chenrankdir-test.puml` | (3 entities) | SVG | — |
| T05 — Hide and show compatibility | `T05.01` | `T05.01-hideshow001-test.puml` | (1 entities) | SVG | — |
|  | `T05.02` | `T05.02-hideshow002-test.puml` | (6 entities) | SVG | — |
|  | `T05.03` | `T05.03-hideshow003-test.puml` | (3 entities) | SVG | — |
|  | `T05.04` | `T05.04-hideshow004-test.puml` | (4 entities) | SVG | — |
