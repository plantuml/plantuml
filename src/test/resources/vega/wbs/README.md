# Work Breakdown Structure — Vega test plan

## Objective

Provide requirement-based non-regression tests for [WBS](../../../../main/java/net/sourceforge/plantuml/wbs/) sizing and pseudo-node behavior.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Autowidth | 1 |
| T02 | Pseudo | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Autowidth | `T01.01` | `T01.01-autowidth.puml` | Work Breakdown Structure | SVG | — |
| T02 — Pseudo | `T02.01` | `T02.01-pseudo-node-multiple.puml` | Work Breakdown Structure | SVG | — |
|  | `T02.02` | `T02.02-pseudo-node.puml` | Work Breakdown Structure | SVG | — |
