# General rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the cross-cutting rendering behavior: annotations, box drawing, icons, indentation, connectors, and character sets.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Annotations | 1 |
| R02 | Box | 1 |
| R03 | Icons | 1 |
| R04 | Indentation | 1 |
| R05 | Windows ASCII rendering regression | 1 |
| R06 | Legacy | 1 |
| R07 | Diagrams without connectors | 1 |
| R08 | Windows | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Annotations | `R01.01` | `R01.01-annotations.puml` | (Files) | SVG | — |
| R02 — Box | `R02.01` | `R02.01-box-drawing.puml` | (Files) | ASCII text | — |
| R03 — Icons | `R03.01` | `R03.01-icons.puml` | (Files) | SVG | — |
| R04 — Indentation | `R04.01` | `R04.01-indentation.puml` | (Files) | Unicode text | — |
| R05 — Windows ASCII rendering regression | `R05.01` | `R05.01-issue3010-windows-ascii.puml` | (Files) | Unicode text | — |
| R06 — Legacy | `R06.01` | `R06.01-legacy-dark.puml` | (Files) | SVG | — |
| R07 — Diagrams without connectors | `R07.01` | `R07.01-no-connectors.puml` | (Files) | SVG | — |
| R08 — Windows | `R08.01` | `R08.01-windows-unicode.puml` | (Files) | Unicode text | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
