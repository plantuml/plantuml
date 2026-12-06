# General rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the cross-cutting rendering behavior: annotations, box drawing, icons, indentation, connectors, and character sets.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Annotations | 1 |
| T02 | Box | 1 |
| T03 | Icons | 1 |
| T04 | Indentation | 1 |
| T05 | Windows ASCII rendering regression | 1 |
| T06 | Legacy | 1 |
| T07 | Diagrams without connectors | 1 |
| T08 | Windows | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Annotations | `T01.01` | `T01.01-annotations.puml` | (Files) | SVG | — |
| T02 — Box | `T02.01` | `T02.01-box-drawing.puml` | (Files) | ASCII text | — |
| T03 — Icons | `T03.01` | `T03.01-icons.puml` | (Files) | SVG | — |
| T04 — Indentation | `T04.01` | `T04.01-indentation.puml` | (Files) | Unicode text | — |
| T05 — Windows ASCII rendering regression | `T05.01` | `T05.01-issue3010-windows-ascii.puml` | (Files) | Unicode text | — |
| T06 — Legacy | `T06.01` | `T06.01-legacy-dark.puml` | (Files) | SVG | — |
| T07 — Diagrams without connectors | `T07.01` | `T07.01-no-connectors.puml` | (Files) | SVG | — |
| T08 — Windows | `T08.01` | `T08.01-windows-unicode.puml` | (Files) | Unicode text | — |
