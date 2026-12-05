# State diagrams — Vega test plan

## Objective

Provide requirement-based non-regression tests for the simple, composite, nested, and concurrent states, pseudostates, and transition-label styling.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Composite | 6 |
| R02 | Concurrent | 12 |
| R03 | Junction | 1 |
| R04 | Node | 8 |
| R05 | Simple | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Composite | `R01.01` | `R01.01-composite-autarkic-simple.puml` | Regression case for Composite Autarkic Simple. | SVG | — |
|  | `R01.02` | `R01.02-composite-non-autarkic-outgoing-only.puml` | Regression case for Composite Non Autarkic Outgoing Only. | SVG | — |
|  | `R01.03` | `R01.03-composite-non-autarkic-start-end.puml` | Regression case for Composite Non Autarkic Start End. | SVG | — |
|  | `R01.04` | `R01.04-composite-siblings-with-transition.puml` | Regression case for Composite Siblings With Transition. | SVG | — |
|  | `R01.05` | `R01.05-composite-two-levels-nested.puml` | Regression case for Composite Two Levels Nested. | SVG | — |
|  | `R01.06` | `R01.06-composite-two-levels-non-autarkic.puml` | Regression case for Composite Two Levels Non Autarkic. | SVG | — |
| R02 — Concurrent | `R02.01` | `R02.01-concurrent-composite-non-autarkic-sibling-link.puml` | Regression case for Concurrent Composite Non Autarkic Sibling Link. | SVG | — |
|  | `R02.02` | `R02.02-concurrent-composite-non-autarkic-start-end.puml` | Regression case for Concurrent Composite Non Autarkic Start End. | SVG | — |
|  | `R02.03` | `R02.03-concurrent-dash-three-regions.puml` | Regression case for Concurrent Dash Three Regions. | SVG | — |
|  | `R02.04` | `R02.04-concurrent-dash-two-regions.puml` | Regression case for Concurrent Dash Two Regions. | SVG | — |
|  | `R02.05` | `R02.05-concurrent-empty-first-region.puml` | Regression case for Concurrent Empty First Region. | SVG | — |
|  | `R02.06` | `R02.06-concurrent-nested-inside-composite.puml` | Regression case for Concurrent Nested Inside Composite. | SVG | — |
|  | `R02.07` | `R02.07-concurrent-pipe-three-regions.puml` | Regression case for Concurrent Pipe Three Regions. | SVG | — |
|  | `R02.08` | `R02.08-concurrent-pipe-two-regions.puml` | Regression case for Concurrent Pipe Two Regions. | SVG | — |
|  | `R02.09` | `R02.09-concurrent-pipe-with-nested-composite-region.puml` | Regression case for Concurrent Pipe With Nested Composite Region. | SVG | — |
|  | `R02.10` | `R02.10-concurrent-region-nested-composite.puml` | Regression case for Concurrent Region Nested Composite. | SVG | — |
|  | `R02.11` | `R02.11-concurrent-top-level-root.puml` | Regression case for Concurrent Top Level Root. | SVG | — |
|  | `R02.12` | `R02.12-concurrent-with-internal-transitions.puml` | Regression case for Concurrent With Internal Transitions. | SVG | — |
| R03 — Junction | `R03.01` | `R03.01-junction-pseudostate.puml` | Regression case for Junction Pseudostate. | SVG | — |
| R04 — Node | `R04.01` | `R04.01-node-style-nonode-override.puml` | Regression case for Node Style Nonode Override. | SVG | — |
|  | `R04.02` | `R04.02-node-style-transition-label-arrow-style.puml` | Regression case for Node Style Transition Label Arrow Style. | SVG | — |
|  | `R04.03` | `R04.03-node-style-transition-label-orphaned-by-hide.puml` | Regression case for Node Style Transition Label Orphaned By Hide. | SVG | — |
|  | `R04.04` | `R04.04-node-style-transition-label-orphaned-by-remove-both-sides.puml` | Regression case for Node Style Transition Label Orphaned By Remove Both Sides. | SVG | — |
|  | `R04.05` | `R04.05-node-style-transition-label-orphaned-by-remove-source.puml` | Regression case for Node Style Transition Label Orphaned By Remove Source. | SVG | — |
|  | `R04.06` | `R04.06-node-style-transition-label-orphaned-by-remove.puml` | Regression case for Node Style Transition Label Orphaned By Remove. | SVG | — |
|  | `R04.07` | `R04.07-node-style-transition-label-remove-then-restore.puml` | Regression case for Node Style Transition Label Remove Then Restore. | SVG | — |
|  | `R04.08` | `R04.08-node-style-transition-label.puml` | Regression case for Node Style Transition Label. | SVG | — |
| R05 — Simple | `R05.01` | `R05.01-simple-states.puml` | Regression case for Simple States. | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
