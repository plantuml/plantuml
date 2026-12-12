# Python diagram fixtures — Vega test plan

## Objective

Provide requirement-based non-regression tests for the python-related language and diagram fixtures, grouped by the behavior under test.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic |
|-------|-------|
| T01 | Basic |
| T02 | Blocks |
| T03 | Classes |
| T04 | Classify |
| T05 | Color |
| T06 | Datetime |
| T07 | Errors |
| T08 | Gutter |
| T09 | Interpolation |
| T10 | Language |
| T11 | Legacy |
| T12 | Macro |
| T13 | Metadata |
| T14 | Puml |
| T15 | Recipes |
| T16 | Time |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Basic | `T01.01` | `basic/T01.01-python-basic.puml` | Regression case for Python Basic. | SVG, preprocessor output | — |
|  | `T01.02` | `basic/T01.02-python-basic2.puml` | Regression case for Python Basic2. | SVG, preprocessor output | — |
|  | `T01.03` | `basic/T01.03-python-classify.puml` | Regression case for Python Classify. | SVG, preprocessor output | — |
|  | `T01.04` | `basic/T01.04-python-classify2.puml` | Regression case for Python Classify2. | SVG, preprocessor output | — |
|  | `T01.05` | `basic/T01.05-python-emit.puml` | Regression case for Python Emit. | SVG, preprocessor output | — |
|  | `T01.06` | `basic/T01.06-python-puml.puml` | Regression case for Python Puml. | SVG, preprocessor output | — |
|  | `T01.07` | `basic/T01.07-python-puml2.puml` | Regression case for Python Puml2. | SVG, preprocessor output | — |
| T02 — Blocks | `T02.01` | `blocks/T02.01-bang-inside-string.puml` | Regression case for Bang Inside String. | SVG, preprocessor output | — |
|  | `T02.02` | `blocks/T02.02-bang-inside-string2.puml` | Regression case for Bang Inside String2. | SVG, preprocessor output | — |
|  | `T02.03` | `blocks/T02.03-basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
|  | `T02.04` | `blocks/T02.04-basic2.puml` | Regression case for Basic2. | SVG, preprocessor output | — |
|  | `T02.05` | `blocks/T02.05-decorator.puml` | Regression case for Decorator. | SVG, preprocessor output | — |
|  | `T02.06` | `blocks/T02.06-def-then-used-by-gutter-line.puml` | Regression case for Def Then Used By Gutter Line. | SVG, preprocessor output | — |
|  | `T02.07` | `blocks/T02.07-def-then-used-by-gutter-line2.puml` | Regression case for Def Then Used By Gutter Line2. | SVG, preprocessor output | — |
|  | `T02.08` | `blocks/T02.08-endpy-without-python.puml` | (Error) (expected status 400) | — | — |
|  | `T02.09` | `blocks/T02.09-hash-comment.puml` | Regression case for Hash Comment. | SVG, preprocessor output | — |
|  | `T02.10` | `blocks/T02.10-hash-comment2.puml` | Regression case for Hash Comment2. | SVG, preprocessor output | — |
|  | `T02.11` | `blocks/T02.11-indented-directives.puml` | Regression case for Indented Directives. | SVG, preprocessor output | — |
|  | `T02.12` | `blocks/T02.12-indented-directives2.puml` | Regression case for Indented Directives2. | SVG, preprocessor output | — |
|  | `T02.13` | `blocks/T02.13-legacy-not-applied-inside.puml` | Regression case for Legacy Not Applied Inside. | SVG, preprocessor output | — |
|  | `T02.14` | `blocks/T02.14-legacy-not-applied-inside2.puml` | Regression case for Legacy Not Applied Inside2. | SVG, preprocessor output | — |
|  | `T02.15` | `blocks/T02.15-quote-is-python-string.puml` | Regression case for Quote Is Python String. | SVG, preprocessor output | — |
|  | `T02.16` | `blocks/T02.16-quote-is-python-string2.puml` | Regression case for Quote Is Python String2. | SVG, preprocessor output | — |
|  | `T02.17` | `blocks/T02.17-state-shared-between-chunks.puml` | Regression case for State Shared Between Chunks. | SVG, preprocessor output | — |
|  | `T02.18` | `blocks/T02.18-state-shared-between-chunks2.puml` | Regression case for State Shared Between Chunks2. | SVG, preprocessor output | — |
|  | `T02.19` | `blocks/T02.19-two-blocks.puml` | Regression case for Two Blocks. | SVG, preprocessor output | — |
|  | `T02.20` | `blocks/T02.20-two-blocks2.puml` | Regression case for Two Blocks2. | SVG, preprocessor output | — |
|  | `T02.21` | `blocks/T02.21-unterminated.puml` | (Error) (expected status 400) | — | — |
| T03 — Classes | `T03.01` | `classes/T03.01-bound-method-kept.puml` | Regression case for Bound Method Kept. | SVG, preprocessor output | — |
|  | `T03.02` | `classes/T03.02-class-attribute-counter.puml` | Regression case for Class Attribute Counter. | SVG, preprocessor output | — |
|  | `T03.03` | `classes/T03.03-class-built-in-a-function.puml` | Regression case for Class Built In A Function. | SVG, preprocessor output | — |
|  | `T03.04` | `classes/T03.04-class-in-a-python-block.puml` | Regression case for Class In A Python Block. | SVG, preprocessor output | — |
|  | `T03.05` | `classes/T03.05-default-and-keyword-arguments.puml` | Regression case for Default And Keyword Arguments. | SVG, preprocessor output | — |
|  | `T03.06` | `classes/T03.06-exception-hierarchy.puml` | Regression case for Exception Hierarchy. | SVG, preprocessor output | — |
|  | `T03.07` | `classes/T03.07-fluent-builder.puml` | Regression case for Fluent Builder. | SVG, preprocessor output | — |
|  | `T03.08` | `classes/T03.08-inheritance-and-override.puml` | Regression case for Inheritance And Override. | SVG, preprocessor output | — |
|  | `T03.09` | `classes/T03.09-instance-repr-has-no-address.puml` | Regression case for Instance Repr Has No Address. | SVG, preprocessor output | — |
|  | `T03.10` | `classes/T03.10-instances-in-a-loop.puml` | Regression case for Instances In A Loop. | SVG, preprocessor output | — |
|  | `T03.11` | `classes/T03.11-isinstance-dispatch.puml` | Regression case for Isinstance Dispatch. | SVG, preprocessor output | — |
|  | `T03.12` | `classes/T03.12-method-returns-text.puml` | Regression case for Method Returns Text. | SVG, preprocessor output | — |
|  | `T03.13` | `classes/T03.13-method-with-text-lines.puml` | Regression case for Method With Text Lines. | SVG, preprocessor output | — |
|  | `T03.14` | `classes/T03.14-nested-class.puml` | Regression case for Nested Class. | SVG, preprocessor output | — |
|  | `T03.15` | `classes/T03.15-ordering-sorts-objects.puml` | the participants come in the order of the objects (preproc) | SVG, preprocessor output | — |
|  | `T03.16` | `classes/T03.16-private-attribute.puml` | Regression case for Private Attribute. | SVG, preprocessor output | — |
|  | `T03.17` | `classes/T03.17-sorted-by-attribute.puml` | Regression case for Sorted By Attribute. | SVG, preprocessor output | — |
|  | `T03.18` | `classes/T03.18-str-and-repr-in-text.puml` | the text of an object is its __str__, and its __repr__ in a list (preproc) | SVG, preprocessor output | — |
|  | `T03.19` | `classes/T03.19-subclassing-list-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `T03.20` | `classes/T03.20-super-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `T03.21` | `classes/T03.21-text-line-in-class-body.puml` | (Error) (expected status 400) | — | — |
|  | `T03.22` | `classes/T03.22-type-and-name.puml` | Regression case for Type And Name. | SVG, preprocessor output | — |
|  | `T03.23` | `classes/T03.23-uncaught-user-exception.puml` | (Error) (expected status 400) | — | — |
|  | `T03.24` | `classes/T03.24-user-exception-caught.puml` | Regression case for User Exception Caught. | SVG, preprocessor output | — |
|  | `T03.25` | `classes/T03.25-with-a-macro.puml` | Regression case for With A Macro. | SVG, preprocessor output | — |
| T04 — Classify | `T04.01` | `classify/T04.01-attribute-call.puml` | Regression case for Attribute Call. | SVG, preprocessor output | — |
|  | `T04.02` | `classify/T04.02-attribute-call2.puml` | Regression case for Attribute Call2. | SVG, preprocessor output | — |
|  | `T04.03` | `classify/T04.03-augmented-assignments.puml` | Regression case for Augmented Assignments. | SVG, preprocessor output | — |
|  | `T04.04` | `classify/T04.04-augmented-assignments2.puml` | Regression case for Augmented Assignments2. | SVG, preprocessor output | — |
|  | `T04.05` | `classify/T04.05-bang-digit-parenthesis-bracket.puml` | Regression case for Bang Digit Parenthesis Bracket. | SVG, preprocessor output | — |
|  | `T04.06` | `classify/T04.06-bang-escape-in-block.puml` | Regression case for Bang Escape In Block. | SVG, preprocessor output | — |
|  | `T04.07` | `classify/T04.07-bang-escape-in-note.puml` | Regression case for Bang Escape In Note. | SVG, preprocessor output | — |
|  | `T04.08` | `classify/T04.08-bang-escape-in-procedure.puml` | Regression case for Bang Escape In Procedure. | SVG, preprocessor output | — |
|  | `T04.09` | `classify/T04.09-bang-word-in-note-is-python.puml` | (Error) (expected status 400) | — | — |
|  | `T04.10` | `classify/T04.10-directive-typo-is-python.puml` | (Error) (expected status 400) | — | — |
|  | `T04.11` | `classify/T04.11-double-equal-is-not-assignment.puml` | Regression case for Double Equal Is Not Assignment. | SVG, preprocessor output | — |
|  | `T04.12` | `classify/T04.12-space-after-bang.puml` | (Error) (expected status 400) | — | — |
|  | `T04.13` | `classify/T04.13-subscript-assignment.puml` | Regression case for Subscript Assignment. | SVG, preprocessor output | — |
|  | `T04.14` | `classify/T04.14-subscript-assignment2.puml` | Regression case for Subscript Assignment2. | SVG, preprocessor output | — |
| T05 — Color | `T05.01` | `color/T05.01-darken-lighten-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `T05.02` | `color/T05.02-hsl-color-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `T05.03` | `color/T05.03-import-color.puml` | Regression case for Import Color. | SVG, preprocessor output | — |
|  | `T05.04` | `color/T05.04-is-dark-is-light.puml` | the legacy functions print 1 and 0, Python prints True and False (preproc) | SVG, preprocessor output | — |
|  | `T05.05` | `color/T05.05-no-such-color.puml` | (Error) (expected status 400) | — | — |
|  | `T05.06` | `color/T05.06-reverse-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `T05.07` | `color/T05.07-usable-in-a-function.puml` | the colour of a participant follows the background (preproc) | SVG, preprocessor output | — |
| T06 — Datetime | `T06.01` | `datetime/T06.01-bad-date-is-an-error.puml` | (Error) (expected status 400) | — | — |
|  | `T06.02` | `datetime/T06.02-date-arithmetic.puml` | the arithmetic of CPython with the methods that exist, without operators (preproc) | SVG, preprocessor output | — |
|  | `T06.03` | `datetime/T06.03-equality-and-dict-keys.puml` | the dates are compared by value: ==, in, dict keys, sorted (preproc) | SVG, preprocessor output | — |
|  | `T06.04` | `datetime/T06.04-iso-text.puml` | a date read from text, and written back in other forms (preproc) | SVG, preprocessor output | — |
|  | `T06.05` | `datetime/T06.05-native-class-rules.puml` | the instances cannot be changed and the classes cannot be subclassed (preproc) | SVG, preprocessor output | — |
|  | `T06.06` | `datetime/T06.06-now-is-a-datetime.puml` | the clock changes, so only the shape is checked; the time zone is UTC (preproc) | SVG, preprocessor output | — |
| T07 — Errors | `T07.01` | `errors/T07.01-endless-loop-is-stopped.puml` | (Error) (expected status 400) | — | — |
|  | `T07.02` | `errors/T07.02-endless-loop-not-catchable.puml` | (Error) (expected status 400) | — | — |
|  | `T07.03` | `errors/T07.03-endless-loop-not-catchable2.puml` | (Error) (expected status 400) | — | — |
|  | `T07.04` | `errors/T07.04-error-after-some-output.puml` | (Error) (expected status 400) | — | — |
|  | `T07.05` | `errors/T07.05-error-after-some-output2.puml` | (Error) (expected status 400) | — | — |
|  | `T07.06` | `errors/T07.06-error-in-function-of-earlier-chunk.puml` | (Error) (expected status 400) | — | — |
|  | `T07.07` | `errors/T07.07-if-without-colon-is-legacy.puml` | (Error) (expected status 400) | — | — |
|  | `T07.08` | `errors/T07.08-missing-colon-else.puml` | (Error) (expected status 400) | — | — |
|  | `T07.09` | `errors/T07.09-missing-colon-for.puml` | (Error) (expected status 400) | — | — |
|  | `T07.10` | `errors/T07.10-missing-colon-for-second-line.puml` | (Error) (expected status 400) | — | — |
|  | `T07.11` | `errors/T07.11-missing-colon-if-unknown-function.puml` | (Error) (expected status 400) | — | — |
|  | `T07.12` | `errors/T07.12-missing-colon-while-operator.puml` | (Error) (expected status 400) | — | — |
|  | `T07.13` | `errors/T07.13-no-hint-in-a-legacy-diagram.puml` | (Error) (expected status 400) | — | — |
|  | `T07.14` | `errors/T07.14-no-hint-when-not-python.puml` | (Error) (expected status 400) | — | — |
|  | `T07.15` | `errors/T07.15-python-error-in-included-file.puml` | (Error) (expected status 400) | — | — |
|  | `T07.16` | `errors/T07.16-recursion-is-catchable.puml` | Regression case for Recursion Is Catchable. | SVG, preprocessor output | — |
|  | `T07.17` | `errors/T07.17-recursion-is-catchable2.puml` | Regression case for Recursion Is Catchable2. | SVG, preprocessor output | — |
|  | `T07.18` | `errors/T07.18-runtime-error-line.puml` | (Error) (expected status 400) | — | — |
|  | `T07.19` | `errors/T07.19-second-line-of-a-block.puml` | (Error) (expected status 400) | — | — |
|  | `T07.20` | `errors/T07.20-syntax-error-line.puml` | (Error) (expected status 400) | — | — |
| T08 — Gutter | `T08.01` | `gutter/T08.01-blank-line-in-block.puml` | Regression case for Blank Line In Block. | SVG, preprocessor output | — |
|  | `T08.02` | `gutter/T08.02-dedent-closes-block.puml` | Regression case for Dedent Closes Block. | SVG, preprocessor output | — |
|  | `T08.03` | `gutter/T08.03-function-returns-value.puml` | Regression case for Function Returns Value. | SVG, preprocessor output | — |
|  | `T08.04` | `gutter/T08.04-if-else-text.puml` | Regression case for If Else Text. | SVG, preprocessor output | — |
|  | `T08.05` | `gutter/T08.05-loop-enumerate.puml` | Regression case for Loop Enumerate. | SVG, preprocessor output | — |
|  | `T08.06` | `gutter/T08.06-loop-text.puml` | Regression case for Loop Text. | SVG, preprocessor output | — |
|  | `T08.07` | `gutter/T08.07-nested-loops.puml` | Regression case for Nested Loops. | SVG, preprocessor output | — |
|  | `T08.08` | `gutter/T08.08-procedure-calls-procedure.puml` | Regression case for Procedure Calls Procedure. | SVG, preprocessor output | — |
|  | `T08.09` | `gutter/T08.09-procedure-emit-body.puml` | Regression case for Procedure Emit Body. | SVG, preprocessor output | — |
|  | `T08.10` | `gutter/T08.10-procedure-mixed.puml` | Regression case for Procedure Mixed. | SVG, preprocessor output | — |
|  | `T08.11` | `gutter/T08.11-procedure-recursive.puml` | Regression case for Procedure Recursive. | SVG, preprocessor output | — |
|  | `T08.12` | `gutter/T08.12-procedure-text-body.puml` | Regression case for Procedure Text Body. | SVG, preprocessor output | — |
|  | `T08.13` | `gutter/T08.13-tab-indentation-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `T08.14` | `gutter/T08.14-text-before-any-python.puml` | Regression case for Text Before Any Python. | SVG, preprocessor output | — |
|  | `T08.15` | `gutter/T08.15-text-column0-is-top-level.puml` | Regression case for Text Column0 Is Top Level. | SVG, preprocessor output | — |
| T09 — Interpolation | `T09.01` | `interpolation/T09.01-bool-none-float.puml` | Regression case for Bool None Float. | SVG, preprocessor output | — |
|  | `T09.02` | `interpolation/T09.02-closing-brace-in-string.puml` | Regression case for Closing Brace In String. | SVG, preprocessor output | — |
|  | `T09.03` | `interpolation/T09.03-colon-and-bang-inside-expressions.puml` | Regression case for Colon And Bang Inside Expressions. | SVG, preprocessor output | — |
|  | `T09.04` | `interpolation/T09.04-conversion-r-s.puml` | Regression case for Conversion R S. | SVG, preprocessor output | — |
|  | `T09.05` | `interpolation/T09.05-dict-and-list-access.puml` | Regression case for Dict And List Access. | SVG, preprocessor output | — |
|  | `T09.06` | `interpolation/T09.06-dollar-brace-is-plain-text.puml` | Regression case for Dollar Brace Is Plain Text. | SVG, preprocessor output | — |
|  | `T09.07` | `interpolation/T09.07-error-kept-without-python.puml` | Regression case for Error Kept Without Python. | SVG, preprocessor output | — |
|  | `T09.08` | `interpolation/T09.08-error-raised-when-python-is-later.puml` | (Error) (expected status 400) | — | — |
|  | `T09.09` | `interpolation/T09.09-escape-bang.puml` | Regression case for Escape Bang. | SVG, preprocessor output | — |
|  | `T09.10` | `interpolation/T09.10-escape-bang-in-block.puml` | Regression case for Escape Bang In Block. | SVG, preprocessor output | — |
|  | `T09.11` | `interpolation/T09.11-expression.puml` | Regression case for Expression. | SVG, preprocessor output | — |
|  | `T09.12` | `interpolation/T09.12-format-spec.puml` | Regression case for Format Spec. | SVG, preprocessor output | — |
|  | `T09.13` | `interpolation/T09.13-format-spec-alignment.puml` | Regression case for Format Spec Alignment. | SVG, preprocessor output | — |
|  | `T09.14` | `interpolation/T09.14-format-spec-does-not-apply.puml` | (Error) (expected status 400) | — | — |
|  | `T09.15` | `interpolation/T09.15-format-spec-in-a-block.puml` | Regression case for Format Spec In A Block. | SVG, preprocessor output | — |
|  | `T09.16` | `interpolation/T09.16-format-spec-numbers.puml` | Regression case for Format Spec Numbers. | SVG, preprocessor output | — |
|  | `T09.17` | `interpolation/T09.17-format-spec-without-python.puml` | Regression case for Format Spec Without Python. | SVG, preprocessor output | — |
|  | `T09.18` | `interpolation/T09.18-function-call.puml` | Regression case for Function Call. | SVG, preprocessor output | — |
|  | `T09.19` | `interpolation/T09.19-invalid-conversion.puml` | (Error) (expected status 400) | — | — |
|  | `T09.20` | `interpolation/T09.20-legacy-variable-beside.puml` | Regression case for Legacy Variable Beside. | SVG, preprocessor output | — |
|  | `T09.21` | `interpolation/T09.21-line-starts-with-interpolation.puml` | Regression case for Line Starts With Interpolation. | SVG, preprocessor output | — |
|  | `T09.22` | `interpolation/T09.22-nested-format-spec-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `T09.23` | `interpolation/T09.23-not-a-python-diagram.puml` | Regression case for Not A Python Diagram. | SVG, preprocessor output | — |
|  | `T09.24` | `interpolation/T09.24-simple.puml` | Regression case for Simple. | SVG, preprocessor output | — |
|  | `T09.25` | `interpolation/T09.25-string-and-fstring.puml` | Regression case for String And Fstring. | SVG, preprocessor output | — |
|  | `T09.26` | `interpolation/T09.26-two-per-line.puml` | Regression case for Two Per Line. | SVG, preprocessor output | — |
|  | `T09.27` | `interpolation/T09.27-undefined-name-is-an-error.puml` | (Error) (expected status 400) | SVG | — |
|  | `T09.28` | `interpolation/T09.28-without-python-line.puml` | Regression case for Without Python Line. | SVG, preprocessor output | — |
| T10 — Language | `T10.01` | `language/T10.01-closure.puml` | Regression case for Closure. | SVG, preprocessor output | — |
|  | `T10.02` | `language/T10.02-closure2.puml` | Regression case for Closure2. | SVG, preprocessor output | — |
|  | `T10.03` | `language/T10.03-comprehension-emit.puml` | Regression case for Comprehension Emit. | SVG, preprocessor output | — |
|  | `T10.04` | `language/T10.04-comprehension-emit2.puml` | Regression case for Comprehension Emit2. | SVG, preprocessor output | — |
|  | `T10.05` | `language/T10.05-dict-iteration-order.puml` | Regression case for Dict Iteration Order. | SVG, preprocessor output | — |
|  | `T10.06` | `language/T10.06-dict-iteration-order2.puml` | Regression case for Dict Iteration Order2. | SVG, preprocessor output | — |
|  | `T10.07` | `language/T10.07-dollar-name-is-not-python.puml` | (Error) (expected status 400) | — | — |
|  | `T10.08` | `language/T10.08-f-string-format.puml` | Regression case for F String Format. | SVG, preprocessor output | — |
|  | `T10.09` | `language/T10.09-f-string-format2.puml` | Regression case for F String Format2. | SVG, preprocessor output | — |
|  | `T10.10` | `language/T10.10-global-in-def.puml` | Regression case for Global In Def. | SVG, preprocessor output | — |
|  | `T10.11` | `language/T10.11-global-in-def2.puml` | Regression case for Global In Def2. | SVG, preprocessor output | — |
|  | `T10.12` | `language/T10.12-int-overflow-is-32-bits.puml` | (Error) (expected status 400) | — | — |
|  | `T10.13` | `language/T10.13-try-except.puml` | Regression case for Try Except. | SVG, preprocessor output | — |
|  | `T10.14` | `language/T10.14-try-except2.puml` | Regression case for Try Except2. | SVG, preprocessor output | — |
|  | `T10.15` | `language/T10.15-unsupported-class.puml` | (Error) (expected status 400) | — | — |
|  | `T10.16` | `language/T10.16-unsupported-with.puml` | (Error) (expected status 400) | — | — |
|  | `T10.17` | `language/T10.17-while-with-colon-is-python.puml` | Regression case for While With Colon Is Python. | SVG, preprocessor output | — |
|  | `T10.18` | `language/T10.18-while-with-colon-is-python2.puml` | Regression case for While With Colon Is Python2. | SVG, preprocessor output | — |
| T11 — Legacy | `T11.01` | `legacy/T11.01-adaml-constant.puml` | Regression case for Adaml Constant. | preprocessor output | — |
|  | `T11.02` | `legacy/T11.02-assignment-without-dollar-and-legacy-call.puml` | Regression case for Assignment Without Dollar And Legacy Call. | preprocessor output | — |
|  | `T11.03` | `legacy/T11.03-assignment-without-dollar-beside-python.puml` | Regression case for Assignment Without Dollar Beside Python. | SVG, preprocessor output | — |
|  | `T11.04` | `legacy/T11.04-assignment-without-dollar-stays-legacy.puml` | Regression case for Assignment Without Dollar Stays Legacy. | preprocessor output | — |
|  | `T11.05` | `legacy/T11.05-assignment-without-dollar-warning.puml` | Regression case for Assignment Without Dollar Warning. | SVG, preprocessor output | — |
|  | `T11.06` | `legacy/T11.06-define-untouched.puml` | Regression case for Define Untouched. | SVG, preprocessor output | — |
|  | `T11.07` | `legacy/T11.07-dollar-variable-stays-legacy.puml` | Regression case for Dollar Variable Stays Legacy. | SVG, preprocessor output | — |
|  | `T11.08` | `legacy/T11.08-emit-does-not-include.puml` | Regression case for Emit Does Not Include. | SVG, preprocessor output | — |
|  | `T11.09` | `legacy/T11.09-function-beside-python-def.puml` | Regression case for Function Beside Python Def. | SVG, preprocessor output | — |
|  | `T11.10` | `legacy/T11.10-include-defines-python.puml` | Regression case for Include Defines Python. | SVG, preprocessor output | — |
|  | `T11.11` | `legacy/T11.11-include-defines-python2.puml` | Regression case for Include Defines Python2. | SVG, preprocessor output | — |
|  | `T11.12` | `legacy/T11.12-include-then-python.puml` | Regression case for Include Then Python. | SVG | — |
|  | `T11.13` | `legacy/T11.13-include-then-python2.puml` | Regression case for Include Then Python2. | SVG | — |
|  | `T11.14` | `legacy/T11.14-legacy-if-beside-python.puml` | Regression case for Legacy If Beside Python. | SVG, preprocessor output | — |
|  | `T11.15` | `legacy/T11.15-legacy-while-without-colon.puml` | Regression case for Legacy While Without Colon. | SVG, preprocessor output | — |
|  | `T11.16` | `legacy/T11.16-pragma-untouched.puml` | Regression case for Pragma Untouched. | SVG, preprocessor output | — |
|  | `T11.17` | `legacy/T11.17-pragma-untouched2.puml` | Regression case for Pragma Untouched2. | SVG, preprocessor output | — |
|  | `T11.18` | `legacy/T11.18-preprocessor-output-not-reprocessed.puml` | Regression case for Preprocessor Output Not Reprocessed. | SVG, preprocessor output | — |
|  | `T11.19` | `legacy/T11.19-procedure-called-with-bang.puml` | Regression case for Procedure Called With Bang. | preprocessor output | — |
|  | `T11.20` | `legacy/T11.20-python-and-legacy-variables-are-separate.puml` | Regression case for Python And Legacy Variables Are Separate. | SVG, preprocessor output | — |
|  | `T11.21` | `legacy/T11.21-question-equal-stays-legacy.puml` | Regression case for Question Equal Stays Legacy. | SVG, preprocessor output | — |
|  | `T11.22` | `legacy/T11.22-return-inside-python-def.puml` | Regression case for Return Inside Python Def. | SVG, preprocessor output | — |
|  | `T11.23` | `legacy/T11.23-theme-untouched.puml` | Regression case for Theme Untouched. | SVG | — |
|  | `T11.24` | `legacy/T11.24-theme-untouched2.puml` | Regression case for Theme Untouched2. | SVG | — |
|  | `T11.25` | `legacy/T11.25-let-without-python.puml` | Regression case for Let Without Python. | SVG, preprocessor output | — |
|  | `T11.26` | `legacy/T11.26-let-question-equal.puml` | Regression case for Let Question Equal. | preprocessor output | — |
|  | `T11.27` | `legacy/T11.27-let-and-dollar-are-one-variable.puml` | Regression case for Let And Dollar Are One Variable. | preprocessor output | — |
|  | `T11.28` | `legacy/T11.28-let-beside-python.puml` | Regression case for Let Beside Python. | SVG, preprocessor output | — |
|  | `T11.29` | `legacy/T11.29-let-alone-is-a-python-name.puml` | Regression case for Let Alone Is A Python Name. | preprocessor output | — |
|  | `T11.30` | `legacy/T11.30-let-in-procedure.puml` | Regression case for Let In Procedure. | preprocessor output | — |
| T12 — Macro | `T12.01` | `macro/T12.01-arguments-are-strings.puml` | Regression case for Arguments Are Strings. | SVG, preprocessor output | — |
|  | `T12.02` | `macro/T12.02-arguments-are-strings2.puml` | Regression case for Arguments Are Strings2. | SVG, preprocessor output | — |
|  | `T12.03` | `macro/T12.03-arguments-are-strings3.puml` | Regression case for Arguments Are Strings3. | SVG, preprocessor output | — |
|  | `T12.04` | `macro/T12.04-called-from-a-legacy-procedure.puml` | Regression case for Called From A Legacy Procedure. | SVG, preprocessor output | — |
|  | `T12.05` | `macro/T12.05-called-inside-a-python-block.puml` | Regression case for Called Inside A Python Block. | SVG, preprocessor output | — |
|  | `T12.06` | `macro/T12.06-conflict-with-legacy-define.puml` | (Error) (expected status 400) | — | — |
|  | `T12.07` | `macro/T12.07-declared-before-use.puml` | Regression case for Declared Before Use. | SVG, preprocessor output | — |
|  | `T12.08` | `macro/T12.08-declared-on-a-bang-line.puml` | Regression case for Declared On A Bang Line. | SVG, preprocessor output | — |
|  | `T12.09` | `macro/T12.09-duplicate-declaration.puml` | (Error) (expected status 400) | — | — |
|  | `T12.10` | `macro/T12.10-emits-then-returns.puml` | Regression case for Emits Then Returns. | SVG, preprocessor output | — |
|  | `T12.11` | `macro/T12.11-error-inside-a-macro.puml` | (Error) (expected status 400) | — | — |
|  | `T12.12` | `macro/T12.12-explicit-dollar-name.puml` | Regression case for Explicit Dollar Name. | SVG, preprocessor output | — |
|  | `T12.13` | `macro/T12.13-explicit-legacy-name.puml` | Regression case for Explicit Legacy Name. | SVG, preprocessor output | — |
|  | `T12.14` | `macro/T12.14-function-still-callable.puml` | Regression case for Function Still Callable. | SVG, preprocessor output | — |
|  | `T12.15` | `macro/T12.15-inline-value.puml` | Regression case for Inline Value. | SVG, preprocessor output | — |
|  | `T12.16` | `macro/T12.16-interpolation-first.puml` | Regression case for Interpolation First. | SVG, preprocessor output | — |
|  | `T12.17` | `macro/T12.17-invalid-explicit-name.puml` | (Error) (expected status 400) | — | — |
|  | `T12.18` | `macro/T12.18-keyword-arguments-and-defaults.puml` | Regression case for Keyword Arguments And Defaults. | SVG, preprocessor output | — |
|  | `T12.19` | `macro/T12.19-legacy-define-after-macro.puml` | (Error) (expected status 400) | — | — |
|  | `T12.20` | `macro/T12.20-macro-calls-macro-as-python.puml` | Regression case for Macro Calls Macro As Python. | SVG, preprocessor output | — |
|  | `T12.21` | `macro/T12.21-name-followed-directly-by-parenthesis.puml` | Regression case for Name Followed Directly By Parenthesis. | SVG, preprocessor output | — |
|  | `T12.22` | `macro/T12.22-no-arguments.puml` | Regression case for No Arguments. | SVG, preprocessor output | — |
|  | `T12.23` | `macro/T12.23-no-macro-no-change.puml` | Regression case for No Macro No Change. | SVG, preprocessor output | — |
|  | `T12.24` | `macro/T12.24-parentheses-inside-arguments.puml` | Regression case for Parentheses Inside Arguments. | SVG, preprocessor output | — |
|  | `T12.25` | `macro/T12.25-procedure-emits-lines.puml` | Regression case for Procedure Emits Lines. | SVG, preprocessor output | — |
|  | `T12.26` | `macro/T12.26-procedure-with-text-lines.puml` | Regression case for Procedure With Text Lines. | SVG, preprocessor output | — |
|  | `T12.27` | `macro/T12.27-puml-macro-alias.puml` | Regression case for Puml Macro Alias. | SVG, preprocessor output | — |
|  | `T12.28` | `macro/T12.28-quoted-and-bare-arguments.puml` | Regression case for Quoted And Bare Arguments. | SVG, preprocessor output | — |
|  | `T12.29` | `macro/T12.29-replaced-inside-quotes.puml` | Regression case for Replaced Inside Quotes. | SVG, preprocessor output | — |
|  | `T12.30` | `macro/T12.30-result-not-rescanned.puml` | Regression case for Result Not Rescanned. | SVG, preprocessor output | — |
|  | `T12.31` | `macro/T12.31-returns-none-and-emits-nothing.puml` | Regression case for Returns None And Emits Nothing. | SVG, preprocessor output | — |
|  | `T12.32` | `macro/T12.32-several-calls-per-line.puml` | Regression case for Several Calls Per Line. | SVG, preprocessor output | — |
|  | `T12.33` | `macro/T12.33-too-many-arguments.puml` | (Error) (expected status 400) | — | — |
| T13 — Metadata | `T13.01` | `metadata/T13.01-basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
|  | `T13.02` | `metadata/T13.02-block-text-keeps-indentation.puml` | Regression case for Block Text Keeps Indentation. | SVG, preprocessor output | — |
|  | `T13.03` | `metadata/T13.03-chart-pie-from-header.puml` | Chart Diagram | SVG, preprocessor output | — |
|  | `T13.04` | `metadata/T13.04-duplicate-key-is-an-error.puml` | (Error) (expected status 400) | — | — |
|  | `T13.05` | `metadata/T13.05-get-with-default.puml` | Regression case for Get With Default. | SVG, preprocessor output | — |
|  | `T13.06` | `metadata/T13.06-header-must-be-a-map.puml` | (Error) (expected status 400) | — | — |
|  | `T13.07` | `metadata/T13.07-header-without-python-is-ignored.puml` | (2 participants) | SVG | — |
|  | `T13.08` | `metadata/T13.08-keys-in-document-order.puml` | Regression case for Keys In Document Order. | SVG, preprocessor output | — |
|  | `T13.09` | `metadata/T13.09-nested-map-and-list.puml` | Regression case for Nested Map And List. | SVG, preprocessor output | — |
|  | `T13.10` | `metadata/T13.10-no-header-is-empty-dict.puml` | Regression case for No Header Is Empty Dict. | SVG, preprocessor output | — |
|  | `T13.11` | `metadata/T13.11-values-are-str.puml` | Regression case for Values Are Str. | SVG, preprocessor output | — |
| T14 — Puml | `T14.01` | `puml/T14.01-args-default-is-empty-dict.puml` | Regression case for Args Default Is Empty Dict. | SVG, preprocessor output | — |
|  | `T14.02` | `puml/T14.02-args-default-is-empty-dict2.puml` | Regression case for Args Default Is Empty Dict2. | SVG, preprocessor output | — |
|  | `T14.03` | `puml/T14.03-edition-is-jar-js-or-c.puml` | Regression case for Edition Is Jar Js Or C. | SVG, preprocessor output | — |
|  | `T14.04` | `puml/T14.04-edition-is-jar-js-or-c2.puml` | Regression case for Edition Is Jar Js Or C2. | SVG, preprocessor output | — |
|  | `T14.05` | `puml/T14.05-emit-alias.puml` | Regression case for Emit Alias. | SVG, preprocessor output | — |
|  | `T14.06` | `puml/T14.06-emit-several-lines.puml` | Regression case for Emit Several Lines. | SVG, preprocessor output | — |
|  | `T14.07` | `puml/T14.07-emit-wrong-type.puml` | (Error) (expected status 400) | — | — |
|  | `T14.08` | `puml/T14.08-error-can-be-caught.puml` | Regression case for Error Can Be Caught. | SVG, preprocessor output | — |
|  | `T14.09` | `puml/T14.09-error-can-be-caught2.puml` | Regression case for Error Can Be Caught2. | SVG, preprocessor output | — |
|  | `T14.10` | `puml/T14.10-error-is-reported-on-its-line.puml` | (Error) (expected status 400) | — | — |
|  | `T14.11` | `puml/T14.11-feature-same-as-legacy.puml` | Python gives booleans, the legacy function 1 and 0 (preproc) | SVG, preprocessor output | — |
|  | `T14.12` | `puml/T14.12-file-exists-same-as-legacy.puml` | the result depends on the security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
|  | `T14.13` | `puml/T14.13-getenv-same-as-legacy.puml` | PATH is not read in every security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
|  | `T14.14` | `puml/T14.14-import-of-a-user-module.puml` | (Error) (expected status 400) | — | — |
|  | `T14.15` | `puml/T14.15-import-statement-in-a-block.puml` | Regression case for Import Statement In A Block. | SVG, preprocessor output | — |
|  | `T14.16` | `puml/T14.16-import-statement-in-a-block2.puml` | Regression case for Import Statement In A Block2. | SVG, preprocessor output | — |
|  | `T14.17` | `puml/T14.17-json-dumps.puml` | Regression case for JSON Dumps. | SVG, preprocessor output | — |
|  | `T14.18` | `puml/T14.18-json-dumps2.puml` | Regression case for JSON Dumps2. | SVG, preprocessor output | — |
|  | `T14.19` | `puml/T14.19-json-loads.puml` | Regression case for JSON Loads. | SVG, preprocessor output | — |
|  | `T14.20` | `puml/T14.20-json-loads2.puml` | Regression case for JSON Loads2. | SVG, preprocessor output | — |
|  | `T14.21` | `puml/T14.21-json-loads-error-is-a-value-error.puml` | Regression case for JSON Loads Error Is A Value Error. | SVG, preprocessor output | — |
|  | `T14.22` | `puml/T14.22-json-loads-error-is-a-value-error2.puml` | Regression case for JSON Loads Error Is A Value Error2. | SVG, preprocessor output | — |
|  | `T14.23` | `puml/T14.23-json-round-trip-and-ascii.puml` | Regression case for JSON Round Trip And ASCII. | SVG, preprocessor output | — |
|  | `T14.24` | `puml/T14.24-json-round-trip-and-ascii2.puml` | Regression case for JSON Round Trip And Ascii2. | SVG, preprocessor output | — |
|  | `T14.25` | `puml/T14.25-log-returns-none.puml` | puml.log writes "[Log] ..." on the standard error, as !log does, and gives None (preproc) | SVG, preprocessor output | — |
|  | `T14.26` | `puml/T14.26-math-is-a-global.puml` | Regression case for Math Is A Global. | SVG, preprocessor output | — |
|  | `T14.27` | `puml/T14.27-math-is-a-global2.puml` | Regression case for Math Is A Global2. | SVG, preprocessor output | — |
|  | `T14.28` | `puml/T14.28-print-is-not-emit.puml` | Regression case for Print Is Not Emit. | SVG, preprocessor output | — |
|  | `T14.29` | `puml/T14.29-puml-is-a-global.puml` | Regression case for Puml Is A Global. | SVG, preprocessor output | — |
|  | `T14.30` | `puml/T14.30-random-bad-range.puml` | an empty range is a ValueError (the legacy function fails with a Java exception) (preproc) | SVG, preprocessor output | — |
|  | `T14.31` | `puml/T14.31-random-range.puml` | the draws are not the same from one run to the next, so the test checks the range (preproc) | SVG, preprocessor output | — |
|  | `T14.32` | `puml/T14.32-random-same-as-legacy.puml` | the only draws that are the same every time: one value (preproc) | SVG, preprocessor output | — |
|  | `T14.33` | `puml/T14.33-read-json-file.puml` | the text of a JSON file goes to json.loads (preproc) | SVG, preprocessor output | — |
|  | `T14.34` | `puml/T14.34-read-missing-file.puml` | a file that is not found is a RuntimeError (preproc) | SVG, preprocessor output | — |
|  | `T14.35` | `puml/T14.35-read-newlines.puml` | read_crlf.txt holds "one" CR LF "two" CR "three" LF; as Python reads a text (preproc) | SVG, preprocessor output | — |
|  | `T14.36` | `puml/T14.36-read-text-file.puml` | the file is found like an included one, from the folder of the diagram (preproc) | SVG, preprocessor output | — |
|  | `T14.37` | `puml/T14.37-source-same-as-legacy.puml` | Regression case for Source Same As Legacy. | SVG, preprocessor output | — |
|  | `T14.38` | `puml/T14.38-special-chars-bad-argument.puml` | these functions take no argument, like the legacy ones (preproc) | preprocessor output | — |
|  | `T14.39` | `puml/T14.39-special-chars-same-as-legacy.puml` | the same characters, from %function() and from puml.function() (preproc) | preprocessor output | — |
|  | `T14.40` | `puml/T14.40-theme-read-when-called.puml` | puml.theme() is a function: the theme of a later !theme line is (preproc) | SVG, preprocessor output | — |
|  | `T14.41` | `puml/T14.41-theme-same-as-legacy.puml` | the title is "True 9", puml.theme() is the dict of the metadata of the theme | SVG | — |
|  | `T14.42` | `puml/T14.42-theme-without-theme.puml` | Regression case for Theme Without Theme. | SVG, preprocessor output | — |
|  | `T14.43` | `puml/T14.43-version-and-edition.puml` | Regression case for Version And Edition. | SVG, preprocessor output | — |
|  | `T14.44` | `puml/T14.44-version-and-edition2.puml` | Regression case for Version And Edition2. | SVG, preprocessor output | — |
|  | `T14.45` | `puml/T14.45-version-is-the-legacy-version.puml` | Regression case for Version Is The Legacy Version. | SVG, preprocessor output | — |
|  | `T14.46` | `puml/T14.46-warning-bad-arguments.puml` | no argument, or an argument that is not a str, is a TypeError (preproc) | SVG, preprocessor output | — |
|  | `T14.47` | `puml/T14.47-warning-banner.puml` | a banner with the two lines "be careful" and "second line" above the diagram | SVG | — |
|  | `T14.48` | `puml/T14.48-warning-same-twice.puml` | the same warning twice is shown once (the warnings of a diagram are a set) | SVG | — |
|  | `T14.49` | `puml/T14.49-xargs-after-startuml.puml` | the first line of the diagram, @startuml included, as %xargs() gives (preproc) | SVG, preprocessor output | — |
|  | `T14.50` | `puml/T14.50-xargs-same-as-legacy.puml` | Regression case for Xargs Same As Legacy. | SVG, preprocessor output | — |
| T15 — Recipes | `T15.01` | `recipes/T15.01-splitstr-and-json-set.puml` | each pair of lines is the same value (the legacy prints JSON without spaces, json.dumps with) (preproc) | SVG, preprocessor output | — |
| T16 — Time | `T16.01` | `time/T16.01-clock.puml` | the clock itself is the only thing that changes from one run to the next, so the (preproc) | SVG, preprocessor output | — |
|  | `T16.02` | `time/T16.02-ctime-and-asctime.puml` | the format of the C locale; the day is padded with a space (preproc) | SVG, preprocessor output | — |
|  | `T16.03` | `time/T16.03-gmtime-fields.puml` | year, month, day, hour, minute, second, weekday (Monday is 0), day of the year, 0 (preproc) | SVG, preprocessor output | — |
|  | `T16.04` | `time/T16.04-mktime.puml` | the inverse of gmtime, as if the tuple were UTC (CPython gives these numbers when TZ is UTC) (preproc) | SVG, preprocessor output | — |
|  | `T16.05` | `time/T16.05-mktime-carries.puml` | the fields out of range are carried over, as the C function does (preproc) | SVG, preprocessor output | — |
|  | `T16.06` | `time/T16.06-no-local-time-zone.puml` | there is no local time zone: localtime is gmtime, timezone is 0 (preproc) | SVG, preprocessor output | — |
|  | `T16.07` | `time/T16.07-out-of-range.puml` | the years 1 to 9999 only: a timestamp out of them is an OverflowError (CPython goes further) (preproc) | SVG, preprocessor output | — |
|  | `T16.08` | `time/T16.08-strftime-strict.puml` | not like glibc, a directive that is not in C99 is a ValueError, on every machine (preproc) | SVG, preprocessor output | — |
