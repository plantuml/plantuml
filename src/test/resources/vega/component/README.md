# Component diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the component-diagram node styling and edge-label behavior.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Node-style edge-label rendering | 3 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Node-style edge-label rendering | `T01.01` | `T01.01-node-style-edge-label-decorations.puml` | Regression case for Node Style Edge Label Decorations. | SVG | — |
|  | `T01.02` | `T01.02-node-style-edge-label-per-link.puml` | Regression case for Node Style Edge Label Per Link. | SVG | — |
|  | `T01.03` | `T01.03-node-style-edge-label-skinparam.puml` | Regression case for Node Style Edge Label Skinparam. | SVG | — |
