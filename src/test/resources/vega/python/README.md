# Python diagram fixtures — Vega test plan

## Objective

Provide requirement-based non-regression tests for the python-related language and diagram fixtures, grouped by the behavior under test.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Basic | 7 |
| T02 | Blocks | 21 |
| T03 | Classes | 25 |
| T04 | Classify | 14 |
| T05 | Color | 7 |
| T06 | Datetime | 6 |
| T07 | Errors | 20 |
| T08 | Gutter | 15 |
| T09 | Interpolation | 28 |
| T10 | Language | 18 |
| T11 | Legacy | 24 |
| T12 | Macro | 33 |
| T13 | Metadata | 11 |
| T14 | Puml | 50 |
| T15 | Recipes | 1 |
| T16 | Time | 8 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Basic | `basic/python_basic` | `basic/python_basic.puml` | Regression case for Python Basic. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_basic2` | `basic/python_basic2.puml` | Regression case for Python Basic2. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_classify` | `basic/python_classify.puml` | Regression case for Python Classify. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_classify2` | `basic/python_classify2.puml` | Regression case for Python Classify2. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_emit` | `basic/python_emit.puml` | Regression case for Python Emit. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_puml` | `basic/python_puml.puml` | Regression case for Python Puml. | SVG, preprocessor output | — |
| T01 — Basic | `basic/python_puml2` | `basic/python_puml2.puml` | Regression case for Python Puml2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/bang_inside_string` | `blocks/bang_inside_string.puml` | Regression case for Bang Inside String. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/bang_inside_string2` | `blocks/bang_inside_string2.puml` | Regression case for Bang Inside String2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/basic` | `blocks/basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/basic2` | `blocks/basic2.puml` | Regression case for Basic2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/decorator` | `blocks/decorator.puml` | Regression case for Decorator. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/def_then_used_by_gutter_line` | `blocks/def_then_used_by_gutter_line.puml` | Regression case for Def Then Used By Gutter Line. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/def_then_used_by_gutter_line2` | `blocks/def_then_used_by_gutter_line2.puml` | Regression case for Def Then Used By Gutter Line2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/endpy_without_python` | `blocks/endpy_without_python.puml` | (Error) (expected status 400) | — | — |
| T02 — Blocks | `blocks/hash_comment` | `blocks/hash_comment.puml` | Regression case for Hash Comment. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/hash_comment2` | `blocks/hash_comment2.puml` | Regression case for Hash Comment2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/indented_directives` | `blocks/indented_directives.puml` | Regression case for Indented Directives. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/indented_directives2` | `blocks/indented_directives2.puml` | Regression case for Indented Directives2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/legacy_not_applied_inside` | `blocks/legacy_not_applied_inside.puml` | Regression case for Legacy Not Applied Inside. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/legacy_not_applied_inside2` | `blocks/legacy_not_applied_inside2.puml` | Regression case for Legacy Not Applied Inside2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/quote_is_python_string` | `blocks/quote_is_python_string.puml` | Regression case for Quote Is Python String. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/quote_is_python_string2` | `blocks/quote_is_python_string2.puml` | Regression case for Quote Is Python String2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/state_shared_between_chunks` | `blocks/state_shared_between_chunks.puml` | Regression case for State Shared Between Chunks. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/state_shared_between_chunks2` | `blocks/state_shared_between_chunks2.puml` | Regression case for State Shared Between Chunks2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/two_blocks` | `blocks/two_blocks.puml` | Regression case for Two Blocks. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/two_blocks2` | `blocks/two_blocks2.puml` | Regression case for Two Blocks2. | SVG, preprocessor output | — |
| T02 — Blocks | `blocks/unterminated` | `blocks/unterminated.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `classes/bound_method_kept` | `classes/bound_method_kept.puml` | Regression case for Bound Method Kept. | SVG, preprocessor output | — |
| T03 — Classes | `classes/class_attribute_counter` | `classes/class_attribute_counter.puml` | Regression case for Class Attribute Counter. | SVG, preprocessor output | — |
| T03 — Classes | `classes/class_built_in_a_function` | `classes/class_built_in_a_function.puml` | Regression case for Class Built In A Function. | SVG, preprocessor output | — |
| T03 — Classes | `classes/class_in_a_python_block` | `classes/class_in_a_python_block.puml` | Regression case for Class In A Python Block. | SVG, preprocessor output | — |
| T03 — Classes | `classes/default_and_keyword_arguments` | `classes/default_and_keyword_arguments.puml` | Regression case for Default And Keyword Arguments. | SVG, preprocessor output | — |
| T03 — Classes | `classes/exception_hierarchy` | `classes/exception_hierarchy.puml` | Regression case for Exception Hierarchy. | SVG, preprocessor output | — |
| T03 — Classes | `classes/fluent_builder` | `classes/fluent_builder.puml` | Regression case for Fluent Builder. | SVG, preprocessor output | — |
| T03 — Classes | `classes/inheritance_and_override` | `classes/inheritance_and_override.puml` | Regression case for Inheritance And Override. | SVG, preprocessor output | — |
| T03 — Classes | `classes/instance_repr_has_no_address` | `classes/instance_repr_has_no_address.puml` | Regression case for Instance Repr Has No Address. | SVG, preprocessor output | — |
| T03 — Classes | `classes/instances_in_a_loop` | `classes/instances_in_a_loop.puml` | Regression case for Instances In A Loop. | SVG, preprocessor output | — |
| T03 — Classes | `classes/isinstance_dispatch` | `classes/isinstance_dispatch.puml` | Regression case for Isinstance Dispatch. | SVG, preprocessor output | — |
| T03 — Classes | `classes/method_returns_text` | `classes/method_returns_text.puml` | Regression case for Method Returns Text. | SVG, preprocessor output | — |
| T03 — Classes | `classes/method_with_text_lines` | `classes/method_with_text_lines.puml` | Regression case for Method With Text Lines. | SVG, preprocessor output | — |
| T03 — Classes | `classes/nested_class` | `classes/nested_class.puml` | Regression case for Nested Class. | SVG, preprocessor output | — |
| T03 — Classes | `classes/ordering_sorts_objects` | `classes/ordering_sorts_objects.puml` | the participants come in the order of the objects (preproc) | SVG, preprocessor output | — |
| T03 — Classes | `classes/private_attribute` | `classes/private_attribute.puml` | Regression case for Private Attribute. | SVG, preprocessor output | — |
| T03 — Classes | `classes/sorted_by_attribute` | `classes/sorted_by_attribute.puml` | Regression case for Sorted By Attribute. | SVG, preprocessor output | — |
| T03 — Classes | `classes/str_and_repr_in_text` | `classes/str_and_repr_in_text.puml` | the text of an object is its __str__, and its __repr__ in a list (preproc) | SVG, preprocessor output | — |
| T03 — Classes | `classes/subclassing_list_is_rejected` | `classes/subclassing_list_is_rejected.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `classes/super_is_rejected` | `classes/super_is_rejected.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `classes/text_line_in_class_body` | `classes/text_line_in_class_body.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `classes/type_and_name` | `classes/type_and_name.puml` | Regression case for Type And Name. | SVG, preprocessor output | — |
| T03 — Classes | `classes/uncaught_user_exception` | `classes/uncaught_user_exception.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `classes/user_exception_caught` | `classes/user_exception_caught.puml` | Regression case for User Exception Caught. | SVG, preprocessor output | — |
| T03 — Classes | `classes/with_a_macro` | `classes/with_a_macro.puml` | Regression case for With A Macro. | SVG, preprocessor output | — |
| T04 — Classify | `classify/attribute_call` | `classify/attribute_call.puml` | Regression case for Attribute Call. | SVG, preprocessor output | — |
| T04 — Classify | `classify/attribute_call2` | `classify/attribute_call2.puml` | Regression case for Attribute Call2. | SVG, preprocessor output | — |
| T04 — Classify | `classify/augmented_assignments` | `classify/augmented_assignments.puml` | Regression case for Augmented Assignments. | SVG, preprocessor output | — |
| T04 — Classify | `classify/augmented_assignments2` | `classify/augmented_assignments2.puml` | Regression case for Augmented Assignments2. | SVG, preprocessor output | — |
| T04 — Classify | `classify/bang_digit_parenthesis_bracket` | `classify/bang_digit_parenthesis_bracket.puml` | Regression case for Bang Digit Parenthesis Bracket. | SVG, preprocessor output | — |
| T04 — Classify | `classify/bang_escape_in_block` | `classify/bang_escape_in_block.puml` | Regression case for Bang Escape In Block. | SVG, preprocessor output | — |
| T04 — Classify | `classify/bang_escape_in_note` | `classify/bang_escape_in_note.puml` | Regression case for Bang Escape In Note. | SVG, preprocessor output | — |
| T04 — Classify | `classify/bang_escape_in_procedure` | `classify/bang_escape_in_procedure.puml` | Regression case for Bang Escape In Procedure. | SVG, preprocessor output | — |
| T04 — Classify | `classify/bang_word_in_note_is_python` | `classify/bang_word_in_note_is_python.puml` | (Error) (expected status 400) | — | — |
| T04 — Classify | `classify/directive_typo_is_python` | `classify/directive_typo_is_python.puml` | (Error) (expected status 400) | — | — |
| T04 — Classify | `classify/double_equal_is_not_assignment` | `classify/double_equal_is_not_assignment.puml` | Regression case for Double Equal Is Not Assignment. | SVG, preprocessor output | — |
| T04 — Classify | `classify/space_after_bang` | `classify/space_after_bang.puml` | (Error) (expected status 400) | — | — |
| T04 — Classify | `classify/subscript_assignment` | `classify/subscript_assignment.puml` | Regression case for Subscript Assignment. | SVG, preprocessor output | — |
| T04 — Classify | `classify/subscript_assignment2` | `classify/subscript_assignment2.puml` | Regression case for Subscript Assignment2. | SVG, preprocessor output | — |
| T05 — Color | `color/darken_lighten_same_as_legacy` | `color/darken_lighten_same_as_legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
| T05 — Color | `color/hsl_color_same_as_legacy` | `color/hsl_color_same_as_legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
| T05 — Color | `color/import_color` | `color/import_color.puml` | Regression case for Import Color. | SVG, preprocessor output | — |
| T05 — Color | `color/is_dark_is_light` | `color/is_dark_is_light.puml` | the legacy functions print 1 and 0, Python prints True and False (preproc) | SVG, preprocessor output | — |
| T05 — Color | `color/no_such_color` | `color/no_such_color.puml` | (Error) (expected status 400) | — | — |
| T05 — Color | `color/reverse_same_as_legacy` | `color/reverse_same_as_legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
| T05 — Color | `color/usable_in_a_function` | `color/usable_in_a_function.puml` | the colour of a participant follows the background (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `datetime/bad_date_is_an_error` | `datetime/bad_date_is_an_error.puml` | (Error) (expected status 400) | — | — |
| T06 — Datetime | `datetime/date_arithmetic` | `datetime/date_arithmetic.puml` | the arithmetic of CPython with the methods that exist, without operators (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `datetime/equality_and_dict_keys` | `datetime/equality_and_dict_keys.puml` | the dates are compared by value: ==, in, dict keys, sorted (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `datetime/iso_text` | `datetime/iso_text.puml` | a date read from text, and written back in other forms (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `datetime/native_class_rules` | `datetime/native_class_rules.puml` | the instances cannot be changed and the classes cannot be subclassed (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `datetime/now_is_a_datetime` | `datetime/now_is_a_datetime.puml` | the clock changes, so only the shape is checked; the time zone is UTC (preproc) | SVG, preprocessor output | — |
| T07 — Errors | `errors/endless_loop_is_stopped` | `errors/endless_loop_is_stopped.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/endless_loop_not_catchable` | `errors/endless_loop_not_catchable.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/endless_loop_not_catchable2` | `errors/endless_loop_not_catchable2.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/error_after_some_output` | `errors/error_after_some_output.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/error_after_some_output2` | `errors/error_after_some_output2.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/error_in_function_of_earlier_chunk` | `errors/error_in_function_of_earlier_chunk.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/if_without_colon_is_legacy` | `errors/if_without_colon_is_legacy.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/missing_colon_else` | `errors/missing_colon_else.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/missing_colon_for` | `errors/missing_colon_for.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/missing_colon_for_second_line` | `errors/missing_colon_for_second_line.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/missing_colon_if_unknown_function` | `errors/missing_colon_if_unknown_function.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/missing_colon_while_operator` | `errors/missing_colon_while_operator.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/no_hint_in_a_legacy_diagram` | `errors/no_hint_in_a_legacy_diagram.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/no_hint_when_not_python` | `errors/no_hint_when_not_python.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/python_error_in_included_file` | `errors/python_error_in_included_file.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/recursion_is_catchable` | `errors/recursion_is_catchable.puml` | Regression case for Recursion Is Catchable. | SVG, preprocessor output | — |
| T07 — Errors | `errors/recursion_is_catchable2` | `errors/recursion_is_catchable2.puml` | Regression case for Recursion Is Catchable2. | SVG, preprocessor output | — |
| T07 — Errors | `errors/runtime_error_line` | `errors/runtime_error_line.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/second_line_of_a_block` | `errors/second_line_of_a_block.puml` | (Error) (expected status 400) | — | — |
| T07 — Errors | `errors/syntax_error_line` | `errors/syntax_error_line.puml` | (Error) (expected status 400) | — | — |
| T08 — Gutter | `gutter/blank_line_in_block` | `gutter/blank_line_in_block.puml` | Regression case for Blank Line In Block. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/dedent_closes_block` | `gutter/dedent_closes_block.puml` | Regression case for Dedent Closes Block. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/function_returns_value` | `gutter/function_returns_value.puml` | Regression case for Function Returns Value. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/if_else_text` | `gutter/if_else_text.puml` | Regression case for If Else Text. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/loop_enumerate` | `gutter/loop_enumerate.puml` | Regression case for Loop Enumerate. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/loop_text` | `gutter/loop_text.puml` | Regression case for Loop Text. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/nested_loops` | `gutter/nested_loops.puml` | Regression case for Nested Loops. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/procedure_calls_procedure` | `gutter/procedure_calls_procedure.puml` | Regression case for Procedure Calls Procedure. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/procedure_emit_body` | `gutter/procedure_emit_body.puml` | Regression case for Procedure Emit Body. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/procedure_mixed` | `gutter/procedure_mixed.puml` | Regression case for Procedure Mixed. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/procedure_recursive` | `gutter/procedure_recursive.puml` | Regression case for Procedure Recursive. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/procedure_text_body` | `gutter/procedure_text_body.puml` | Regression case for Procedure Text Body. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/tab_indentation_rejected` | `gutter/tab_indentation_rejected.puml` | (Error) (expected status 400) | — | — |
| T08 — Gutter | `gutter/text_before_any_python` | `gutter/text_before_any_python.puml` | Regression case for Text Before Any Python. | SVG, preprocessor output | — |
| T08 — Gutter | `gutter/text_column0_is_top_level` | `gutter/text_column0_is_top_level.puml` | Regression case for Text Column0 Is Top Level. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/bool_none_float` | `interpolation/bool_none_float.puml` | Regression case for Bool None Float. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/closing_brace_in_string` | `interpolation/closing_brace_in_string.puml` | Regression case for Closing Brace In String. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/colon_and_bang_inside_expressions` | `interpolation/colon_and_bang_inside_expressions.puml` | Regression case for Colon And Bang Inside Expressions. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/conversion_r_s` | `interpolation/conversion_r_s.puml` | Regression case for Conversion R S. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/dict_and_list_access` | `interpolation/dict_and_list_access.puml` | Regression case for Dict And List Access. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/dollar_brace_is_plain_text` | `interpolation/dollar_brace_is_plain_text.puml` | Regression case for Dollar Brace Is Plain Text. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/error_kept_without_python` | `interpolation/error_kept_without_python.puml` | Regression case for Error Kept Without Python. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/error_raised_when_python_is_later` | `interpolation/error_raised_when_python_is_later.puml` | (Error) (expected status 400) | — | — |
| T09 — Interpolation | `interpolation/escape_bang` | `interpolation/escape_bang.puml` | Regression case for Escape Bang. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/escape_bang_in_block` | `interpolation/escape_bang_in_block.puml` | Regression case for Escape Bang In Block. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/expression` | `interpolation/expression.puml` | Regression case for Expression. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/format_spec` | `interpolation/format_spec.puml` | Regression case for Format Spec. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/format_spec_alignment` | `interpolation/format_spec_alignment.puml` | Regression case for Format Spec Alignment. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/format_spec_does_not_apply` | `interpolation/format_spec_does_not_apply.puml` | (Error) (expected status 400) | — | — |
| T09 — Interpolation | `interpolation/format_spec_in_a_block` | `interpolation/format_spec_in_a_block.puml` | Regression case for Format Spec In A Block. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/format_spec_numbers` | `interpolation/format_spec_numbers.puml` | Regression case for Format Spec Numbers. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/format_spec_without_python` | `interpolation/format_spec_without_python.puml` | Regression case for Format Spec Without Python. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/function_call` | `interpolation/function_call.puml` | Regression case for Function Call. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/invalid_conversion` | `interpolation/invalid_conversion.puml` | (Error) (expected status 400) | — | — |
| T09 — Interpolation | `interpolation/legacy_variable_beside` | `interpolation/legacy_variable_beside.puml` | Regression case for Legacy Variable Beside. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/line_starts_with_interpolation` | `interpolation/line_starts_with_interpolation.puml` | Regression case for Line Starts With Interpolation. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/nested_format_spec_is_rejected` | `interpolation/nested_format_spec_is_rejected.puml` | (Error) (expected status 400) | — | — |
| T09 — Interpolation | `interpolation/not_a_python_diagram` | `interpolation/not_a_python_diagram.puml` | Regression case for Not A Python Diagram. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/simple` | `interpolation/simple.puml` | Regression case for Simple. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/string_and_fstring` | `interpolation/string_and_fstring.puml` | Regression case for String And Fstring. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/two_per_line` | `interpolation/two_per_line.puml` | Regression case for Two Per Line. | SVG, preprocessor output | — |
| T09 — Interpolation | `interpolation/undefined_name_is_an_error` | `interpolation/undefined_name_is_an_error.puml` | (Error) (expected status 400) | SVG | — |
| T09 — Interpolation | `interpolation/without_python_line` | `interpolation/without_python_line.puml` | Regression case for Without Python Line. | SVG, preprocessor output | — |
| T10 — Language | `language/closure` | `language/closure.puml` | Regression case for Closure. | SVG, preprocessor output | — |
| T10 — Language | `language/closure2` | `language/closure2.puml` | Regression case for Closure2. | SVG, preprocessor output | — |
| T10 — Language | `language/comprehension_emit` | `language/comprehension_emit.puml` | Regression case for Comprehension Emit. | SVG, preprocessor output | — |
| T10 — Language | `language/comprehension_emit2` | `language/comprehension_emit2.puml` | Regression case for Comprehension Emit2. | SVG, preprocessor output | — |
| T10 — Language | `language/dict_iteration_order` | `language/dict_iteration_order.puml` | Regression case for Dict Iteration Order. | SVG, preprocessor output | — |
| T10 — Language | `language/dict_iteration_order2` | `language/dict_iteration_order2.puml` | Regression case for Dict Iteration Order2. | SVG, preprocessor output | — |
| T10 — Language | `language/dollar_name_is_not_python` | `language/dollar_name_is_not_python.puml` | (Error) (expected status 400) | — | — |
| T10 — Language | `language/f_string_format` | `language/f_string_format.puml` | Regression case for F String Format. | SVG, preprocessor output | — |
| T10 — Language | `language/f_string_format2` | `language/f_string_format2.puml` | Regression case for F String Format2. | SVG, preprocessor output | — |
| T10 — Language | `language/global_in_def` | `language/global_in_def.puml` | Regression case for Global In Def. | SVG, preprocessor output | — |
| T10 — Language | `language/global_in_def2` | `language/global_in_def2.puml` | Regression case for Global In Def2. | SVG, preprocessor output | — |
| T10 — Language | `language/int_overflow_is_32_bits` | `language/int_overflow_is_32_bits.puml` | (Error) (expected status 400) | — | — |
| T10 — Language | `language/try_except` | `language/try_except.puml` | Regression case for Try Except. | SVG, preprocessor output | — |
| T10 — Language | `language/try_except2` | `language/try_except2.puml` | Regression case for Try Except2. | SVG, preprocessor output | — |
| T10 — Language | `language/unsupported_class` | `language/unsupported_class.puml` | (Error) (expected status 400) | — | — |
| T10 — Language | `language/unsupported_with` | `language/unsupported_with.puml` | (Error) (expected status 400) | — | — |
| T10 — Language | `language/while_with_colon_is_python` | `language/while_with_colon_is_python.puml` | Regression case for While With Colon Is Python. | SVG, preprocessor output | — |
| T10 — Language | `language/while_with_colon_is_python2` | `language/while_with_colon_is_python2.puml` | Regression case for While With Colon Is Python2. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/adaml_constant` | `legacy/adaml_constant.puml` | Regression case for Adaml Constant. | preprocessor output | — |
| T11 — Legacy | `legacy/assignment_without_dollar_and_legacy_call` | `legacy/assignment_without_dollar_and_legacy_call.puml` | Regression case for Assignment Without Dollar And Legacy Call. | preprocessor output | — |
| T11 — Legacy | `legacy/assignment_without_dollar_beside_python` | `legacy/assignment_without_dollar_beside_python.puml` | Regression case for Assignment Without Dollar Beside Python. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/assignment_without_dollar_stays_legacy` | `legacy/assignment_without_dollar_stays_legacy.puml` | Regression case for Assignment Without Dollar Stays Legacy. | preprocessor output | — |
| T11 — Legacy | `legacy/assignment_without_dollar_warning` | `legacy/assignment_without_dollar_warning.puml` | Regression case for Assignment Without Dollar Warning. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/define_untouched` | `legacy/define_untouched.puml` | Regression case for Define Untouched. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/dollar_variable_stays_legacy` | `legacy/dollar_variable_stays_legacy.puml` | Regression case for Dollar Variable Stays Legacy. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/emit_does_not_include` | `legacy/emit_does_not_include.puml` | Regression case for Emit Does Not Include. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/function_beside_python_def` | `legacy/function_beside_python_def.puml` | Regression case for Function Beside Python Def. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/include_defines_python` | `legacy/include_defines_python.puml` | Regression case for Include Defines Python. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/include_defines_python2` | `legacy/include_defines_python2.puml` | Regression case for Include Defines Python2. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/include_then_python` | `legacy/include_then_python.puml` | Regression case for Include Then Python. | SVG | — |
| T11 — Legacy | `legacy/include_then_python2` | `legacy/include_then_python2.puml` | Regression case for Include Then Python2. | SVG | — |
| T11 — Legacy | `legacy/legacy_if_beside_python` | `legacy/legacy_if_beside_python.puml` | Regression case for Legacy If Beside Python. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/legacy_while_without_colon` | `legacy/legacy_while_without_colon.puml` | Regression case for Legacy While Without Colon. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/pragma_untouched` | `legacy/pragma_untouched.puml` | Regression case for Pragma Untouched. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/pragma_untouched2` | `legacy/pragma_untouched2.puml` | Regression case for Pragma Untouched2. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/preprocessor_output_not_reprocessed` | `legacy/preprocessor_output_not_reprocessed.puml` | Regression case for Preprocessor Output Not Reprocessed. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/procedure_called_with_bang` | `legacy/procedure_called_with_bang.puml` | Regression case for Procedure Called With Bang. | preprocessor output | — |
| T11 — Legacy | `legacy/python_and_legacy_variables_are_separate` | `legacy/python_and_legacy_variables_are_separate.puml` | Regression case for Python And Legacy Variables Are Separate. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/question_equal_stays_legacy` | `legacy/question_equal_stays_legacy.puml` | Regression case for Question Equal Stays Legacy. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/return_inside_python_def` | `legacy/return_inside_python_def.puml` | Regression case for Return Inside Python Def. | SVG, preprocessor output | — |
| T11 — Legacy | `legacy/theme_untouched` | `legacy/theme_untouched.puml` | Regression case for Theme Untouched. | SVG | — |
| T11 — Legacy | `legacy/theme_untouched2` | `legacy/theme_untouched2.puml` | Regression case for Theme Untouched2. | SVG | — |
| T12 — Macro | `macro/arguments_are_strings` | `macro/arguments_are_strings.puml` | Regression case for Arguments Are Strings. | SVG, preprocessor output | — |
| T12 — Macro | `macro/arguments_are_strings2` | `macro/arguments_are_strings2.puml` | Regression case for Arguments Are Strings2. | SVG, preprocessor output | — |
| T12 — Macro | `macro/arguments_are_strings3` | `macro/arguments_are_strings3.puml` | Regression case for Arguments Are Strings3. | SVG, preprocessor output | — |
| T12 — Macro | `macro/called_from_a_legacy_procedure` | `macro/called_from_a_legacy_procedure.puml` | Regression case for Called From A Legacy Procedure. | SVG, preprocessor output | — |
| T12 — Macro | `macro/called_inside_a_python_block` | `macro/called_inside_a_python_block.puml` | Regression case for Called Inside A Python Block. | SVG, preprocessor output | — |
| T12 — Macro | `macro/conflict_with_legacy_define` | `macro/conflict_with_legacy_define.puml` | (Error) (expected status 400) | — | — |
| T12 — Macro | `macro/declared_before_use` | `macro/declared_before_use.puml` | Regression case for Declared Before Use. | SVG, preprocessor output | — |
| T12 — Macro | `macro/declared_on_a_bang_line` | `macro/declared_on_a_bang_line.puml` | Regression case for Declared On A Bang Line. | SVG, preprocessor output | — |
| T12 — Macro | `macro/duplicate_declaration` | `macro/duplicate_declaration.puml` | (Error) (expected status 400) | — | — |
| T12 — Macro | `macro/emits_then_returns` | `macro/emits_then_returns.puml` | Regression case for Emits Then Returns. | SVG, preprocessor output | — |
| T12 — Macro | `macro/error_inside_a_macro` | `macro/error_inside_a_macro.puml` | (Error) (expected status 400) | — | — |
| T12 — Macro | `macro/explicit_dollar_name` | `macro/explicit_dollar_name.puml` | Regression case for Explicit Dollar Name. | SVG, preprocessor output | — |
| T12 — Macro | `macro/explicit_legacy_name` | `macro/explicit_legacy_name.puml` | Regression case for Explicit Legacy Name. | SVG, preprocessor output | — |
| T12 — Macro | `macro/function_still_callable` | `macro/function_still_callable.puml` | Regression case for Function Still Callable. | SVG, preprocessor output | — |
| T12 — Macro | `macro/inline_value` | `macro/inline_value.puml` | Regression case for Inline Value. | SVG, preprocessor output | — |
| T12 — Macro | `macro/interpolation_first` | `macro/interpolation_first.puml` | Regression case for Interpolation First. | SVG, preprocessor output | — |
| T12 — Macro | `macro/invalid_explicit_name` | `macro/invalid_explicit_name.puml` | (Error) (expected status 400) | — | — |
| T12 — Macro | `macro/keyword_arguments_and_defaults` | `macro/keyword_arguments_and_defaults.puml` | Regression case for Keyword Arguments And Defaults. | SVG, preprocessor output | — |
| T12 — Macro | `macro/legacy_define_after_macro` | `macro/legacy_define_after_macro.puml` | (Error) (expected status 400) | — | — |
| T12 — Macro | `macro/macro_calls_macro_as_python` | `macro/macro_calls_macro_as_python.puml` | Regression case for Macro Calls Macro As Python. | SVG, preprocessor output | — |
| T12 — Macro | `macro/name_followed_directly_by_parenthesis` | `macro/name_followed_directly_by_parenthesis.puml` | Regression case for Name Followed Directly By Parenthesis. | SVG, preprocessor output | — |
| T12 — Macro | `macro/no_arguments` | `macro/no_arguments.puml` | Regression case for No Arguments. | SVG, preprocessor output | — |
| T12 — Macro | `macro/no_macro_no_change` | `macro/no_macro_no_change.puml` | Regression case for No Macro No Change. | SVG, preprocessor output | — |
| T12 — Macro | `macro/parentheses_inside_arguments` | `macro/parentheses_inside_arguments.puml` | Regression case for Parentheses Inside Arguments. | SVG, preprocessor output | — |
| T12 — Macro | `macro/procedure_emits_lines` | `macro/procedure_emits_lines.puml` | Regression case for Procedure Emits Lines. | SVG, preprocessor output | — |
| T12 — Macro | `macro/procedure_with_text_lines` | `macro/procedure_with_text_lines.puml` | Regression case for Procedure With Text Lines. | SVG, preprocessor output | — |
| T12 — Macro | `macro/puml_macro_alias` | `macro/puml_macro_alias.puml` | Regression case for Puml Macro Alias. | SVG, preprocessor output | — |
| T12 — Macro | `macro/quoted_and_bare_arguments` | `macro/quoted_and_bare_arguments.puml` | Regression case for Quoted And Bare Arguments. | SVG, preprocessor output | — |
| T12 — Macro | `macro/replaced_inside_quotes` | `macro/replaced_inside_quotes.puml` | Regression case for Replaced Inside Quotes. | SVG, preprocessor output | — |
| T12 — Macro | `macro/result_not_rescanned` | `macro/result_not_rescanned.puml` | Regression case for Result Not Rescanned. | SVG, preprocessor output | — |
| T12 — Macro | `macro/returns_none_and_emits_nothing` | `macro/returns_none_and_emits_nothing.puml` | Regression case for Returns None And Emits Nothing. | SVG, preprocessor output | — |
| T12 — Macro | `macro/several_calls_per_line` | `macro/several_calls_per_line.puml` | Regression case for Several Calls Per Line. | SVG, preprocessor output | — |
| T12 — Macro | `macro/too_many_arguments` | `macro/too_many_arguments.puml` | (Error) (expected status 400) | — | — |
| T13 — Metadata | `metadata/basic` | `metadata/basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/block_text_keeps_indentation` | `metadata/block_text_keeps_indentation.puml` | Regression case for Block Text Keeps Indentation. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/chart_pie_from_header` | `metadata/chart_pie_from_header.puml` | Chart Diagram | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/duplicate_key_is_an_error` | `metadata/duplicate_key_is_an_error.puml` | (Error) (expected status 400) | — | — |
| T13 — Metadata | `metadata/get_with_default` | `metadata/get_with_default.puml` | Regression case for Get With Default. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/header_must_be_a_map` | `metadata/header_must_be_a_map.puml` | (Error) (expected status 400) | — | — |
| T13 — Metadata | `metadata/header_without_python_is_ignored` | `metadata/header_without_python_is_ignored.puml` | (2 participants) | SVG | — |
| T13 — Metadata | `metadata/keys_in_document_order` | `metadata/keys_in_document_order.puml` | Regression case for Keys In Document Order. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/nested_map_and_list` | `metadata/nested_map_and_list.puml` | Regression case for Nested Map And List. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/no_header_is_empty_dict` | `metadata/no_header_is_empty_dict.puml` | Regression case for No Header Is Empty Dict. | SVG, preprocessor output | — |
| T13 — Metadata | `metadata/values_are_str` | `metadata/values_are_str.puml` | Regression case for Values Are Str. | SVG, preprocessor output | — |
| T14 — Puml | `puml/args_default_is_empty_dict` | `puml/args_default_is_empty_dict.puml` | Regression case for Args Default Is Empty Dict. | SVG, preprocessor output | — |
| T14 — Puml | `puml/args_default_is_empty_dict2` | `puml/args_default_is_empty_dict2.puml` | Regression case for Args Default Is Empty Dict2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/edition_is_jar_js_or_c` | `puml/edition_is_jar_js_or_c.puml` | Regression case for Edition Is Jar Js Or C. | SVG, preprocessor output | — |
| T14 — Puml | `puml/edition_is_jar_js_or_c2` | `puml/edition_is_jar_js_or_c2.puml` | Regression case for Edition Is Jar Js Or C2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/emit_alias` | `puml/emit_alias.puml` | Regression case for Emit Alias. | SVG, preprocessor output | — |
| T14 — Puml | `puml/emit_several_lines` | `puml/emit_several_lines.puml` | Regression case for Emit Several Lines. | SVG, preprocessor output | — |
| T14 — Puml | `puml/emit_wrong_type` | `puml/emit_wrong_type.puml` | (Error) (expected status 400) | — | — |
| T14 — Puml | `puml/error_can_be_caught` | `puml/error_can_be_caught.puml` | Regression case for Error Can Be Caught. | SVG, preprocessor output | — |
| T14 — Puml | `puml/error_can_be_caught2` | `puml/error_can_be_caught2.puml` | Regression case for Error Can Be Caught2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/error_is_reported_on_its_line` | `puml/error_is_reported_on_its_line.puml` | (Error) (expected status 400) | — | — |
| T14 — Puml | `puml/feature_same_as_legacy` | `puml/feature_same_as_legacy.puml` | Python gives booleans, the legacy function 1 and 0 (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/file_exists_same_as_legacy` | `puml/file_exists_same_as_legacy.puml` | the result depends on the security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/getenv_same_as_legacy` | `puml/getenv_same_as_legacy.puml` | PATH is not read in every security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/import_of_a_user_module` | `puml/import_of_a_user_module.puml` | (Error) (expected status 400) | — | — |
| T14 — Puml | `puml/import_statement_in_a_block` | `puml/import_statement_in_a_block.puml` | Regression case for Import Statement In A Block. | SVG, preprocessor output | — |
| T14 — Puml | `puml/import_statement_in_a_block2` | `puml/import_statement_in_a_block2.puml` | Regression case for Import Statement In A Block2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_dumps` | `puml/json_dumps.puml` | Regression case for JSON Dumps. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_dumps2` | `puml/json_dumps2.puml` | Regression case for JSON Dumps2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_loads` | `puml/json_loads.puml` | Regression case for JSON Loads. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_loads2` | `puml/json_loads2.puml` | Regression case for JSON Loads2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_loads_error_is_a_value_error` | `puml/json_loads_error_is_a_value_error.puml` | Regression case for JSON Loads Error Is A Value Error. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_loads_error_is_a_value_error2` | `puml/json_loads_error_is_a_value_error2.puml` | Regression case for JSON Loads Error Is A Value Error2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_round_trip_and_ascii` | `puml/json_round_trip_and_ascii.puml` | Regression case for JSON Round Trip And ASCII. | SVG, preprocessor output | — |
| T14 — Puml | `puml/json_round_trip_and_ascii2` | `puml/json_round_trip_and_ascii2.puml` | Regression case for JSON Round Trip And Ascii2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/log_returns_none` | `puml/log_returns_none.puml` | puml.log writes "[Log] ..." on the standard error, as !log does, and gives None (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/math_is_a_global` | `puml/math_is_a_global.puml` | Regression case for Math Is A Global. | SVG, preprocessor output | — |
| T14 — Puml | `puml/math_is_a_global2` | `puml/math_is_a_global2.puml` | Regression case for Math Is A Global2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/print_is_not_emit` | `puml/print_is_not_emit.puml` | Regression case for Print Is Not Emit. | SVG, preprocessor output | — |
| T14 — Puml | `puml/puml_is_a_global` | `puml/puml_is_a_global.puml` | Regression case for Puml Is A Global. | SVG, preprocessor output | — |
| T14 — Puml | `puml/random_bad_range` | `puml/random_bad_range.puml` | an empty range is a ValueError (the legacy function fails with a Java exception) (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/random_range` | `puml/random_range.puml` | the draws are not the same from one run to the next, so the test checks the range (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/random_same_as_legacy` | `puml/random_same_as_legacy.puml` | the only draws that are the same every time: one value (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/read_json_file` | `puml/read_json_file.puml` | the text of a JSON file goes to json.loads (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/read_missing_file` | `puml/read_missing_file.puml` | a file that is not found is a RuntimeError (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/read_newlines` | `puml/read_newlines.puml` | read_crlf.txt holds "one" CR LF "two" CR "three" LF; as Python reads a text (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/read_text_file` | `puml/read_text_file.puml` | the file is found like an included one, from the folder of the diagram (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/source_same_as_legacy` | `puml/source_same_as_legacy.puml` | Regression case for Source Same As Legacy. | SVG, preprocessor output | — |
| T14 — Puml | `puml/special_chars_bad_argument` | `puml/special_chars_bad_argument.puml` | these functions take no argument, like the legacy ones (preproc) | preprocessor output | — |
| T14 — Puml | `puml/special_chars_same_as_legacy` | `puml/special_chars_same_as_legacy.puml` | the same characters, from %function() and from puml.function() (preproc) | preprocessor output | — |
| T14 — Puml | `puml/theme_read_when_called` | `puml/theme_read_when_called.puml` | puml.theme() is a function: the theme of a later !theme line is (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/theme_same_as_legacy` | `puml/theme_same_as_legacy.puml` | the title is "True 9", puml.theme() is the dict of the metadata of the theme | SVG | — |
| T14 — Puml | `puml/theme_without_theme` | `puml/theme_without_theme.puml` | Regression case for Theme Without Theme. | SVG, preprocessor output | — |
| T14 — Puml | `puml/version_and_edition` | `puml/version_and_edition.puml` | Regression case for Version And Edition. | SVG, preprocessor output | — |
| T14 — Puml | `puml/version_and_edition2` | `puml/version_and_edition2.puml` | Regression case for Version And Edition2. | SVG, preprocessor output | — |
| T14 — Puml | `puml/version_is_the_legacy_version` | `puml/version_is_the_legacy_version.puml` | Regression case for Version Is The Legacy Version. | SVG, preprocessor output | — |
| T14 — Puml | `puml/warning_bad_arguments` | `puml/warning_bad_arguments.puml` | no argument, or an argument that is not a str, is a TypeError (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/warning_banner` | `puml/warning_banner.puml` | a banner with the two lines "be careful" and "second line" above the diagram | SVG | — |
| T14 — Puml | `puml/warning_same_twice` | `puml/warning_same_twice.puml` | the same warning twice is shown once (the warnings of a diagram are a set) | SVG | — |
| T14 — Puml | `puml/xargs_after_startuml` | `puml/xargs_after_startuml.puml` | the first line of the diagram, @startuml included, as %xargs() gives (preproc) | SVG, preprocessor output | — |
| T14 — Puml | `puml/xargs_same_as_legacy` | `puml/xargs_same_as_legacy.puml` | Regression case for Xargs Same As Legacy. | SVG, preprocessor output | — |
| T15 — Recipes | `recipes/splitstr_and_json_set` | `recipes/splitstr_and_json_set.puml` | each pair of lines is the same value (the legacy prints JSON without spaces, json.dumps with) (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/clock` | `time/clock.puml` | the clock itself is the only thing that changes from one run to the next, so the (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/ctime_and_asctime` | `time/ctime_and_asctime.puml` | the format of the C locale; the day is padded with a space (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/gmtime_fields` | `time/gmtime_fields.puml` | year, month, day, hour, minute, second, weekday (Monday is 0), day of the year, 0 (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/mktime` | `time/mktime.puml` | the inverse of gmtime, as if the tuple were UTC (CPython gives these numbers when TZ is UTC) (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/mktime_carries` | `time/mktime_carries.puml` | the fields out of range are carried over, as the C function does (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/no_local_time_zone` | `time/no_local_time_zone.puml` | there is no local time zone: localtime is gmtime, timezone is 0 (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/out_of_range` | `time/out_of_range.puml` | the years 1 to 9999 only: a timestamp out of them is an OverflowError (CPython goes further) (preproc) | SVG, preprocessor output | — |
| T16 — Time | `time/strftime_strict` | `time/strftime_strict.puml` | not like glibc, a directive that is not in C99 is a ValueError, on every machine (preproc) | SVG, preprocessor output | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
