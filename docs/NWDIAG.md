# NWDIAG.md — network diagrams: where they stand, and a new implementation

Design note for the `nwdiag` package (`@startnwdiag`). It records what the current
code does and why it keeps breaking, then proposes a new implementation that draws
the same diagram in pixels (SVG, PNG...) and as text (`-tutxt`, `-ttxt`) from one
layout.

The regression net is in `src/test/resources/vega/nwdiag/` (see its README): one
test per example of <https://plantuml.com/nwdiag> (T01 to T15), the diagrams of the
closed issues (T16), the error messages and the warnings (T17), and what the new
layout draws and the former renderer could not (T18). Every step below is checked
against it.

---

## 1. In short

- The current code gives a statement a meaning that depends on what came before it
  (is a network open? a group? has a network been declared yet?). Several of the
  fixed bugs (#408, #1222, #1301, #1398) were of that kind, and each fix added a
  branch.
- A peer link (`a -- b`) is an invisible network, so it cannot carry anything
  (address, label) nor go sideways.
- Positions are computed while drawing: `drawNetworkTube()` stores `y`, `xmin` and
  `xmax` in each `Network`, which `NServerDraw.drawLinks()` reads afterwards.
- There was no text rendering: `-tutxt` fell back to the generic output, which only
  places the labels. Since step 3 of section 5, the text output is the new renderer,
  and since step 4 the pixel output too.

The proposal is the pipeline that `chart` already uses (resolve once, then one
renderer per medium), with one more stage because a network diagram has a real
layout:

```
parse ──> model ──> layout ──> geometry ──> renderer
         (what)    (where,     (sizes, in     UGraphic  (SVG, PNG, ...)
                    unit-free)  px or chars)  InfinitePlan (UTXT, ATXT)
```

Nothing is computed while drawing, and the layout knows no unit, so the text and
the pixel renderings are the same diagram.

---

## 2. Where we are

This section describes the code as it was before the migration. Since step 4 of
section 5, both outputs come from the new pipeline; the old classes are still built
from the commands, unused, until step 5 removes them.

### 2.1 Code map (about 3100 lines)

| Part | Classes | Role |
|------|---------|------|
| Commands | `CommandNwDiagInit`, `CommandNetwork`, `CommandGroup`, `CommandElement`, `CommandLink`, `CommandProperty`, `CommandEndSomething`, `CommandComment` | One regex per statement |
| Diagram | `NwDiagram` (461 lines) | Holds the state of the parsing (a stack of open blocks) and builds the layout structures as it goes |
| Core | `NServer`, `Network`, `NwGroup`, `NStackable` | Element, network, group |
| Layout | `NPlayField`, `NStage`, `NBar`, `NBox`, `NTetris`, `BooleanGrid` | A stage per network; a bar per element (the stages it spans); a box per group; first-fit packing of bars and boxes into columns |
| Drawing | `GridTextBlockSimple`, `GridTextBlockDecorated`, `NServerDraw`, `VerticalLine`, `NwArray` | A grid of cells, one row per network, then links, tubes and groups over it |

### 2.2 What goes wrong, and why

**a. The meaning of a statement depends on the statements before it.**
`NwDiagram.addElement()` branches on whether a group is open, whether a network is
open and whether a network exists yet (one of these branches can no longer be
reached). `link()` creates invisible networks
on the fly (`veryFirstLink()`, reuse of the invisible network `justAfter()` the
main network), `openNetwork()` may first attach every lone element to a hidden
network (`eventuallyConnectAllStandaloneServersToHiddenNetwork()`), and
`makeDiagramReady()` attaches what is still alone to the first network. The "main
network" of an element is simply the first entry of its `LinkedHashMap`. The closed
issues #408, #1222, #1301 and #1398 are of this family: the same diagram, with a
group or a shape declared before or after a network, gave another picture.

**b. A peer link is a network.** `a -- b` creates an invisible `Network` and
connects both ends to it. There is nothing left to attach an address or a label to
(#1752, #2217, #2218), no way to draw it sideways (#1749) or to follow it (#1750).
`CommandLink` also accepts fewer names than `CommandElement` (no `-` nor `.`, cf.
#827).

**c. Groups.** A group is a `Set<String>`; a node may be in one group only (#2220)
and groups cannot nest (#1221). The box is the bounding box of the member cells:
its label can overflow it (T06.01) and is crossed by the links (T14.01).

**d. Layout.** `NTetris` puts every bar at the first free column, in declaration
order, and gives up with an `IllegalStateException` past column 100. It has no idea
of a crossing: a link that goes down through a network it does not join is drawn
with a jump, even when another order would avoid it. Every node hangs below its
bus, so a network with many nodes is as wide as all of them (#2038 asks for nodes
on both sides of the bus). The drawing relies on
magic values: `MAGIC = 15`, `magicDelta()` shifting the links of even and odd
networks by ±2 px so that they do not overlap, `seven = 9.0` between the links of
one element, `NETWORK_THIN = 5`, a minimum row height of 50, a minimum width of 70.

**e. Text placement.** Every address is centered on its link, so the line runs
through the text (all the T01 to T16 references show it). A network label always
sits in the left gutter, even when its bus starts several columns further right
(T16.01, `telekom`).

**f. Style.** Alignments are hard-coded (`RIGHT` for network names, `LEFT` for
addresses, `CENTER` in nodes: #1640, #2033). `color` is the only per-element style
(#1224, #1964). Unknown attributes are silently dropped by `NwDiagram.toSet()`
(#1223).

**g. Shapes.** A node is drawn with `USymbol.asSmall()`. `USymbolHexagon.asSmall()`
draws only the text, because description diagrams draw the hexagon from the
Graphviz polygon (`EntityImageDescription.drawHexagon()`): in nwdiag, a hexagon is
a bare label (T15.05).

### 2.3 The issues

Closed (kept as T16 tests): #195, #408, #532, #800, #827, #1222, #1224, #1226 and
#1755, #1301, #1398 (same diagram as T11.01), #1754, #2603 (T17.01). Also related:
#173 (any `USymbol` as shape), #232 and #453 (styles, now `<style>`), #2547 (the
`@startnwdiag` form).

Open, and where they land in the plan of section 5:

| Issue | Request | Step |
|-------|---------|------|
| [#2038](https://github.com/plantuml/plantuml/issues/2038) | Nodes on both sides of the bus ("opposite" or "alternate" arrangement), centered nodes | 2 (levels above the bus, `arrangement = alternate`), 3 and 4 (drawn) |
| [#1223](https://github.com/plantuml/plantuml/issues/1223) | Unknown attributes should be an error | 1 (attribute table; a warning for now) |
| [#1752](https://github.com/plantuml/plantuml/issues/1752) | Address on a peer link | 6 |
| [#2217](https://github.com/plantuml/plantuml/issues/2217), [#2218](https://github.com/plantuml/plantuml/issues/2218) | Labels on links | 6 |
| [#1221](https://github.com/plantuml/plantuml/issues/1221) | Nested groups | 6 |
| [#2220](https://github.com/plantuml/plantuml/issues/2220) | A node in two groups | 6 (nested: yes; crossing groups: laid out when possible, else a clear error) |
| [#1964](https://github.com/plantuml/plantuml/issues/1964) | Line color per network | 6 (stereotypes) |
| [#1640](https://github.com/plantuml/plantuml/issues/1640), [#2033](https://github.com/plantuml/plantuml/issues/2033) | `HorizontalAlignment` from the style | 4 (done) |
| [#1749](https://github.com/plantuml/plantuml/issues/1749) | Peer link to the left or right | later |
| [#1750](https://github.com/plantuml/plantuml/issues/1750) | `route { a -> b }` | later |
| [#1745](https://github.com/plantuml/plantuml/issues/1745) | `shape = router`, `shape = firewall` | later |
| [#1523](https://github.com/plantuml/plantuml/issues/1523) | Packet diagrams | done by `packetdiag` (#2520, #2529): can be closed |

---

## 3. What the other diagrams do for text

Two families exist:

- **chart** (`chart/txt/`): `ChartDiagram.resolveCartesian()` returns an immutable
  `CartesianChart`, "read by the renderers, graphic or text, which do not need to
  know how it was written". `ChartTxt` draws on a private `CharGrid`, and
  `TxtCharset` holds every drawing character for UTXT and ATXT ("the renderers
  never write a drawing character themselves").
- **asciiverse** (sequence, WBS, Gantt): `AsciiBlock` (`asciiDimension()`,
  `asciiDraw()`) drawn on an `InfinitePlan`, which already knows the UTXT/ATXT
  boxes, lines, double lines and junctions (`drawBox()`, `drawDoubleHLine()`,
  `muteChar()`), measures text with `TextStringBounder` (one unit per character)
  and is the canvas of `DiagramChromeFactory.createAscii()` (the title).

nwdiag should take the first one's structure (resolve once, two renderers) and the
second one's canvas (`InfinitePlan`), with a charset table of its own as `chart`
does. `NwDiagram.exportTxt()` then follows `ChartDiagram.exportTxt()`.

---

## 4. The proposal

### 4.1 Model (`nwdiag.model`)

Parsing only records facts; no statement creates layout structures.

- `NwNode`: name, description (`Display`), shape, color, stereotypes, and the
  attributes given anywhere (in a network, in a group, alone, before or after):
  they are merged, so `cloud [shape = cloud]` after the network (#1398) or inside a
  group (#1222) means the same thing.
- `NwNetwork`: name, description, address, color, `width = full`, and its
  attachments in order: `(node, addresses)`.
- `NwPeerLink`: `a -- b`, its two ends and, later, its attributes (address, label).
  A first-class object, no longer a network.
- `NwGroup`: description, color, members, and its parent group (a tree).
- `NwAttributes`: the table of the known attributes per kind (network, node, group,
  link). An unknown one is reported with its line (#1223), with the list of the
  known ones: a warning for now (section 7), so that a diagram with a typo still
  draws.

The statements keep one order-related meaning only: the **order of the slots**,
where a slot is a network or a peer link, in declaration order. That is all the
layout needs, and it gives the documented examples the levels they have today
(section 6).

### 4.2 Layout (`nwdiag.layout`), unit-free

The output is an immutable `NwLayout`: a level for every bus and every node, a
column for every node, the span of every bus, and the list of the links with the
buses they go through.

**Levels.** Each slot gets a bus level, in slot order. A node sits on the level just
below the first slot it belongs to. The upper end of a peer link that belongs to no
earlier slot sits just above the hidden bus of the link: `inet -- router` before
`network { router; ... }` gives `inet`, then `router`, then the network (T08.01,
T09). A node that belongs to nothing sits on the first level. Hidden buses take no
height when the peer link is straight. Unused levels are dropped.

A node that is only on one network may also sit on the level just above its bus,
its line going down to it. That is all the "alternate" arrangement of #2038 needs
(every other such node above the bus); on T15.01 it halves the width:

```
         ┌─────┐   ┌────────┐   ╭─────╮    ┌─────────┐
         │Agent│   │Boundary│   │Cloud│    │Component│
         └──┬──┘   └────┬───┘   ╰──┬──╯    └────┬────┘
            │           │          │            │
Network ════╪═══════════╪══════════╪════════════╪═══════
            │           │          │            │
         ╭──┴──╮   ┌────┴───┐   ┌──┴─┐    ┌─────┴─────┐
         │Actor│   │Artifact│   │Card│    │Collections│
         ╰─────╯   └────────┘   └────┘    └───────────┘
```

It stays an option, an attribute of the network (`arrangement = alternate`, section
7): on a diagram with several networks, a node above a bus sits in the band of the
network before it, which reads less well.

**Columns.** A node occupies its column over its span: from its own level to the
lowest bus it joins. Two spans can share a column when one ends on the bus where the
other starts (a node right under another one, as the current code allows). A group
is a block: its members are packed inside it (they may stack in one column), and no
other node may enter the rectangle of the block. Nested groups are blocks inside
blocks. The packing works on a sparse occupancy set, with no limit on the number of
columns.

**Order.** First-fit in declaration order, as `NTetris` does today, so the usual
diagrams keep their picture. Then, only if a link goes through a bus it does not
join (a crossing), a second pass: blocks are taken level by level, those whose
links go down the deepest first, each one at the free column nearest to the bus it
hangs from, rightwards (the prototype tried leftwards only past 100 columns, so
never). The result is kept if it has fewer crossings, then fewer columns.

An example, with the diagram of #2038 (`e1` named first, then `n1 {e1 e2 e3}`,
`n2 {e3 e4 e5}`, `n3 {e2 e6 e7 e8}`). Today `e1` is drawn above `n1`, because it was
named before any network (one more effect of the order). In the model `e1` hangs
from `n1` like the others; first-fit then makes `e2` cut `n2`, the second pass does
not:

```
first-fit                      crossing pass
n1 ═══╤══════╤══════╤══        n1 ═══╤══════╤══════╤══
      │      │      │                │      │      │
    ┌─┴┐   ┌─┴┐   ┌─┴┐             ┌─┴┐   ┌─┴┐   ┌─┴┐
    │e1│   │e2│   │e3│             │e2│   │e3│   │e1│
    └──┘   └─┬┘   └─┬┘             └─┬┘   └─┬┘   └──┘
             │      │                │      │
n2 ═══╤═════════════╪══        n2    │   ═══╪══════╤══
      │      │      │                │      │      │
    ┌─┴┐     │    ┌─┴┐               │    ┌─┴┐   ┌─┴┐
    │e4│     │    │e5│               │    │e4│   │e5│
    └──┘     │    └──┘               │    └──┘   └──┘
             │                       │
n3 ═══╤══════╪══════╤══        n3 ═══╪══════╤══════╤══
      │      │      │                │      │      │
    ┌─┴┐   ┌─┴┐   ┌─┴┐             ┌─┴┐   ┌─┴┐   ┌─┴┐
    │e6│   │e7│   │e8│             │e6│   │e7│   │e8│
    └──┘   └──┘   └──┘             └──┘   └──┘   └──┘
```

`e2` goes down to `n3`: placed first, it no longer cuts `n2`. Among the Vega
examples, only the variants of this diagram on the documentation page have a
crossing after first-fit (section 6): the second pass removes it in T12.13 and
T12.14, and nothing can in T12.15 and T12.16, where `n2` is `width = full`.

**Links.** One vertical line per node: up to the bus (or the peer) it hangs from,
and down through every lower bus it joins. A bus it joins on the way is a junction,
a bus it does not join is a crossing. This replaces the parallel links spaced by
`seven` and shifted by `magicDelta()`. A peer link whose ends are not in the same
column becomes an elbow on its hidden bus level, instead of two stubs ending on an
invisible tube.

### 4.3 Geometry, one per medium

A `NwMetrics` interface answers the questions that need a unit; it is implemented
twice:

| Question | Pixels | Characters |
|----------|--------|------------|
| Size of a node | `USymbol.asSmall(...).calculateDimension()` | label width + 2, lines + 2 |
| Size of a text (address, names) | `TextBlock` + `StringBounder` | `TextStringBounder` (one per character) |
| Gaps (column, row, group padding) | px, constants of `NwMetricsPixel` for now (20, 24, 10); the style's `Padding` and `Margin` later | 3, 1, 2 |
| Bus height, overhang of a bus past its first and last line, width of a line | 5, 10, 0 | 1, 1, 1 |
| Header of a group | a band above the boxes, as high as the label | the top border, the label written on it |

From them, `NwGeometry` computes, for each column, the room left and right of its
line (the box is centered on the line, the addresses are written **beside** it, on
the right, never across it), the height of each level (the addresses above and
below the boxes, a header line for a group), the x of every line, and the
rectangles of the groups. A group is at least as wide as its label, and the label
is written on the top border, between the lines that cross it: when no stretch of
the border is long enough, the group widens where it costs the least (between two
lines, or beside them). The first version of this note let the label hide a line
when there was no room, as on T04.02, T06.01, T14 and T16.08. An address is written
just under the bus, or the hidden bus of a peer link, that the line comes from, and
just over the bus it goes down to: never on the border of a group.

### 4.4 Renderers

The pixel renderer draws the geometry with `UGraphic`: tubes, lines (the jump of
`VerticalLine` is kept for the crossings), addresses, nodes, groups. For the
hexagon it draws the shape itself instead of relying on `asSmall()`. A line stops on
the outline of its node as the node's `TextBlock` gives it (`getMagneticBorder()`):
on the body of a folder, not on the top of its tab. Fonts, colors, strokes, shadows
and `HorizontalAlignment` come from the style (`network`, `server`, `arrow` and the
group style); the skin gives `right` to the network names and `center` to the node
labels, the former hard-coded values.

The text renderer draws the same geometry on an `InfinitePlan`, through an
`NwCharset`:

| Element | UTXT | ATXT |
|---------|------|------|
| Bus | `═` | `=` |
| Line leaving a bus downwards / arriving from above / both | `╤` `╧` `╪` | `+` |
| Crossing (the line passes behind the bus) | `═` unchanged | `=` unchanged |
| Line | `│` | `\|` |
| Box | `┌─┐ └─┘`, line ends `┴` `┬` | ``,-. `-'``, line ends `+` |
| Rounded shapes (cloud, database, storage, usecase, person, actor) | `╭─╮ ╰─╯` | `(` `)` |
| Group | `┌┄┐ ┆ └┄┘`, label on the top border | `. : '` |
| Peer link whose ends are not in the same column, on its hidden bus | `─`, `└ ┘ ┌ ┐` | `-`, `+` |

Sprites and OpenIconic are left out of the text. Colors are ignored. The title goes
through `DiagramChromeFactory.createAscii()`. A shorter line of a label is centered
in its box, the odd space on its right. The diagram is drawn on a sparse canvas of
its own, then copied to the `InfinitePlan`: an `AsciiBlock` gives its size before
it is drawn, and the drawing starts left of its first column (the network labels).

Text renderings of the Vega examples by the prototype (UTXT unless said otherwise):

T01.04, two networks (UTXT, then ATXT):

```
         dmz ════╤════════════════╤═══════════
210.x.x.x/24     │210.x.x.1       │210.x.x.2
              ┌──┴──┐          ┌──┴──┐
              │web01│          │web02│
              └──┬──┘          └──┬──┘
                 │172.x.x.1       │172.x.x.2
    internal ════╪════════════════╪═══════════
172.x.x.x/24     │                │
              ┌──┴─┐           ┌──┴─┐
              │db01│           │db02│
              └────┘           └────┘

         dmz ====+================+===========
210.x.x.x/24     |210.x.x.1       |210.x.x.2
              ,--+--.          ,--+--.
              |web01|          |web02|
              `--+--'          `--+--'
                 |172.x.x.1       |172.x.x.2
    internal ====+================+===========
172.x.x.x/24     |                |
              ,--+-.           ,--+-.
              |db01|           |db02|
              `----'           `----'
```

T03.03, two groups:

```
         dmz   ════╤═══════════════════╤═══════════
210.x.x.x/24       │210.x.x.1          │210.x.x.2
              ┌┄┄┄┄│┄┄┄┄┄┄┄┄┄┄┄┐  ┌┄┄┄┄│┄┄┄┄┄┄┄┄┄┄┄┐
              ┆ ┌──┴──┐        ┆  ┆ ┌──┴──┐        ┆
              ┆ │web01│        ┆  ┆ │web02│        ┆
              ┆ └──┬──┘        ┆  ┆ └──┬──┘        ┆
              ┆    │           ┆  ┆    │           ┆
              ┆    │172.x.x.1  ┆  ┆    │172.x.x.2  ┆
    internal  ┆════╪═══════════════════╪═══════════┆
172.x.x.x/24  ┆    │           ┆  ┆    │           ┆
              ┆    │           ┆  ┆    │           ┆
              ┆ ┌──┴─┐         ┆  ┆ ┌──┴─┐         ┆
              ┆ │db01│         ┆  ┆ │db02│         ┆
              ┆ └────┘         ┆  ┆ └────┘         ┆
              └┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┘  └┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┘
```

T07.01, the same nodes on three networks (junctions `╪`, `╧`):

```
      dmz   ════╤═════════╤════
                │         │
           ┌┄┄┄┄│┄┄┄┄┄┄┄┄┄│┄┄┄┄┄┄┄┄┄┄┄┄┄┐
           ┆ ┌──┴──┐   ┌──┴──┐          ┆
           ┆ │web01│   │web02│          ┆
           ┆ └──┬──┘   └──┬──┘          ┆
           ┆    │         │             ┆
           ┆    │         │             ┆
 internal  ┆════╪═════════╪═════════╤═══┆
           ┆    │         │         │   ┆
           ┆    │         │         │   ┆
           ┆    │         │      ╭──┴─╮ ┆
           ┆    │         │      │db01│ ┆
           ┆    │         │      ╰──┬─╯ ┆
           └┄┄┄┄│┄┄┄┄┄┄┄┄┄│┄┄┄┄┄┄┄┄┄│┄┄┄┘
                │         │         │
internal2   ════╧═════════╧═════════╧═══
```

T09.02, a peer link above a group:

```
           ╭────────╮
           │internet│
           ╰────┬───╯
                │
                │
            ┌───┴──┐
            │router│
            └───┬──┘
                │
  proxy   ══════╪═════
                │
         ┌┄┄┄┄┄┄│┄┄┄┄┄┐
         ┆    ┌─┴─┐   ┆
         ┆    │app│   ┆
         ┆    └─┬─┘   ┆
         ┆      │     ┆
         ┆      │     ┆
default  ┆══════╪═════┆
         ┆      │     ┆
         ┆      │     ┆
         ┆    ┌─┴┐    ┆
         ┆    │db│    ┆
         ┆    └──┘    ┆
         └┄┄┄┄┄┄┄┄┄┄┄┄┘
```

T13.02, a chain of peer links with addresses:

```
LAN1 ═════╤═════
          │a1
         ┌┴┐
         │a│
         └┬┘
          │a2
LAN2 ═════╪═════
          │s2
      ┌───┴──┐
      │switch│
      └───┬──┘
          │
          │e3
       ┌──┴──┐
       │equip│
       └──┬──┘
          │
          │USB
      ┌───┴───┐
      │printer│
      └───────┘
```

### 4.5 Syntax that the model makes possible (later steps)

None of this is needed for the first steps; it is listed to check that the model
does not close a door.

- Attributes and label on a peer link: `web -- peer2 [address = "text"]` (#1752),
  `web1 -- db1 : retrieve token` (#2218); labels at both ends `"1" a -- b "443"`
  (#2217).
- Nested groups (#1221). A node in two groups (#2220) when one group contains the
  other; two groups that only overlap are laid out when the members of each group
  can be made contiguous, and get an error that says so otherwise.
- Stereotypes on networks, nodes and groups, for the style:
  `network dmz <<public>> {` then `.public { LineColor ... }` (#1964, #1224).

---

## 5. Migration plan

The new code lives next to the old one until it draws every Vega example at least
as well; each step is one commit, checked against the whole Vega suite.

0. **Vega test plan** (done): `vega/nwdiag/`, SVG references of today's rendering.
   Completed later with the examples the documentation page gained since (T12.09 to
   T12.16, T14.03, T15.06, T15.07).
1. **Model and attribute table** (done). `nwdiag.model`: `NwNode`, `NwNetwork` and
   its `NwAttachment`s, `NwPeerLink`, `NwGroup`, built by `NwModelBuilder` from the
   commands (`NwDiagram.getModel()`), next to the old structures, so the SVGs do not
   move. `NwAttributes` holds the known attributes per kind; an unknown one is a
   warning that gives its line and the known ones (T17.04). The names in brackets
   are case sensitive, as the old code reads them (`Shape` was silently dropped, it
   is now reported); the `key = value` lines are not, as before. An attribute outside
   any network or group, which threw a `NullPointerException` for `description`, is
   a warning too (T17.05). `NwModelTest` checks the facts the model records.
2. **Layout** (done). `nwdiag.layout`: `NwLevels` (the levels and their
   compaction), `NwOccupancy` (the sparse occupancy set, where a node may sit right
   under another one), `NwColumns` (first-fit in declaration order, then the
   crossing pass) and `NwLayout`, the immutable result: levels, columns, the span of
   every bus, the line of every node with its crossings, and a `dump()` for the
   tests. `NwLayoutTest` checks the levels and columns of every Vega example from T01
   to T16, the same as the prototype's, and the #2038 cases: one crossing after
   first-fit, none after the crossing pass, and `arrangement = alternate`, which the
   model now reads (drawn from step 3 in text, step 4 in pixels). Groups are flat:
   nesting comes with step 6.
3. **Text renderer** (done). `nwdiag.geometry`: `NwMetrics`, the questions that
   need a unit, and `NwGeometry`, every position computed once from the layout.
   `nwdiag.txt`: `NwMetricsTxt` (characters), `NwCharset` (UTXT and ATXT), `NwTxt`,
   the `AsciiBlock` that draws the geometry, and `NwDiagram.exportTxt()`.
   `-tutxt`/`-ttxt` were useless, so nothing could regress: the T01 to T16 tests
   record `utxt, atxt` too (T17 stays SVG only), and T18 holds what only the text
   draws for now: `arrangement = alternate`, a peer link between two columns, two
   networks one right after the other. The text is the prototype's on every Vega
   example, except for three things the prototype did not handle: the label of a
   group never hides a line (4.3), a peer link whose ends are in two columns turns
   on its hidden bus, and the addresses of the links between two networks that
   follow each other get rows of their own instead of being written over the upper
   network.
4. **Pixel renderer** (done). `nwdiag.pixel`: `NwMetricsPixel` (sizes from the
   `StringBounder` and the style), `NwHexagon` (the hexagon around the label of
   `asSmall()`) and `NwPixel`, the `TextBlock` that draws the geometry;
   `NwDiagram.getTextBlock()` returns it, with no pragma (section 7), and the old
   drawing code of `NwDiagram` is gone. Addresses are beside the line, groups as wide
   as their label and the label never hides a line, the hexagon is drawn, the
   alignment comes from the style (#1640, #2033), the border of a group takes its
   `LineColor` and `LineThickness` (T16.08). `NwGeometry` serves both media: the
   height of a bus, its overhang and the width of a line come from `NwMetrics`, and
   so do the header of a group (a band that holds the label, in pixels) and the room
   between the labels of two networks. The text output did not move. The SVG
   references of T01 to T17 were regenerated and reviewed one by one, with the two
   stdlib tests that are network diagrams (`stdlib/office/T21.04`,
   `stdlib2/office/T19.04`); T18 is drawn in SVG too, and its files were renamed
   from `text` to `layout`. The sums of `NwGeometry` are written from left to
   right, `x = x + a + b`: the JavaScript that TeaVM generates drops the
   parentheses of `x + (a + b)`, and T15.01 and T18.01 differed by 0.001 under
   `gradle vegaJs`. Two things differ from what this step announced:
   - **The label of a network stays in the left gutter**, as before (T16.01
     `telekom`, T12.13 `n2`). Next to its bus, it would sit between the bus and the
     line of the column before, with the addresses that line may carry: it needs a
     room of its own in the width of the columns, and in the text as well, since both
     media share the geometry. That is a change of layout for both outputs,
     proposed for step 6.
   - **The gaps are constants** of `NwMetricsPixel`, not the `Padding` and `Margin`
     of the style: the skin defines none for nwdiag today, and reading them belongs
     with the stereotypes of step 6.
5. **Clean-up.** The old classes go (`next/*`, `VerticalLine`, most of `NwDiagram`,
   `NServer`), and the commands only feed the model.
6. **Features**: peer link attributes and labels, nested groups, stereotypes (with
   the gaps from the style), the label of a network next to its bus, then sideways
   peer links and routes.

## 6. Prototype

The algorithms of sections 4.2 to 4.4 were tried on a throwaway Python prototype
(parser, levels, columns, text geometry, UTXT/ATXT), outside this repository. On
the 49 Vega files that draw a diagram (T17 are errors):

- the column count is the one of today's SVG reference in every case (counted on
  the SVG from the node labels; T16.07 and T16.10 by eye, their labels are a single
  letter or a sprite), and no example has a crossing. The examples added later to
  the page (T12.09 to T12.16) give the Java layout the same levels and columns as
  the prototype; T12.13 to T12.16 are the diagram of #2038 with fewer nodes, see
  4.2;
- the order of the levels is today's, including the peer links of T08, T09, T13 and
  T16.02/T16.03;
- the order inside a row may differ when a group is involved (T03.02: the group
  first, then `db02`; today `db02` first);
- the #2038 diagram: first-fit, one crossing on 3 columns; second pass, none on 3
  columns; "alternate", none on 4 columns but harder to read;
- the renderings of section 4 come from it unchanged.

## 7. Decisions

The open questions of the first version of this note, and their answers:

1. An unknown attribute (#1223): error, as the issue asks, or a warning for a few
   releases? **A warning for now**, with the line and the known attributes.
2. A node in two groups that only overlap (#2220): error, or try to lay them out
   (it works only when the members of each group can be made contiguous)? **Try**;
   an error only when it cannot be done.
3. The column order may change on a diagram that has crossings today, and inside a
   row that holds a group (T03.02); a node named before any network no longer
   floats above the first one, it hangs from its first network. **Acceptable.**
4. The name of the pragma, and how long the legacy renderer stays. **No pragma**:
   the new renderer replaces the old one directly (steps 4 and 5).
5. UTXT bus: `═` or `━`? **`═`**, which reads as a bus and keeps `─` for the boxes.
6. #2038: the "alternate" arrangement as an attribute of the network or as a style
   property? **An attribute of the network**, `arrangement = alternate`.
