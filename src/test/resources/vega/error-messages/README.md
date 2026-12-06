# Error and information messages — Vega test plan

## Objective

Provide requirement-based non-regression tests for the message rendering variants, rule selection, clock behavior, and text output.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Patreon | 1 |
| T02 | Liberapay | 1 |
| T03 | GitHub Sponsors message | 1 |
| T04 | Arecibo | 1 |
| T05 | Sponsor message ordering | 1 |
| T06 | Missing message rule | 1 |
| T07 | Missing clock | 1 |
| T08 | Text output | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Patreon | `T01.01` | `T01.01-patreon.puml` | Minute 1: the Patreon rule, above and below the error (expected status 400) | SVG | — |
| T02 — Liberapay | `T02.01` | `T02.01-liberapay.puml` | Minute 15: the Liberapay rule, a text with a QR code, above and below (expected status 400) | SVG | — |
| T03 — GitHub Sponsors message | `T03.01` | `T03.01-github-sponsors.puml` | Minute 20: the GitHub Sponsors rule (every ten minutes), above only (expected status 400) | SVG | — |
| T04 — Arecibo | `T04.01` | `T04.01-arecibo.puml` | Minute 2 has no time rule: "arecibo" in the source shows the Arecibo message, on the right (expected status 400) | SVG | — |
| T05 — Sponsor message ordering | `T05.01` | `T05.01-github-sponsors-before-arecibo.puml` | Minute 30: GitHub Sponsors comes before Arecibo in messages.yaml, so it wins (expected status 400) | SVG | — |
| T06 — Missing message rule | `T06.01` | `T06.01-no-rule.puml` | Minute 2, no "arecibo" in the source: no rule matches, no message (expected status 400) | SVG | — |
| T07 — Missing clock | `T07.01` | `T07.01-no-clock.puml` | No clock in the header: Vega never shows a message, even with "arecibo (expected status 400) | SVG | — |
| T08 — Text output | `T08.01` | `T08.01-text-output.puml` | The text outputs show the error only, even at a minute with a rule (expected status 400) | Unicode text | — |
