# Sequence diagram text output — Vega test plan

## Objective

Provide requirement-based non-regression tests for the text rendering of sequence diagrams across page boundaries.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Newpage |
| T02 | Numbers too large for an int |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Newpage | `T01.01` | `T01.01-newpage.puml` | (2 participants) | — | — |
| T02 — Numbers too large for an int | `T02.01` | `T02.01-autonumber-long-start.puml` | renders | — | — |
| T02 — Numbers too large for an int | `T02.02` | `T02.02-autonumber-past-int-max.puml` | renders | — | — |
| T02 — Numbers too large for an int | `T02.03` | `T02.03-error-autonumber-start-too-large.puml` | (Error) | — | — |
| T02 — Numbers too large for an int | `T02.04` | `T02.04-error-autonumber-step-too-large.puml` | (Error) | — | — |
| T02 — Numbers too large for an int | `T02.05` | `T02.05-error-autonumber-resume-too-large.puml` | (Error) | — | — |
| T02 — Numbers too large for an int | `T02.06` | `T02.06-error-autonewpage-too-large.puml` | (Error) | — | — |
| T02 — Numbers too large for an int | `T02.07` | `T02.07-error-hspace-too-large.puml` | (Error) | — | — |
