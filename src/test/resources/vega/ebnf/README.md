# EBNF — Vega test plan

## Objective

Provide requirement-based non-regression tests for [EBNF diagrams](../../../../main/java/net/sourceforge/plantuml/ebnf/) using `@startebnf` / `@endebnf`.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Minimal EBNF diagram |
| T02 | Elements, operators, and grouping |
| T03 | Special sequences |
| T04 | Full repetition |
| T05 | Drawing modes |
| T06 | Comments and notes |
| T07 | Global style |
| T08 | Rerouted arrow heads |
| T09 | Concatenation order |
| T10 | Unicode identifiers |
| T11 | Except/restriction operator |
| T12 | Empty rules and empty special sequences |
| T13 | Rules spread over several lines |

File names follow `Rnn.xx-<slug>.puml`; all files and their SVG references are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result | Request or Issue |
|-------------|---------|------|-----------------|:----------------:|
| T01 — Minimal diagram | T01.01 | `T01.01-minimal-binary.puml` | Renders the `binaryDigit` rule with two alternatives | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| T02 — EBNF elements | T02.01 | `T02.01-all-elements.puml` | Literals, special tokens, rules, required/optional items, repetitions, separators, terminators, alternatives, and grouping | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| T03 — Special sequences | T03.01 | `T03.01-special-sequences.puml` | ISO-style and Unicode special sequences | [QA-16781](https://forum.plantuml.net/16781/allow-special-sequence-management-special-sequence-symbol) |
| T04 — Full repetition | T04.01 | `T04.01-full-repetition.puml` | Repetition counts on terminals, rules, and optional/repeated expressions | [QA-16750](https://forum.plantuml.net/16750/ebnf-allow-full-repetition-management-with-repetition-symbol) |
| T05 — Drawing modes | T05.01 | `T05.01-expanded-mode.puml` | Expanded repetition rendering (default) | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
|  | T05.02 | `T05.02-compact-mode.puml` | Compact rendering selected with `!pragma compact` | [QA-16692](https://forum.plantuml.net/16692/ebnf-theo-as-default), [GH-1585](https://github.com/plantuml/plantuml/issues/1585) |
| T06 — Comments and notes | T06.01 | `T06.01-comments.puml` | Rule notes and inline notes | [QA-16694](https://forum.plantuml.net/16694/ebnf-add-notes) |
|  | T06.02 | `T06.02-comment-positions.puml` | Notes above and below rules, alternatives, and terms | — |
| T07 — Global style | T07.01 | `T07.01-style.puml` | EBNF elements and notes use the configured colors | [QA-16529](https://forum.plantuml.net/16529/could-we-add-syntax-diagrams) |
| T08 — Rerouted arrows | T08.01 | `T08.01-rerouted-arrows.puml` | Rerouted lines retain arrow heads | [EBNF more arrow head](https://github.com/plantuml/plantuml/commit/5bbb5a8d27e56db31aec97617edfbda6e3082703) |
| T09 — Concatenation order | T09.01 | `T09.01-concatenation-order.puml` | Grouped elements and their notes preserve source order | [QA-17090](https://forum.plantuml.net/17090/ebnf-perserve-the-order-of-element), [EBNF concatenation order](https://github.com/plantuml/plantuml/commit/9521f6c06f6fa3af96c3d12ceb897c54fb97541a) |
| T10 — Unicode identifiers | T10.01 | `T10.01-unicode-identifiers.puml` | Accented identifiers are accepted and rendered | [QA-17145](https://forum.plantuml.net/17145/ebnf-allow-accentuated-unicode-char-ebnf-meta-identifier-rule), [EBNF better unicode support](https://github.com/plantuml/plantuml/commit/99ea667a0c3b38fea848a208730d6776d668b5a6) |
| T11 — Except/restriction | T11.01 | `T11.01-except-symbol.puml` | A character range and a rule exclusion render correctly | [QA-16735](https://forum.plantuml.net/16735/ebnf-allow-full-restriction-management-with-except-symbol) |
| T12 — Empty rules | T12.01 | `T12.01-empty-rule.puml` | An empty rule as in §8.2 of ISO-EBNF | [QA-16779](https://forum.plantuml.net/16779/ebnf-allow-empty-definition) |
|  | T12.02 | `T12.02-empty-special-sequence.puml` | Empty special sequence `??` | — |
| T13 — Rules over several lines | T13.01 | `T13.01-terminal-at-line-start.puml` | A single-quoted terminal can start a line; a line comment stays a comment | [GH-2296](https://github.com/plantuml/plantuml/issues/2296) |
|  | T13.02 | `T13.02-definition-on-next-line.puml` | The `=` can start the line after the rule name | [GH-2296](https://github.com/plantuml/plantuml/issues/2296) |
