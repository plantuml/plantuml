# General rendering — Vega test plan

## Objective

Provide requirement-based non-regression tests for the cross-cutting rendering behavior: annotations, box drawing, icons, indentation, connectors, and character sets.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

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
| T01 — Annotations | `annotations` | `annotations.puml` | (Files) | SVG | — |
| T02 — Box | `box_drawing` | `box_drawing.puml` | (Files) | ASCII text | — |
| T03 — Icons | `icons` | `icons.puml` | (Files) | SVG | — |
| T04 — Indentation | `indentation` | `indentation.puml` | (Files) | Unicode text | — |
| T05 — Windows ASCII rendering regression | `issue3010_windows_ascii` | `issue3010_windows_ascii.puml` | (Files) | Unicode text | — |
| T06 — Legacy | `legacy_dark` | `legacy_dark.puml` | (Files) | SVG | — |
| T07 — Diagrams without connectors | `no_connectors` | `no_connectors.puml` | (Files) | SVG | — |
| T08 — Windows | `windows_unicode` | `windows_unicode.puml` | (Files) | Unicode text | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
