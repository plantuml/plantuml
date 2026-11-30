# State diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the simple, composite, nested, and concurrent states, pseudostates, and transition-label styling.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Composite | 6 |
| T02 | Concurrent | 12 |
| T03 | Junction | 1 |
| T04 | Node | 8 |
| T05 | Simple | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Composite | `composite-autarkic-simple` | `composite-autarkic-simple.puml` | Regression case for Composite Autarkic Simple. | SVG | — |
| T01 — Composite | `composite-non-autarkic-outgoing-only` | `composite-non-autarkic-outgoing-only.puml` | Regression case for Composite Non Autarkic Outgoing Only. | SVG | — |
| T01 — Composite | `composite-non-autarkic-start-end` | `composite-non-autarkic-start-end.puml` | Regression case for Composite Non Autarkic Start End. | SVG | — |
| T01 — Composite | `composite-siblings-with-transition` | `composite-siblings-with-transition.puml` | Regression case for Composite Siblings With Transition. | SVG | — |
| T01 — Composite | `composite-two-levels-nested` | `composite-two-levels-nested.puml` | Regression case for Composite Two Levels Nested. | SVG | — |
| T01 — Composite | `composite-two-levels-non-autarkic` | `composite-two-levels-non-autarkic.puml` | Regression case for Composite Two Levels Non Autarkic. | SVG | — |
| T02 — Concurrent | `concurrent-composite-non-autarkic-sibling-link` | `concurrent-composite-non-autarkic-sibling-link.puml` | Regression case for Concurrent Composite Non Autarkic Sibling Link. | SVG | — |
| T02 — Concurrent | `concurrent-composite-non-autarkic-start-end` | `concurrent-composite-non-autarkic-start-end.puml` | Regression case for Concurrent Composite Non Autarkic Start End. | SVG | — |
| T02 — Concurrent | `concurrent-dash-three-regions` | `concurrent-dash-three-regions.puml` | Regression case for Concurrent Dash Three Regions. | SVG | — |
| T02 — Concurrent | `concurrent-dash-two-regions` | `concurrent-dash-two-regions.puml` | Regression case for Concurrent Dash Two Regions. | SVG | — |
| T02 — Concurrent | `concurrent-empty-first-region` | `concurrent-empty-first-region.puml` | Regression case for Concurrent Empty First Region. | SVG | — |
| T02 — Concurrent | `concurrent-nested-inside-composite` | `concurrent-nested-inside-composite.puml` | Regression case for Concurrent Nested Inside Composite. | SVG | — |
| T02 — Concurrent | `concurrent-pipe-three-regions` | `concurrent-pipe-three-regions.puml` | Regression case for Concurrent Pipe Three Regions. | SVG | — |
| T02 — Concurrent | `concurrent-pipe-two-regions` | `concurrent-pipe-two-regions.puml` | Regression case for Concurrent Pipe Two Regions. | SVG | — |
| T02 — Concurrent | `concurrent-pipe-with-nested-composite-region` | `concurrent-pipe-with-nested-composite-region.puml` | Regression case for Concurrent Pipe With Nested Composite Region. | SVG | — |
| T02 — Concurrent | `concurrent-region-nested-composite` | `concurrent-region-nested-composite.puml` | Regression case for Concurrent Region Nested Composite. | SVG | — |
| T02 — Concurrent | `concurrent-top-level-root` | `concurrent-top-level-root.puml` | Regression case for Concurrent Top Level Root. | SVG | — |
| T02 — Concurrent | `concurrent-with-internal-transitions` | `concurrent-with-internal-transitions.puml` | Regression case for Concurrent With Internal Transitions. | SVG | — |
| T03 — Junction | `junction-pseudostate` | `junction-pseudostate.puml` | Regression case for Junction Pseudostate. | SVG | — |
| T04 — Node | `node-style-nonode-override` | `node-style-nonode-override.puml` | Regression case for Node Style Nonode Override. | SVG | — |
| T04 — Node | `node-style-transition-label-arrow-style` | `node-style-transition-label-arrow-style.puml` | Regression case for Node Style Transition Label Arrow Style. | SVG | — |
| T04 — Node | `node-style-transition-label-orphaned-by-hide` | `node-style-transition-label-orphaned-by-hide.puml` | Regression case for Node Style Transition Label Orphaned By Hide. | SVG | — |
| T04 — Node | `node-style-transition-label-orphaned-by-remove-both-sides` | `node-style-transition-label-orphaned-by-remove-both-sides.puml` | Regression case for Node Style Transition Label Orphaned By Remove Both Sides. | SVG | — |
| T04 — Node | `node-style-transition-label-orphaned-by-remove-source` | `node-style-transition-label-orphaned-by-remove-source.puml` | Regression case for Node Style Transition Label Orphaned By Remove Source. | SVG | — |
| T04 — Node | `node-style-transition-label-orphaned-by-remove` | `node-style-transition-label-orphaned-by-remove.puml` | Regression case for Node Style Transition Label Orphaned By Remove. | SVG | — |
| T04 — Node | `node-style-transition-label-remove-then-restore` | `node-style-transition-label-remove-then-restore.puml` | Regression case for Node Style Transition Label Remove Then Restore. | SVG | — |
| T04 — Node | `node-style-transition-label` | `node-style-transition-label.puml` | Regression case for Node Style Transition Label. | SVG | — |
| T05 — Simple | `simple-states` | `simple-states.puml` | Regression case for Simple States. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
