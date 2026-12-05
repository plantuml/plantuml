# PDF output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the pDF rendering for representative diagram types, colors, links, and sprites.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Class | 1 |
| R02 | Colors | 1 |
| R03 | Hello | 1 |
| R04 | Link | 1 |
| R05 | Sprite | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Class | `R01.01` | `R01.01-class.puml` | Regression case for Class. | PDF | — |
| R02 — Colors | `R02.01` | `R02.01-colors.puml` | Regression case for Colors. | PDF | — |
| R03 — Hello | `R03.01` | `R03.01-hello.puml` | Regression case for Hello. | PDF | — |
| R04 — Link | `R04.01` | `R04.01-link.puml` | Regression case for Link. | PDF | — |
| R05 — Sprite | `R05.01` | `R05.01-sprite-emoji.puml` | Regression case for Sprite Emoji. | PDF | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
