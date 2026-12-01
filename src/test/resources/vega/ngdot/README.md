# DOT / ngDOT — Vega test plan

## Objective

Provide requirement-based non-regression tests for PlantUML's native DOT renderer (`@startdot` / `@enddot`) using the ngDOT parser, layout engine, and SVG renderer.

> [!TIP]
> Each test is a single `.puml` file rendered by the Vega harness (`test.vega.VegaTest`) and compared with its committed reference output. E01 and E02 return plain-text error output (`.utxt`) with an expected HTTP status of 400.

## Requirement groups

| Group | Topic |
|-------|-------|
| E01-E02 | Parser and syntax errors |
| P01-P15 | Basic graphs, layout options, attributes, preprocessing, and strict graphs |
| R01-R10 | Ranks, groups, clusters, and compass ports |
| S01-S09 | Colors, styles, shapes, arrows, labels, clusters, and state machines |
| D01-D06 | Record shapes: fields, nested lists, ports, rank directions |
| D07-D11 | HTML-like labels: tables, rich text, cell ports; plain labels drawn verbatim |

File names follow `Enn-*`, `Pnn-*`, `Rnn-*`, `Snn-*`, or `Dnn-*`; all fixtures and their reference files are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result |
|-------------|---------|------|-----------------|
| E01 — Edge operator | E01.01 | `E01-wrong-edge-operator.puml` | A mixed directed/undirected graph returns status 400 |
| E02 — Unclosed graph | E02.01 | `E02-unclosed-graph.puml` | A missing closing brace returns status 400 |
| P01 — Basic graph | P01.01 | `P01-simple.puml` | Directed edges and an edge shortcut render |
| P02 — Left-to-right rank | P02.01 | `P02-rankdir-lr.puml` | `rankdir=LR` lays out the graph from left to right |
| P03 — Bottom-to-top rank | P03.01 | `P03-rankdir-bt.puml` | `rankdir=BT` lays out the graph from bottom to top |
| P04 — Right-to-left rank | P04.01 | `P04-rankdir-rl.puml` | `rankdir=RL` lays out the graph from right to left |
| P05 — Undirected graph | P05.01 | `P05-undirected.puml` | Undirected edges render as a graph |
| P06 — Node shapes | P06.01 | `P06-shapes.puml` | Standard shapes, custom dimensions, and unknown shapes render |
| P07 — Clusters | P07.01 | `P07-cluster.puml` | Subgraphs and cluster labels render |
| P08 — Labels | P08.01 | `P08-label-justification.puml` | Multiline labels, escape sequences, and label justification render |
| P09 — Rank separation | P09.01 | `P09-nodesep-ranksep.puml` | `nodesep` and `ranksep` affect spacing |
| P10 — Edge attributes | P10.01 | `P10-edge-attributes.puml` | Weights, constraints, directions, and arrow attributes render |
| P11 — Preprocessor | P11.01 | `P11-preprocessor.puml` | Variables and preprocessor loops expand inside DOT input |
| P12 — Dark background | P12.01 | `P12-dark.puml` | The graph renders on a dark background |
| P13 — Strict graph and ports | P13.01 | `P13-strict-and-ports.puml` | Strict duplicate edges merge and compass/quoted names are supported |
| P14 — Empty graph | P14.01 | `P14-empty.puml` | An empty graph renders |
| P15 — Font size | P15.01 | `P15-fontsize.puml` | Node, graph, and edge font sizes render |
| R01 — Explicit ranks | R01.01 | `R01-rank-same.puml` | Nodes in the same rank stay aligned |
| R02 — Minimum and maximum ranks | R02.01 | `R02-rank-min-max.puml` | `rank=min` and `rank=max` place nodes at the graph boundaries |
| R03 — Source and sink ranks | R03.01 | `R03-rank-source-sink.puml` | `rank=source` and `rank=sink` constrain rank placement |
| R04 — Ranks in clusters | R04.01 | `R04-rank-in-cluster.puml` | Rank constraints work across nodes in clusters |
| R05 — Compass ports | R05.01 | `R05-compass-ports.puml` | Compass ports and ellipse ports render |
| R06 — Cluster compass ports | R06.01 | `R06-compass-ports-cluster.puml` | Compass ports work for nodes and clusters |
| R07 — Groups | R07.01 | `R07-group.puml` | Node groups constrain edge routing |
| R08 — Ports on loops | R08.01 | `R08-ports-on-loop.puml` | Compass ports render on self-loop edges |
| R09 — Left-to-right compass ports | R09.01 | `R09-compass-ports-lr.puml` | Compass ports render in a left-to-right layout |
| R10 — Bottom-to-top compass ports | R10.01 | `R10-compass-ports-bt.puml` | Compass ports render in a bottom-to-top layout |
| S01 — Colors | S01.01 | `S01-colors.puml` | Named, X11, hex, HSV, alpha, transparent, and unknown colors render |
| S02 — Styles | S02.01 | `S02-styles.puml` | Node and edge styles, pen widths, and invisible elements render |
| S03 — Additional shapes | S03.01 | `S03-shapes.puml` | Points, diamonds, circles, peripheries, and point sizes render |
| S04 — Diamond clipping | S04.01 | `S04-diamond-clip.puml` | Diamond nodes clip edges and loops correctly |
| S05 — Arrows | S05.01 | `S05-arrows.puml` | Arrow heads, tails, sizes, and bidirectional edges render |
| S06 — Port labels | S06.01 | `S06-port-labels.puml` | Head, tail, font, angle, and distance labels render |
| S07 — Graph labels | S07.01 | `S07-graph-label.puml` | Graph title, placement, justification, and background render |
| S08 — Cluster styles | S08.01 | `S08-cluster-styles.puml` | Cluster colors, backgrounds, labels, borders, and hidden styles render |
| S09 — State machine | S09.01 | `S09-state-machine.puml` | Directed state-machine nodes and transition labels render |
| D01 — Record fields and ports | D01.01 | `D01-record-structs.puml` | Fields, nested lists, hard spaces and edges to field ports render as in the Graphviz `structs` example |
| D02 — Records left to right | D02.01 | `D02-record-rankdir-lr.puml` | With `rankdir=LR` the fields are stacked and field ports (with and without compass) work |
| D03 — Records right to left | D03.01 | `D03-record-rankdir-rl.puml` | With `rankdir=RL` the layout is mirrored but the fields keep their reading order |
| D04 — Records bottom to top | D04.01 | `D04-record-rankdir-bt.puml` | With `rankdir=BT` the layout is mirrored but the fields keep their reading order |
| D05 — Record styles | D05.01 | `D05-record-styles.puml` | `Mrecord`, fill, `\l`/`\r` justification, bad label, empty fields, default label, `width`, `port:compass` |
| D06 — Hash table | D06.01 | `D06-record-hashtable.puml` | The Graphviz `hashtable` example renders |
| D07 — HTML table | D07.01 | `D07-html-table.puml` | A table with cell borders, background and left-aligned cells, and a table with the default borders |
| D08 — HTML spans and styles | D08.01 | `D08-html-spans-and-styles.puml` | Row and column spans, rounded table, rules, `SIDES`, `BALIGN`, rich text (`FONT B I U O S SUB SUP BR`), entities, HTML edge label, invalid HTML drawn as text |
| D09 — HTML ports | D09.01 | `D09-html-ports.puml` | Edges end on the side of the cells with a `PORT`, nested tables and compass points included |
| D10 — HTML ports left to right | D10.01 | `D10-html-ports-lr.puml` | The same with `rankdir=LR` |
| D11 — Plain label markup | D11.01 | `D11-plain-label-markup.puml` | `<b>`, `<color>`... in a label that is not HTML-like are drawn as text |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are rewritten on every run and must be reverted.
