# GraphML import — Vega test plan

## Objective

Provide requirement-based non-regression tests for the graphML input documents and the PlantUML fixtures that exercise their import.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | GML | 2 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — GML | `T01.01` | `T01.01-gml0000.puml` | (1 entities) | — | GraphML input |
|  | `T01.02` | `T01.02-gml0001.puml` | (2 entities) | — | GraphML input |
