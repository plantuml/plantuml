# Error and information messages — Vega test plan

## Objective

Provide requirement-based non-regression tests for the message rendering variants, rule selection, clock behavior, and text output.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Patreon | 1 |
| R02 | Liberapay | 1 |
| R03 | GitHub Sponsors message | 1 |
| R04 | Arecibo | 1 |
| R05 | Sponsor message ordering | 1 |
| R06 | Missing message rule | 1 |
| R07 | Missing clock | 1 |
| R08 | Text output | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Patreon | `R01.01` | `R01.01-patreon.puml` | Minute 1: the Patreon rule, above and below the error (expected status 400) | SVG | — |
| R02 — Liberapay | `R02.01` | `R02.01-liberapay.puml` | Minute 15: the Liberapay rule, a text with a QR code, above and below (expected status 400) | SVG | — |
| R03 — GitHub Sponsors message | `R03.01` | `R03.01-github-sponsors.puml` | Minute 20: the GitHub Sponsors rule (every ten minutes), above only (expected status 400) | SVG | — |
| R04 — Arecibo | `R04.01` | `R04.01-arecibo.puml` | Minute 2 has no time rule: "arecibo" in the source shows the Arecibo message, on the right (expected status 400) | SVG | — |
| R05 — Sponsor message ordering | `R05.01` | `R05.01-github-sponsors-before-arecibo.puml` | Minute 30: GitHub Sponsors comes before Arecibo in messages.yaml, so it wins (expected status 400) | SVG | — |
| R06 — Missing message rule | `R06.01` | `R06.01-no-rule.puml` | Minute 2, no "arecibo" in the source: no rule matches, no message (expected status 400) | SVG | — |
| R07 — Missing clock | `R07.01` | `R07.01-no-clock.puml` | No clock in the header: Vega never shows a message, even with "arecibo (expected status 400) | SVG | — |
| R08 — Text output | `R08.01` | `R08.01-text-output.puml` | The text outputs show the error only, even at a minute with a rule (expected status 400) | Unicode text | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
