# PDF output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the pDF rendering for representative diagram types, colors, links, and sprites.

See the [Vega README](../README.md) for the test harness and execution notes.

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
