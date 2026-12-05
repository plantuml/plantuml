# Work Breakdown Structure — Vega test plan

## Objective

Provide requirement-based non-regression tests for [WBS](../../../../main/java/net/sourceforge/plantuml/wbs/) sizing and pseudo-node behavior.

See the [Vega README](../README.md) for the test harness and execution notes.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Autowidth | 1 |
| R02 | Pseudo | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Autowidth | `R01.01` | `R01.01-autowidth.puml` | Work Breakdown Structure | SVG | — |
| R02 — Pseudo | `R02.01` | `R02.01-pseudo-node-multiple.puml` | Work Breakdown Structure | SVG | — |
|  | `R02.02` | `R02.02-pseudo-node.puml` | Work Breakdown Structure | SVG | — |
