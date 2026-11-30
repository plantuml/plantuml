# PDF output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the pDF rendering for representative diagram types, colors, links, and sprites.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Class | 1 |
| T02 | Colors | 1 |
| T03 | Hello | 1 |
| T04 | Link | 1 |
| T05 | Sprite | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Class | `class` | `class.puml` | Regression case for Class. | PDF | — |
| T02 — Colors | `colors` | `colors.puml` | Regression case for Colors. | PDF | — |
| T03 — Hello | `hello` | `hello.puml` | Regression case for Hello. | PDF | — |
| T04 — Link | `link` | `link.puml` | Regression case for Link. | PDF | — |
| T05 — Sprite | `sprite_emoji` | `sprite_emoji.puml` | Regression case for Sprite Emoji. | PDF | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
