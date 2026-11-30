# Non-regression cases — Vega test plan

## Objective

Provide requirement-based non-regression tests for the issue- and feature-focused regressions grouped in topic-specific subdirectories.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Activity | 1 |
| T02 | Activity Color Prefix | 10 |
| T03 | Activity Deprecated Color | 15 |
| T04 | Embedded SVG Size | 5 |
| T05 | Group1068 | 1 |
| T06 | Group1602 | 2 |
| T07 | Group2032 | 1 |
| T08 | Group20505 | 5 |
| T09 | Group20541 | 7 |
| T10 | Group20542 | 6 |
| T11 | Group2457 | 2 |
| T12 | Group2628 | 1 |
| T13 | Group2632 | 31 |
| T14 | Group2668 | 2 |
| T15 | Group2679 | 8 |
| T16 | Group2681 | 6 |
| T17 | Group2712 | 4 |
| T18 | Group2727 | 6 |
| T19 | Group2729 | 5 |
| T20 | Group2730 | 4 |
| T21 | Group2731 | 1 |
| T22 | Group2732 | 2 |
| T23 | Group2783 | 4 |
| T24 | Group2788 | 33 |
| T25 | Group2791 | 15 |
| T26 | Group2814 | 6 |
| T27 | Group2834 | 2 |
| T28 | Group2846 | 3 |
| T29 | Group2882 | 3 |
| T30 | Group2883 | 5 |
| T31 | Group2896 | 7 |
| T32 | Group2903 | 5 |
| T33 | Group2904 | 7 |
| T34 | Group2917 | 3 |
| T35 | Group2935 | 5 |
| T36 | Group2936 | 7 |
| T37 | Group2937 | 5 |
| T38 | Group2938 | 9 |
| T39 | Group2941 | 5 |
| T40 | Group2944 | 7 |
| T41 | Group2950 | 4 |
| T42 | Group2972 | 2 |
| T43 | Group2987 | 2 |
| T44 | Group2995 | 3 |
| T45 | Group2997 | 24 |
| T46 | Group3015 | 5 |
| T47 | Group3019 | 10 |
| T48 | Group3022 | 1 |
| T49 | Group3028 | 6 |
| T50 | Group3030 | 18 |
| T51 | Group3031 | 9 |
| T52 | Group712 | 2 |
| T53 | JSON | 1 |
| T54 | Mindmap | 4 |
| T55 | Note Across Group | 5 |
| T56 | Object Stereotype Style | 2 |
| T57 | Simple | 20 |
| T58 | Smetana Input Order | 4 |
| T59 | Stereogroup | 1 |
| T60 | Stereotype | 7 |
| T61 | SVG | 3 |
| T62 | Warnings | 14 |
| T63 | WBS | 5 |
| T64 | YAML | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Activity | `activity/style-block-unclosed-at-eof` | `activity/style-block-unclosed-at-eof.puml` | Regression case for Style Block Unclosed At Eof. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_before_fork` | `activity-color-prefix/color_before_fork.puml` | Regression case for Color Before Fork. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_before_if` | `activity-color-prefix/color_before_if.puml` | Regression case for Color Before If. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_before_switch` | `activity-color-prefix/color_before_switch.puml` | Regression case for Color Before Switch. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_before_switch_three_cases` | `activity-color-prefix/color_before_switch_three_cases.puml` | Regression case for Color Before Switch Three Cases. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_before_while` | `activity-color-prefix/color_before_while.puml` | Regression case for Color Before While. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_inside_case` | `activity-color-prefix/color_inside_case.puml` | Regression case for Color Inside Case. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_multiline_activity` | `activity-color-prefix/color_multiline_activity.puml` | Regression case for Color Multiline Activity. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/color_then_action` | `activity-color-prefix/color_then_action.puml` | Regression case for Color Then Action. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/deprecated_color_ignored` | `activity-color-prefix/deprecated_color_ignored.puml` | Regression case for Deprecated Color Ignored. | SVG | — |
| T02 — Activity Color Prefix | `activity-color-prefix/stereotype_color_before_switch` | `activity-color-prefix/stereotype_color_before_switch.puml` | Regression case for Stereotype Color Before Switch. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/elseif_color` | `activity-deprecated-color/elseif_color.puml` | Regression case for Elseif Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/elseif_is_color` | `activity-deprecated-color/elseif_is_color.puml` | Regression case for Elseif Is Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/elseif_is_stereo` | `activity-deprecated-color/elseif_is_stereo.puml` | Regression case for Elseif Is Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/elseif_stereo` | `activity-deprecated-color/elseif_stereo.puml` | Regression case for Elseif Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/if_color` | `activity-deprecated-color/if_color.puml` | Regression case for If Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/if_is_color` | `activity-deprecated-color/if_is_color.puml` | Regression case for If Is Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/if_is_stereo` | `activity-deprecated-color/if_is_stereo.puml` | Regression case for If Is Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/if_stereo` | `activity-deprecated-color/if_stereo.puml` | Regression case for If Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/repeat_color` | `activity-deprecated-color/repeat_color.puml` | Regression case for Repeat Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/repeat_label_color` | `activity-deprecated-color/repeat_label_color.puml` | Regression case for Repeat Label Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/repeat_stereo` | `activity-deprecated-color/repeat_stereo.puml` | Regression case for Repeat Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/switch_color` | `activity-deprecated-color/switch_color.puml` | Regression case for Switch Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/switch_stereo` | `activity-deprecated-color/switch_stereo.puml` | Regression case for Switch Stereo. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/while_color` | `activity-deprecated-color/while_color.puml` | Regression case for While Color. | SVG | — |
| T03 — Activity Deprecated Color | `activity-deprecated-color/while_stereo` | `activity-deprecated-color/while_stereo.puml` | Regression case for While Stereo. | SVG | — |
| T04 — Embedded SVG Size | `embedded-svg-size/activity_box` | `embedded-svg-size/activity_box.puml` | Regression case for Activity Box. | SVG | — |
| T04 — Embedded SVG Size | `embedded-svg-size/arrow_label` | `embedded-svg-size/arrow_label.puml` | Regression case for Arrow Label. | SVG | — |
| T04 — Embedded SVG Size | `embedded-svg-size/note_class` | `embedded-svg-size/note_class.puml` | Regression case for Note Class. | SVG | — |
| T04 — Embedded SVG Size | `embedded-svg-size/note_sequence` | `embedded-svg-size/note_sequence.puml` | Regression case for Note Sequence. | SVG | — |
| T04 — Embedded SVG Size | `embedded-svg-size/note_smetana_theme` | `embedded-svg-size/note_smetana_theme.puml` | Regression case for Note Smetana Theme. | SVG | — |
| T05 — Group1068 | `group1068/port_labels_do_not_overlap` | `group1068/port_labels_do_not_overlap.puml` | Regression case for Port Labels Do Not Overlap. | SVG | — |
| T06 — Group1602 | `group1602/portout_to_nested_portin` | `group1602/portout_to_nested_portin.puml` | Regression case for Portout To Nested Portin. | SVG | — |
| T06 — Group1602 | `group1602/portouts_below_port_only_children` | `group1602/portouts_below_port_only_children.puml` | Regression case for Portouts Below Port Only Children. | SVG | — |
| T07 — Group2032 | `group2032/left_to_right_portouts` | `group2032/left_to_right_portouts.puml` | Regression case for Left To Right Portouts. | SVG | — |
| T08 — Group20505 | `group20505/min_width_center` | `group20505/min_width_center.puml` | Regression case for Min Width Center. | SVG | — |
| T08 — Group20505 | `group20505/min_width_default` | `group20505/min_width_default.puml` | Regression case for Min Width Default. | SVG | — |
| T08 — Group20505 | `group20505/min_width_left` | `group20505/min_width_left.puml` | Regression case for Min Width Left. | SVG | — |
| T08 — Group20505 | `group20505/min_width_right` | `group20505/min_width_right.puml` | Regression case for Min Width Right. | SVG | — |
| T08 — Group20505 | `group20505/min_width_skinparam` | `group20505/min_width_skinparam.puml` | Regression case for Min Width Skinparam. | SVG | — |
| T09 — Group20541 | `group20541/happens_at_date_unchanged_table` | `group20541/happens_at_date_unchanged_table.puml` | Regression case for Happens At Date Unchanged Table. | Unicode text | — |
| T09 — Group20541 | `group20541/happens_at_end_unchanged_table` | `group20541/happens_at_end_unchanged_table.puml` | Regression case for Happens At End Unchanged Table. | Unicode text | — |
| T09 — Group20541 | `group20541/milestone_alone_error` | `group20541/milestone_alone_error.puml` | (Error) (expected status 400) | — | — |
| T09 — Group20541 | `group20541/then_milestone` | `group20541/then_milestone.puml` | Regression case for Then Milestone. | SVG | — |
| T09 — Group20541 | `group20541/then_milestone_table` | `group20541/then_milestone_table.puml` | Regression case for Then Milestone Table. | Unicode text | — |
| T09 — Group20541 | `group20541/then_milestone_then_task` | `group20541/then_milestone_then_task.puml` | Regression case for Then Milestone Then Task. | SVG | — |
| T09 — Group20541 | `group20541/then_milestone_then_task_table` | `group20541/then_milestone_then_task_table.puml` | Regression case for Then Milestone Then Task Table. | Unicode text | — |
| T10 — Group20542 | `group20542/daily_month_footer` | `group20542/daily_month_footer.puml` | Regression case for Daily Month Footer. | SVG | — |
| T10 — Group20542 | `group20542/daily_no_footbox` | `group20542/daily_no_footbox.puml` | Regression case for Daily No Footbox. | SVG | — |
| T10 — Group20542 | `group20542/monthly_footer` | `group20542/monthly_footer.puml` | Regression case for Monthly Footer. | SVG | — |
| T10 — Group20542 | `group20542/quarterly_footer` | `group20542/quarterly_footer.puml` | Regression case for Quarterly Footer. | SVG | — |
| T10 — Group20542 | `group20542/weekly_footer` | `group20542/weekly_footer.puml` | Regression case for Weekly Footer. | SVG | — |
| T10 — Group20542 | `group20542/yearly_footer` | `group20542/yearly_footer.puml` | Regression case for Yearly Footer. | SVG | — |
| T11 — Group2457 | `group2457/mixing_portin_portout` | `group2457/mixing_portin_portout.puml` | Regression case for Mixing Portin Portout. | SVG | — |
| T11 — Group2457 | `group2457/nested_portout` | `group2457/nested_portout.puml` | Regression case for Nested Portout. | SVG | — |
| T12 — Group2628 | `group2628/note_under_folder` | `group2628/note_under_folder.puml` | Regression case for Note Under Folder. | Unicode text | — |
| T13 — Group2632 | `group2632/connect_and_gap_side_by_side` | `group2632/connect_and_gap_side_by_side.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/connect_issue_example` | `group2632/connect_issue_example.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/connect_missing_at_both_ends` | `group2632/connect_missing_at_both_ends.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/connect_two_missing_values` | `group2632/connect_two_missing_values.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/connect_with_color_and_labels` | `group2632/connect_with_color_and_labels.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/grouped_bars` | `group2632/grouped_bars.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/horizontal_bars_with_labels` | `group2632/horizontal_bars_with_labels.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/issue_example` | `group2632/issue_example.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/line_gap` | `group2632/line_gap.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_bar` | `group2632/minimal_bar.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_bar_and_line` | `group2632/minimal_bar_and_line.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_horizontal_bar` | `group2632/minimal_horizontal_bar.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_line_h_axis_range` | `group2632/minimal_line_h_axis_range.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_line_pairs_negative_x` | `group2632/minimal_line_pairs_negative_x.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_line_range` | `group2632/minimal_line_range.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_line_range_0_1` | `group2632/minimal_line_range_0_1.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_pairs_then_h_axis_labels` | `group2632/minimal_pairs_then_h_axis_labels.puml` | (Error) (expected status 400) | — | — |
| T13 — Group2632 | `group2632/minimal_pairs_then_h_axis_range` | `group2632/minimal_pairs_then_h_axis_range.puml` | (Error) (expected status 400) | — | — |
| T13 — Group2632 | `group2632/minimal_pairs_then_list` | `group2632/minimal_pairs_then_list.puml` | (Error) (expected status 400) | — | — |
| T13 — Group2632 | `group2632/minimal_range_after_data` | `group2632/minimal_range_after_data.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_range_and_h_axis_labels` | `group2632/minimal_range_and_h_axis_labels.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_range_different_lengths` | `group2632/minimal_range_different_lengths.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_range_missing_values` | `group2632/minimal_range_missing_values.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_range_single_value` | `group2632/minimal_range_single_value.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter` | `group2632/minimal_scatter.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter_and_line_pairs` | `group2632/minimal_scatter_and_line_pairs.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter_explicit_range` | `group2632/minimal_scatter_explicit_range.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter_range` | `group2632/minimal_scatter_range.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter_same_negative_x` | `group2632/minimal_scatter_same_negative_x.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/minimal_scatter_single_point` | `group2632/minimal_scatter_single_point.puml` | Chart Diagram | SVG | — |
| T13 — Group2632 | `group2632/stacked_bars` | `group2632/stacked_bars.puml` | Chart Diagram | SVG | — |
| T14 — Group2668 | `group2668/other_class_like_types` | `group2668/other_class_like_types.puml` | Regression case for Other Class Like Types. | SVG | — |
| T14 — Group2668 | `group2668/reported_case` | `group2668/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T15 — Group2679 | `group2679/border_thickness_style` | `group2679/border_thickness_style.puml` | Regression case for Border Thickness Style. | SVG | — |
| T15 — Group2679 | `group2679/group_header_legacy_flat` | `group2679/group_header_legacy_flat.puml` | Regression case for Group Header Legacy Flat. | SVG | — |
| T15 — Group2679 | `group2679/group_header_nested` | `group2679/group_header_nested.puml` | Regression case for Group Header Nested. | SVG | — |
| T15 — Group2679 | `group2679/group_header_nested_overrides_flat` | `group2679/group_header_nested_overrides_flat.puml` | Regression case for Group Header Nested Overrides Flat. | SVG | — |
| T15 — Group2679 | `group2679/long_title` | `group2679/long_title.puml` | Regression case for Long Title. | SVG | — |
| T15 — Group2679 | `group2679/reference_header_nested` | `group2679/reference_header_nested.puml` | Regression case for Reference Header Nested. | SVG | — |
| T15 — Group2679 | `group2679/round_corner` | `group2679/round_corner.puml` | Regression case for Round Corner. | SVG | — |
| T15 — Group2679 | `group2679/title_padding` | `group2679/title_padding.puml` | Regression case for Title Padding. | SVG | — |
| T16 — Group2681 | `group2681/history_deep_class` | `group2681/history_deep_class.puml` | Regression case for History Deep Class. | SVG | — |
| T16 — Group2681 | `group2681/history_in_composite` | `group2681/history_in_composite.puml` | Regression case for History In Composite. | SVG | — |
| T16 — Group2681 | `group2681/history_inline_color` | `group2681/history_inline_color.puml` | Regression case for History Inline Color. | SVG | — |
| T16 — Group2681 | `group2681/history_style_all_forms` | `group2681/history_style_all_forms.puml` | Regression case for History Style All Forms. | SVG | — |
| T16 — Group2681 | `group2681/inline_stereotype_style` | `group2681/inline_stereotype_style.puml` | Regression case for Inline Stereotype Style. | SVG | — |
| T16 — Group2681 | `group2681/name_description_body` | `group2681/name_description_body.puml` | Regression case for Name Description Body. | SVG | — |
| T17 — Group2712 | `group2712/down_direction` | `group2712/down_direction.puml` | Regression case for Down Direction. | SVG | — |
| T17 — Group2712 | `group2712/left_direction` | `group2712/left_direction.puml` | Regression case for Left Direction. | SVG | — |
| T17 — Group2712 | `group2712/reported_case` | `group2712/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T17 — Group2712 | `group2712/right_direction` | `group2712/right_direction.puml` | Regression case for Right Direction. | SVG | — |
| T18 — Group2727 | `group2727/dump_memory_shown_with_verbose` | `group2727/dump_memory_shown_with_verbose.puml` | (2 entities) | SVG | — |
| T18 — Group2727 | `group2727/dump_memory_silent_by_default` | `group2727/dump_memory_silent_by_default.puml` | (2 entities) | SVG | — |
| T18 — Group2727 | `group2727/log_basic` | `group2727/log_basic.puml` | (2 entities) | SVG | — |
| T18 — Group2727 | `group2727/log_multiple_calls_sequence_diagram` | `group2727/log_multiple_calls_sequence_diagram.puml` | (2 participants) | SVG | — |
| T18 — Group2727 | `group2727/log_still_clean_with_verbose` | `group2727/log_still_clean_with_verbose.puml` | (2 entities) | SVG | — |
| T18 — Group2727 | `group2727/log_with_variable` | `group2727/log_with_variable.puml` | (2 entities) | SVG | — |
| T19 — Group2729 | `group2729/bare_activate_after_divider` | `group2729/bare_activate_after_divider.puml` | (2 participants) | SVG | — |
| T19 — Group2729 | `group2729/bare_activate_before_any_message` | `group2729/bare_activate_before_any_message.puml` | (2 participants) | SVG | — |
| T19 — Group2729 | `group2729/bare_activate_two_participants_after_divider` | `group2729/bare_activate_two_participants_after_divider.puml` | (3 participants) | SVG | — |
| T19 — Group2729 | `group2729/destroy_after_divider` | `group2729/destroy_after_divider.puml` | (2 participants) | SVG | — |
| T19 — Group2729 | `group2729/message_before_activate_after_divider` | `group2729/message_before_activate_after_divider.puml` | (2 participants) | SVG | — |
| T20 — Group2730 | `group2730/table_baseline` | `group2730/table_baseline.puml` | (Salt) | SVG | — |
| T20 — Group2730 | `group2730/tree_table_multiline` | `group2730/tree_table_multiline.puml` | (Salt) | SVG | — |
| T20 — Group2730 | `group2730/tree_table_toplevel` | `group2730/tree_table_toplevel.puml` | (Salt) | SVG | — |
| T20 — Group2730 | `group2730/tree_table_wrapped` | `group2730/tree_table_wrapped.puml` | (Salt) | SVG | — |
| T21 — Group2731 | `group2731/pipe_escape` | `group2731/pipe_escape.puml` | (Salt) | SVG | — |
| T22 — Group2732 | `group2732/brace_escape` | `group2732/brace_escape.puml` | (Salt) | SVG | — |
| T22 — Group2732 | `group2732/plain_text_braces` | `group2732/plain_text_braces.puml` | (Salt) | SVG | — |
| T23 — Group2783 | `group2783/composite_with_usymbol_unaffected` | `group2783/composite_with_usymbol_unaffected.puml` | Regression case for Composite With Usymbol Unaffected. | SVG | — |
| T23 — Group2783 | `group2783/hide_stereotype` | `group2783/hide_stereotype.puml` | Regression case for Hide Stereotype. | SVG | — |
| T23 — Group2783 | `group2783/nested_styled_composite` | `group2783/nested_styled_composite.puml` | Regression case for Nested Styled Composite. | SVG | — |
| T23 — Group2783 | `group2783/reported_case` | `group2783/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T24 — Group2788 | `group2788/activation` | `group2788/activation.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/alt_else` | `group2788/alt_else.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/cedeti_10_bufu072` | `group2788/cedeti_10_bufu072.puml` | (2 participants) | SVG | — |
| T24 — Group2788 | `group2788/create` | `group2788/create.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/delay` | `group2788/delay.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/divider` | `group2788/divider.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/exo_message` | `group2788/exo_message.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/explicit_participants` | `group2788/explicit_participants.puml` | (4 participants) | SVG | — |
| T24 — Group2788 | `group2788/forum7710_amp_group` | `group2788/forum7710_amp_group.puml` | (3 participants) | SVG | — |
| T24 — Group2788 | `group2788/forum7710_delay` | `group2788/forum7710_delay.puml` | (3 participants) | SVG | — |
| T24 — Group2788 | `group2788/forum7710_notes_arrows` | `group2788/forum7710_notes_arrows.puml` | (3 participants) | SVG | — |
| T24 — Group2788 | `group2788/forum7710_rightmost` | `group2788/forum7710_rightmost.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/group_at_end` | `group2788/group_at_end.puml` | (3 participants) | SVG | — |
| T24 — Group2788 | `group2788/issue_ok` | `group2788/issue_ok.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/lirasa_26_tazo607` | `group2788/lirasa_26_tazo607.puml` | (4 participants) | SVG | — |
| T24 — Group2788 | `group2788/long_title` | `group2788/long_title.puml` | (4 participants) | SVG | — |
| T24 — Group2788 | `group2788/loop_long_label` | `group2788/loop_long_label.puml` | (3 participants) | SVG | — |
| T24 — Group2788 | `group2788/nested_group` | `group2788/nested_group.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/nested_twice` | `group2788/nested_twice.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/note_left_leftmost` | `group2788/note_left_leftmost.puml` | (2 participants) | SVG | — |
| T24 — Group2788 | `group2788/note_over` | `group2788/note_over.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/note_over_several` | `group2788/note_over_several.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/note_right` | `group2788/note_right.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/par_amp` | `group2788/par_amp.puml` | (4 participants) | SVG | — |
| T24 — Group2788 | `group2788/ref_over` | `group2788/ref_over.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/right_margin_matches_left_both_self` | `group2788/right_margin_matches_left_both_self.puml` | (4 participants) | SVG | — |
| T24 — Group2788 | `group2788/right_margin_matches_left_mixed_self` | `group2788/right_margin_matches_left_mixed_self.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/self_message` | `group2788/self_message.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/self_note_right` | `group2788/self_note_right.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/x_outside_explicit_participant` | `group2788/x_outside_explicit_participant.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/x_outside_nested_group` | `group2788/x_outside_nested_group.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/x_outside_note_left` | `group2788/x_outside_note_left.puml` | (5 participants) | SVG | — |
| T24 — Group2788 | `group2788/x_outside_reverse_self` | `group2788/x_outside_reverse_self.puml` | (5 participants) | SVG | — |
| T25 — Group2791 | `group2791/box_between_external_participants` | `group2791/box_between_external_participants.puml` | (3 participants) | SVG | — |
| T25 — Group2791 | `group2791/box_forward_self_message_clears_next_participant` | `group2791/box_forward_self_message_clears_next_participant.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/box_reverse_self_message_clears_previous_participant` | `group2791/box_reverse_self_message_clears_previous_participant.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/hnote_left_on_self_message` | `group2791/hnote_left_on_self_message.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/nested_boxes_self_messages` | `group2791/nested_boxes_self_messages.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/note_left_on_self_message` | `group2791/note_left_on_self_message.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/note_left_on_self_message_clears_previous_participant` | `group2791/note_left_on_self_message_clears_previous_participant.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/note_on_self_message_inside_group_at_box_edge` | `group2791/note_on_self_message_inside_group_at_box_edge.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/note_over_solo_box_participant` | `group2791/note_over_solo_box_participant.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/note_right_on_self_message` | `group2791/note_right_on_self_message.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/self_message_leftmost_of_multi` | `group2791/self_message_leftmost_of_multi.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/self_message_leftmost_participant` | `group2791/self_message_leftmost_participant.puml` | (2 participants) | SVG | — |
| T25 — Group2791 | `group2791/self_message_reverse_only` | `group2791/self_message_reverse_only.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/self_message_solo` | `group2791/self_message_solo.puml` | (1 participants) | SVG | — |
| T25 — Group2791 | `group2791/standalone_note_left_of_box_participant` | `group2791/standalone_note_left_of_box_participant.puml` | (1 participants) | SVG | — |
| T26 — Group2814 | `group2814/class_level_note_unaffected` | `group2814/class_level_note_unaffected.puml` | Regression case for Class Level Note Unaffected. | SVG | — |
| T26 — Group2814 | `group2814/field_and_method_note` | `group2814/field_and_method_note.puml` | Regression case for Field And Method Note. | SVG | — |
| T26 — Group2814 | `group2814/reported_case` | `group2814/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T26 — Group2814 | `group2814/reversed_order` | `group2814/reversed_order.puml` | Regression case for Reversed Order. | SVG | — |
| T26 — Group2814 | `group2814/stereotype_colors` | `group2814/stereotype_colors.puml` | Regression case for Stereotype Colors. | SVG | — |
| T26 — Group2814 | `group2814/three_members` | `group2814/three_members.puml` | Regression case for Three Members. | SVG | — |
| T27 — Group2834 | `group2834/nested_groups_and_notes` | `group2834/nested_groups_and_notes.puml` | Regression case for Nested Groups And Notes. | SVG | — |
| T27 — Group2834 | `group2834/reported_case` | `group2834/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T28 — Group2846 | `group2846/bug` | `group2846/bug.puml` | Regression case for Bug. | SVG | — |
| T28 — Group2846 | `group2846/correct_code` | `group2846/correct_code.puml` | Regression case for Correct Code. | SVG | — |
| T28 — Group2846 | `group2846/dollar_sign_code` | `group2846/dollar_sign_code.puml` | (2 entities) | SVG | — |
| T29 — Group2882 | `group2882/open_droplist_overlaps_following_row` | `group2882/open_droplist_overlaps_following_row.puml` | (Salt) | SVG | — |
| T29 — Group2882 | `group2882/open_droplist_wide_item` | `group2882/open_droplist_wide_item.puml` | (Salt) | SVG | — |
| T29 — Group2882 | `group2882/reported_example` | `group2882/reported_example.puml` | (Salt) | SVG | — |
| T30 — Group2883 | `group2883/left_right_over_parallel` | `group2883/left_right_over_parallel.puml` | (2 participants) | SVG | — |
| T30 — Group2883 | `group2883/message_and_parallel_notes` | `group2883/message_and_parallel_notes.puml` | (4 participants) | SVG | — |
| T30 — Group2883 | `group2883/mixed_same_and_different_participant_parallel_notes` | `group2883/mixed_same_and_different_participant_parallel_notes.puml` | (3 participants) | SVG | — |
| T30 — Group2883 | `group2883/reported_example` | `group2883/reported_example.puml` | (4 participants) | SVG | — |
| T30 — Group2883 | `group2883/same_participant_parallel_notes_stack` | `group2883/same_participant_parallel_notes_stack.puml` | (2 participants) | SVG | — |
| T31 — Group2896 | `group2896/import_zip_include` | `group2896/import_zip_include.puml` | (2 participants) | SVG | — |
| T31 — Group2896 | `group2896/include_before_import` | `group2896/include_before_import.puml` | Regression case for Include Before Import. (expected status 400) | — | — |
| T31 — Group2896 | `group2896/included_file_has_startuml` | `group2896/included_file_has_startuml.puml` | (2 participants) | SVG | — |
| T31 — Group2896 | `group2896/includesub_from_zip` | `group2896/includesub_from_zip.puml` | (2 participants) | SVG | — |
| T31 — Group2896 | `group2896/missing_entry` | `group2896/missing_entry.puml` | Regression case for Missing Entry. (expected status 400) | — | — |
| T31 — Group2896 | `group2896/nested_relative_include` | `group2896/nested_relative_include.puml` | (4 participants) | SVG | — |
| T31 — Group2896 | `group2896/root_relative_from_nested` | `group2896/root_relative_from_nested.puml` | (2 participants) | SVG | — |
| T32 — Group2903 | `group2903/left_to_right` | `group2903/left_to_right.puml` | Regression case for Left To Right. | SVG | — |
| T32 — Group2903 | `group2903/nodesep_ranksep` | `group2903/nodesep_ranksep.puml` | Regression case for Nodesep Ranksep. | SVG | — |
| T32 — Group2903 | `group2903/reported_case` | `group2903/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T32 — Group2903 | `group2903/two_association_classes` | `group2903/two_association_classes.puml` | Regression case for Two Association Classes. | SVG | — |
| T32 — Group2903 | `group2903/without_association_class` | `group2903/without_association_class.puml` | Regression case for Without Association Class. | SVG | — |
| T33 — Group2904 | `group2904/all_visibilities` | `group2904/all_visibilities.puml` | Regression case for All Visibilities. | SVG | — |
| T33 — Group2904 | `group2904/diamond_at_tail` | `group2904/diamond_at_tail.puml` | Regression case for Diamond At Tail. | SVG | — |
| T33 — Group2904 | `group2904/icon_size_zero` | `group2904/icon_size_zero.puml` | Regression case for Icon Size Zero. | SVG | — |
| T33 — Group2904 | `group2904/left_to_right` | `group2904/left_to_right.puml` | Regression case for Left To Right. | SVG | — |
| T33 — Group2904 | `group2904/reported_case` | `group2904/reported_case.puml` | Regression case for Reported Case. | SVG | — |
| T33 — Group2904 | `group2904/role_tail_only` | `group2904/role_tail_only.puml` | Regression case for Role Tail Only. | SVG | — |
| T33 — Group2904 | `group2904/role_without_visibility` | `group2904/role_without_visibility.puml` | Regression case for Role Without Visibility. | SVG | — |
| T34 — Group2917 | `group2917/smetana_hide_class` | `group2917/smetana_hide_class.puml` | (3 entities) | SVG | — |
| T34 — Group2917 | `group2917/smetana_hide_state_node_label` | `group2917/smetana_hide_state_node_label.puml` | (5 entities) | SVG | — |
| T34 — Group2917 | `group2917/smetana_hide_state_plain_edges` | `group2917/smetana_hide_state_plain_edges.puml` | (3 entities) | SVG | — |
| T35 — Group2935 | `group2935/create_destroy` | `group2935/create_destroy.puml` | (3 participants) | SVG | — |
| T35 — Group2935 | `group2935/exo_messages` | `group2935/exo_messages.puml` | (2 participants) | SVG | — |
| T35 — Group2935 | `group2935/issue_example` | `group2935/issue_example.puml` | (2 participants) | SVG | — |
| T35 — Group2935 | `group2935/note_and_group` | `group2935/note_and_group.puml` | (3 participants) | SVG | — |
| T35 — Group2935 | `group2935/self_message` | `group2935/self_message.puml` | (2 participants) | SVG | — |
| T36 — Group2936 | `group2936/dark_theme_stereotype` | `group2936/dark_theme_stereotype.puml` | (2 entities) | SVG | — |
| T36 — Group2936 | `group2936/generic_dark_theme` | `group2936/generic_dark_theme.puml` | (1 entities) | SVG | — |
| T36 — Group2936 | `group2936/light_theme_nested_package` | `group2936/light_theme_nested_package.puml` | (2 entities) | SVG | — |
| T36 — Group2936 | `group2936/skinparam_stereotype_font` | `group2936/skinparam_stereotype_font.puml` | (1 entities) | SVG | — |
| T36 — Group2936 | `group2936/skinparam_stereotype_per_stereotype` | `group2936/skinparam_stereotype_per_stereotype.puml` | (2 entities) | SVG | — |
| T36 — Group2936 | `group2936/style_class_stereotype_size` | `group2936/style_class_stereotype_size.puml` | (1 entities) | SVG | — |
| T36 — Group2936 | `group2936/style_stereotype_color` | `group2936/style_stereotype_color.puml` | (2 entities) | SVG | — |
| T37 — Group2937 | `group2937/self_note_left_then_right` | `group2937/self_note_left_then_right.puml` | Regression case for Self Note Left Then Right. | SVG | — |
| T37 — Group2937 | `group2937/self_note_left_twice` | `group2937/self_note_left_twice.puml` | Regression case for Self Note Left Twice. | SVG | — |
| T37 — Group2937 | `group2937/self_note_right_then_left` | `group2937/self_note_right_then_left.puml` | Regression case for Self Note Right Then Left. | SVG | — |
| T37 — Group2937 | `group2937/self_note_right_twice` | `group2937/self_note_right_twice.puml` | Regression case for Self Note Right Twice. | SVG | — |
| T37 — Group2937 | `group2937/two_participants_note_right_then_left` | `group2937/two_participants_note_right_then_left.puml` | Regression case for Two Participants Note Right Then Left. | SVG | — |
| T38 — Group2938 | `group2938/dot_separator` | `group2938/dot_separator.puml` | (2 entities) | SVG | — |
| T38 — Group2938 | `group2938/double_backslash_separator` | `group2938/double_backslash_separator.puml` | (2 entities) | SVG | — |
| T38 — Group2938 | `group2938/intermediate_packages` | `group2938/intermediate_packages.puml` | (1 entities) | SVG | — |
| T38 — Group2938 | `group2938/issue_example` | `group2938/issue_example.puml` | (1 entities) | SVG | — |
| T38 — Group2938 | `group2938/keyword_namespaceseparator` | `group2938/keyword_namespaceseparator.puml` | (2 entities) | SVG | — |
| T38 — Group2938 | `group2938/namespace_block` | `group2938/namespace_block.puml` | (2 entities) | SVG | — |
| T38 — Group2938 | `group2938/nested_links` | `group2938/nested_links.puml` | (3 entities) | SVG | — |
| T38 — Group2938 | `group2938/object_diagram` | `group2938/object_diagram.puml` | (2 entities) | SVG | — |
| T38 — Group2938 | `group2938/stereotype_and_note` | `group2938/stereotype_and_note.puml` | (2 entities) | SVG | — |
| T39 — Group2941 | `group2941/inline_color_with_legend` | `group2941/inline_color_with_legend.puml` | Chart Diagram | SVG | — |
| T39 — Group2941 | `group2941/issue_inline_color` | `group2941/issue_inline_color.puml` | Chart Diagram | SVG | — |
| T39 — Group2941 | `group2941/issue_theme` | `group2941/issue_theme.puml` | Chart Diagram | SVG | — |
| T39 — Group2941 | `group2941/style_line_color` | `group2941/style_line_color.puml` | Chart Diagram | SVG | — |
| T39 — Group2941 | `group2941/style_stereotype_and_inline_color` | `group2941/style_stereotype_and_inline_color.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/color_v2_and_labels` | `group2944/color_v2_and_labels.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/coordinate_pairs` | `group2944/coordinate_pairs.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/coordinate_pairs_repeated_x` | `group2944/coordinate_pairs_repeated_x.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/coordinate_pairs_x_not_increasing` | `group2944/coordinate_pairs_x_not_increasing.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/issue_example` | `group2944/issue_example.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/missing_value_bridged` | `group2944/missing_value_bridged.puml` | Chart Diagram | SVG | — |
| T40 — Group2944 | `group2944/two_points_across_a_gap` | `group2944/two_points_across_a_gap.puml` | Chart Diagram | SVG | — |
| T41 — Group2950 | `group2950/connect_and_interpolate` | `group2950/connect_and_interpolate.puml` | Chart Diagram | SVG | — |
| T41 — Group2950 | `group2950/default_thickness` | `group2950/default_thickness.puml` | Chart Diagram | SVG | — |
| T41 — Group2950 | `group2950/global_line_style` | `group2950/global_line_style.puml` | Chart Diagram | SVG | — |
| T41 — Group2950 | `group2950/issue_example` | `group2950/issue_example.puml` | Chart Diagram | SVG | — |
| T42 — Group2972 | `group2972/index_inline_color` | `group2972/index_inline_color.puml` | Chart Diagram | SVG | — |
| T42 — Group2972 | `group2972/style_font_color` | `group2972/style_font_color.puml` | Chart Diagram | SVG | — |
| T43 — Group2987 | `group2987/constraint_arrowhead_order` | `group2987/constraint_arrowhead_order.puml` | (Timing Diagram) | SVG | — |
| T43 — Group2987 | `group2987/constraint_arrowhead_signal_types` | `group2987/constraint_arrowhead_signal_types.puml` | (Timing Diagram) | SVG | — |
| T44 — Group2995 | `group2995/empty_package_maximum_width` | `group2995/empty_package_maximum_width.puml` | (0 entities) | SVG | — |
| T44 — Group2995 | `group2995/package_maximum_width` | `group2995/package_maximum_width.puml` | (1 entities) | SVG | — |
| T44 — Group2995 | `group2995/skinparam_wrap_width` | `group2995/skinparam_wrap_width.puml` | (1 entities) | SVG | — |
| T45 — Group2997 | `group2997/skinparam_shadowing_false` | `group2997/skinparam_shadowing_false.puml` | Regression case for Skinparam Shadowing False. | SVG | — |
| T45 — Group2997 | `group2997/skinparam_shadowing_true` | `group2997/skinparam_shadowing_true.puml` | Regression case for Skinparam Shadowing True. | SVG | — |
| T45 — Group2997 | `group2997/style_error_brace_without_selector` | `group2997/style_error_brace_without_selector.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_deep_in_block` | `group2997/style_error_deep_in_block.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_linethickness_abc` | `group2997/style_error_linethickness_abc.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_missing_value` | `group2997/style_error_missing_value.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_property_outside_block` | `group2997/style_error_property_outside_block.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_roundcorner_true` | `group2997/style_error_roundcorner_true.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_shadowing_two_dots` | `group2997/style_error_shadowing_two_dots.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_unclosed_style` | `group2997/style_error_unclosed_style.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_unclosed_style_class` | `group2997/style_error_unclosed_style_class.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_error_unclosed_style_typo` | `group2997/style_error_unclosed_style_typo.puml` | (Error) (expected status 400) | — | — |
| T45 — Group2997 | `group2997/style_linethickness_with_unit_and_dot` | `group2997/style_linethickness_with_unit_and_dot.puml` | Regression case for Style Linethickness With Unit And Dot. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_0` | `group2997/style_shadowing_0.puml` | Regression case for Style Shadowing 0. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_3` | `group2997/style_shadowing_3.puml` | Regression case for Style Shadowing 3. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_false` | `group2997/style_shadowing_false.puml` | Regression case for Style Shadowing False. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_no` | `group2997/style_shadowing_no.puml` | Regression case for Style Shadowing No. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_true` | `group2997/style_shadowing_true.puml` | Regression case for Style Shadowing True. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_true_uppercase` | `group2997/style_shadowing_true_uppercase.puml` | Regression case for Style Shadowing True Uppercase. | SVG | — |
| T45 — Group2997 | `group2997/style_shadowing_yes` | `group2997/style_shadowing_yes.puml` | Regression case for Style Shadowing Yes. | SVG | — |
| T45 — Group2997 | `group2997/style_tolerated_extra_brace` | `group2997/style_tolerated_extra_brace.puml` | Regression case for Style Tolerated Extra Brace. | SVG | — |
| T45 — Group2997 | `group2997/style_tolerated_unclosed_block` | `group2997/style_tolerated_unclosed_block.puml` | Regression case for Style Tolerated Unclosed Block. | SVG | — |
| T45 — Group2997 | `group2997/style_tolerated_unknown_property` | `group2997/style_tolerated_unknown_property.puml` | Regression case for Style Tolerated Unknown Property. | SVG | — |
| T45 — Group2997 | `group2997/style_tolerated_unknown_selector` | `group2997/style_tolerated_unknown_selector.puml` | Regression case for Style Tolerated Unknown Selector. | SVG | — |
| T46 — Group3015 | `group3015/mono_line_arrow_plain` | `group3015/mono_line_arrow_plain.puml` | Regression case for Mono Line Arrow Plain. | SVG | — |
| T46 — Group3015 | `group3015/mono_line_arrow_theme` | `group3015/mono_line_arrow_theme.puml` | Regression case for Mono Line Arrow Theme. | SVG | — |
| T46 — Group3015 | `group3015/mono_line_arrow_variable` | `group3015/mono_line_arrow_variable.puml` | Regression case for Mono Line Arrow Variable. | SVG | — |
| T46 — Group3015 | `group3015/mono_line_note_theme` | `group3015/mono_line_note_theme.puml` | Regression case for Mono Line Note Theme. | SVG | — |
| T46 — Group3015 | `group3015/multi_line_note_theme` | `group3015/multi_line_note_theme.puml` | Regression case for Multi Line Note Theme. | SVG | — |
| T47 — Group3019 | `group3019/forward_message_note_over_target` | `group3019/forward_message_note_over_target.puml` | (2 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_first_then_reversed_message` | `group3019/note_first_then_reversed_message.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_left_of_end_of_note_over_two_participants` | `group3019/note_left_of_end_of_note_over_two_participants.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_left_of_end_of_wider_note_over_two_participants` | `group3019/note_left_of_end_of_wider_note_over_two_participants.puml` | (4 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_over_two_participants_then_note_it_covers` | `group3019/note_over_two_participants_then_note_it_covers.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_over_two_participants_written_left_first` | `group3019/note_over_two_participants_written_left_first.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/note_then_note_over_two_participants_covering_it` | `group3019/note_then_note_over_two_participants_covering_it.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/reversed_message_note_left_of_middle` | `group3019/reversed_message_note_left_of_middle.puml` | (3 participants) | SVG | — |
| T47 — Group3019 | `group3019/reversed_message_note_left_of_target` | `group3019/reversed_message_note_left_of_target.puml` | (2 participants) | SVG | — |
| T47 — Group3019 | `group3019/reversed_message_note_over_target` | `group3019/reversed_message_note_over_target.puml` | (2 participants) | SVG | — |
| T48 — Group3022 | `group3022/reversed_message_note_over_two_participants` | `group3022/reversed_message_note_over_two_participants.puml` | (3 participants) | SVG | — |
| T49 — Group3028 | `group3028/break_close_events` | `group3028/break_close_events.puml` | (Timing Diagram) | SVG | — |
| T49 — Group3028 | `group3028/close_events` | `group3028/close_events.puml` | (Timing Diagram) | SVG | — |
| T49 — Group3028 | `group3028/manual_axis_codes` | `group3028/manual_axis_codes.puml` | (Timing Diagram) | SVG | — |
| T49 — Group3028 | `group3028/neighbours_fit` | `group3028/neighbours_fit.puml` | (Timing Diagram) | SVG | — |
| T49 — Group3028 | `group3028/overflow_without_neighbour` | `group3028/overflow_without_neighbour.puml` | (Timing Diagram) | SVG | — |
| T49 — Group3028 | `group3028/rectangle_close_events` | `group3028/rectangle_close_events.puml` | (Timing Diagram) | SVG | — |
| T50 — Group3030 | `group3030/annotation_y_infinity` | `group3030/annotation_y_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/area_stack_overflow` | `group3030/area_stack_overflow.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/bar_infinity` | `group3030/bar_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/bar_minus_infinity` | `group3030/bar_minus_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/bar_nan` | `group3030/bar_nan.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/bar_overflow` | `group3030/bar_overflow.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/extreme_negative_value` | `group3030/extreme_negative_value.puml` | Chart Diagram | SVG | — |
| T50 — Group3030 | `group3030/fixed_v_axis_nan` | `group3030/fixed_v_axis_nan.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/line_infinity` | `group3030/line_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/pie_infinity` | `group3030/pie_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/radar_infinity` | `group3030/radar_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/scatter_pair_infinity` | `group3030/scatter_pair_infinity.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/smallest_value` | `group3030/smallest_value.puml` | Chart Diagram | SVG | — |
| T50 — Group3030 | `group3030/spread_overflow` | `group3030/spread_overflow.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/stacked_overflow` | `group3030/stacked_overflow.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/stacked_overflow_fixed_axis` | `group3030/stacked_overflow_fixed_axis.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/v_axis_overflow` | `group3030/v_axis_overflow.puml` | (Error) (expected status 400) | — | — |
| T50 — Group3030 | `group3030/valid_bar` | `group3030/valid_bar.puml` | Chart Diagram | SVG | — |
| T51 — Group3031 | `group3031/empty_h_axis_horizontal` | `group3031/empty_h_axis_horizontal.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/empty_v2_axis` | `group3031/empty_v2_axis.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/empty_v_axis_line` | `group3031/empty_v_axis_line.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/empty_v_axis_spacing` | `group3031/empty_v_axis_spacing.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/reversed_h_axis_horizontal` | `group3031/reversed_h_axis_horizontal.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/reversed_h_axis_pairs` | `group3031/reversed_h_axis_pairs.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/reversed_v_axis` | `group3031/reversed_v_axis.puml` | (Error) (expected status 400) | — | — |
| T51 — Group3031 | `group3031/valid_h_axis_horizontal` | `group3031/valid_h_axis_horizontal.puml` | Chart Diagram | SVG | — |
| T51 — Group3031 | `group3031/valid_v_axis` | `group3031/valid_v_axis.puml` | Chart Diagram | SVG | — |
| T52 — Group712 | `group712/empty_list_item` | `group712/empty_list_item.puml` | Regression case for Empty List Item. | SVG | — |
| T52 — Group712 | `group712/list_item_key_without_value` | `group712/list_item_key_without_value.puml` | Regression case for List Item Key Without Value. | SVG | — |
| T53 — JSON | `json/style-highlight-with-style-tags` | `json/style-highlight-with-style-tags.puml` | Regression case for Style Highlight With Style Tags. | SVG | — |
| T54 — Mindmap | `mindmap/mindmap-boxless-and-leaf-variants` | `mindmap/mindmap-boxless-and-leaf-variants.puml` | Regression case for Mindmap Boxless And Leaf Variants. | SVG | — |
| T54 — Mindmap | `mindmap/mindmap-deep-ancestor-cascade-with-stereotype` | `mindmap/mindmap-deep-ancestor-cascade-with-stereotype.puml` | Regression case for Mindmap Deep Ancestor Cascade With Stereotype. | SVG | — |
| T54 — Mindmap | `mindmap/mindmap-double-tab-indented-items` | `mindmap/mindmap-double-tab-indented-items.puml` | Regression case for Mindmap Double Tab Indented Items. | SVG | — |
| T54 — Mindmap | `mindmap/mindmap-tab-indented-items` | `mindmap/mindmap-tab-indented-items.puml` | Regression case for Mindmap Tab Indented Items. | SVG | — |
| T55 — Note Across Group | `note_across_group/message_after_group` | `note_across_group/message_after_group.puml` | (3 participants) | SVG | — |
| T55 — Note Across Group | `note_across_group/nested_group` | `note_across_group/nested_group.puml` | (3 participants) | SVG | — |
| T55 — Note Across Group | `note_across_group/participant_declared_after_group` | `note_across_group/participant_declared_after_group.puml` | (3 participants) | SVG | — |
| T55 — Note Across Group | `note_across_group/reported` | `note_across_group/reported.puml` | (3 participants) | SVG | — |
| T55 — Note Across Group | `note_across_group/two_notes_across` | `note_across_group/two_notes_across.puml` | (3 participants) | SVG | — |
| T56 — Object Stereotype Style | `object_stereotype_style/skinparam` | `object_stereotype_style/skinparam.puml` | Regression case for Skinparam. | SVG | — |
| T56 — Object Stereotype Style | `object_stereotype_style/style` | `object_stereotype_style/style.puml` | Regression case for Style. | SVG | — |
| T57 — Simple | `simple/A0004` | `simple/A0004.puml` | (12 activities) | SVG | — |
| T57 — Simple | `simple/A0005` | `simple/A0005.puml` | (2 entities) | SVG | — |
| T57 — Simple | `simple/ComponentExtraArrows_0001` | `simple/ComponentExtraArrows_0001.puml` | (4 entities) | SVG | — |
| T57 — Simple | `simple/NamespaceSeparatorColon001` | `simple/NamespaceSeparatorColon001.puml` | (1 entities) | SVG | — |
| T57 — Simple | `simple/QualifiedAssoc001` | `simple/QualifiedAssoc001.puml` | (9 entities) | SVG | — |
| T57 — Simple | `simple/QualifiedAssoc002` | `simple/QualifiedAssoc002.puml` | (4 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaArrowHeadColor001` | `simple/SmetanaArrowHeadColor001.puml` | (3 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaArrowHeadColor002` | `simple/SmetanaArrowHeadColor002.puml` | (3 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho001` | `simple/SmetanaOrtho001.puml` | (3 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho002` | `simple/SmetanaOrtho002.puml` | (2 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho003` | `simple/SmetanaOrtho003.puml` | (2 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho004` | `simple/SmetanaOrtho004.puml` | (2 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho005` | `simple/SmetanaOrtho005.puml` | (8 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho006` | `simple/SmetanaOrtho006.puml` | (6 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho007` | `simple/SmetanaOrtho007.puml` | (3 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho008` | `simple/SmetanaOrtho008.puml` | (3 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho009` | `simple/SmetanaOrtho009.puml` | (6 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho010` | `simple/SmetanaOrtho010.puml` | (5 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho011` | `simple/SmetanaOrtho011.puml` | (9 entities) | SVG | — |
| T57 — Simple | `simple/SmetanaOrtho012` | `simple/SmetanaOrtho012.puml` | (6 entities) | SVG | — |
| T58 — Smetana Input Order | `smetana-input-order/empty_package_after_leaves_in_cluster` | `smetana-input-order/empty_package_after_leaves_in_cluster.puml` | Regression case for Empty Package After Leaves In Cluster. | SVG | — |
| T58 — Smetana Input Order | `smetana-input-order/empty_package_before_root_entities` | `smetana-input-order/empty_package_before_root_entities.puml` | Regression case for Empty Package Before Root Entities. | SVG | — |
| T58 — Smetana Input Order | `smetana-input-order/hidden_left_chain_in_nested_components` | `smetana-input-order/hidden_left_chain_in_nested_components.puml` | Regression case for Hidden Left Chain In Nested Components. | SVG | — |
| T58 — Smetana Input Order | `smetana-input-order/packed_group_keeps_its_position` | `smetana-input-order/packed_group_keeps_its_position.puml` | Regression case for Packed Group Keeps Its Position. | SVG | — |
| T59 — Stereogroup | `stereogroup/inline-semicolon-property-list` | `stereogroup/inline-semicolon-property-list.puml` | Regression case for Inline Semicolon Property List. | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-all-show-one-stereotype` | `stereotype/seq-hide-all-show-one-stereotype.puml` | (2 participants) | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-all-stereotypes` | `stereotype/seq-hide-all-stereotypes.puml` | (2 participants) | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-one-label-of-several` | `stereotype/seq-hide-one-label-of-several.puml` | (2 participants) | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-one-stereotype` | `stereotype/seq-hide-one-stereotype.puml` | (2 participants) | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-stereotype-of-one-participant` | `stereotype/seq-hide-stereotype-of-one-participant.puml` | (2 participants) | SVG | — |
| T60 — Stereotype | `stereotype/seq-hide-then-show-same-stereotype` | `stereotype/seq-hide-then-show-same-stereotype.puml` | (1 participants) | SVG | — |
| T60 — Stereotype | `stereotype/stereotype-selector-with-embedded-space` | `stereotype/stereotype-selector-with-embedded-space.puml` | Regression case for Stereotype Selector With Embedded Space. | SVG | — |
| T61 — SVG | `svg/SVG0001` | `svg/SVG0001.puml` | (8 participants) | SVG | — |
| T61 — SVG | `svg/SVG0002` | `svg/SVG0002.puml` | (8 participants) | SVG | — |
| T61 — SVG | `svg/SVG0003` | `svg/SVG0003.puml` | (16 participants) | SVG | — |
| T62 — Warnings | `warnings/activity_color` | `warnings/activity_color.puml` | Regression case for Activity Color. | SVG | — |
| T62 — Warnings | `warnings/activity_stereotype_before_colon` | `warnings/activity_stereotype_before_colon.puml` | Regression case for Activity Stereotype Before Colon. | SVG | — |
| T62 — Warnings | `warnings/end_group` | `warnings/end_group.puml` | Regression case for End Group. | SVG | — |
| T62 — Warnings | `warnings/gantt_labels` | `warnings/gantt_labels.puml` | Regression case for Gantt Labels. | SVG | — |
| T62 — Warnings | `warnings/note_top_after_group` | `warnings/note_top_after_group.puml` | Regression case for Note Top After Group. | SVG | — |
| T62 — Warnings | `warnings/note_top_on_ref` | `warnings/note_top_on_ref.puml` | Regression case for Note Top On Ref. | SVG | — |
| T62 — Warnings | `warnings/option_novalue` | `warnings/option_novalue.puml` | Regression case for Option Novalue. | SVG | — |
| T62 — Warnings | `warnings/option_unknown` | `warnings/option_unknown.puml` | Regression case for Option Unknown. | SVG | — |
| T62 — Warnings | `warnings/partition_no_bracket` | `warnings/partition_no_bracket.puml` | Regression case for Partition No Bracket. | SVG | — |
| T62 — Warnings | `warnings/repeat_color` | `warnings/repeat_color.puml` | Regression case for Repeat Color. | SVG | — |
| T62 — Warnings | `warnings/repeat_label_color` | `warnings/repeat_label_color.puml` | Regression case for Repeat Label Color. | SVG | — |
| T62 — Warnings | `warnings/skinparam_handwritten` | `warnings/skinparam_handwritten.puml` | Regression case for Skinparam Handwritten. | SVG | — |
| T62 — Warnings | `warnings/skinparam_participantpadding` | `warnings/skinparam_participantpadding.puml` | Regression case for Skinparam Participantpadding. | SVG | — |
| T62 — Warnings | `warnings/wbs_old_order` | `warnings/wbs_old_order.puml` | Regression case for WBS Old Order. | SVG | — |
| T63 — WBS | `wbs/star-and-plain-same-stereotype` | `wbs/star-and-plain-same-stereotype.puml` | Regression case for Star And Plain Same Stereotype. | SVG | — |
| T63 — WBS | `wbs/wbs-boxless-and-leaf-variants` | `wbs/wbs-boxless-and-leaf-variants.puml` | Regression case for WBS Boxless And Leaf Variants. | SVG | — |
| T63 — WBS | `wbs/wbs-deep-ancestor-cascade-with-stereotype` | `wbs/wbs-deep-ancestor-cascade-with-stereotype.puml` | Regression case for WBS Deep Ancestor Cascade With Stereotype. | SVG | — |
| T63 — WBS | `wbs/wbs-space-tab-indented-items` | `wbs/wbs-space-tab-indented-items.puml` | Regression case for WBS Space Tab Indented Items. | SVG | — |
| T63 — WBS | `wbs/wbs-tab-indented-items` | `wbs/wbs-tab-indented-items.puml` | Regression case for WBS Tab Indented Items. | SVG | — |
| T64 — YAML | `yaml/theme-with-empty-style-block` | `yaml/theme-with-empty-style-block.puml` | Regression case for Theme With Empty Style Block. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
