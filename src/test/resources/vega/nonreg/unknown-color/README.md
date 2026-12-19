# Unknown colors — Vega test plan

See the [Vega README](../../README.md) for the test harness and execution notes.

An unknown color (`#nimportequoi`) in a command is reported as `No such color` on the line of the
command. Inside creole text, an unknown color is ignored and the default color is kept.

| Test | Expected Result |
|------|-----------------|
| `T65.01-single-line-class.puml` | `No such color` on the line of a class with an unknown background color |
| `T65.02-single-line-line-color.puml` | `No such color` for an unknown line color (`##nimportequoi`) |
| `T65.03-single-line-participant.puml` | `No such color` on a sequence participant |
| `T65.04-single-line-activate.puml` | `No such color` on `activate` |
| `T65.05-single-line-group.puml` | `No such color` on a sequence group |
| `T65.06-single-line-note.puml` | `No such color` on a single-line note |
| `T65.07-single-line-mindmap.puml` | `No such color` on a mindmap node |
| `T65.08-activity-arrow-color.puml` | `No such color` on an activity arrow (`-[#nimportequoi]->`) |
| `T65.09-activity-stereogroup.puml` | `No such color` on an activity stereogroup (`<<#nimportequoi>>`) |
| `T65.10-multiline-note.puml` | `No such color` on a multiline note |
| `T65.11-multiline-class.puml` | `No such color` on a multiline class |
| `T65.12-preprocessor-darken.puml` | `No such color` from the `%darken` builtin |
| `T65.13-creole-color.puml` | `<color:nimportequoi>` keeps the default text color |
| `T65.14-creole-emoji-color.puml` | An emoji with an unknown color keeps its own colors |
| `T65.15-stereotype-colors.puml` | Unknown colors in a stereotype skinparam and a stereotype circle are ignored |
| `T65.16-activity-repeat-while-stereogroup.puml` | `No such color` on `repeat while` with an unknown stereogroup color (it used to fail while drawing, with an empty image) |
| `T65.17-stereotype-circle-color.puml` | `No such color` for an unknown color in a stereotype circle (`<< (S,nimportequoi) >>`) |
| `T65.18-json-stereotype-circle-color.puml` | The same on a multiline JSON |
| `T65.19-multiline-object-color.puml` | `No such color` on a multiline object |
