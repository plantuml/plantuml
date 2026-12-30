# Chart diagram — Vega test plan

## Objective

Provide requirement-based non-regression tests for the [chart diagram](../../../../main/java/net/sourceforge/plantuml/chart/) syntax (`@startchart` / `@endchart`).

See the [Vega README](../README.md) for the test harness and execution notes.

The T18 tests are rendered as text and compared with the committed `.utxt` and
`.atxt` files. The T19 to T23 and T26 tests are rendered as SVG, `.utxt` and `.atxt`
(the error tests as SVG only).

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Series (bar, line, area, scatter, labels) |
| T02 | Axes (h-axis, v-axis, v2-axis) |
| T03 | Layout (legend, grid) |
| T04 | Style |
| T05 | Annotation |
| T06 | Preprocessor |
| T07 | Errors |
| T08 | Missing values (`interpolate`, `connect`) |
| T09 | Default vertical range |
| T10 | Drawing order of series |
| T11 | Horizontal orientation |
| T12 | Short series title without quotes |
| T13 | Zero values |
| T15 | Pie (`pie`, `a-axis`, `labels`, `percent`, `donut`) |
| T16 | Radar (`radar`, `a-axis`, `r-axis`) |
| T17 | Errors of pie and radar |
| T18 | Text output (`utxt`, `atxt`) |
| T19 | Lenient JSON-like data for pie and radar (`{}`, `()`, single and double quotes) |
| T20 | Lenient JSON-like data for bar, line, area and scatter (`{}`, `()`, quotes, `[x, y]` pairs) |
| T21 | Keyed values for bar, line, area and scatter (`{Jan: 10, Feb: 20}`), matched with the h-axis categories |
| T22 | Pie and radar data written as a list, one value per line (`* key : value`, `- key : value`, `"key": value`) |
| T23 | Bar, line, area and scatter data written as a list (`bar "Sales"` then `* Jan : 10`) |
| T26 | ISO date-time ([ISO 8601](https://en.wikipedia.org/wiki/ISO_8601)) as input: date-time keys of a line or a scatter placed by elapsed time |

File names follow `Rnn.xx-<group>-<slug>.puml`; all files are flat in this directory.

## Test matrix

| Requirement | Test ID | File | Expected Result | Request or Issue |
|-------------|---------|------|-----------------|:----------------:|
| T01 — Series | T01.01 | `T01.01-series-bar-basic.puml` | Renders a single bar series |
|  | T01.02 | `T01.02-series-bar-grouped.puml` | Two bar series side by side |
|  | T01.03 | `T01.03-series-bar-stacked.puml` | Two bar series stacked |
|  | T01.04 | `T01.04-series-bar-horizontal.puml` | Horizontal bars |
|  | T01.05 | `T01.05-series-line-basic.puml` | Renders a line series |
|  | T01.06 | `T01.06-series-line-coordinate-pair.puml` | Line from (x,y) pairs on numeric h-axis |
|  | T01.07 | `T01.07-series-area-basic.puml` | Renders an area series |
|  | T01.08 | `T01.08-series-scatter-style-with-stereotypes.puml` | Circle, square and triangle markers |
|  | T01.09 | `T01.09-series-mixed-types.puml` | Bar, line and area in one chart |
|  | T01.10 | `T01.10-series-data-labels.puml` | Values shown on bar and line |
| T02 — Axes | T02.01 | `T02.01-axes-h-axis-spacing.puml` | Titled categorical axis with spacing |
|  | T02.02 | `T02.02-axes-v-axis-ticks.puml` | Custom ticks with labels |
|  | T02.03 | `T02.03-axes-v-axis-negative.puml` | Negative range and values |
|  | T02.04 | `T02.04-axes-v2-axis.puml` | Secondary axis used by a line |
|  | T02.05 | `T02.05-axes-label-position.puml` | label-right and label-top |
|  | T02.06 | `T02.06-axes-v-axis-title-wide-labels.puml` | v-axis title clear of wide tick labels (70000) | [#2618](https://github.com/plantuml/plantuml/issues/2618)
|  | T02.07 | `T02.07-axes-v2-axis-title-wide-labels.puml` | Same on the v2-axis, with the legend on the right |
|  | T02.08 | `T02.08-axes-v-axis-title-custom-ticks.puml` | Same with wide custom tick labels |
| T03 — Layout | T03.01 | `T03.01-layout-legend-bottom.puml` | Legend placed at the bottom |
|  | T03.02 | `T03.02-layout-grid-both.puml` | Grid on both axes |
|  | T03.03 | `T03.03-layout-grid-v-scatter.puml` | Grid on v-axis of a scatter chart |
|  | T03.04 | `T03.04-layout-grid-h-categories.puml` | h-axis grid: one line per category, at its tick | [#2636](https://github.com/plantuml/plantuml/issues/2636)
|  | T03.05 | `T03.05-layout-grid-v-ticks.puml` | v-axis grid: one line per v-axis tick (5 intervals) |
|  | T03.06 | `T03.06-layout-grid-spacing-custom-ticks.puml` | Grid follows h-axis `spacing` and v-axis custom ticks |
|  | T03.07 | `T03.07-layout-grid-horizontal-categories.puml` | Horizontal chart, `v-axis [A, B, C] grid` |
|  | T03.08 | `T03.08-layout-grid-horizontal-values.puml` | Horizontal chart, `h-axis 0 --> 100 grid` |
| T04 — Style | T04.01 | `T04.01-style-block.puml` | chartDiagram style applied |
|  | T04.02 | `T04.02-style-stereotypes.puml` | Stereotype-based style on a bar |
| T05 — Annotation | T05.01 | `T05.01-annotation-arrow.puml` | Annotation with arrow |
| T06 — Preprocessor | T06.01 | `T06.01-preproc-procedure.puml` | Procedure expands to a bar |
|  | T06.02 | `T06.02-preproc-function.puml` | Function result used as data |
| T07 — Error | T07.01 | `T07.01-error-coordinate-pair-with-categorical-axis.puml` | Status 400 (see notes) |
|  | T07.02 | `T07.02-error-coordinate-out-of-range.puml` | Status 400, message `X-coordinate 50.0 is outside h-axis range [0.0, 10.0]` |
|  | T07.03 | `T07.03-error-mixed-formats.puml` | Status 400 (see notes) |
|  | T07.04 | `T07.04-error-unknown-keyword.puml` | Status 400 (see notes) |
|  | T07.05 | `T07.05-error-missing-endchart.puml` | No diagram block (see notes) |
| T08 — Missing values | T08.01 | `T08.01-missing-minimal-line-interpolate.puml` | Minimal line with `interpolate` |
|  | T08.02 | `T08.02-missing-value-interpolate.puml` | Missing value interpolated |
|  | T08.03 | `T08.03-missing-value-interpolate-labels.puml` | Interpolate with inline colour and labels |
|  | T08.04 | `T08.04-missing-values-interpolate-connect.puml` | Interpolate and connect over two missing values |
|  | T08.05 | `T08.05-missing-value-scatter.puml` | Scatter with a missing value: no marker at index 2 | [#3008](https://github.com/plantuml/plantuml/issues/3008)
|  | T08.06 | `T08.06-missing-value-scatter-h-axis-range.puml` | Same, values spread over `h-axis 0 -> 10`, with labels |
| T09 — Default range | T09.01 | `T09.01-range-line-default.puml` | Line, default v range  | [#2956](https://github.com/plantuml/plantuml/issues/2956)
|  | T09.02 | `T09.02-range-line-explicit.puml` | Line, explicit `v-axis 5 -> 40` |
|  | T09.03 | `T09.03-range-line-above-100.puml` | Line, values above 100 |
|  | T09.04 | `T09.04-range-bar-default.puml` | Bar, default v range |
|  | T09.05 | `T09.05-range-bar-above-100.puml` | Bar, values above 100 |
|  | T09.06 | `T09.06-range-line-missing-value.puml` | Line with missing value, default range |
|  | T09.07 | `T09.07-range-bar-stacked.puml` | Stacked bars: the range holds the sums (0 -> 150) |
|  | T09.08 | `T09.08-range-horizontal-above-100.puml` | Horizontal bar above 100 stays inside the plot |
|  | T09.09 | `T09.09-range-bar-negative.puml` | Negative value: -20 -> 80, 0 on a tick |
|  | T09.10 | `T09.10-range-v2-axis-after-series.puml` | `v2-axis` written after the series that uses it |
|  | T09.11 | `T09.11-range-bar-decimal.puml` | Values below 1: 0 -> 1, ticks 0.2 apart |
| T10 — Drawing order | T10.01 | `T10.01-order-bar-then-area.puml` | Bar defined before area issue | [#2973](https://github.com/plantuml/plantuml/issues/2973)
|  | T10.02 | `T10.02-order-area-then-bar.puml` | Area defined before bar: bars on top |
|  | T10.03 | `T10.03-order-area-then-line.puml` | Area defined before line: line on top |
|  | T10.04 | `T10.04-order-mixed-groups.puml` | Areas drawn together at the first area, bars at the first bar |
| T11 — Horizontal | T11.01 | `T11.01-horizontal-grouped.puml` | Horizontal grouped bars |
|  | T11.02 | `T11.02-horizontal-stacked.puml` | Horizontal stacked bars |
|  | T11.03 | `T11.03-horizontal-negative-value.puml` | Horizontal bar with a negative value |
|  | T11.04 | `T11.04-horizontal-area-legend-right.puml` | Horizontal areas with spacing and legend right |
| T12 — Short title | T12.01 | `T12.01-short-title-without-quote.puml` | `bar bar_title [...]` names the series `bar_title` | Part 3. of [#2632](https://github.com/plantuml/plantuml/issues/2632)
|  | T12.02 | `T12.02-short-title-all-series.puml` | Unquoted names on bar (with stereotype), line, area and scatter |
|  | T12.03 | `T12.03-short-title-needs-blank.puml` | Status 400: `barfoo [1, 2]` is not a bar named `foo` |
| T13 — Zero value | T13.01 | `T13.01-zero-value-vertical.puml` | Grouped bars with a zero value, vertical |
|  | T13.02 | `T13.02-zero-value-horizontal.puml` | Same chart, horizontal |
|  | T13.03 | `T13.03-zero-value-vertical-stacked.puml` | Stacked bars with a zero value, vertical |
|  | T13.04 | `T13.04-zero-value-horizontal-stacked.puml` | Stacked bars with a zero value, horizontal |
| T15 — Pie | T15.01 | `T15.01-pie-keyed.puml` | `pie [Dogs: 386, ...]`, names around the pie | [#3011](https://github.com/plantuml/plantuml/issues/3011)
|  | T15.02 | `T15.02-pie-a-axis-percent-legend.puml` | Names from `a-axis`, `percent`, legend at the bottom |
|  | T15.03 | `T15.03-pie-donut-labels-colors.puml` | `labels percent donut 40%`, a color per slice, legend right |
|  | T15.04 | `T15.04-pie-single-value-donut.puml` | A single value: a whole ring, `donut` alone is 50% |
|  | T15.05 | `T15.05-pie-quoted-keys-missing-zero.puml` | Quoted keys with `,` and `:`; zero and missing values give no slice |
|  | T15.06 | `T15.06-pie-style-stereotype.puml` | Stereotype style on the pie, legend at the top |
| T16 — Radar | T16.01 | `T16.01-radar-basic.puml` | Two series, by position and by key, `r-axis 0 --> 5 spacing 1` |
|  | T16.02 | `T16.02-radar-keys-auto-scale-circle.puml` | Categories from the keys, automatic scale, `grid circle` |
|  | T16.03 | `T16.03-radar-missing-value-custom-ticks.puml` | Missing value at the center, custom ticks, legend right |
|  | T16.04 | `T16.04-radar-style.puml` | `radar` style: LineColor and transparent BackGroundColor |
| T17 — Pie and radar errors | T17.01 | `T17.01-polar-error-pie-with-h-axis.puml` | Status 400: `"pie" cannot be used with "h-axis"` |
|  | T17.02 | `T17.02-polar-error-two-pies.puml` | Status 400: only one pie in a chart |
|  | T17.03 | `T17.03-polar-error-pie-negative.puml` | Status 400: negative value in a pie |
|  | T17.04 | `T17.04-polar-error-radar-with-bar.puml` | Status 400: `"bar" cannot be used with "radar"` |
|  | T17.05 | `T17.05-polar-error-unknown-key.puml` | Status 400: key not in `a-axis` |
|  | T17.06 | `T17.06-polar-error-mixed-keys.puml` | Status 400: keyed and positional values mixed |
|  | T17.07 | `T17.07-polar-error-r-axis-with-pie.puml` | Status 400: `"pie" cannot be used with "r-axis"` |
| T18 — Text output | T18.01 | `T18.01-txt-bar-vertical.puml` | Vertical bars, half blocks at the top, a long category label wrapped |
|  | T18.02 | `T18.02-txt-bar-horizontal.puml` | Horizontal bars, a band of rows per category, value ticks along the bottom |
|  | T18.03 | `T18.03-txt-line.puml` | A line in steps turning halfway between categories |
|  | T18.04 | `T18.04-txt-bar-line-axis-title.puml` | Bars and a line on a `v-axis` range with a title, legend under the title |
|  | T18.05 | `T18.05-txt-bar-grouped-line-legend.puml` | Three bar series side by side, each with its own fill, and a line |
|  | T18.06 | `T18.06-txt-bar-stacked-negative.puml` | Stacked bars, negative values growing downwards from 0 |
|  | T18.07 | `T18.07-txt-horizontal-grouped-titles.puml` | Horizontal grouped bars, title of the value axis under its ticks |
|  | T18.08 | `T18.08-txt-pie-table.puml` | A pie written as a table of shares |
|  | T18.09 | `T18.09-txt-table-area-line.puml` | An area cannot be drawn as text: the whole chart is a table of values |
|  | T18.10 | `T18.10-txt-table-radar.puml` | A radar written as a table, one per series |
|  | T18.11 | `T18.11-txt-missing-value.puml` | A missing value breaks the line, the points alone are short dashes |
|  | T18.12 | `T18.12-txt-no-series.puml` | No series: only the title |
|  | T18.13 | `T18.13-txt-table-coordinate-pairs.puml` | Coordinate pairs written as a table, named by their x |
| T19 — Lenient data | T19.01 | `T19.01-lenient-pie-json-braces.puml` | Braces, quoted values: `{"Dogs": 386, "Cats": "85"}` |
|  | T19.02 | `T19.02-lenient-pie-parentheses.puml` | Data between parentheses |
|  | T19.03 | `T19.03-lenient-pie-single-quotes.puml` | Keys and values between single quotes |
|  | T19.04 | `T19.04-lenient-pie-quoted-values-spaces.puml` | Spaces around `:`, `,` and inside quoted values |
|  | T19.05 | `T19.05-lenient-pie-json-colors-donut.puml` | Colors after quoted values, donut, legend right |
|  | T19.06 | `T19.06-lenient-pie-apostrophe-and-quoted-comma.puml` | Unquoted apostrophe (`Driver's`), comma in single quotes, apostrophe in double quotes |
|  | T19.07 | `T19.07-lenient-pie-preprocessor-json.puml` | The data of a preprocessor JSON variable: `pie $data.pets`, `title $data.title` |
|  | T19.08 | `T19.08-lenient-pie-json-missing-value.puml` | `""` and an empty value are missing values |
|  | T19.09 | `T19.09-lenient-pie-name-stereotype-braces.puml` | Stereotype and name before braces |
|  | T19.10 | `T19.10-lenient-pie-json-decimals.puml` | Decimals and exponent, quoted or not |
|  | T19.11 | `T19.11-lenient-pie-json-a-axis-order.puml` | `a-axis` with JSON-like keyed data |
|  | T19.12 | `T19.12-lenient-pie-quoted-hash-and-colon.puml` | `#` and `:` inside quoted keys |
|  | T19.13 | `T19.13-lenient-pie-positional-braces.puml` | Positional values in braces, quoted or not |
|  | T19.14 | `T19.14-lenient-radar-braces-two-series.puml` | A series between brackets and a keyed series between braces |
|  | T19.15 | `T19.15-lenient-radar-parentheses-single-quotes.puml` | Parentheses, single quotes, unquoted apostrophe |
|  | T19.16 | `T19.16-lenient-radar-preprocessor-json.puml` | Two series from the members of a preprocessor JSON variable |
|  | T19.17 | `T19.17-lenient-radar-positional-braces-color.puml` | Positional values in braces with a color |
|  | T19.18 | `T19.18-lenient-radar-json-missing-value.puml` | `""` is a missing value |
|  | T19.19 | `T19.19-lenient-radar-mixed-brackets-series.puml` | Three series using brackets, parentheses and braces |
|  | T19.20 | `T19.20-lenient-error-mismatched-brackets.puml` | Status 400: `Mismatched '{' and ']' around data` |
|  | T19.21 | `T19.21-lenient-error-unclosed-single-quote.puml` | Status 400: unbalanced quotes |
|  | T19.22 | `T19.22-lenient-error-quoted-non-number.puml` | Status 400: `Invalid number "many"` |
|  | T19.23 | `T19.23-lenient-error-braces-mixed-keys.puml` | Status 400: keyed and positional values mixed |
|  | T19.24 | `T19.24-lenient-error-radar-mismatched-parentheses.puml` | Status 400: `Mismatched '(' and '}' around data` |
| T20 — Lenient cartesian data | T20.01 | `T20.01-lenient-xy-line-braces-quoted.puml` | Values between braces, double and single quotes, labels |
|  | T20.02 | `T20.02-lenient-xy-line-parentheses.puml` | Values between parentheses, with a color |
|  | T20.03 | `T20.03-lenient-xy-line-json-pairs-brackets.puml` | JSON array of pairs: `[[1, 2], [3, 5]]` |
|  | T20.04 | `T20.04-lenient-xy-line-pairs-braces-quoted.puml` | Pairs between braces, quoted coordinates |
|  | T20.05 | `T20.05-lenient-xy-line-pairs-mixed-delimiters.puml` | Pairs written with `()`, `[]` and `{}` in one series |
|  | T20.06 | `T20.06-lenient-xy-line-missing-values-quoted.puml` | `""` and an empty value are missing values, with and without `connect` |
|  | T20.07 | `T20.07-lenient-xy-line-preprocessor-json.puml` | `h-axis $d.months` and `line $d.sales` from a JSON variable, quoted numbers |
|  | T20.08 | `T20.08-lenient-xy-line-preprocessor-json-pairs.puml` | Pairs from a JSON array variable, `interpolate` |
|  | T20.09 | `T20.09-lenient-xy-line-v2-interpolate-braces.puml` | Braces with `v2` and `interpolate`, next to a bar |
|  | T20.10 | `T20.10-lenient-xy-line-decimals-negative.puml` | Negative, decimal and exponent values, quoted or not |
|  | T20.11 | `T20.11-lenient-xy-bar-braces-quoted.puml` | Bar values between braces, quoted, color and labels |
|  | T20.12 | `T20.12-lenient-xy-bar-parentheses-stacked.puml` | Stacked bars between parentheses and braces |
|  | T20.13 | `T20.13-lenient-xy-bar-horizontal-single-quotes.puml` | Horizontal bar, values between single quotes |
|  | T20.14 | `T20.14-lenient-xy-area-braces-quoted.puml` | Area values between braces, quoted |
|  | T20.15 | `T20.15-lenient-xy-area-parentheses-v2.puml` | Area between parentheses on the `v2-axis` |
|  | T20.16 | `T20.16-lenient-xy-scatter-json-pairs.puml` | Scatter pairs as JSON arrays and between braces |
|  | T20.17 | `T20.17-lenient-xy-scatter-parentheses-values.puml` | Scatter values between parentheses, quoted |
|  | T20.18 | `T20.18-lenient-xy-mixed-series-all-delimiters.puml` | Bar `[]`, line `()` and area `{}` in one chart |
|  | T20.19 | `T20.19-lenient-xy-error-mismatched-brackets.puml` | Status 400: `Mismatched '{' and ']' around data` |
|  | T20.20 | `T20.20-lenient-xy-error-pairs-in-bar.puml` | Status 400: coordinate pairs are not allowed in a bar |
|  | T20.21 | `T20.21-lenient-xy-error-pair-three-coordinates.puml` | Status 400: `Invalid coordinate pair "[1, 2, 3]"` |
|  | T20.22 | `T20.22-lenient-xy-error-mismatched-pair.puml` | Status 400: `Mismatched '(' and ']' around a coordinate pair` |
|  | T20.23 | `T20.23-lenient-xy-error-unclosed-quote.puml` | Status 400: unbalanced quotes |
|  | T20.24 | `T20.24-lenient-xy-error-quoted-non-number.puml` | Status 400: `Invalid number "ten"` |
| T21 — Keyed cartesian data | T21.01 | `T21.01-keyed-xy-bar-h-axis-order-missing.puml` | Keys in any order placed on the h-axis categories, a missing one leaves a gap |
|  | T21.02 | `T21.02-keyed-xy-line-categories-from-keys.puml` | No h-axis: the keys are the categories |
|  | T21.03 | `T21.03-keyed-xy-line-union-of-keys.puml` | No h-axis: the keys of the first series, then the new keys of the next ones |
|  | T21.04 | `T21.04-keyed-xy-line-preprocessor-json-object.puml` | A preprocessor JSON object: `line $data.adopted`, `title $data.title` |
|  | T21.05 | `T21.05-keyed-xy-bar-stacked-different-orders.puml` | Stacked bars whose keys are written in different orders |
|  | T21.06 | `T21.06-keyed-xy-area-missing-category.puml` | A category missing from an area breaks it, stacked on the other area |
|  | T21.07 | `T21.07-keyed-xy-scatter-keys.puml` | Scatter points placed by key |
|  | T21.08 | `T21.08-keyed-xy-bar-horizontal-v-axis.puml` | Horizontal chart: the keys are categories of the v-axis |
|  | T21.09 | `T21.09-keyed-xy-mixed-keyed-and-positional.puml` | A positional bar and a keyed line on the same h-axis |
|  | T21.10 | `T21.10-keyed-xy-quoted-special-keys.puml` | Keys with `,`, `:`, `#` and an unquoted apostrophe |
|  | T21.11 | `T21.11-keyed-xy-line-connect-interpolate.puml` | Missing keys with and without `interpolate connect` |
|  | T21.12 | `T21.12-keyed-xy-line-v2.puml` | Keyed line on the `v2-axis` |
|  | T21.13 | `T21.13-keyed-xy-brackets-and-parentheses.puml` | Unquoted keys between brackets and parentheses |
|  | T21.14 | `T21.14-keyed-xy-h-axis-after-series.puml` | `h-axis` written after the keyed series, with a category without value |
|  | T21.15 | `T21.15-keyed-xy-preprocessor-json-series.puml` | Two bars from the members of a preprocessor JSON object |
|  | T21.16 | `T21.16-keyed-xy-error-key-not-in-h-axis.puml` | Status 400: `"Mar" is not in h-axis` |
|  | T21.17 | `T21.17-keyed-xy-error-key-not-in-h-axis-after.puml` | Status 400: same, the h-axis being written after the series |
|  | T21.18 | `T21.18-keyed-xy-error-keys-with-h-axis-range.puml` | Status 400: keys need h-axis categories, not a range |
|  | T21.19 | `T21.19-keyed-xy-error-h-axis-range-after-keys.puml` | Status 400: same, the range being written after the series |
|  | T21.20 | `T21.20-keyed-xy-error-mixed-keyed-values.puml` | Status 400: keyed and positional values mixed in a series |
|  | T21.21 | `T21.21-keyed-xy-error-keyed-pair.puml` | Status 400: a coordinate pair cannot have a key |
|  | T21.22 | `T21.22-keyed-xy-error-key-not-in-v-axis.puml` | Status 400: `"C" is not in v-axis` (horizontal chart) |
|  | T21.23 | `T21.23-keyed-xy-error-empty-key.puml` | Status 400: `Empty key before the value 1` |
|  | T21.24 | `T21.24-keyed-xy-area-positional-missing-value.puml` | An empty value in an area (`[2, , 3, 4, ]`) breaks it |
| T22 — Data as a list | T22.01 | `T22.01-list-pie-star-items.puml` | `pie` alone, then `* key : value` items |
|  | T22.02 | `T22.02-list-pie-dash-items.puml` | `- key : value` items |
|  | T22.03 | `T22.03-list-pie-mermaid-quoted-keys.puml` | Mermaid items: `"Nitrogen": 78` |
|  | T22.04 | `T22.04-list-pie-name-options.puml` | Name and options on the `pie` line: `labels percent donut 40%` |
|  | T22.05 | `T22.05-list-pie-item-colors.puml` | A color after each value |
|  | T22.06 | `T22.06-list-pie-special-keys.puml` | Unquoted comma and apostrophe in keys, quoted `#` and `:` |
|  | T22.07 | `T22.07-list-pie-values-only.puml` | Values without keys: `* 50` |
|  | T22.08 | `T22.08-list-pie-missing-and-zero.puml` | An empty and a zero value give no slice, a quoted value |
|  | T22.09 | `T22.09-list-pie-title-colon-legend.puml` | `title Air: composition` stays a title; `legend` after the items |
|  | T22.10 | `T22.10-list-pie-stereotype-style.puml` | Stereotype style on a pie written as a list |
|  | T22.11 | `T22.11-list-pie-mixed-bullets.puml` | `*`, `-` and bare items mixed, any indentation, a tab |
|  | T22.12 | `T22.12-list-pie-preprocessor-foreach-keys.puml` | Items generated by `!foreach` over the keys of a JSON object |
|  | T22.13 | `T22.13-list-pie-preprocessor-foreach-array.puml` | Items generated by `!foreach` over a JSON array of objects |
|  | T22.14 | `T22.14-list-radar-a-axis.puml` | Two radars written as lists against the `a-axis`, color and labels |
|  | T22.15 | `T22.15-list-radar-categories-from-keys.puml` | No a-axis: the categories are the keys of the items |
|  | T22.16 | `T22.16-list-radar-values-only.puml` | Values without keys, matched with the a-axis by position |
|  | T22.17 | `T22.17-list-radar-inline-then-items.puml` | A radar with inline data, then a radar written as a list |
|  | T22.18 | `T22.18-list-radar-a-axis-after-items.puml` | `a-axis` written after the items |
|  | T22.19 | `T22.19-list-error-item-without-series.puml` | Status 400: an item needs a series written without data before it |
|  | T22.20 | `T22.20-list-error-bare-key-without-series.puml` | Status 400: same for a bare `Nitrogen : 78` line |
|  | T22.21 | `T22.21-list-error-mixed-keyed-items.puml` | Status 400: keyed and positional items mixed |
|  | T22.22 | `T22.22-list-error-pie-negative-item.puml` | Status 400: negative value in a pie |
|  | T22.23 | `T22.23-list-error-pie-all-zero.puml` | Status 400: a pie needs a value greater than 0 (checked once every line is read) |
|  | T22.24 | `T22.24-list-error-empty-pie.puml` | Status 400: same, for a pie without items |
|  | T22.25 | `T22.25-list-error-radar-key-not-in-a-axis.puml` | Status 400: `"QA" is not in a-axis` |
|  | T22.26 | `T22.26-list-error-a-axis-after-unknown-key.puml` | Status 400: same, the a-axis being written after the items |
|  | T22.27 | `T22.27-list-error-item-after-inline-pie.puml` | Status 400: a pie with inline data takes no items |
|  | T22.28 | `T22.28-list-error-item-after-inline-bar.puml` | Status 400: a bar with inline data takes no items |
|  | T22.29 | `T22.29-list-error-unclosed-quote-item.puml` | Status 400: unbalanced quotes in an item |
| T23 — Cartesian data as a list | T23.01 | `T23.01-xy-list-bar-keys-h-axis.puml` | Keyed items in any order placed on the h-axis, a missing one leaves a gap |
|  | T23.02 | `T23.02-xy-list-bar-categories-from-keys.puml` | No h-axis: the keys of the items are the categories |
|  | T23.03 | `T23.03-xy-list-line-mermaid-keys.puml` | Mermaid items: `"Jan": 38` |
|  | T23.04 | `T23.04-xy-list-line-values-only.puml` | Values without keys, `interpolate` |
|  | T23.05 | `T23.05-xy-list-line-missing-connect.puml` | Missing keys with and without `interpolate connect` |
|  | T23.06 | `T23.06-xy-list-area-stacked-lists.puml` | Two areas written as lists, a missing key breaks the second one |
|  | T23.07 | `T23.07-xy-list-bar-stacked-lists.puml` | Stacked bars written as lists, keys in different orders |
|  | T23.08 | `T23.08-xy-list-bar-horizontal.puml` | Horizontal chart: the keys are categories of the v-axis |
|  | T23.09 | `T23.09-xy-list-scatter-keys.puml` | Scatter points written as keyed items |
|  | T23.10 | `T23.10-xy-list-line-v2-with-inline-bar.puml` | A list on the `v2-axis` next to a bar with inline data |
|  | T23.11 | `T23.11-xy-list-mixed-series-lists.puml` | Bar, line and area lists: the categories are the union of their keys |
|  | T23.12 | `T23.12-xy-list-special-keys.puml` | Unquoted comma and apostrophe, quoted `#` and `:` |
|  | T23.13 | `T23.13-xy-list-h-axis-after-items.puml` | `h-axis` written after the items, with a category without value |
|  | T23.14 | `T23.14-xy-list-preprocessor-foreach.puml` | Items generated by `!foreach` over the keys of a JSON object |
|  | T23.15 | `T23.15-xy-list-title-legend-around-items.puml` | `title Sales: 2024` stays a title; an item after `legend` still goes to the bar |
|  | T23.16 | `T23.16-xy-list-error-item-color.puml` | Status 400: `A value of a bar cannot have a color of its own` |
|  | T23.17 | `T23.17-xy-list-error-key-not-in-h-axis.puml` | Status 400: `"Mar" is not in h-axis` |
|  | T23.18 | `T23.18-xy-list-error-key-not-in-h-axis-after.puml` | Status 400: same, the h-axis being written after the items |
|  | T23.19 | `T23.19-xy-list-error-keys-with-h-axis-range.puml` | Status 400: keys need h-axis categories, not a range |
|  | T23.20 | `T23.20-xy-list-error-coordinate-pair-item.puml` | Status 400: a coordinate pair cannot be written as a list item |
|  | T23.21 | `T23.21-xy-list-error-list-after-pairs.puml` | Status 400: a list cannot follow coordinate pairs |
|  | T23.22 | `T23.22-xy-list-error-mixed-keyed-items.puml` | Status 400: keyed and positional items mixed |
|  | T23.23 | `T23.23-xy-list-error-key-not-in-v-axis.puml` | Status 400: `"C" is not in v-axis` (horizontal chart) |
| T26 — ISO date-time as input | T26.01 | `T26.01-datetime-axis-scatter.puml` | The date-times of a scatter are placed by elapsed time, the ticks labeled as times |
|  | T26.02 | `T26.02-datetime-axis-line.puml` | A line whose keys are date-times, written without the seconds |
|  | T26.03 | `T26.03-datetime-axis-two-series.puml` | Two series on the same date-time axis, the keys of the second one quoted |
|  | T26.04 | `T26.04-datetime-keys-keep-category-axis.puml` | A key that is not a date-time keeps the category axis, as in T21 |
|  | T26.05 | `T26.05-datetime-axis-offsets.puml` | Date-times with a `Z` or `±HH:mm` offset, placed by their instant |

> [!NOTE]
> - T07.01 to T07.04 declare `expected-status: 400`: the parser rejects the chart or the renderer reports an error, and the error image is the reference.
>  T07.02 and T07.03 report a chart-specific message (T07.03: `Either every item is a coordinate pair (x, y), or none is`).
>  For T07.01 and T07.04 the chart command regex does not match,
>  so the parser falls back to the default welcome image instead of a dedicated error message.
> - T07.05 intentionally has no `@endchart`: no diagram block is found, which the harness cannot render,
>  so the file uses `allow-failure: true` (reported as skipped) and has no reference `.svg`.

> [!WARNING]
> - T09: with no range, a value axis goes from 0 (or below, for negative values) to a round maximum,
>  split in five intervals of 1, 2, 3, 4, 5, 6 or 8 times a power of ten. Stacked bars and areas count by their sums,
>  interpolated lines by their curve, arrow annotations get room above their point.
> - T10: series are drawn in the order they are written. Bars (grouped or stacked) and areas (stacked) are each drawn
>  as one group, at the place of the first series of the group: in T10.04 the area `A2`, written after the bar, is still under it.
> - T03: a grid line is drawn at each tick of the axis it belongs to, and only there:
>  `h-axis ... grid` gives lines across the h-axis ticks, `v-axis ... grid` across the v-axis ticks, in both orientations.
> - T23: a bar, a line, an area or a scatter written without data takes its items in the same way. Their keys are
>  categories of the h-axis, as in T21; their values take no color, and coordinate pairs cannot be written as items.
> - T22: a pie or a radar written without data takes its values from the lines that follow it, one per line, as a
>  Markdown list item (`* key : value`, `- key : value`, `* value`) or as in Mermaid (`"key": value`). An item is read as an
>  item between brackets, except that a key may hold a comma without quotes. The items go to the last pie or radar written
>  without data, until another series is written. A bare line starting with `'` is a PlantUML comment: quote such a key
>  after a `*` or `-`. A pie written as a list is checked once every line is read.
> - T21: the values of a bar, a line, an area or a scatter may have keys, as for a radar: they are categories of the
>  h-axis (the v-axis of a horizontal chart), whatever their order. Without axis labels, the categories are the keys of the
>  first series, then the new keys of the next ones. A category without value in a series is a missing value, which also
>  breaks an area. Keys need categories: they cannot be used with an h-axis range.
> - T26: the keys of a line or a scatter may be [ISO] date-times, quoted or not (a date-time holds colons, so an unquoted
>  one is read as the key at the start of the item). When every series is a line or a scatter whose keys are all
>  date-times, and no h-axis labels or range are given, they are placed by elapsed time on a numeric h-axis spanning
>  them, and its ticks are labeled as date-times. A date-time without an offset counts as UTC, and so are the ticks.
>  Any other chart keeps its category axis: a key that is not a date-time, a bar or an area, h-axis labels or a range.
> - T20: the data of a bar, a line, an area or a scatter may be JSON-like in the same way, and a coordinate pair may be
>  written `(x, y)`, `[x, y]` or `{x, y}`, so that a JSON array of arrays can be used directly (`line $points`).
>  Every item is a pair, or none is; a bar and an area take no pairs.
> - T19: the data of a pie or a radar may be JSON-like: enclosed in `[]`, `{}` or `()`, with keys and values quoted with
>  `"` or `'`, so that a preprocessor JSON object can be used directly (`pie $data.pets`). A single quote only opens a
>  quoted text at the start of an item, so an apostrophe (`Driver's: 5`) needs no quoting.
> - T15/T16: a pie or a radar takes its data as values (`[78, 21, 1]`) or keyed values (`[Nitrogen: 78, ...]`),
>  each optionally followed by a color. The categories around the circle come from `a-axis`, else from the keys.
>  Slices and spokes go clockwise from 12 o'clock. A pie and a radar cannot be mixed with each other, nor with the
>  cartesian keywords (bar, line, area, scatter, h-axis, v-axis, orientation, stackMode, annotation): see T17.
> - T18: as text, bars and lines are drawn on axes with the ticks of the graphic rendering; every value axis tick
>  gets a dotted line. A pie, and a chart holding an area, a scatter, coordinate pairs or a `v2-axis` (or a line in a
>  horizontal chart), are written as tables of values. Annotations, value labels and colors are not shown.
> - T16: the rings of a radar are always drawn, at the ticks of `r-axis`; `grid polygon` (default) or `grid circle`
>  gives their shape. Without a style color, each series takes a default color, its inside translucent.
> - T12: a series name is quoted (and may hold spaces) or a single word of letters, digits, `_`, `.` and `-`,
>  separated from the keyword by a blank.
