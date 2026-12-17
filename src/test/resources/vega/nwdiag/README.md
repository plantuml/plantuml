# Network diagram (nwdiag) — Vega test plan

## Objective

Provide requirement-based non-regression tests for the [network diagram](../../../../main/java/net/sourceforge/plantuml/nwdiag/)
syntax (`@startnwdiag` / `@endnwdiag`), as documented on <https://plantuml.com/nwdiag>, plus the bugs reported on
GitHub that have been fixed.

See the [Vega README](../README.md) for the test harness and execution notes.

T01 to T15 follow the sections of the documentation page, in order. T16 keeps the diagrams of closed issues, T17 the
error messages and the warnings, T18 what the new layout draws and the former renderer could not. T01 to T16 and T18
are rendered as SVG, UTXT and ATXT, by the renderer of [NWDIAG.md](../../../../../docs/NWDIAG.md): one model, one
unit-free layout, then one geometry in pixels for the SVG and one in characters for the text, so both outputs are the
same diagram. T17 is SVG only.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Simple diagram: a network, its elements, two networks |
| T02 | Several addresses for one element |
| T03 | Grouping nodes |
| T04 | Extended syntax: `color`, `shape`, `description` |
| T05 | Sprites from the standard library |
| T06 | OpenIconic |
| T07 | Same nodes on more than two networks |
| T08 | Peer networks (`a -- b`) |
| T09 | Peer networks and group |
| T10 | Title, caption, header, footer and legend |
| T11 | Shadow |
| T12 | `width = full` |
| T13 | Other internal networks (peer chains) |
| T14 | Global style |
| T15 | Every shape |
| T16 | Closed issues |
| T17 | Errors and warnings |
| T18 | New layout: what the former renderer did not draw |

