# Compatibility and migration — Vega test plan

## Objective

Provide requirement-based non-regression tests for the chen-style entity-relationship diagrams and hide/show behavior kept stable by regression tests.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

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
| T01 — Chen ER diagrams | `ChenMovie_Test` | `ChenMovie_Test.puml` | (16 entities) | SVG | — |
| T02 — Chen ER diagrams with aliases | `ChenMovieAlias_Test` | `ChenMovieAlias_Test.puml` | (30 entities) | SVG | — |
| T03 — Extended Chen ER diagrams | `ChenMovieExtended_Test` | `ChenMovieExtended_Test.puml` | (30 entities) | SVG | — |
| T04 — Chen ER layout direction | `ChenRankDir_Test` | `ChenRankDir_Test.puml` | (3 entities) | SVG | — |
| T05 — Hide and show compatibility | `HideShow001_Test` | `HideShow001_Test.puml` | (1 entities) | SVG | — |
| T05 — Hide and show compatibility | `HideShow002_Test` | `HideShow002_Test.puml` | (6 entities) | SVG | — |
| T05 — Hide and show compatibility | `HideShow003_Test` | `HideShow003_Test.puml` | (3 entities) | SVG | — |
| T05 — Hide and show compatibility | `HideShow004_Test` | `HideShow004_Test.puml` | (4 entities) | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
