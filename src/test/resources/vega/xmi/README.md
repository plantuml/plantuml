# XMI import — Vega test plan

## Objective

Provide requirement-based non-regression tests for the XMI model inputs organized by class and component diagrams.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Clazz | 4 |
| T02 | Component | 1 |
| T03 | XMI | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Clazz | `T01.01` | `clazz/T01.01-xmi0000-class.puml` | (1 entities) | — | XMI input |
|  | `T01.02` | `clazz/T01.02-xmi0002-class.puml` | (2 entities) | — | XMI input |
|  | `T01.03` | `clazz/T01.03-xmi0003-class.puml` | (3 entities) | — | XMI input |
|  | `T01.04` | `clazz/T01.04-xmi0004-class.puml` | (2 entities) | — | XMI input |
| T02 — Component | `T02.01` | `component/T02.01-xmi0000.puml` | (3 entities) | — | XMI input |
| T03 — XMI | `T03.01` | `T03.01-xmi0000.puml` | (1 entities) | — | XMI input |