File names follow `Tnn.xx-<group>-<slug>.puml`; all files are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result | Request or Issue |
|-------------|---------|------|-----------------|:----------------:|
| T01 — Simple diagram | T01.01 | `T01.01-simple-network-wrapped.puml` | One network, inside `nwdiag { }` |
|  | T01.02 | `T01.02-simple-network-unwrapped.puml` | The same network without the `nwdiag { }` wrapper | [#2547](https://github.com/plantuml/plantuml/pull/2547) |
|  | T01.03 | `T01.03-simple-elements.puml` | Two elements, each with its address on its link |
|  | T01.04 | `T01.04-simple-two-networks.puml` | Two networks sharing two elements |
| T02 — Addresses | T02.01 | `T02.01-addresses-multiple.puml` | `address = "a, b"` written on two lines |
| T03 — Groups | T03.01 | `T03.01-group-inside-network.puml` | Named groups declared inside the networks |
|  | T03.02 | `T03.02-group-outside-network.puml` | A colored group declared before the networks |
|  | T03.03 | `T03.03-group-two-groups.puml` | Two groups side by side |
|  | T03.04 | `T03.04-group-three-groups.puml` | Three groups side by side |
| T04 — Extended syntax | T04.01 | `T04.01-extended-network.puml` | Network `color`, element `shape`, two addresses |
|  | T04.02 | `T04.02-extended-group.puml` | Group `color` and `description` |
| T05 — Sprites | T05.01 | `T05.01-sprites-stdlib.puml` | `<$sprite>` from `<office/...>` in descriptions |
| T06 — OpenIconic | T06.01 | `T06.01-openiconic.puml` | `<&icon*scale>` in element and group descriptions |
| T07 — Three networks | T07.01 | `T07.01-same-node-three-networks.puml` | Links jump over the network they do not join |
| T08 — Peer networks | T08.01 | `T08.01-peer-network.puml` | `inet -- router` above an unnamed network |
| T09 — Peer and group | T09.01 | `T09.01-peer-group-none.puml` | Peer link and two networks, no group |
|  | T09.02 | `T09.02-peer-group-first.puml` | Same, group declared before the networks |
|  | T09.03 | `T09.03-peer-group-second.puml` | Same, group declared between the networks |
|  | T09.04 | `T09.04-peer-group-third.puml` | Same, group declared after the networks |
| T10 — Decorations | T10.01 | `T10.01-title-caption-header-footer-legend.puml` | Title, caption, header, footer and legend around the diagram |
| T11 — Shadow | T11.01 | `T11.01-shadow-default.puml` | Default shadowing |
|  | T11.02 | `T11.02-shadow-none.puml` | `shadowing 0` in a style |
| T12 — `width = full` | T12.01 | `T12.01-width-two-none.puml` | Each network only as wide as its elements |
|  | T12.02 | `T12.02-width-two-full-all.puml` | Both networks full width |
|  | T12.03 | `T12.03-width-two-full-first.puml` | First network full width (already the widest) |
|  | T12.04 | `T12.04-width-two-full-second.puml` | Second network stretched to the full width |
|  | T12.05 | `T12.05-width-three-none.puml` | Three networks of different widths |
|  | T12.06 | `T12.06-width-three-full-all.puml` | All three full width |
|  | T12.07 | `T12.07-width-three-full-first.puml` | First network stretched |
|  | T12.08 | `T12.08-width-three-full-middle.puml` | Middle network stretched |
|  | T12.09 | `T12.09-width-base-none.puml` | `dev_B` on three networks, no `width = full` |
|  | T12.10 | `T12.10-width-base-full-first.puml` | Same, first network full width |
|  | T12.11 | `T12.11-width-base-full-two.puml` | Same, first two networks full width |
|  | T12.12 | `T12.12-width-base-full-all.puml` | Same, all three full width |
|  | T12.13 | `T12.13-width-e1-none.puml` | `e1` named before the networks, `e2` from `n1` down to `n3`: the diagram of the issue, with two nodes less on `n3` | [#2038](https://github.com/plantuml/plantuml/issues/2038) |
|  | T12.14 | `T12.14-width-e1-full-first.puml` | Same, `n1` full width |
|  | T12.15 | `T12.15-width-e1-full-two.puml` | Same, `n1` and `n2` full width |
|  | T12.16 | `T12.16-width-e1-full-all.puml` | Same, all three full width |
| T13 — Internal networks | T13.01 | `T13.01-internal-network-plain.puml` | Peer chain `switch -- equip -- printer` below a network |
|  | T13.02 | `T13.02-internal-network-addresses.puml` | Same chain, each element with an address |
| T14 — Style | T14.01 | `T14.01-style-default.puml` | Default style, with a group description |
|  | T14.02 | `T14.02-style-global.puml` | `network`, `server`, `arrow` and `group` styled |
|  | T14.03 | `T14.03-style-global-colors.puml` | The same style with the colors of today's page (background of `network`, `server` and `group`) |
| T15 — Shapes | T15.01 | `T15.01-shapes-actor-to-component.puml` | actor, agent, artifact, boundary, card, cloud, collections, component |
|  | T15.02 | `T15.02-shapes-control-to-interface.puml` | control, database, entity, file, folder, frame, hexagon, interface |
|  | T15.03 | `T15.03-shapes-label-to-usecase.puml` | label, node, package, person, queue, stack, rectangle, storage, usecase |
|  | T15.04 | `T15.04-shapes-folder-alone.puml` | A folder alone: the line reaches its body, not the top of its tab (marked FIXME in the documentation) |
|  | T15.05 | `T15.05-shapes-hexagon-alone.puml` | A hexagon alone: the shape is drawn, the former renderer drew only its label (marked FIXME in the documentation) |
|  | T15.06 | `T15.06-shapes-folder-hexagon.puml` | A folder and a hexagon on one network |
|  | T15.07 | `T15.07-shapes-folder-hexagon-long-label.puml` | The same, with a two-line description holding a comma |
| T16 — Closed issues | T16.01 | `T16.01-issue195-node-on-three-networks.puml` | `router` linked to `dg` and `external`, across `telekom` | [#195](https://github.com/plantuml/plantuml/issues/195) |
|  | T16.02 | `T16.02-issue408-group-before-networks.puml` | Group declared before the networks keeps the structure | [#408](https://github.com/plantuml/plantuml/issues/408) |
|  | T16.03 | `T16.03-issue532-groups-without-overlap.puml` | Two groups that share no network: no exception | [#532](https://github.com/plantuml/plantuml/issues/532) |
|  | T16.04 | `T16.04-issue800-hide-footbox.puml` | `hide footbox` (from a shared include) is ignored | [#800](https://github.com/plantuml/plantuml/issues/800) |
|  | T16.05 | `T16.05-issue827-hostname-hyphen-dot.puml` | Names with `-` and `.` | [#827](https://github.com/plantuml/plantuml/issues/827) |
|  | T16.06 | `T16.06-issue1222-shape-in-group.puml` | `shape` given in a group is kept | [#1222](https://github.com/plantuml/plantuml/issues/1222) |
|  | T16.07 | `T16.07-issue1224-node-color.puml` | `color` fills the element | [#1224](https://github.com/plantuml/plantuml/issues/1224) |
|  | T16.08 | `T16.08-issue1226-group-border-style.puml` | Group `LineColor` and `LineThickness` from the style | [#1226](https://github.com/plantuml/plantuml/issues/1226), [#1755](https://github.com/plantuml/plantuml/issues/1755) |
|  | T16.09 | `T16.09-issue1301-group-wrong-network.puml` | `thing_1` stays on `net1` only | [#1301](https://github.com/plantuml/plantuml/issues/1301) |
|  | T16.10 | `T16.10-issue1754-material-sprite.puml` | A `<material/...>` sprite as description | [#1754](https://github.com/plantuml/plantuml/issues/1754) |
| T17 — Errors | T17.01 | `T17.01-error-startuml.puml` | `nwdiag {` under `@startuml` asks for `@startnwdiag` | [#2603](https://github.com/plantuml/plantuml/issues/2603) |
|  | T17.02 | `T17.02-error-network-in-group.puml` | A network cannot be opened in a group |
|  | T17.03 | `T17.03-error-nested-network.puml` | A network cannot be nested |
|  | T17.04 | `T17.04-warning-unknown-attribute.puml` | Unknown attributes of a node and of a group: a warning with the line and the known attributes, the diagram is drawn | [#1223](https://github.com/plantuml/plantuml/issues/1223) |
|  | T17.05 | `T17.05-warning-attribute-outside.puml` | An attribute outside any network or group: a warning (it used to throw a `NullPointerException`) |
| T18 — New layout | T18.01 | `T18.01-layout-alternate-arrangement.puml` | `arrangement = alternate`: every other node above the bus, half the width | [#2038](https://github.com/plantuml/plantuml/issues/2038) |
|  | T18.02 | `T18.02-layout-peer-link-elbow.puml` | A peer link whose ends are not in the same column turns on its hidden bus |
|  | T18.03 | `T18.03-layout-consecutive-networks.puml` | Two networks one right after the other: the addresses of the links between them get their own rows |

## Notes

> - T12.09 to T12.16, T14.03, T15.06 and T15.07 were added when the page was read again: its section "Change
>   width of the networks" had new examples, T12.01 to T12.08 keep the former ones. The page also dropped the
>   `nwdiag { }` wrapper of its first examples and the title of its default style example: the same diagrams, so
>   T01.03 to T03.04 and T14.01 were left as they are.
> - The examples of T01 to T15 are those of the documentation page, under `@startnwdiag`: since
>  [#2547](https://github.com/plantuml/plantuml/pull/2547) a network diagram under `@startuml` is an error (T17.01).
> - The open issues ([#1221](https://github.com/plantuml/plantuml/issues/1221) nested groups,
>  [#2220](https://github.com/plantuml/plantuml/issues/2220) an element in two groups,
>  [#2217](https://github.com/plantuml/plantuml/issues/2217)/[#2218](https://github.com/plantuml/plantuml/issues/2218)
>  labels on links, [#1749](https://github.com/plantuml/plantuml/issues/1749) peer links to the left or right,
>  [#1752](https://github.com/plantuml/plantuml/issues/1752) address on a peer link...) have no test here yet: a
>  test would only freeze today's error or silence. [#1223](https://github.com/plantuml/plantuml/issues/1223)
>  (unknown attributes) is T17.04: a warning for now.
