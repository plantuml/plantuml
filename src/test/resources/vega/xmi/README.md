# XMI import — Vega test plan

## Objective

Provide requirement-based non-regression tests for the xMI model inputs organized by class and component diagrams.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Clazz | 4 |
| T02 | Component | 1 |
| T03 | XMI | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Clazz | `clazz/XMI0000_class` | `clazz/XMI0000_class.puml` | (1 entities) | — | XMI input |
| T01 — Clazz | `clazz/XMI0002_class` | `clazz/XMI0002_class.puml` | (2 entities) | — | XMI input |
| T01 — Clazz | `clazz/XMI0003_class` | `clazz/XMI0003_class.puml` | (3 entities) | — | XMI input |
| T01 — Clazz | `clazz/XMI0004_class` | `clazz/XMI0004_class.puml` | (2 entities) | — | XMI input |
| T02 — Component | `component/xmi0000` | `component/xmi0000.puml` | (3 entities) | — | XMI input |
| T03 — XMI | `xmi0000` | `xmi0000.puml` | (1 entities) | — | XMI input |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
