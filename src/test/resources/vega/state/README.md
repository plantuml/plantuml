# State diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the simple, composite, nested, and concurrent states, pseudostates, and transition-label styling.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Composite |
| T02 | Concurrent |
| T03 | Junction |
| T04 | Node |
| T05 | Simple |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Composite | `T01.01` | `T01.01-composite-autarkic-simple.puml` | Regression case for Composite Autarkic Simple. | SVG | — |
|  | `T01.02` | `T01.02-composite-non-autarkic-outgoing-only.puml` | Regression case for Composite Non Autarkic Outgoing Only. | SVG | — |
|  | `T01.03` | `T01.03-composite-non-autarkic-start-end.puml` | Regression case for Composite Non Autarkic Start End. | SVG | — |
|  | `T01.04` | `T01.04-composite-siblings-with-transition.puml` | Regression case for Composite Siblings With Transition. | SVG | — |
|  | `T01.05` | `T01.05-composite-two-levels-nested.puml` | Regression case for Composite Two Levels Nested. | SVG | — |
|  | `T01.06` | `T01.06-composite-two-levels-non-autarkic.puml` | Regression case for Composite Two Levels Non Autarkic. | SVG | — |
| T02 — Concurrent | `T02.01` | `T02.01-concurrent-composite-non-autarkic-sibling-link.puml` | Regression case for Concurrent Composite Non Autarkic Sibling Link. | SVG | — |
|  | `T02.02` | `T02.02-concurrent-composite-non-autarkic-start-end.puml` | Regression case for Concurrent Composite Non Autarkic Start End. | SVG | — |
|  | `T02.03` | `T02.03-concurrent-dash-three-regions.puml` | Regression case for Concurrent Dash Three Regions. | SVG | — |
|  | `T02.04` | `T02.04-concurrent-dash-two-regions.puml` | Regression case for Concurrent Dash Two Regions. | SVG | — |
|  | `T02.05` | `T02.05-concurrent-empty-first-region.puml` | Regression case for Concurrent Empty First Region. | SVG | — |
|  | `T02.06` | `T02.06-concurrent-nested-inside-composite.puml` | Regression case for Concurrent Nested Inside Composite. | SVG | — |
|  | `T02.07` | `T02.07-concurrent-pipe-three-regions.puml` | Regression case for Concurrent Pipe Three Regions. | SVG | — |
|  | `T02.08` | `T02.08-concurrent-pipe-two-regions.puml` | Regression case for Concurrent Pipe Two Regions. | SVG | — |
|  | `T02.09` | `T02.09-concurrent-pipe-with-nested-composite-region.puml` | Regression case for Concurrent Pipe With Nested Composite Region. | SVG | — |
|  | `T02.10` | `T02.10-concurrent-region-nested-composite.puml` | Regression case for Concurrent Region Nested Composite. | SVG | — |
|  | `T02.11` | `T02.11-concurrent-top-level-root.puml` | Regression case for Concurrent Top Level Root. | SVG | — |
|  | `T02.12` | `T02.12-concurrent-with-internal-transitions.puml` | Regression case for Concurrent With Internal Transitions. | SVG | — |
|  | `T02.13` | `T02.13-concurrent-link-to-nested-state-same-region.puml` | A region links to a state nested in one of its own composite states (#1484). | SVG | — |
|  | `T02.14` | `T02.14-concurrent-link-to-nested-state-other-region.puml` | A region still cannot link to a state nested in a composite of another region. | Status 400, message `The state A1 cannot be used here. (Assumed diagram type: state)` | — |
| T03 — Junction | `T03.01` | `T03.01-junction-pseudostate.puml` | Regression case for Junction Pseudostate. | SVG | — |
| T04 — Node | `T04.01` | `T04.01-node-style-nonode-override.puml` | Regression case for Node Style Nonode Override. | SVG | — |
|  | `T04.02` | `T04.02-node-style-transition-label-arrow-style.puml` | Regression case for Node Style Transition Label Arrow Style. | SVG | — |
|  | `T04.03` | `T04.03-node-style-transition-label-orphaned-by-hide.puml` | Regression case for Node Style Transition Label Orphaned By Hide. | SVG | — |
|  | `T04.04` | `T04.04-node-style-transition-label-orphaned-by-remove-both-sides.puml` | Regression case for Node Style Transition Label Orphaned By Remove Both Sides. | SVG | — |
|  | `T04.05` | `T04.05-node-style-transition-label-orphaned-by-remove-source.puml` | Regression case for Node Style Transition Label Orphaned By Remove Source. | SVG | — |
|  | `T04.06` | `T04.06-node-style-transition-label-orphaned-by-remove.puml` | Regression case for Node Style Transition Label Orphaned By Remove. | SVG | — |
|  | `T04.07` | `T04.07-node-style-transition-label-remove-then-restore.puml` | Regression case for Node Style Transition Label Remove Then Restore. | SVG | — |
|  | `T04.08` | `T04.08-node-style-transition-label.puml` | Regression case for Node Style Transition Label. | SVG | — |
|  | `T04.09` | `T04.09-node-style-transition-label-stable-ids.puml` | The transition nodes keep the same ids from one run to another, and identical transitions get distinct ones. | SCXML | — |
| T05 — Simple | `T05.01` | `T05.01-simple-states.puml` | Regression case for Simple States. | SVG | — |
