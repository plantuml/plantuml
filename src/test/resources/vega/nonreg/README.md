# Non-regression cases — Vega test plan

## Objective

Provide requirement-based non-regression tests for the issue- and feature-focused regressions grouped in topic-specific subdirectories.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Activity | 1 |
| R02 | Activity Color Prefix | 10 |
| R03 | Activity Deprecated Color | 15 |
| R04 | Embedded SVG Size | 5 |
| R05 | Group1068 | 1 |
| R06 | Group1602 | 2 |
| R07 | Group2032 | 1 |
| R08 | Group20505 | 5 |
| R09 | Group20541 | 7 |
| R10 | Group20542 | 6 |
| R11 | Group2457 | 2 |
| R12 | Group2628 | 1 |
| R13 | Group2632 | 31 |
| R14 | Group2668 | 2 |
| R15 | Group2679 | 8 |
| R16 | Group2681 | 6 |
| R17 | Group2712 | 4 |
| R18 | Group2727 | 6 |
| R19 | Group2729 | 5 |
| R20 | Group2730 | 4 |
| R21 | Group2731 | 1 |
| R22 | Group2732 | 2 |
| R23 | Group2783 | 4 |
| R24 | Group2788 | 33 |
| R25 | Group2791 | 15 |
| R26 | Group2814 | 6 |
| R27 | Group2834 | 2 |
| R28 | Group2846 | 3 |
| R29 | Group2882 | 3 |
| R30 | Group2883 | 5 |
| R31 | Group2896 | 7 |
| R32 | Group2903 | 5 |
| R33 | Group2904 | 7 |
| R34 | Group2917 | 3 |
| R35 | Group2935 | 5 |
| R36 | Group2936 | 7 |
| R37 | Group2937 | 5 |
| R38 | Group2938 | 9 |
| R39 | Group2941 | 5 |
| R40 | Group2944 | 7 |
| R41 | Group2950 | 4 |
| R42 | Group2972 | 2 |
| R43 | Group2987 | 2 |
| R44 | Group2995 | 3 |
| R45 | Group2997 | 24 |
| R46 | Group3015 | 5 |
| R47 | Group3019 | 10 |
| R48 | Group3022 | 1 |
| R49 | Group3028 | 6 |
| R50 | Group3030 | 18 |
| R51 | Group3031 | 9 |
| R52 | Group712 | 2 |
| R53 | JSON | 1 |
| R54 | Mindmap | 4 |
| R55 | Note Across Group | 5 |
| R56 | Object Stereotype Style | 2 |
| R57 | Simple | 20 |
| R58 | Smetana Input Order | 4 |
| R59 | Stereogroup | 1 |
| R60 | Stereotype | 7 |
| R61 | SVG | 3 |
| R62 | Warnings | 14 |
| R63 | WBS | 5 |
| R64 | YAML | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Activity | `R01.01` | `activity/R01.01-style-block-unclosed-at-eof.puml` | Regression case for Style Block Unclosed At Eof. | SVG | — |
| R02 — Activity Color Prefix | `R02.01` | `activity-color-prefix/R02.01-color-before-fork.puml` | Regression case for Color Before Fork. | SVG | — |
|  | `R02.02` | `activity-color-prefix/R02.02-color-before-if.puml` | Regression case for Color Before If. | SVG | — |
|  | `R02.03` | `activity-color-prefix/R02.03-color-before-switch.puml` | Regression case for Color Before Switch. | SVG | — |
|  | `R02.04` | `activity-color-prefix/R02.04-color-before-switch-three-cases.puml` | Regression case for Color Before Switch Three Cases. | SVG | — |
|  | `R02.05` | `activity-color-prefix/R02.05-color-before-while.puml` | Regression case for Color Before While. | SVG | — |
|  | `R02.06` | `activity-color-prefix/R02.06-color-inside-case.puml` | Regression case for Color Inside Case. | SVG | — |
|  | `R02.07` | `activity-color-prefix/R02.07-color-multiline-activity.puml` | Regression case for Color Multiline Activity. | SVG | — |
|  | `R02.08` | `activity-color-prefix/R02.08-color-then-action.puml` | Regression case for Color Then Action. | SVG | — |
|  | `R02.09` | `activity-color-prefix/R02.09-deprecated-color-ignored.puml` | Regression case for Deprecated Color Ignored. | SVG | — |
|  | `R02.10` | `activity-color-prefix/R02.10-stereotype-color-before-switch.puml` | Regression case for Stereotype Color Before Switch. | SVG | — |
| R03 — Activity Deprecated Color | `R03.01` | `activity-deprecated-color/R03.01-elseif-color.puml` | Regression case for Elseif Color. | SVG | — |
|  | `R03.02` | `activity-deprecated-color/R03.02-elseif-is-color.puml` | Regression case for Elseif Is Color. | SVG | — |
|  | `R03.03` | `activity-deprecated-color/R03.03-elseif-is-stereo.puml` | Regression case for Elseif Is Stereo. | SVG | — |
|  | `R03.04` | `activity-deprecated-color/R03.04-elseif-stereo.puml` | Regression case for Elseif Stereo. | SVG | — |
|  | `R03.05` | `activity-deprecated-color/R03.05-if-color.puml` | Regression case for If Color. | SVG | — |
|  | `R03.06` | `activity-deprecated-color/R03.06-if-is-color.puml` | Regression case for If Is Color. | SVG | — |
|  | `R03.07` | `activity-deprecated-color/R03.07-if-is-stereo.puml` | Regression case for If Is Stereo. | SVG | — |
|  | `R03.08` | `activity-deprecated-color/R03.08-if-stereo.puml` | Regression case for If Stereo. | SVG | — |
|  | `R03.09` | `activity-deprecated-color/R03.09-repeat-color.puml` | Regression case for Repeat Color. | SVG | — |
|  | `R03.10` | `activity-deprecated-color/R03.10-repeat-label-color.puml` | Regression case for Repeat Label Color. | SVG | — |
|  | `R03.11` | `activity-deprecated-color/R03.11-repeat-stereo.puml` | Regression case for Repeat Stereo. | SVG | — |
|  | `R03.12` | `activity-deprecated-color/R03.12-switch-color.puml` | Regression case for Switch Color. | SVG | — |
|  | `R03.13` | `activity-deprecated-color/R03.13-switch-stereo.puml` | Regression case for Switch Stereo. | SVG | — |
|  | `R03.14` | `activity-deprecated-color/R03.14-while-color.puml` | Regression case for While Color. | SVG | — |
|  | `R03.15` | `activity-deprecated-color/R03.15-while-stereo.puml` | Regression case for While Stereo. | SVG | — |
| R04 — Embedded SVG Size | `R04.01` | `embedded-svg-size/R04.01-activity-box.puml` | Regression case for Activity Box. | SVG | — |
|  | `R04.02` | `embedded-svg-size/R04.02-arrow-label.puml` | Regression case for Arrow Label. | SVG | — |
|  | `R04.03` | `embedded-svg-size/R04.03-note-class.puml` | Regression case for Note Class. | SVG | — |
|  | `R04.04` | `embedded-svg-size/R04.04-note-sequence.puml` | Regression case for Note Sequence. | SVG | — |
|  | `R04.05` | `embedded-svg-size/R04.05-note-smetana-theme.puml` | Regression case for Note Smetana Theme. | SVG | — |
| R05 — Group1068 | `R05.01` | `group1068/R05.01-port-labels-do-not-overlap.puml` | Regression case for Port Labels Do Not Overlap. | SVG | — |
| R06 — Group1602 | `R06.01` | `group1602/R06.01-portout-to-nested-portin.puml` | Regression case for Portout To Nested Portin. | SVG | — |
|  | `R06.02` | `group1602/R06.02-portouts-below-port-only-children.puml` | Regression case for Portouts Below Port Only Children. | SVG | — |
| R07 — Group2032 | `R07.01` | `group2032/R07.01-left-to-right-portouts.puml` | Regression case for Left To Right Portouts. | SVG | — |
| R08 — Group20505 | `R08.01` | `group20505/R08.01-min-width-center.puml` | Regression case for Min Width Center. | SVG | — |
|  | `R08.02` | `group20505/R08.02-min-width-default.puml` | Regression case for Min Width Default. | SVG | — |
|  | `R08.03` | `group20505/R08.03-min-width-left.puml` | Regression case for Min Width Left. | SVG | — |
|  | `R08.04` | `group20505/R08.04-min-width-right.puml` | Regression case for Min Width Right. | SVG | — |
|  | `R08.05` | `group20505/R08.05-min-width-skinparam.puml` | Regression case for Min Width Skinparam. | SVG | — |
| R09 — Group20541 | `R09.01` | `group20541/R09.01-happens-at-date-unchanged-table.puml` | Regression case for Happens At Date Unchanged Table. | Unicode text | — |
|  | `R09.02` | `group20541/R09.02-happens-at-end-unchanged-table.puml` | Regression case for Happens At End Unchanged Table. | Unicode text | — |
|  | `R09.03` | `group20541/R09.03-milestone-alone-error.puml` | (Error) (expected status 400) | — | — |
|  | `R09.04` | `group20541/R09.04-then-milestone.puml` | Regression case for Then Milestone. | SVG | — |
|  | `R09.05` | `group20541/R09.05-then-milestone-table.puml` | Regression case for Then Milestone Table. | Unicode text | — |
|  | `R09.06` | `group20541/R09.06-then-milestone-then-task.puml` | Regression case for Then Milestone Then Task. | SVG | — |
|  | `R09.07` | `group20541/R09.07-then-milestone-then-task-table.puml` | Regression case for Then Milestone Then Task Table. | Unicode text | — |
| R10 — Group20542 | `R10.01` | `group20542/R10.01-daily-month-footer.puml` | Regression case for Daily Month Footer. | SVG | — |
|  | `R10.02` | `group20542/R10.02-daily-no-footbox.puml` | Regression case for Daily No Footbox. | SVG | — |
|  | `R10.03` | `group20542/R10.03-monthly-footer.puml` | Regression case for Monthly Footer. | SVG | — |
|  | `R10.04` | `group20542/R10.04-quarterly-footer.puml` | Regression case for Quarterly Footer. | SVG | — |
|  | `R10.05` | `group20542/R10.05-weekly-footer.puml` | Regression case for Weekly Footer. | SVG | — |
|  | `R10.06` | `group20542/R10.06-yearly-footer.puml` | Regression case for Yearly Footer. | SVG | — |
| R11 — Group2457 | `R11.01` | `group2457/R11.01-mixing-portin-portout.puml` | Regression case for Mixing Portin Portout. | SVG | — |
|  | `R11.02` | `group2457/R11.02-nested-portout.puml` | Regression case for Nested Portout. | SVG | — |
| R12 — Group2628 | `R12.01` | `group2628/R12.01-note-under-folder.puml` | Regression case for Note Under Folder. | Unicode text | — |
| R13 — Group2632 | `R13.01` | `group2632/R13.01-connect-and-gap-side-by-side.puml` | Chart Diagram | SVG | — |
|  | `R13.02` | `group2632/R13.02-connect-issue-example.puml` | Chart Diagram | SVG | — |
|  | `R13.03` | `group2632/R13.03-connect-missing-at-both-ends.puml` | Chart Diagram | SVG | — |
|  | `R13.04` | `group2632/R13.04-connect-two-missing-values.puml` | Chart Diagram | SVG | — |
|  | `R13.05` | `group2632/R13.05-connect-with-color-and-labels.puml` | Chart Diagram | SVG | — |
|  | `R13.06` | `group2632/R13.06-grouped-bars.puml` | Chart Diagram | SVG | — |
|  | `R13.07` | `group2632/R13.07-horizontal-bars-with-labels.puml` | Chart Diagram | SVG | — |
|  | `R13.08` | `group2632/R13.08-issue-example.puml` | Chart Diagram | SVG | — |
|  | `R13.09` | `group2632/R13.09-line-gap.puml` | Chart Diagram | SVG | — |
|  | `R13.10` | `group2632/R13.10-minimal-bar.puml` | Chart Diagram | SVG | — |
|  | `R13.11` | `group2632/R13.11-minimal-bar-and-line.puml` | Chart Diagram | SVG | — |
|  | `R13.12` | `group2632/R13.12-minimal-horizontal-bar.puml` | Chart Diagram | SVG | — |
|  | `R13.13` | `group2632/R13.13-minimal-line-h-axis-range.puml` | Chart Diagram | SVG | — |
|  | `R13.14` | `group2632/R13.14-minimal-line-pairs-negative-x.puml` | Chart Diagram | SVG | — |
|  | `R13.15` | `group2632/R13.15-minimal-line-range.puml` | Chart Diagram | SVG | — |
|  | `R13.16` | `group2632/R13.16-minimal-line-range-0-1.puml` | Chart Diagram | SVG | — |
|  | `R13.17` | `group2632/R13.17-minimal-pairs-then-h-axis-labels.puml` | (Error) (expected status 400) | — | — |
|  | `R13.18` | `group2632/R13.18-minimal-pairs-then-h-axis-range.puml` | (Error) (expected status 400) | — | — |
|  | `R13.19` | `group2632/R13.19-minimal-pairs-then-list.puml` | (Error) (expected status 400) | — | — |
|  | `R13.20` | `group2632/R13.20-minimal-range-after-data.puml` | Chart Diagram | SVG | — |
|  | `R13.21` | `group2632/R13.21-minimal-range-and-h-axis-labels.puml` | Chart Diagram | SVG | — |
|  | `R13.22` | `group2632/R13.22-minimal-range-different-lengths.puml` | Chart Diagram | SVG | — |
|  | `R13.23` | `group2632/R13.23-minimal-range-missing-values.puml` | Chart Diagram | SVG | — |
|  | `R13.24` | `group2632/R13.24-minimal-range-single-value.puml` | Chart Diagram | SVG | — |
|  | `R13.25` | `group2632/R13.25-minimal-scatter.puml` | Chart Diagram | SVG | — |
|  | `R13.26` | `group2632/R13.26-minimal-scatter-and-line-pairs.puml` | Chart Diagram | SVG | — |
|  | `R13.27` | `group2632/R13.27-minimal-scatter-explicit-range.puml` | Chart Diagram | SVG | — |
|  | `R13.28` | `group2632/R13.28-minimal-scatter-range.puml` | Chart Diagram | SVG | — |
|  | `R13.29` | `group2632/R13.29-minimal-scatter-same-negative-x.puml` | Chart Diagram | SVG | — |
|  | `R13.30` | `group2632/R13.30-minimal-scatter-single-point.puml` | Chart Diagram | SVG | — |
|  | `R13.31` | `group2632/R13.31-stacked-bars.puml` | Chart Diagram | SVG | — |
| R14 — Group2668 | `R14.01` | `group2668/R14.01-other-class-like-types.puml` | Regression case for Other Class Like Types. | SVG | — |
|  | `R14.02` | `group2668/R14.02-reported-case.puml` | Regression case for Reported Case. | SVG | — |
| R15 — Group2679 | `R15.01` | `group2679/R15.01-border-thickness-style.puml` | Regression case for Border Thickness Style. | SVG | — |
|  | `R15.02` | `group2679/R15.02-group-header-legacy-flat.puml` | Regression case for Group Header Legacy Flat. | SVG | — |
|  | `R15.03` | `group2679/R15.03-group-header-nested.puml` | Regression case for Group Header Nested. | SVG | — |
|  | `R15.04` | `group2679/R15.04-group-header-nested-overrides-flat.puml` | Regression case for Group Header Nested Overrides Flat. | SVG | — |
|  | `R15.05` | `group2679/R15.05-long-title.puml` | Regression case for Long Title. | SVG | — |
|  | `R15.06` | `group2679/R15.06-reference-header-nested.puml` | Regression case for Reference Header Nested. | SVG | — |
|  | `R15.07` | `group2679/R15.07-round-corner.puml` | Regression case for Round Corner. | SVG | — |
|  | `R15.08` | `group2679/R15.08-title-padding.puml` | Regression case for Title Padding. | SVG | — |
| R16 — Group2681 | `R16.01` | `group2681/R16.01-history-deep-class.puml` | Regression case for History Deep Class. | SVG | — |
|  | `R16.02` | `group2681/R16.02-history-in-composite.puml` | Regression case for History In Composite. | SVG | — |
|  | `R16.03` | `group2681/R16.03-history-inline-color.puml` | Regression case for History Inline Color. | SVG | — |
|  | `R16.04` | `group2681/R16.04-history-style-all-forms.puml` | Regression case for History Style All Forms. | SVG | — |
|  | `R16.05` | `group2681/R16.05-inline-stereotype-style.puml` | Regression case for Inline Stereotype Style. | SVG | — |
|  | `R16.06` | `group2681/R16.06-name-description-body.puml` | Regression case for Name Description Body. | SVG | — |
| R17 — Group2712 | `R17.01` | `group2712/R17.01-down-direction.puml` | Regression case for Down Direction. | SVG | — |
|  | `R17.02` | `group2712/R17.02-left-direction.puml` | Regression case for Left Direction. | SVG | — |
|  | `R17.03` | `group2712/R17.03-reported-case.puml` | Regression case for Reported Case. | SVG | — |
|  | `R17.04` | `group2712/R17.04-right-direction.puml` | Regression case for Right Direction. | SVG | — |
| R18 — Group2727 | `R18.01` | `group2727/R18.01-dump-memory-shown-with-verbose.puml` | (2 entities) | SVG | — |
|  | `R18.02` | `group2727/R18.02-dump-memory-silent-by-default.puml` | (2 entities) | SVG | — |
|  | `R18.03` | `group2727/R18.03-log-basic.puml` | (2 entities) | SVG | — |
|  | `R18.04` | `group2727/R18.04-log-multiple-calls-sequence-diagram.puml` | (2 participants) | SVG | — |
|  | `R18.05` | `group2727/R18.05-log-still-clean-with-verbose.puml` | (2 entities) | SVG | — |
|  | `R18.06` | `group2727/R18.06-log-with-variable.puml` | (2 entities) | SVG | — |
| R19 — Group2729 | `R19.01` | `group2729/R19.01-bare-activate-after-divider.puml` | (2 participants) | SVG | — |
|  | `R19.02` | `group2729/R19.02-bare-activate-before-any-message.puml` | (2 participants) | SVG | — |
|  | `R19.03` | `group2729/R19.03-bare-activate-two-participants-after-divider.puml` | (3 participants) | SVG | — |
|  | `R19.04` | `group2729/R19.04-destroy-after-divider.puml` | (2 participants) | SVG | — |
|  | `R19.05` | `group2729/R19.05-message-before-activate-after-divider.puml` | (2 participants) | SVG | — |
| R20 — Group2730 | `R20.01` | `group2730/R20.01-table-baseline.puml` | (Salt) | SVG | — |
|  | `R20.02` | `group2730/R20.02-tree-table-multiline.puml` | (Salt) | SVG | — |
|  | `R20.03` | `group2730/R20.03-tree-table-toplevel.puml` | (Salt) | SVG | — |
|  | `R20.04` | `group2730/R20.04-tree-table-wrapped.puml` | (Salt) | SVG | — |
| R21 — Group2731 | `R21.01` | `group2731/R21.01-pipe-escape.puml` | (Salt) | SVG | — |
| R22 — Group2732 | `R22.01` | `group2732/R22.01-brace-escape.puml` | (Salt) | SVG | — |
|  | `R22.02` | `group2732/R22.02-plain-text-braces.puml` | (Salt) | SVG | — |
| R23 — Group2783 | `R23.01` | `group2783/R23.01-composite-with-usymbol-unaffected.puml` | Regression case for Composite With Usymbol Unaffected. | SVG | — |
|  | `R23.02` | `group2783/R23.02-hide-stereotype.puml` | Regression case for Hide Stereotype. | SVG | — |
|  | `R23.03` | `group2783/R23.03-nested-styled-composite.puml` | Regression case for Nested Styled Composite. | SVG | — |
|  | `R23.04` | `group2783/R23.04-reported-case.puml` | Regression case for Reported Case. | SVG | — |
| R24 — Group2788 | `R24.01` | `group2788/R24.01-activation.puml` | (5 participants) | SVG | — |
|  | `R24.02` | `group2788/R24.02-alt-else.puml` | (5 participants) | SVG | — |
|  | `R24.03` | `group2788/R24.03-cedeti-10-bufu072.puml` | (2 participants) | SVG | — |
|  | `R24.04` | `group2788/R24.04-create.puml` | (5 participants) | SVG | — |
|  | `R24.05` | `group2788/R24.05-delay.puml` | (5 participants) | SVG | — |
|  | `R24.06` | `group2788/R24.06-divider.puml` | (5 participants) | SVG | — |
|  | `R24.07` | `group2788/R24.07-exo-message.puml` | (5 participants) | SVG | — |
|  | `R24.08` | `group2788/R24.08-explicit-participants.puml` | (4 participants) | SVG | — |
|  | `R24.09` | `group2788/R24.09-forum7710-amp-group.puml` | (3 participants) | SVG | — |
|  | `R24.10` | `group2788/R24.10-forum7710-delay.puml` | (3 participants) | SVG | — |
|  | `R24.11` | `group2788/R24.11-forum7710-notes-arrows.puml` | (3 participants) | SVG | — |
|  | `R24.12` | `group2788/R24.12-forum7710-rightmost.puml` | (5 participants) | SVG | — |
|  | `R24.13` | `group2788/R24.13-group-at-end.puml` | (3 participants) | SVG | — |
|  | `R24.14` | `group2788/R24.14-issue-ok.puml` | (5 participants) | SVG | — |
|  | `R24.15` | `group2788/R24.15-lirasa-26-tazo607.puml` | (4 participants) | SVG | — |
|  | `R24.16` | `group2788/R24.16-long-title.puml` | (4 participants) | SVG | — |
|  | `R24.17` | `group2788/R24.17-loop-long-label.puml` | (3 participants) | SVG | — |
|  | `R24.18` | `group2788/R24.18-nested-group.puml` | (5 participants) | SVG | — |
|  | `R24.19` | `group2788/R24.19-nested-twice.puml` | (5 participants) | SVG | — |
|  | `R24.20` | `group2788/R24.20-note-left-leftmost.puml` | (2 participants) | SVG | — |
|  | `R24.21` | `group2788/R24.21-note-over.puml` | (5 participants) | SVG | — |
|  | `R24.22` | `group2788/R24.22-note-over-several.puml` | (5 participants) | SVG | — |
|  | `R24.23` | `group2788/R24.23-note-right.puml` | (5 participants) | SVG | — |
|  | `R24.24` | `group2788/R24.24-par-amp.puml` | (4 participants) | SVG | — |
|  | `R24.25` | `group2788/R24.25-ref-over.puml` | (5 participants) | SVG | — |
|  | `R24.26` | `group2788/R24.26-right-margin-matches-left-both-self.puml` | (4 participants) | SVG | — |
|  | `R24.27` | `group2788/R24.27-right-margin-matches-left-mixed-self.puml` | (5 participants) | SVG | — |
|  | `R24.28` | `group2788/R24.28-self-message.puml` | (5 participants) | SVG | — |
|  | `R24.29` | `group2788/R24.29-self-note-right.puml` | (5 participants) | SVG | — |
|  | `R24.30` | `group2788/R24.30-x-outside-explicit-participant.puml` | (5 participants) | SVG | — |
|  | `R24.31` | `group2788/R24.31-x-outside-nested-group.puml` | (5 participants) | SVG | — |
|  | `R24.32` | `group2788/R24.32-x-outside-note-left.puml` | (5 participants) | SVG | — |
|  | `R24.33` | `group2788/R24.33-x-outside-reverse-self.puml` | (5 participants) | SVG | — |
| R25 — Group2791 | `R25.01` | `group2791/R25.01-box-between-external-participants.puml` | (3 participants) | SVG | — |
|  | `R25.02` | `group2791/R25.02-box-forward-self-message-clears-next-participant.puml` | (2 participants) | SVG | — |
|  | `R25.03` | `group2791/R25.03-box-reverse-self-message-clears-previous-participant.puml` | (2 participants) | SVG | — |
|  | `R25.04` | `group2791/R25.04-hnote-left-on-self-message.puml` | (1 participants) | SVG | — |
|  | `R25.05` | `group2791/R25.05-nested-boxes-self-messages.puml` | (2 participants) | SVG | — |
|  | `R25.06` | `group2791/R25.06-note-left-on-self-message.puml` | (1 participants) | SVG | — |
|  | `R25.07` | `group2791/R25.07-note-left-on-self-message-clears-previous-participant.puml` | (2 participants) | SVG | — |
|  | `R25.08` | `group2791/R25.08-note-on-self-message-inside-group-at-box-edge.puml` | (1 participants) | SVG | — |
|  | `R25.09` | `group2791/R25.09-note-over-solo-box-participant.puml` | (1 participants) | SVG | — |
|  | `R25.10` | `group2791/R25.10-note-right-on-self-message.puml` | (1 participants) | SVG | — |
|  | `R25.11` | `group2791/R25.11-self-message-leftmost-of-multi.puml` | (2 participants) | SVG | — |
|  | `R25.12` | `group2791/R25.12-self-message-leftmost-participant.puml` | (2 participants) | SVG | — |
|  | `R25.13` | `group2791/R25.13-self-message-reverse-only.puml` | (1 participants) | SVG | — |
|  | `R25.14` | `group2791/R25.14-self-message-solo.puml` | (1 participants) | SVG | — |
|  | `R25.15` | `group2791/R25.15-standalone-note-left-of-box-participant.puml` | (1 participants) | SVG | — |
| R26 — Group2814 | `R26.01` | `group2814/R26.01-class-level-note-unaffected.puml` | Regression case for Class Level Note Unaffected. | SVG | — |
|  | `R26.02` | `group2814/R26.02-field-and-method-note.puml` | Regression case for Field And Method Note. | SVG | — |
|  | `R26.03` | `group2814/R26.03-reported-case.puml` | Regression case for Reported Case. | SVG | — |
|  | `R26.04` | `group2814/R26.04-reversed-order.puml` | Regression case for Reversed Order. | SVG | — |
|  | `R26.05` | `group2814/R26.05-stereotype-colors.puml` | Regression case for Stereotype Colors. | SVG | — |
|  | `R26.06` | `group2814/R26.06-three-members.puml` | Regression case for Three Members. | SVG | — |
| R27 — Group2834 | `R27.01` | `group2834/R27.01-nested-groups-and-notes.puml` | Regression case for Nested Groups And Notes. | SVG | — |
|  | `R27.02` | `group2834/R27.02-reported-case.puml` | Regression case for Reported Case. | SVG | — |
| R28 — Group2846 | `R28.01` | `group2846/R28.01-bug.puml` | Regression case for Bug. | SVG | — |
|  | `R28.02` | `group2846/R28.02-correct-code.puml` | Regression case for Correct Code. | SVG | — |
|  | `R28.03` | `group2846/R28.03-dollar-sign-code.puml` | (2 entities) | SVG | — |
| R29 — Group2882 | `R29.01` | `group2882/R29.01-open-droplist-overlaps-following-row.puml` | (Salt) | SVG | — |
|  | `R29.02` | `group2882/R29.02-open-droplist-wide-item.puml` | (Salt) | SVG | — |
|  | `R29.03` | `group2882/R29.03-reported-example.puml` | (Salt) | SVG | — |
| R30 — Group2883 | `R30.01` | `group2883/R30.01-left-right-over-parallel.puml` | (2 participants) | SVG | — |
|  | `R30.02` | `group2883/R30.02-message-and-parallel-notes.puml` | (4 participants) | SVG | — |
|  | `R30.03` | `group2883/R30.03-mixed-same-and-different-participant-parallel-notes.puml` | (3 participants) | SVG | — |
|  | `R30.04` | `group2883/R30.04-reported-example.puml` | (4 participants) | SVG | — |
|  | `R30.05` | `group2883/R30.05-same-participant-parallel-notes-stack.puml` | (2 participants) | SVG | — |
| R31 — Group2896 | `R31.01` | `group2896/R31.01-import-zip-include.puml` | (2 participants) | SVG | — |
|  | `R31.02` | `group2896/R31.02-include-before-import.puml` | Regression case for Include Before Import. (expected status 400) | — | — |
|  | `R31.03` | `group2896/R31.03-included-file-has-startuml.puml` | (2 participants) | SVG | — |
|  | `R31.04` | `group2896/R31.04-includesub-from-zip.puml` | (2 participants) | SVG | — |
|  | `R31.05` | `group2896/R31.05-missing-entry.puml` | Regression case for Missing Entry. (expected status 400) | — | — |
|  | `R31.06` | `group2896/R31.06-nested-relative-include.puml` | (4 participants) | SVG | — |
|  | `R31.07` | `group2896/R31.07-root-relative-from-nested.puml` | (2 participants) | SVG | — |
| R32 — Group2903 | `R32.01` | `group2903/R32.01-left-to-right.puml` | Regression case for Left To Right. | SVG | — |
|  | `R32.02` | `group2903/R32.02-nodesep-ranksep.puml` | Regression case for Nodesep Ranksep. | SVG | — |
|  | `R32.03` | `group2903/R32.03-reported-case.puml` | Regression case for Reported Case. | SVG | — |
|  | `R32.04` | `group2903/R32.04-two-association-classes.puml` | Regression case for Two Association Classes. | SVG | — |
|  | `R32.05` | `group2903/R32.05-without-association-class.puml` | Regression case for Without Association Class. | SVG | — |
| R33 — Group2904 | `R33.01` | `group2904/R33.01-all-visibilities.puml` | Regression case for All Visibilities. | SVG | — |
|  | `R33.02` | `group2904/R33.02-diamond-at-tail.puml` | Regression case for Diamond At Tail. | SVG | — |
|  | `R33.03` | `group2904/R33.03-icon-size-zero.puml` | Regression case for Icon Size Zero. | SVG | — |
|  | `R33.04` | `group2904/R33.04-left-to-right.puml` | Regression case for Left To Right. | SVG | — |
|  | `R33.05` | `group2904/R33.05-reported-case.puml` | Regression case for Reported Case. | SVG | — |
|  | `R33.06` | `group2904/R33.06-role-tail-only.puml` | Regression case for Role Tail Only. | SVG | — |
|  | `R33.07` | `group2904/R33.07-role-without-visibility.puml` | Regression case for Role Without Visibility. | SVG | — |
| R34 — Group2917 | `R34.01` | `group2917/R34.01-smetana-hide-class.puml` | (3 entities) | SVG | — |
|  | `R34.02` | `group2917/R34.02-smetana-hide-state-node-label.puml` | (5 entities) | SVG | — |
|  | `R34.03` | `group2917/R34.03-smetana-hide-state-plain-edges.puml` | (3 entities) | SVG | — |
| R35 — Group2935 | `R35.01` | `group2935/R35.01-create-destroy.puml` | (3 participants) | SVG | — |
|  | `R35.02` | `group2935/R35.02-exo-messages.puml` | (2 participants) | SVG | — |
|  | `R35.03` | `group2935/R35.03-issue-example.puml` | (2 participants) | SVG | — |
|  | `R35.04` | `group2935/R35.04-note-and-group.puml` | (3 participants) | SVG | — |
|  | `R35.05` | `group2935/R35.05-self-message.puml` | (2 participants) | SVG | — |
| R36 — Group2936 | `R36.01` | `group2936/R36.01-dark-theme-stereotype.puml` | (2 entities) | SVG | — |
|  | `R36.02` | `group2936/R36.02-generic-dark-theme.puml` | (1 entities) | SVG | — |
|  | `R36.03` | `group2936/R36.03-light-theme-nested-package.puml` | (2 entities) | SVG | — |
|  | `R36.04` | `group2936/R36.04-skinparam-stereotype-font.puml` | (1 entities) | SVG | — |
|  | `R36.05` | `group2936/R36.05-skinparam-stereotype-per-stereotype.puml` | (2 entities) | SVG | — |
|  | `R36.06` | `group2936/R36.06-style-class-stereotype-size.puml` | (1 entities) | SVG | — |
|  | `R36.07` | `group2936/R36.07-style-stereotype-color.puml` | (2 entities) | SVG | — |
| R37 — Group2937 | `R37.01` | `group2937/R37.01-self-note-left-then-right.puml` | Regression case for Self Note Left Then Right. | SVG | — |
|  | `R37.02` | `group2937/R37.02-self-note-left-twice.puml` | Regression case for Self Note Left Twice. | SVG | — |
|  | `R37.03` | `group2937/R37.03-self-note-right-then-left.puml` | Regression case for Self Note Right Then Left. | SVG | — |
|  | `R37.04` | `group2937/R37.04-self-note-right-twice.puml` | Regression case for Self Note Right Twice. | SVG | — |
|  | `R37.05` | `group2937/R37.05-two-participants-note-right-then-left.puml` | Regression case for Two Participants Note Right Then Left. | SVG | — |
| R38 — Group2938 | `R38.01` | `group2938/R38.01-dot-separator.puml` | (2 entities) | SVG | — |
|  | `R38.02` | `group2938/R38.02-double-backslash-separator.puml` | (2 entities) | SVG | — |
|  | `R38.03` | `group2938/R38.03-intermediate-packages.puml` | (1 entities) | SVG | — |
|  | `R38.04` | `group2938/R38.04-issue-example.puml` | (1 entities) | SVG | — |
|  | `R38.05` | `group2938/R38.05-keyword-namespaceseparator.puml` | (2 entities) | SVG | — |
|  | `R38.06` | `group2938/R38.06-namespace-block.puml` | (2 entities) | SVG | — |
|  | `R38.07` | `group2938/R38.07-nested-links.puml` | (3 entities) | SVG | — |
|  | `R38.08` | `group2938/R38.08-object-diagram.puml` | (2 entities) | SVG | — |
|  | `R38.09` | `group2938/R38.09-stereotype-and-note.puml` | (2 entities) | SVG | — |
| R39 — Group2941 | `R39.01` | `group2941/R39.01-inline-color-with-legend.puml` | Chart Diagram | SVG | — |
|  | `R39.02` | `group2941/R39.02-issue-inline-color.puml` | Chart Diagram | SVG | — |
|  | `R39.03` | `group2941/R39.03-issue-theme.puml` | Chart Diagram | SVG | — |
|  | `R39.04` | `group2941/R39.04-style-line-color.puml` | Chart Diagram | SVG | — |
|  | `R39.05` | `group2941/R39.05-style-stereotype-and-inline-color.puml` | Chart Diagram | SVG | — |
| R40 — Group2944 | `R40.01` | `group2944/R40.01-color-v2-and-labels.puml` | Chart Diagram | SVG | — |
|  | `R40.02` | `group2944/R40.02-coordinate-pairs.puml` | Chart Diagram | SVG | — |
|  | `R40.03` | `group2944/R40.03-coordinate-pairs-repeated-x.puml` | Chart Diagram | SVG | — |
|  | `R40.04` | `group2944/R40.04-coordinate-pairs-x-not-increasing.puml` | Chart Diagram | SVG | — |
|  | `R40.05` | `group2944/R40.05-issue-example.puml` | Chart Diagram | SVG | — |
|  | `R40.06` | `group2944/R40.06-missing-value-bridged.puml` | Chart Diagram | SVG | — |
|  | `R40.07` | `group2944/R40.07-two-points-across-a-gap.puml` | Chart Diagram | SVG | — |
| R41 — Group2950 | `R41.01` | `group2950/R41.01-connect-and-interpolate.puml` | Chart Diagram | SVG | — |
|  | `R41.02` | `group2950/R41.02-default-thickness.puml` | Chart Diagram | SVG | — |
|  | `R41.03` | `group2950/R41.03-global-line-style.puml` | Chart Diagram | SVG | — |
|  | `R41.04` | `group2950/R41.04-issue-example.puml` | Chart Diagram | SVG | — |
| R42 — Group2972 | `R42.01` | `group2972/R42.01-index-inline-color.puml` | Chart Diagram | SVG | — |
|  | `R42.02` | `group2972/R42.02-style-font-color.puml` | Chart Diagram | SVG | — |
| R43 — Group2987 | `R43.01` | `group2987/R43.01-constraint-arrowhead-order.puml` | (Timing Diagram) | SVG | — |
|  | `R43.02` | `group2987/R43.02-constraint-arrowhead-signal-types.puml` | (Timing Diagram) | SVG | — |
| R44 — Group2995 | `R44.01` | `group2995/R44.01-empty-package-maximum-width.puml` | (0 entities) | SVG | — |
|  | `R44.02` | `group2995/R44.02-package-maximum-width.puml` | (1 entities) | SVG | — |
|  | `R44.03` | `group2995/R44.03-skinparam-wrap-width.puml` | (1 entities) | SVG | — |
| R45 — Group2997 | `R45.01` | `group2997/R45.01-skinparam-shadowing-false.puml` | Regression case for Skinparam Shadowing False. | SVG | — |
|  | `R45.02` | `group2997/R45.02-skinparam-shadowing-true.puml` | Regression case for Skinparam Shadowing True. | SVG | — |
|  | `R45.03` | `group2997/R45.03-style-error-brace-without-selector.puml` | (Error) (expected status 400) | — | — |
|  | `R45.04` | `group2997/R45.04-style-error-deep-in-block.puml` | (Error) (expected status 400) | — | — |
|  | `R45.05` | `group2997/R45.05-style-error-linethickness-abc.puml` | (Error) (expected status 400) | — | — |
|  | `R45.06` | `group2997/R45.06-style-error-missing-value.puml` | (Error) (expected status 400) | — | — |
|  | `R45.07` | `group2997/R45.07-style-error-property-outside-block.puml` | (Error) (expected status 400) | — | — |
|  | `R45.08` | `group2997/R45.08-style-error-roundcorner-true.puml` | (Error) (expected status 400) | — | — |
|  | `R45.09` | `group2997/R45.09-style-error-shadowing-two-dots.puml` | (Error) (expected status 400) | — | — |
|  | `R45.10` | `group2997/R45.10-style-error-unclosed-style.puml` | (Error) (expected status 400) | — | — |
|  | `R45.11` | `group2997/R45.11-style-error-unclosed-style-class.puml` | (Error) (expected status 400) | — | — |
|  | `R45.12` | `group2997/R45.12-style-error-unclosed-style-typo.puml` | (Error) (expected status 400) | — | — |
|  | `R45.13` | `group2997/R45.13-style-linethickness-with-unit-and-dot.puml` | Regression case for Style Linethickness With Unit And Dot. | SVG | — |
|  | `R45.14` | `group2997/R45.14-style-shadowing-0.puml` | Regression case for Style Shadowing 0. | SVG | — |
|  | `R45.15` | `group2997/R45.15-style-shadowing-3.puml` | Regression case for Style Shadowing 3. | SVG | — |
|  | `R45.16` | `group2997/R45.16-style-shadowing-false.puml` | Regression case for Style Shadowing False. | SVG | — |
|  | `R45.17` | `group2997/R45.17-style-shadowing-no.puml` | Regression case for Style Shadowing No. | SVG | — |
|  | `R45.18` | `group2997/R45.18-style-shadowing-true.puml` | Regression case for Style Shadowing True. | SVG | — |
|  | `R45.19` | `group2997/R45.19-style-shadowing-true-uppercase.puml` | Regression case for Style Shadowing True Uppercase. | SVG | — |
|  | `R45.20` | `group2997/R45.20-style-shadowing-yes.puml` | Regression case for Style Shadowing Yes. | SVG | — |
|  | `R45.21` | `group2997/R45.21-style-tolerated-extra-brace.puml` | Regression case for Style Tolerated Extra Brace. | SVG | — |
|  | `R45.22` | `group2997/R45.22-style-tolerated-unclosed-block.puml` | Regression case for Style Tolerated Unclosed Block. | SVG | — |
|  | `R45.23` | `group2997/R45.23-style-tolerated-unknown-property.puml` | Regression case for Style Tolerated Unknown Property. | SVG | — |
|  | `R45.24` | `group2997/R45.24-style-tolerated-unknown-selector.puml` | Regression case for Style Tolerated Unknown Selector. | SVG | — |
| R46 — Group3015 | `R46.01` | `group3015/R46.01-mono-line-arrow-plain.puml` | Regression case for Mono Line Arrow Plain. | SVG | — |
|  | `R46.02` | `group3015/R46.02-mono-line-arrow-theme.puml` | Regression case for Mono Line Arrow Theme. | SVG | — |
|  | `R46.03` | `group3015/R46.03-mono-line-arrow-variable.puml` | Regression case for Mono Line Arrow Variable. | SVG | — |
|  | `R46.04` | `group3015/R46.04-mono-line-note-theme.puml` | Regression case for Mono Line Note Theme. | SVG | — |
|  | `R46.05` | `group3015/R46.05-multi-line-note-theme.puml` | Regression case for Multi Line Note Theme. | SVG | — |
| R47 — Group3019 | `R47.01` | `group3019/R47.01-forward-message-note-over-target.puml` | (2 participants) | SVG | — |
|  | `R47.02` | `group3019/R47.02-note-first-then-reversed-message.puml` | (3 participants) | SVG | — |
|  | `R47.03` | `group3019/R47.03-note-left-of-end-of-note-over-two-participants.puml` | (3 participants) | SVG | — |
|  | `R47.04` | `group3019/R47.04-note-left-of-end-of-wider-note-over-two-participants.puml` | (4 participants) | SVG | — |
|  | `R47.05` | `group3019/R47.05-note-over-two-participants-then-note-it-covers.puml` | (3 participants) | SVG | — |
|  | `R47.06` | `group3019/R47.06-note-over-two-participants-written-left-first.puml` | (3 participants) | SVG | — |
|  | `R47.07` | `group3019/R47.07-note-then-note-over-two-participants-covering-it.puml` | (3 participants) | SVG | — |
|  | `R47.08` | `group3019/R47.08-reversed-message-note-left-of-middle.puml` | (3 participants) | SVG | — |
|  | `R47.09` | `group3019/R47.09-reversed-message-note-left-of-target.puml` | (2 participants) | SVG | — |
|  | `R47.10` | `group3019/R47.10-reversed-message-note-over-target.puml` | (2 participants) | SVG | — |
| R48 — Group3022 | `R48.01` | `group3022/R48.01-reversed-message-note-over-two-participants.puml` | (3 participants) | SVG | — |
| R49 — Group3028 | `R49.01` | `group3028/R49.01-break-close-events.puml` | (Timing Diagram) | SVG | — |
|  | `R49.02` | `group3028/R49.02-close-events.puml` | (Timing Diagram) | SVG | — |
|  | `R49.03` | `group3028/R49.03-manual-axis-codes.puml` | (Timing Diagram) | SVG | — |
|  | `R49.04` | `group3028/R49.04-neighbours-fit.puml` | (Timing Diagram) | SVG | — |
|  | `R49.05` | `group3028/R49.05-overflow-without-neighbour.puml` | (Timing Diagram) | SVG | — |
|  | `R49.06` | `group3028/R49.06-rectangle-close-events.puml` | (Timing Diagram) | SVG | — |
| R50 — Group3030 | `R50.01` | `group3030/R50.01-annotation-y-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.02` | `group3030/R50.02-area-stack-overflow.puml` | (Error) (expected status 400) | — | — |
|  | `R50.03` | `group3030/R50.03-bar-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.04` | `group3030/R50.04-bar-minus-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.05` | `group3030/R50.05-bar-nan.puml` | (Error) (expected status 400) | — | — |
|  | `R50.06` | `group3030/R50.06-bar-overflow.puml` | (Error) (expected status 400) | — | — |
|  | `R50.07` | `group3030/R50.07-extreme-negative-value.puml` | Chart Diagram | SVG | — |
|  | `R50.08` | `group3030/R50.08-fixed-v-axis-nan.puml` | (Error) (expected status 400) | — | — |
|  | `R50.09` | `group3030/R50.09-line-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.10` | `group3030/R50.10-pie-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.11` | `group3030/R50.11-radar-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.12` | `group3030/R50.12-scatter-pair-infinity.puml` | (Error) (expected status 400) | — | — |
|  | `R50.13` | `group3030/R50.13-smallest-value.puml` | Chart Diagram | SVG | — |
|  | `R50.14` | `group3030/R50.14-spread-overflow.puml` | (Error) (expected status 400) | — | — |
|  | `R50.15` | `group3030/R50.15-stacked-overflow.puml` | (Error) (expected status 400) | — | — |
|  | `R50.16` | `group3030/R50.16-stacked-overflow-fixed-axis.puml` | (Error) (expected status 400) | — | — |
|  | `R50.17` | `group3030/R50.17-v-axis-overflow.puml` | (Error) (expected status 400) | — | — |
|  | `R50.18` | `group3030/R50.18-valid-bar.puml` | Chart Diagram | SVG | — |
| R51 — Group3031 | `R51.01` | `group3031/R51.01-empty-h-axis-horizontal.puml` | (Error) (expected status 400) | — | — |
|  | `R51.02` | `group3031/R51.02-empty-v2-axis.puml` | (Error) (expected status 400) | — | — |
|  | `R51.03` | `group3031/R51.03-empty-v-axis-line.puml` | (Error) (expected status 400) | — | — |
|  | `R51.04` | `group3031/R51.04-empty-v-axis-spacing.puml` | (Error) (expected status 400) | — | — |
|  | `R51.05` | `group3031/R51.05-reversed-h-axis-horizontal.puml` | (Error) (expected status 400) | — | — |
|  | `R51.06` | `group3031/R51.06-reversed-h-axis-pairs.puml` | (Error) (expected status 400) | — | — |
|  | `R51.07` | `group3031/R51.07-reversed-v-axis.puml` | (Error) (expected status 400) | — | — |
|  | `R51.08` | `group3031/R51.08-valid-h-axis-horizontal.puml` | Chart Diagram | SVG | — |
|  | `R51.09` | `group3031/R51.09-valid-v-axis.puml` | Chart Diagram | SVG | — |
| R52 — Group712 | `R52.01` | `group712/R52.01-empty-list-item.puml` | Regression case for Empty List Item. | SVG | — |
|  | `R52.02` | `group712/R52.02-list-item-key-without-value.puml` | Regression case for List Item Key Without Value. | SVG | — |
| R53 — JSON | `R53.01` | `json/R53.01-style-highlight-with-style-tags.puml` | Regression case for Style Highlight With Style Tags. | SVG | — |
| R54 — Mindmap | `R54.01` | `mindmap/R54.01-mindmap-boxless-and-leaf-variants.puml` | Regression case for Mindmap Boxless And Leaf Variants. | SVG | — |
|  | `R54.02` | `mindmap/R54.02-mindmap-deep-ancestor-cascade-with-stereotype.puml` | Regression case for Mindmap Deep Ancestor Cascade With Stereotype. | SVG | — |
|  | `R54.03` | `mindmap/R54.03-mindmap-double-tab-indented-items.puml` | Regression case for Mindmap Double Tab Indented Items. | SVG | — |
|  | `R54.04` | `mindmap/R54.04-mindmap-tab-indented-items.puml` | Regression case for Mindmap Tab Indented Items. | SVG | — |
| R55 — Note Across Group | `R55.01` | `note_across_group/R55.01-message-after-group.puml` | (3 participants) | SVG | — |
|  | `R55.02` | `note_across_group/R55.02-nested-group.puml` | (3 participants) | SVG | — |
|  | `R55.03` | `note_across_group/R55.03-participant-declared-after-group.puml` | (3 participants) | SVG | — |
|  | `R55.04` | `note_across_group/R55.04-reported.puml` | (3 participants) | SVG | — |
|  | `R55.05` | `note_across_group/R55.05-two-notes-across.puml` | (3 participants) | SVG | — |
| R56 — Object Stereotype Style | `R56.01` | `object_stereotype_style/R56.01-skinparam.puml` | Regression case for Skinparam. | SVG | — |
|  | `R56.02` | `object_stereotype_style/R56.02-style.puml` | Regression case for Style. | SVG | — |
| R57 — Simple | `R57.01` | `simple/R57.01-a0004.puml` | (12 activities) | SVG | — |
|  | `R57.02` | `simple/R57.02-a0005.puml` | (2 entities) | SVG | — |
|  | `R57.03` | `simple/R57.03-componentextraarrows-0001.puml` | (4 entities) | SVG | — |
|  | `R57.04` | `simple/R57.04-namespaceseparatorcolon001.puml` | (1 entities) | SVG | — |
|  | `R57.05` | `simple/R57.05-qualifiedassoc001.puml` | (9 entities) | SVG | — |
|  | `R57.06` | `simple/R57.06-qualifiedassoc002.puml` | (4 entities) | SVG | — |
|  | `R57.07` | `simple/R57.07-smetanaarrowheadcolor001.puml` | (3 entities) | SVG | — |
|  | `R57.08` | `simple/R57.08-smetanaarrowheadcolor002.puml` | (3 entities) | SVG | — |
|  | `R57.09` | `simple/R57.09-smetanaortho001.puml` | (3 entities) | SVG | — |
|  | `R57.10` | `simple/R57.10-smetanaortho002.puml` | (2 entities) | SVG | — |
|  | `R57.11` | `simple/R57.11-smetanaortho003.puml` | (2 entities) | SVG | — |
|  | `R57.12` | `simple/R57.12-smetanaortho004.puml` | (2 entities) | SVG | — |
|  | `R57.13` | `simple/R57.13-smetanaortho005.puml` | (8 entities) | SVG | — |
|  | `R57.14` | `simple/R57.14-smetanaortho006.puml` | (6 entities) | SVG | — |
|  | `R57.15` | `simple/R57.15-smetanaortho007.puml` | (3 entities) | SVG | — |
|  | `R57.16` | `simple/R57.16-smetanaortho008.puml` | (3 entities) | SVG | — |
|  | `R57.17` | `simple/R57.17-smetanaortho009.puml` | (6 entities) | SVG | — |
|  | `R57.18` | `simple/R57.18-smetanaortho010.puml` | (5 entities) | SVG | — |
|  | `R57.19` | `simple/R57.19-smetanaortho011.puml` | (9 entities) | SVG | — |
|  | `R57.20` | `simple/R57.20-smetanaortho012.puml` | (6 entities) | SVG | — |
| R58 — Smetana Input Order | `R58.01` | `smetana-input-order/R58.01-empty-package-after-leaves-in-cluster.puml` | Regression case for Empty Package After Leaves In Cluster. | SVG | — |
|  | `R58.02` | `smetana-input-order/R58.02-empty-package-before-root-entities.puml` | Regression case for Empty Package Before Root Entities. | SVG | — |
|  | `R58.03` | `smetana-input-order/R58.03-hidden-left-chain-in-nested-components.puml` | Regression case for Hidden Left Chain In Nested Components. | SVG | — |
|  | `R58.04` | `smetana-input-order/R58.04-packed-group-keeps-its-position.puml` | Regression case for Packed Group Keeps Its Position. | SVG | — |
| R59 — Stereogroup | `R59.01` | `stereogroup/R59.01-inline-semicolon-property-list.puml` | Regression case for Inline Semicolon Property List. | SVG | — |
| R60 — Stereotype | `R60.01` | `stereotype/R60.01-seq-hide-all-show-one-stereotype.puml` | (2 participants) | SVG | — |
|  | `R60.02` | `stereotype/R60.02-seq-hide-all-stereotypes.puml` | (2 participants) | SVG | — |
|  | `R60.03` | `stereotype/R60.03-seq-hide-one-label-of-several.puml` | (2 participants) | SVG | — |
|  | `R60.04` | `stereotype/R60.04-seq-hide-one-stereotype.puml` | (2 participants) | SVG | — |
|  | `R60.05` | `stereotype/R60.05-seq-hide-stereotype-of-one-participant.puml` | (2 participants) | SVG | — |
|  | `R60.06` | `stereotype/R60.06-seq-hide-then-show-same-stereotype.puml` | (1 participants) | SVG | — |
|  | `R60.07` | `stereotype/R60.07-stereotype-selector-with-embedded-space.puml` | Regression case for Stereotype Selector With Embedded Space. | SVG | — |
| R61 — SVG | `R61.01` | `svg/R61.01-svg0001.puml` | (8 participants) | SVG | — |
|  | `R61.02` | `svg/R61.02-svg0002.puml` | (8 participants) | SVG | — |
|  | `R61.03` | `svg/R61.03-svg0003.puml` | (16 participants) | SVG | — |
| R62 — Warnings | `R62.01` | `warnings/R62.01-activity-color.puml` | Regression case for Activity Color. | SVG | — |
|  | `R62.02` | `warnings/R62.02-activity-stereotype-before-colon.puml` | Regression case for Activity Stereotype Before Colon. | SVG | — |
|  | `R62.03` | `warnings/R62.03-end-group.puml` | Regression case for End Group. | SVG | — |
|  | `R62.04` | `warnings/R62.04-gantt-labels.puml` | Regression case for Gantt Labels. | SVG | — |
|  | `R62.05` | `warnings/R62.05-note-top-after-group.puml` | Regression case for Note Top After Group. | SVG | — |
|  | `R62.06` | `warnings/R62.06-note-top-on-ref.puml` | Regression case for Note Top On Ref. | SVG | — |
|  | `R62.07` | `warnings/R62.07-option-novalue.puml` | Regression case for Option Novalue. | SVG | — |
|  | `R62.08` | `warnings/R62.08-option-unknown.puml` | Regression case for Option Unknown. | SVG | — |
|  | `R62.09` | `warnings/R62.09-partition-no-bracket.puml` | Regression case for Partition No Bracket. | SVG | — |
|  | `R62.10` | `warnings/R62.10-repeat-color.puml` | Regression case for Repeat Color. | SVG | — |
|  | `R62.11` | `warnings/R62.11-repeat-label-color.puml` | Regression case for Repeat Label Color. | SVG | — |
|  | `R62.12` | `warnings/R62.12-skinparam-handwritten.puml` | Regression case for Skinparam Handwritten. | SVG | — |
|  | `R62.13` | `warnings/R62.13-skinparam-participantpadding.puml` | Regression case for Skinparam Participantpadding. | SVG | — |
|  | `R62.14` | `warnings/R62.14-wbs-old-order.puml` | Regression case for WBS Old Order. | SVG | — |
| R63 — WBS | `R63.01` | `wbs/R63.01-star-and-plain-same-stereotype.puml` | Regression case for Star And Plain Same Stereotype. | SVG | — |
|  | `R63.02` | `wbs/R63.02-wbs-boxless-and-leaf-variants.puml` | Regression case for WBS Boxless And Leaf Variants. | SVG | — |
|  | `R63.03` | `wbs/R63.03-wbs-deep-ancestor-cascade-with-stereotype.puml` | Regression case for WBS Deep Ancestor Cascade With Stereotype. | SVG | — |
|  | `R63.04` | `wbs/R63.04-wbs-space-tab-indented-items.puml` | Regression case for WBS Space Tab Indented Items. | SVG | — |
|  | `R63.05` | `wbs/R63.05-wbs-tab-indented-items.puml` | Regression case for WBS Tab Indented Items. | SVG | — |
| R64 — YAML | `R64.01` | `yaml/R64.01-theme-with-empty-style-block.puml` | Regression case for Theme With Empty Style Block. | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
