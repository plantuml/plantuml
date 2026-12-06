# DOT / ngDOT — Vega test plan

## Objective

Provide requirement-based non-regression tests for PlantUML's native DOT renderer (`@startdot` / `@enddot`) using the ngDOT parser, layout engine, and SVG renderer.

See the [Vega README](../README.md) for the test harness and execution notes.

T01 and T02 return plain-text error output (`.utxt`) with an expected HTTP status of 400.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01-T02 | Parser and syntax errors |
| T03-T17 | Basic graphs, layout options, attributes, preprocessing, and strict graphs |
| T18-T27 | Ranks, groups, clusters, and compass ports |
| T28-T36 | Colors, styles, shapes, arrows, labels, clusters, and state machines |
| T37-T42 | Record shapes: fields, nested lists, ports, rank directions |
| T43-T47 | HTML-like labels: tables, rich text, cell ports; plain labels drawn verbatim |

File names follow `Rnn.xx-<slug>.puml`; all fixtures and their reference files are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result |
|-------------|---------|------|-----------------|
| T01 — Edge operator | T01.01 | `T01.01-wrong-edge-operator.puml` | A mixed directed/undirected graph returns status 400 |
| T02 — Unclosed graph | T02.01 | `T02.01-unclosed-graph.puml` | A missing closing brace returns status 400 |
| T03 — Basic graph | T03.01 | `T03.01-simple.puml` | Directed edges and an edge shortcut render |
| T04 — Left-to-right rank | T04.01 | `T04.01-rankdir-lr.puml` | `rankdir=LR` lays out the graph from left to right |
| T05 — Bottom-to-top rank | T05.01 | `T05.01-rankdir-bt.puml` | `rankdir=BT` lays out the graph from bottom to top |
| T06 — Right-to-left rank | T06.01 | `T06.01-rankdir-rl.puml` | `rankdir=RL` lays out the graph from right to left |
| T07 — Undirected graph | T07.01 | `T07.01-undirected.puml` | Undirected edges render as a graph |
| T08 — Node shapes | T08.01 | `T08.01-shapes.puml` | Standard shapes, custom dimensions, and unknown shapes render |
| T09 — Clusters | T09.01 | `T09.01-cluster.puml` | Subgraphs and cluster labels render |
| T10 — Labels | T10.01 | `T10.01-label-justification.puml` | Multiline labels, escape sequences, and label justification render |
| T11 — Rank separation | T11.01 | `T11.01-nodesep-ranksep.puml` | `nodesep` and `ranksep` affect spacing |
| T12 — Edge attributes | T12.01 | `T12.01-edge-attributes.puml` | Weights, constraints, directions, and arrow attributes render |
| T13 — Preprocessor | T13.01 | `T13.01-preprocessor.puml` | Variables and preprocessor loops expand inside DOT input |
| T14 — Dark background | T14.01 | `T14.01-dark.puml` | The graph renders on a dark background |
| T15 — Strict graph and ports | T15.01 | `T15.01-strict-and-ports.puml` | Strict duplicate edges merge and compass/quoted names are supported |
| T16 — Empty graph | T16.01 | `T16.01-empty.puml` | An empty graph renders |
| T17 — Font size | T17.01 | `T17.01-fontsize.puml` | Node, graph, and edge font sizes render |
| T18 — Explicit ranks | T18.01 | `T18.01-rank-same.puml` | Nodes in the same rank stay aligned |
| T19 — Minimum and maximum ranks | T19.01 | `T19.01-rank-min-max.puml` | `rank=min` and `rank=max` place nodes at the graph boundaries |
| T20 — Source and sink ranks | T20.01 | `T20.01-rank-source-sink.puml` | `rank=source` and `rank=sink` constrain rank placement |
| T21 — Ranks in clusters | T21.01 | `T21.01-rank-in-cluster.puml` | Rank constraints work across nodes in clusters |
| T22 — Compass ports | T22.01 | `T22.01-compass-ports.puml` | Compass ports and ellipse ports render |
| T23 — Cluster compass ports | T23.01 | `T23.01-compass-ports-cluster.puml` | Compass ports work for nodes and clusters |
| T24 — Groups | T24.01 | `T24.01-group.puml` | Node groups constrain edge routing |
| T25 — Ports on loops | T25.01 | `T25.01-ports-on-loop.puml` | Compass ports render on self-loop edges |
| T26 — Left-to-right compass ports | T26.01 | `T26.01-compass-ports-lr.puml` | Compass ports render in a left-to-right layout |
| T27 — Bottom-to-top compass ports | T27.01 | `T27.01-compass-ports-bt.puml` | Compass ports render in a bottom-to-top layout |
| T28 — Colors | T28.01 | `T28.01-colors.puml` | Named, X11, hex, HSV, alpha, transparent, and unknown colors render |
| T29 — Styles | T29.01 | `T29.01-styles.puml` | Node and edge styles, pen widths, and invisible elements render |
| T30 — Additional shapes | T30.01 | `T30.01-shapes.puml` | Points, diamonds, circles, peripheries, and point sizes render |
| T31 — Diamond clipping | T31.01 | `T31.01-diamond-clip.puml` | Diamond nodes clip edges and loops correctly |
| T32 — Arrows | T32.01 | `T32.01-arrows.puml` | Arrow heads, tails, sizes, and bidirectional edges render |
| T33 — Port labels | T33.01 | `T33.01-port-labels.puml` | Head, tail, font, angle, and distance labels render |
| T34 — Graph labels | T34.01 | `T34.01-graph-label.puml` | Graph title, placement, justification, and background render |
| T35 — Cluster styles | T35.01 | `T35.01-cluster-styles.puml` | Cluster colors, backgrounds, labels, borders, and hidden styles render |
| T36 — State machine | T36.01 | `T36.01-state-machine.puml` | Directed state-machine nodes and transition labels render |
| T37 — Record fields and ports | T37.01 | `T37.01-record-structs.puml` | Fields, nested lists, hard spaces and edges to field ports render as in the Graphviz `structs` example |
| T38 — Records left to right | T38.01 | `T38.01-record-rankdir-lr.puml` | With `rankdir=LR` the fields are stacked and field ports (with and without compass) work |
| T39 — Records right to left | T39.01 | `T39.01-record-rankdir-rl.puml` | With `rankdir=RL` the layout is mirrored but the fields keep their reading order |
| T40 — Records bottom to top | T40.01 | `T40.01-record-rankdir-bt.puml` | With `rankdir=BT` the layout is mirrored but the fields keep their reading order |
| T41 — Record styles | T41.01 | `T41.01-record-styles.puml` | `Mrecord`, fill, `\l`/`\r` justification, bad label, empty fields, default label, `width`, `port:compass` |
| T42 — Hash table | T42.01 | `T42.01-record-hashtable.puml` | The Graphviz `hashtable` example renders |
| T43 — HTML table | T43.01 | `T43.01-html-table.puml` | A table with cell borders, background and left-aligned cells, and a table with the default borders |
| T44 — HTML spans and styles | T44.01 | `T44.01-html-spans-and-styles.puml` | Row and column spans, rounded table, rules, `SIDES`, `BALIGN`, rich text (`FONT B I U O S SUB SUP BR`), entities, HTML edge label, invalid HTML drawn as text |
| T45 — HTML ports | T45.01 | `T45.01-html-ports.puml` | Edges end on the side of the cells with a `PORT`, nested tables and compass points included |
| T46 — HTML ports left to right | T46.01 | `T46.01-html-ports-lr.puml` | The same with `rankdir=LR` |
| T47 — Plain label markup | T47.01 | `T47.01-plain-label-markup.puml` | `<b>`, `<color>`... in a label that is not HTML-like are drawn as text |
