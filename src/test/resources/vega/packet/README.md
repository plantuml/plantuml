# Packet diagram — Vega test plan

## Objective

Provide requirement-based non-regression tests for the [packet diagram](../../../../main/java/net/sourceforge/plantuml/packetdiag/) syntax (`@startpacketdiag` / `@endpacketdiag`).

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Bit-grid layout |
| T02 | `colwidth` |
| T03 | `node_height` |
| T04 | `scale_direction` |
| T05 | `scale_interval` |
| T06 | Range |
| T07 | Range errors |
| T08 | Automatic wrapping |
| T09 | Wrapping at a range boundary |
| T10 | Sparse packets |
| T11 | `len` attribute |
| T12 | `rotate` attribute |
| T13 | `height` and `colheight` attributes |
| T14 | `description` attribute |
| T15 | `label` attribute |
| T16 | `numbered` attribute |
| T17 | Per-field styling |
| T18 | Global style |
| T19 | Variable-length payload |
| T20 | Nested/composite fields |
| T21 | Length validation |
| T22 | `same_height` |
| T23 | Syntax errors |
| T24 | Runtime errors |

## Test matrix

| Requirement | Test ID | File | Expected Result | Request or Issue |
|-------------|---------|------|-----------------|:----------------:|
| T01 — Bit-grid | T01.01 | `T01.01-simple.puml` | Basic packet fields aligned to a bit grid | [#2530](https://github.com/plantuml/plantuml/issues/2530) |
| T02 — `colwidth` | T02.01 | `T02.01-colwidth_0.puml` | Zero bits per column |
|  | T02.02 | `T02.02-colwidth_1.puml` | One bit per column |
|  | T02.03 | `T02.03-colwidth_10.puml` | Ten bits per column |
|  | T02.04 | `T02.04-colwidth_16.puml` | Sixteen bits per column |
|  | T02.05 | `T02.05-colwidth_32.puml` | Thirty-two bits per column |
|  | T02.06 | `T02.06-colwidth_33.puml` | More than thirty-two bits per column |
| T03 — `node_height` | T03.01 | `T03.01-node_height_0.puml` | Zero node height |
|  | T03.02 | `T03.02-node_height_80.puml` | Node height of 80 |
|  | T03.03 | `T03.03-node_height_0_with_range.puml` | Zero node height with an explicit range |
|  | T03.04 | `T03.04-node_height_80_with_range.puml` | Node height of 80 with an explicit range |
|  | T03.05 | `T03.05-node_height_0_at_end_with_range.puml` | Range declared after zero node height |
|  | T03.06 | `T03.06-node_height_80_at_end_with_range.puml` | Range declared after node height of 80 |
| T04 — `scale_direction` | T04.01 | `T04.01-scale_direction_ltr.puml` | Scale runs left to right |
|  | T04.02 | `T04.02-scale_direction_rtl.puml` | Scale runs right to left |
| T05 — `scale_interval` | T05.01 | `T05.01-scale_interval_0.puml` | Scale interval of 0 |
|  | T05.02 | `T05.02-scale_interval_1.puml` | Scale interval of 1 |
|  | T05.03 | `T05.03-scale_interval_2.puml` | Scale interval of 2 |
|  | T05.04 | `T05.04-scale_interval_4.puml` | Scale interval of 4 |
|  | T05.05 | `T05.05-scale_interval_8.puml` | Scale interval of 8 |
| T06 — Range | T06.01 | `T06.01-Range_2.puml` | Range of 2 |
|  | T06.02 | `T06.02-Range_8.puml` | Range of 8 |
|  | T06.03 | `T06.03-Range_16.puml` | Range of 16 |
| T07 — Range errors | T07.01 | `T07.01-Range_Error1.puml` | Invalid range (`4-2`) raises `IllegalArgumentException` |
|  | T07.02 | `T07.02-Range_Error2.puml` | Zero-width range (`4-3`) draws an empty field, like `len = 0` |
| T08 — Automatic wrapping | T08.01 | `T08.01-Automatic_wrapping_0.puml` | Automatic wrapping with `colwidth = 0` |
|  | T08.02 | `T08.02-Automatic_wrapping_1.puml` | Automatic wrapping with `colwidth = 1` |
|  | T08.03 | `T08.03-Automatic_wrapping_2.puml` | Automatic wrapping with `colwidth = 2` |
|  | T08.04 | `T08.04-Automatic_wrapping_4.puml` | Automatic wrapping with `colwidth = 4` |
|  | T08.05 | `T08.05-Automatic_wrapping_8.puml` | Automatic wrapping with `colwidth = 8` |
| T09 — Range and wrapping | T09.01 | `T09.01-Range_17_automatic_wrapping.puml` | 17-bit field with automatic wrapping |
| T10 — Sparse packets | T10.01 | `T10.01-Sparse_packet.puml` | Sparse packet fields |
|  | T10.02 | `T10.02-Sparse_packet_with_range.puml` | Sparse packet fields with an explicit range |
| T11 — `len` | T11.01 | `T11.01-len_0.puml` | Field with `len = 0` |
|  | T11.02 | `T11.02-len_1.puml` | Field with `len = 1` |
|  | T11.03 | `T11.03-len_2.puml` | Field with `len = 2` |
|  | T11.04 | `T11.04-len_16.puml` | Field with `len = 16` |
|  | T11.05 | `T11.05-len_17.puml` | Field with `len = 17` |
|  | T11.06 | `T11.06-len_empty_8.puml` | Empty `len` followed by a field with `len = 8` |
|  | T11.07 | `T11.07-len_0_8.puml` | Fields with `len = 0` and `len = 8` |
|  | T11.08 | `T11.08-len_1_8.puml` | Fields with `len = 1` and `len = 8` |
|  | T11.09 | `T11.09-len_8_8.puml` | Two fields with `len = 8` |
|  | T11.10 | `T11.10-len_9_8.puml` | Fields with `len = 9` and `len = 8` |
| T12 — `rotate` | T12.01 | `T12.01-rotate_270.puml` | Field rotated by 270 degrees |
|  | T12.02 | `T12.02-rotate_0_360.puml` | Rotation values from 0 to 360 degrees |
| T13 — Field height | T13.01 | `T13.01-height.puml` | Field-specific `height` |
|  | T13.02 | `T13.02-colheight.puml` | Field-specific `colheight` |
| T14 — `description` | T14.01 | `T14.01-description.puml` | Unquoted description value |
|  | T14.02 | `T14.02-description_quoted.puml` | Quoted description value |
| T15 — `label` | T15.01 | `T15.01-label.puml` | Custom labels for fields |
| T16 — `numbered` | T16.01 | `T16.01-numbered.puml` | Custom field numbering |
| T17 — Per-field style | T17.01 | `T17.01-color.puml` | Field fill, text, and line colors |
| T18 — Global style | T18.01 | `T18.01-skin.puml` | Apply the `rose` skin inside a `packetdiag` block |
|  | T18.02 | `T18.02-skin.puml` | Apply the `rose` skin without a `packetdiag` block |
| T22 — `same_height` | T22.01 | `T22.01-same_height_default.puml` | Default behavior |
|  | T22.02 | `T22.02-same_height_true.puml` | `same_height = true` |
|  | T22.03 | `T22.03-same_height_false.puml` | `same_height = false` |
|  | T22.04 | `T22.04-same_height_default_colheight.puml` | Default behavior with `colheight` |
|  | T22.05 | `T22.05-same_height_true_colheight.puml` | `same_height = true` with `colheight` |
|  | T22.06 | `T22.06-same_height_false_colheight.puml` | `same_height = false` with `colheight` |
| T23 — Syntax error | T23.01 | `T23.01-error.puml` | Status 400 for invalid packet syntax |
| T24 — Runtime error | T24.01 | `T24.01-error-with-exception.puml` | Status 503 with `IllegalArgumentException` for an invalid range | — |

> [!NOTE]
> - `T01.01-simple.puml` also has a committed `.txt` debug-output reference.
> - T19 to T21 (variable-length payloads, nested/composite fields, and length validation) are listed as unsupported in the [issue inventory](https://github.com/plantuml/plantuml/issues/2530#issuecomment-3951079667) and have no Vega cases here.

> [!WARNING]
> The issue inventory is a snapshot from its comment; the Vega matrix above records the tests currently present in this directory.
