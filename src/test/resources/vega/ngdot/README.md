# DOT / ngDOT — Vega test plan

## Objective

Provide requirement-based non-regression tests for PlantUML's native DOT renderer (`@startdot` / `@enddot`) using the ngDOT parser, layout engine, and SVG renderer.

> [!TIP]
> Each test is a single `.puml` file rendered by the Vega harness (`test.vega.VegaTest`) and compared with its committed reference output. R01 and R02 return plain-text error output (`.utxt`) with an expected HTTP status of 400.

## Requirement groups

| Group | Topic |
|-------|-------|
| R01-R02 | Parser and syntax errors |
| R03-R17 | Basic graphs, layout options, attributes, preprocessing, and strict graphs |
| R18-R27 | Ranks, groups, clusters, and compass ports |
| R28-R36 | Colors, styles, shapes, arrows, labels, clusters, and state machines |
| R37-R42 | Record shapes: fields, nested lists, ports, rank directions |
| R43-R47 | HTML-like labels: tables, rich text, cell ports; plain labels drawn verbatim |

File names follow `Rnn.xx-<slug>.puml`; all fixtures and their reference files are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result |
|-------------|---------|------|-----------------|
| R01 — Edge operator | R01.01 | `R01.01-wrong-edge-operator.puml` | A mixed directed/undirected graph returns status 400 |
| R02 — Unclosed graph | R02.01 | `R02.01-unclosed-graph.puml` | A missing closing brace returns status 400 |
| R03 — Basic graph | R03.01 | `R03.01-simple.puml` | Directed edges and an edge shortcut render |
| R04 — Left-to-right rank | R04.01 | `R04.01-rankdir-lr.puml` | `rankdir=LR` lays out the graph from left to right |
| R05 — Bottom-to-top rank | R05.01 | `R05.01-rankdir-bt.puml` | `rankdir=BT` lays out the graph from bottom to top |
| R06 — Right-to-left rank | R06.01 | `R06.01-rankdir-rl.puml` | `rankdir=RL` lays out the graph from right to left |
| R07 — Undirected graph | R07.01 | `R07.01-undirected.puml` | Undirected edges render as a graph |
| R08 — Node shapes | R08.01 | `R08.01-shapes.puml` | Standard shapes, custom dimensions, and unknown shapes render |
| R09 — Clusters | R09.01 | `R09.01-cluster.puml` | Subgraphs and cluster labels render |
| R10 — Labels | R10.01 | `R10.01-label-justification.puml` | Multiline labels, escape sequences, and label justification render |
| R11 — Rank separation | R11.01 | `R11.01-nodesep-ranksep.puml` | `nodesep` and `ranksep` affect spacing |
| R12 — Edge attributes | R12.01 | `R12.01-edge-attributes.puml` | Weights, constraints, directions, and arrow attributes render |
| R13 — Preprocessor | R13.01 | `R13.01-preprocessor.puml` | Variables and preprocessor loops expand inside DOT input |
| R14 — Dark background | R14.01 | `R14.01-dark.puml` | The graph renders on a dark background |
| R15 — Strict graph and ports | R15.01 | `R15.01-strict-and-ports.puml` | Strict duplicate edges merge and compass/quoted names are supported |
| R16 — Empty graph | R16.01 | `R16.01-empty.puml` | An empty graph renders |
| R17 — Font size | R17.01 | `R17.01-fontsize.puml` | Node, graph, and edge font sizes render |
| R18 — Explicit ranks | R18.01 | `R18.01-rank-same.puml` | Nodes in the same rank stay aligned |
| R19 — Minimum and maximum ranks | R19.01 | `R19.01-rank-min-max.puml` | `rank=min` and `rank=max` place nodes at the graph boundaries |
| R20 — Source and sink ranks | R20.01 | `R20.01-rank-source-sink.puml` | `rank=source` and `rank=sink` constrain rank placement |
| R21 — Ranks in clusters | R21.01 | `R21.01-rank-in-cluster.puml` | Rank constraints work across nodes in clusters |
| R22 — Compass ports | R22.01 | `R22.01-compass-ports.puml` | Compass ports and ellipse ports render |
| R23 — Cluster compass ports | R23.01 | `R23.01-compass-ports-cluster.puml` | Compass ports work for nodes and clusters |
| R24 — Groups | R24.01 | `R24.01-group.puml` | Node groups constrain edge routing |
| R25 — Ports on loops | R25.01 | `R25.01-ports-on-loop.puml` | Compass ports render on self-loop edges |
| R26 — Left-to-right compass ports | R26.01 | `R26.01-compass-ports-lr.puml` | Compass ports render in a left-to-right layout |
| R27 — Bottom-to-top compass ports | R27.01 | `R27.01-compass-ports-bt.puml` | Compass ports render in a bottom-to-top layout |
| R28 — Colors | R28.01 | `R28.01-colors.puml` | Named, X11, hex, HSV, alpha, transparent, and unknown colors render |
| R29 — Styles | R29.01 | `R29.01-styles.puml` | Node and edge styles, pen widths, and invisible elements render |
| R30 — Additional shapes | R30.01 | `R30.01-shapes.puml` | Points, diamonds, circles, peripheries, and point sizes render |
| R31 — Diamond clipping | R31.01 | `R31.01-diamond-clip.puml` | Diamond nodes clip edges and loops correctly |
| R32 — Arrows | R32.01 | `R32.01-arrows.puml` | Arrow heads, tails, sizes, and bidirectional edges render |
| R33 — Port labels | R33.01 | `R33.01-port-labels.puml` | Head, tail, font, angle, and distance labels render |
| R34 — Graph labels | R34.01 | `R34.01-graph-label.puml` | Graph title, placement, justification, and background render |
| R35 — Cluster styles | R35.01 | `R35.01-cluster-styles.puml` | Cluster colors, backgrounds, labels, borders, and hidden styles render |
| R36 — State machine | R36.01 | `R36.01-state-machine.puml` | Directed state-machine nodes and transition labels render |
| R37 — Record fields and ports | R37.01 | `R37.01-record-structs.puml` | Fields, nested lists, hard spaces and edges to field ports render as in the Graphviz `structs` example |
| R38 — Records left to right | R38.01 | `R38.01-record-rankdir-lr.puml` | With `rankdir=LR` the fields are stacked and field ports (with and without compass) work |
| R39 — Records right to left | R39.01 | `R39.01-record-rankdir-rl.puml` | With `rankdir=RL` the layout is mirrored but the fields keep their reading order |
| R40 — Records bottom to top | R40.01 | `R40.01-record-rankdir-bt.puml` | With `rankdir=BT` the layout is mirrored but the fields keep their reading order |
| R41 — Record styles | R41.01 | `R41.01-record-styles.puml` | `Mrecord`, fill, `\l`/`\r` justification, bad label, empty fields, default label, `width`, `port:compass` |
| R42 — Hash table | R42.01 | `R42.01-record-hashtable.puml` | The Graphviz `hashtable` example renders |
| R43 — HTML table | R43.01 | `R43.01-html-table.puml` | A table with cell borders, background and left-aligned cells, and a table with the default borders |
| R44 — HTML spans and styles | R44.01 | `R44.01-html-spans-and-styles.puml` | Row and column spans, rounded table, rules, `SIDES`, `BALIGN`, rich text (`FONT B I U O S SUB SUP BR`), entities, HTML edge label, invalid HTML drawn as text |
| R45 — HTML ports | R45.01 | `R45.01-html-ports.puml` | Edges end on the side of the cells with a `PORT`, nested tables and compass points included |
| R46 — HTML ports left to right | R46.01 | `R46.01-html-ports-lr.puml` | The same with `rankdir=LR` |
| R47 — Plain label markup | R47.01 | `R47.01-plain-label-markup.puml` | `<b>`, `<color>`... in a label that is not HTML-like are drawn as text |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are rewritten on every run and must be reverted.
