# EBNF — Vega test plan

## Objective

Provide requirement-based non-regression tests for [EBNF diagrams](../../../../main/java/net/sourceforge/plantuml/ebnf/) using `@startebnf` / `@endebnf`.

> [!TIP]
> Each test is a `.puml` file rendered to SVG by the Vega harness (`test.vega.VegaTest`) and compared with its committed reference `.svg`.

## Requirement groups

| Group | Topic |
|-------|-------|
| R01 | Minimal EBNF diagram |
| R02 | Elements, operators, and grouping |
| R03 | Special sequences |
| R04 | Full repetition |
| R05 | Drawing modes |
| R06 | Comments and notes |
| R07 | Global style |
| R08 | Rerouted arrow heads |
| R09 | Concatenation order |
| R10 | Unicode identifiers |
| R11 | Except/restriction operator |
| R12 | Empty rules and empty special sequences |

File names follow `Rnn.xx-<slug>.puml`; all files and their SVG references are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result | Request or Issue |
|-------------|---------|------|-----------------|:----------------:|
| R01 — Minimal diagram | R01.01 | `R01.01-minimal-binary.puml` | Renders the `binaryDigit` rule with two alternatives | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| R02 — EBNF elements | R02.01 | `R02.01-all-elements.puml` | Literals, special tokens, rules, required/optional items, repetitions, separators, terminators, alternatives, and grouping | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| R03 — Special sequences | R03.01 | `R03.01-special-sequences.puml` | ISO-style and Unicode special sequences | [QA-16781](https://forum.plantuml.net/16781/allow-special-sequence-management-special-sequence-symbol) |
| R04 — Full repetition | R04.01 | `R04.01-full-repetition.puml` | Repetition counts on terminals, rules, and optional/repeated expressions | [QA-16750](https://forum.plantuml.net/16750/ebnf-allow-full-repetition-management-with-repetition-symbol) |
| R05 — Drawing modes | R05.01 | `R05.01-expanded-mode.puml` | Expanded repetition rendering (default) | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
|  | R05.02 | `R05.02-compact-mode.puml` | Compact rendering selected with `!pragma compact` | [QA-16692](https://forum.plantuml.net/16692/ebnf-theo-as-default), [GH-1585](https://github.com/plantuml/plantuml/issues/1585) |
| R06 — Comments and notes | R06.01 | `R06.01-comments.puml` | Rule notes and inline notes | [QA-16694](https://forum.plantuml.net/16694/ebnf-add-notes) |
|  | R06.02 | `R06.02-comment-positions.puml` | Notes above and below rules, alternatives, and terms | — |
| R07 — Global style | R07.01 | `R07.01-style.puml` | EBNF elements and notes use the configured colors | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| R08 — Rerouted arrows | R08.01 | `R08.01-rerouted-arrows.puml` | Rerouted lines retain arrow heads | [EBNF more arrow head](https://github.com/plantuml/plantuml/commit/5bbb5a8d27e56db31aec97617edfbda6e3082703) |
| R09 — Concatenation order | R09.01 | `R09.01-concatenation-order.puml` | Grouped elements and their notes preserve source order | [QA-17090](https://forum.plantuml.net/17090/ebnf-perserve-the-order-of-element), [EBNF concatenation order](https://github.com/plantuml/plantuml/commit/9521f6c06f6fa3af96c3d12ceb897c54fb97541a) |
| R10 — Unicode identifiers | R10.01 | `R10.01-unicode-identifiers.puml` | Accented identifiers are accepted and rendered | [QA-17145](https://forum.plantuml.net/17145/ebnf-allow-accentuated-unicode-char-ebnf-meta-identifier-rule), [EBNF better unicode support](https://github.com/plantuml/plantuml/commit/99ea667a0c3b38fea848a208730d6776d668b5a6) |
| R11 — Except/restriction | R11.01 | `R11.01-except-symbol.puml` | A character range and a rule exclusion render correctly | [QA-16735](https://forum.plantuml.net/16735/ebnf-allow-full-restriction-management-with-except-symbol) |
| R12 — Empty rules | R12.01 | `R12.01-empty-rule.puml` | An empty rule as in §8.2 of ISO-EBNF | [QA-16779](https://forum.plantuml.net/16779/ebnf-allow-empty-definition) |
|  | R12.02 | `R12.02-empty-special-sequence.puml` | Empty special sequence `??` | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root.
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are rewritten on every run.
