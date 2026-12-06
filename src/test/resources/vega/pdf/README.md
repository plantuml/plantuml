# PDF output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the PDF rendering for representative diagram types, colors, links, and sprites.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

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
| T01 — Class | `T01.01` | `T01.01-class.puml` | Regression case for Class. | PDF | — |
| T02 — Colors | `T02.01` | `T02.01-colors.puml` | Regression case for Colors. | PDF | — |
| T03 — Hello | `T03.01` | `T03.01-hello.puml` | Regression case for Hello. | PDF | — |
| T04 — Link | `T04.01` | `T04.01-link.puml` | Regression case for Link. | PDF | — |
| T05 — Sprite | `T05.01` | `T05.01-sprite-emoji.puml` | Regression case for Sprite Emoji. | PDF | — |
