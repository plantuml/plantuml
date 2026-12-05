# Python diagram fixtures — Vega test plan

## Objective

Provide requirement-based non-regression tests for the python-related language and diagram fixtures, grouped by the behavior under test.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Basic | 7 |
| R02 | Blocks | 21 |
| R03 | Classes | 25 |
| R04 | Classify | 14 |
| R05 | Color | 7 |
| R06 | Datetime | 6 |
| R07 | Errors | 20 |
| R08 | Gutter | 15 |
| R09 | Interpolation | 28 |
| R10 | Language | 18 |
| R11 | Legacy | 24 |
| R12 | Macro | 33 |
| R13 | Metadata | 11 |
| R14 | Puml | 50 |
| R15 | Recipes | 1 |
| R16 | Time | 8 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Basic | `R01.01` | `basic/R01.01-python-basic.puml` | Regression case for Python Basic. | SVG, preprocessor output | — |
|  | `R01.02` | `basic/R01.02-python-basic2.puml` | Regression case for Python Basic2. | SVG, preprocessor output | — |
|  | `R01.03` | `basic/R01.03-python-classify.puml` | Regression case for Python Classify. | SVG, preprocessor output | — |
|  | `R01.04` | `basic/R01.04-python-classify2.puml` | Regression case for Python Classify2. | SVG, preprocessor output | — |
|  | `R01.05` | `basic/R01.05-python-emit.puml` | Regression case for Python Emit. | SVG, preprocessor output | — |
|  | `R01.06` | `basic/R01.06-python-puml.puml` | Regression case for Python Puml. | SVG, preprocessor output | — |
|  | `R01.07` | `basic/R01.07-python-puml2.puml` | Regression case for Python Puml2. | SVG, preprocessor output | — |
| R02 — Blocks | `R02.01` | `blocks/R02.01-bang-inside-string.puml` | Regression case for Bang Inside String. | SVG, preprocessor output | — |
|  | `R02.02` | `blocks/R02.02-bang-inside-string2.puml` | Regression case for Bang Inside String2. | SVG, preprocessor output | — |
|  | `R02.03` | `blocks/R02.03-basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
|  | `R02.04` | `blocks/R02.04-basic2.puml` | Regression case for Basic2. | SVG, preprocessor output | — |
|  | `R02.05` | `blocks/R02.05-decorator.puml` | Regression case for Decorator. | SVG, preprocessor output | — |
|  | `R02.06` | `blocks/R02.06-def-then-used-by-gutter-line.puml` | Regression case for Def Then Used By Gutter Line. | SVG, preprocessor output | — |
|  | `R02.07` | `blocks/R02.07-def-then-used-by-gutter-line2.puml` | Regression case for Def Then Used By Gutter Line2. | SVG, preprocessor output | — |
|  | `R02.08` | `blocks/R02.08-endpy-without-python.puml` | (Error) (expected status 400) | — | — |
|  | `R02.09` | `blocks/R02.09-hash-comment.puml` | Regression case for Hash Comment. | SVG, preprocessor output | — |
|  | `R02.10` | `blocks/R02.10-hash-comment2.puml` | Regression case for Hash Comment2. | SVG, preprocessor output | — |
|  | `R02.11` | `blocks/R02.11-indented-directives.puml` | Regression case for Indented Directives. | SVG, preprocessor output | — |
|  | `R02.12` | `blocks/R02.12-indented-directives2.puml` | Regression case for Indented Directives2. | SVG, preprocessor output | — |
|  | `R02.13` | `blocks/R02.13-legacy-not-applied-inside.puml` | Regression case for Legacy Not Applied Inside. | SVG, preprocessor output | — |
|  | `R02.14` | `blocks/R02.14-legacy-not-applied-inside2.puml` | Regression case for Legacy Not Applied Inside2. | SVG, preprocessor output | — |
|  | `R02.15` | `blocks/R02.15-quote-is-python-string.puml` | Regression case for Quote Is Python String. | SVG, preprocessor output | — |
|  | `R02.16` | `blocks/R02.16-quote-is-python-string2.puml` | Regression case for Quote Is Python String2. | SVG, preprocessor output | — |
|  | `R02.17` | `blocks/R02.17-state-shared-between-chunks.puml` | Regression case for State Shared Between Chunks. | SVG, preprocessor output | — |
|  | `R02.18` | `blocks/R02.18-state-shared-between-chunks2.puml` | Regression case for State Shared Between Chunks2. | SVG, preprocessor output | — |
|  | `R02.19` | `blocks/R02.19-two-blocks.puml` | Regression case for Two Blocks. | SVG, preprocessor output | — |
|  | `R02.20` | `blocks/R02.20-two-blocks2.puml` | Regression case for Two Blocks2. | SVG, preprocessor output | — |
|  | `R02.21` | `blocks/R02.21-unterminated.puml` | (Error) (expected status 400) | — | — |
| R03 — Classes | `R03.01` | `classes/R03.01-bound-method-kept.puml` | Regression case for Bound Method Kept. | SVG, preprocessor output | — |
|  | `R03.02` | `classes/R03.02-class-attribute-counter.puml` | Regression case for Class Attribute Counter. | SVG, preprocessor output | — |
|  | `R03.03` | `classes/R03.03-class-built-in-a-function.puml` | Regression case for Class Built In A Function. | SVG, preprocessor output | — |
|  | `R03.04` | `classes/R03.04-class-in-a-python-block.puml` | Regression case for Class In A Python Block. | SVG, preprocessor output | — |
|  | `R03.05` | `classes/R03.05-default-and-keyword-arguments.puml` | Regression case for Default And Keyword Arguments. | SVG, preprocessor output | — |
|  | `R03.06` | `classes/R03.06-exception-hierarchy.puml` | Regression case for Exception Hierarchy. | SVG, preprocessor output | — |
|  | `R03.07` | `classes/R03.07-fluent-builder.puml` | Regression case for Fluent Builder. | SVG, preprocessor output | — |
|  | `R03.08` | `classes/R03.08-inheritance-and-override.puml` | Regression case for Inheritance And Override. | SVG, preprocessor output | — |
|  | `R03.09` | `classes/R03.09-instance-repr-has-no-address.puml` | Regression case for Instance Repr Has No Address. | SVG, preprocessor output | — |
|  | `R03.10` | `classes/R03.10-instances-in-a-loop.puml` | Regression case for Instances In A Loop. | SVG, preprocessor output | — |
|  | `R03.11` | `classes/R03.11-isinstance-dispatch.puml` | Regression case for Isinstance Dispatch. | SVG, preprocessor output | — |
|  | `R03.12` | `classes/R03.12-method-returns-text.puml` | Regression case for Method Returns Text. | SVG, preprocessor output | — |
|  | `R03.13` | `classes/R03.13-method-with-text-lines.puml` | Regression case for Method With Text Lines. | SVG, preprocessor output | — |
|  | `R03.14` | `classes/R03.14-nested-class.puml` | Regression case for Nested Class. | SVG, preprocessor output | — |
|  | `R03.15` | `classes/R03.15-ordering-sorts-objects.puml` | the participants come in the order of the objects (preproc) | SVG, preprocessor output | — |
|  | `R03.16` | `classes/R03.16-private-attribute.puml` | Regression case for Private Attribute. | SVG, preprocessor output | — |
|  | `R03.17` | `classes/R03.17-sorted-by-attribute.puml` | Regression case for Sorted By Attribute. | SVG, preprocessor output | — |
|  | `R03.18` | `classes/R03.18-str-and-repr-in-text.puml` | the text of an object is its __str__, and its __repr__ in a list (preproc) | SVG, preprocessor output | — |
|  | `R03.19` | `classes/R03.19-subclassing-list-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `R03.20` | `classes/R03.20-super-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `R03.21` | `classes/R03.21-text-line-in-class-body.puml` | (Error) (expected status 400) | — | — |
|  | `R03.22` | `classes/R03.22-type-and-name.puml` | Regression case for Type And Name. | SVG, preprocessor output | — |
|  | `R03.23` | `classes/R03.23-uncaught-user-exception.puml` | (Error) (expected status 400) | — | — |
|  | `R03.24` | `classes/R03.24-user-exception-caught.puml` | Regression case for User Exception Caught. | SVG, preprocessor output | — |
|  | `R03.25` | `classes/R03.25-with-a-macro.puml` | Regression case for With A Macro. | SVG, preprocessor output | — |
| R04 — Classify | `R04.01` | `classify/R04.01-attribute-call.puml` | Regression case for Attribute Call. | SVG, preprocessor output | — |
|  | `R04.02` | `classify/R04.02-attribute-call2.puml` | Regression case for Attribute Call2. | SVG, preprocessor output | — |
|  | `R04.03` | `classify/R04.03-augmented-assignments.puml` | Regression case for Augmented Assignments. | SVG, preprocessor output | — |
|  | `R04.04` | `classify/R04.04-augmented-assignments2.puml` | Regression case for Augmented Assignments2. | SVG, preprocessor output | — |
|  | `R04.05` | `classify/R04.05-bang-digit-parenthesis-bracket.puml` | Regression case for Bang Digit Parenthesis Bracket. | SVG, preprocessor output | — |
|  | `R04.06` | `classify/R04.06-bang-escape-in-block.puml` | Regression case for Bang Escape In Block. | SVG, preprocessor output | — |
|  | `R04.07` | `classify/R04.07-bang-escape-in-note.puml` | Regression case for Bang Escape In Note. | SVG, preprocessor output | — |
|  | `R04.08` | `classify/R04.08-bang-escape-in-procedure.puml` | Regression case for Bang Escape In Procedure. | SVG, preprocessor output | — |
|  | `R04.09` | `classify/R04.09-bang-word-in-note-is-python.puml` | (Error) (expected status 400) | — | — |
|  | `R04.10` | `classify/R04.10-directive-typo-is-python.puml` | (Error) (expected status 400) | — | — |
|  | `R04.11` | `classify/R04.11-double-equal-is-not-assignment.puml` | Regression case for Double Equal Is Not Assignment. | SVG, preprocessor output | — |
|  | `R04.12` | `classify/R04.12-space-after-bang.puml` | (Error) (expected status 400) | — | — |
|  | `R04.13` | `classify/R04.13-subscript-assignment.puml` | Regression case for Subscript Assignment. | SVG, preprocessor output | — |
|  | `R04.14` | `classify/R04.14-subscript-assignment2.puml` | Regression case for Subscript Assignment2. | SVG, preprocessor output | — |
| R05 — Color | `R05.01` | `color/R05.01-darken-lighten-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `R05.02` | `color/R05.02-hsl-color-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `R05.03` | `color/R05.03-import-color.puml` | Regression case for Import Color. | SVG, preprocessor output | — |
|  | `R05.04` | `color/R05.04-is-dark-is-light.puml` | the legacy functions print 1 and 0, Python prints True and False (preproc) | SVG, preprocessor output | — |
|  | `R05.05` | `color/R05.05-no-such-color.puml` | (Error) (expected status 400) | — | — |
|  | `R05.06` | `color/R05.06-reverse-same-as-legacy.puml` | each pair of lines is the same colour (preproc) | SVG, preprocessor output | — |
|  | `R05.07` | `color/R05.07-usable-in-a-function.puml` | the colour of a participant follows the background (preproc) | SVG, preprocessor output | — |
| R06 — Datetime | `R06.01` | `datetime/R06.01-bad-date-is-an-error.puml` | (Error) (expected status 400) | — | — |
|  | `R06.02` | `datetime/R06.02-date-arithmetic.puml` | the arithmetic of CPython with the methods that exist, without operators (preproc) | SVG, preprocessor output | — |
|  | `R06.03` | `datetime/R06.03-equality-and-dict-keys.puml` | the dates are compared by value: ==, in, dict keys, sorted (preproc) | SVG, preprocessor output | — |
|  | `R06.04` | `datetime/R06.04-iso-text.puml` | a date read from text, and written back in other forms (preproc) | SVG, preprocessor output | — |
|  | `R06.05` | `datetime/R06.05-native-class-rules.puml` | the instances cannot be changed and the classes cannot be subclassed (preproc) | SVG, preprocessor output | — |
|  | `R06.06` | `datetime/R06.06-now-is-a-datetime.puml` | the clock changes, so only the shape is checked; the time zone is UTC (preproc) | SVG, preprocessor output | — |
| R07 — Errors | `R07.01` | `errors/R07.01-endless-loop-is-stopped.puml` | (Error) (expected status 400) | — | — |
|  | `R07.02` | `errors/R07.02-endless-loop-not-catchable.puml` | (Error) (expected status 400) | — | — |
|  | `R07.03` | `errors/R07.03-endless-loop-not-catchable2.puml` | (Error) (expected status 400) | — | — |
|  | `R07.04` | `errors/R07.04-error-after-some-output.puml` | (Error) (expected status 400) | — | — |
|  | `R07.05` | `errors/R07.05-error-after-some-output2.puml` | (Error) (expected status 400) | — | — |
|  | `R07.06` | `errors/R07.06-error-in-function-of-earlier-chunk.puml` | (Error) (expected status 400) | — | — |
|  | `R07.07` | `errors/R07.07-if-without-colon-is-legacy.puml` | (Error) (expected status 400) | — | — |
|  | `R07.08` | `errors/R07.08-missing-colon-else.puml` | (Error) (expected status 400) | — | — |
|  | `R07.09` | `errors/R07.09-missing-colon-for.puml` | (Error) (expected status 400) | — | — |
|  | `R07.10` | `errors/R07.10-missing-colon-for-second-line.puml` | (Error) (expected status 400) | — | — |
|  | `R07.11` | `errors/R07.11-missing-colon-if-unknown-function.puml` | (Error) (expected status 400) | — | — |
|  | `R07.12` | `errors/R07.12-missing-colon-while-operator.puml` | (Error) (expected status 400) | — | — |
|  | `R07.13` | `errors/R07.13-no-hint-in-a-legacy-diagram.puml` | (Error) (expected status 400) | — | — |
|  | `R07.14` | `errors/R07.14-no-hint-when-not-python.puml` | (Error) (expected status 400) | — | — |
|  | `R07.15` | `errors/R07.15-python-error-in-included-file.puml` | (Error) (expected status 400) | — | — |
|  | `R07.16` | `errors/R07.16-recursion-is-catchable.puml` | Regression case for Recursion Is Catchable. | SVG, preprocessor output | — |
|  | `R07.17` | `errors/R07.17-recursion-is-catchable2.puml` | Regression case for Recursion Is Catchable2. | SVG, preprocessor output | — |
|  | `R07.18` | `errors/R07.18-runtime-error-line.puml` | (Error) (expected status 400) | — | — |
|  | `R07.19` | `errors/R07.19-second-line-of-a-block.puml` | (Error) (expected status 400) | — | — |
|  | `R07.20` | `errors/R07.20-syntax-error-line.puml` | (Error) (expected status 400) | — | — |
| R08 — Gutter | `R08.01` | `gutter/R08.01-blank-line-in-block.puml` | Regression case for Blank Line In Block. | SVG, preprocessor output | — |
|  | `R08.02` | `gutter/R08.02-dedent-closes-block.puml` | Regression case for Dedent Closes Block. | SVG, preprocessor output | — |
|  | `R08.03` | `gutter/R08.03-function-returns-value.puml` | Regression case for Function Returns Value. | SVG, preprocessor output | — |
|  | `R08.04` | `gutter/R08.04-if-else-text.puml` | Regression case for If Else Text. | SVG, preprocessor output | — |
|  | `R08.05` | `gutter/R08.05-loop-enumerate.puml` | Regression case for Loop Enumerate. | SVG, preprocessor output | — |
|  | `R08.06` | `gutter/R08.06-loop-text.puml` | Regression case for Loop Text. | SVG, preprocessor output | — |
|  | `R08.07` | `gutter/R08.07-nested-loops.puml` | Regression case for Nested Loops. | SVG, preprocessor output | — |
|  | `R08.08` | `gutter/R08.08-procedure-calls-procedure.puml` | Regression case for Procedure Calls Procedure. | SVG, preprocessor output | — |
|  | `R08.09` | `gutter/R08.09-procedure-emit-body.puml` | Regression case for Procedure Emit Body. | SVG, preprocessor output | — |
|  | `R08.10` | `gutter/R08.10-procedure-mixed.puml` | Regression case for Procedure Mixed. | SVG, preprocessor output | — |
|  | `R08.11` | `gutter/R08.11-procedure-recursive.puml` | Regression case for Procedure Recursive. | SVG, preprocessor output | — |
|  | `R08.12` | `gutter/R08.12-procedure-text-body.puml` | Regression case for Procedure Text Body. | SVG, preprocessor output | — |
|  | `R08.13` | `gutter/R08.13-tab-indentation-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `R08.14` | `gutter/R08.14-text-before-any-python.puml` | Regression case for Text Before Any Python. | SVG, preprocessor output | — |
|  | `R08.15` | `gutter/R08.15-text-column0-is-top-level.puml` | Regression case for Text Column0 Is Top Level. | SVG, preprocessor output | — |
| R09 — Interpolation | `R09.01` | `interpolation/R09.01-bool-none-float.puml` | Regression case for Bool None Float. | SVG, preprocessor output | — |
|  | `R09.02` | `interpolation/R09.02-closing-brace-in-string.puml` | Regression case for Closing Brace In String. | SVG, preprocessor output | — |
|  | `R09.03` | `interpolation/R09.03-colon-and-bang-inside-expressions.puml` | Regression case for Colon And Bang Inside Expressions. | SVG, preprocessor output | — |
|  | `R09.04` | `interpolation/R09.04-conversion-r-s.puml` | Regression case for Conversion R S. | SVG, preprocessor output | — |
|  | `R09.05` | `interpolation/R09.05-dict-and-list-access.puml` | Regression case for Dict And List Access. | SVG, preprocessor output | — |
|  | `R09.06` | `interpolation/R09.06-dollar-brace-is-plain-text.puml` | Regression case for Dollar Brace Is Plain Text. | SVG, preprocessor output | — |
|  | `R09.07` | `interpolation/R09.07-error-kept-without-python.puml` | Regression case for Error Kept Without Python. | SVG, preprocessor output | — |
|  | `R09.08` | `interpolation/R09.08-error-raised-when-python-is-later.puml` | (Error) (expected status 400) | — | — |
|  | `R09.09` | `interpolation/R09.09-escape-bang.puml` | Regression case for Escape Bang. | SVG, preprocessor output | — |
|  | `R09.10` | `interpolation/R09.10-escape-bang-in-block.puml` | Regression case for Escape Bang In Block. | SVG, preprocessor output | — |
|  | `R09.11` | `interpolation/R09.11-expression.puml` | Regression case for Expression. | SVG, preprocessor output | — |
|  | `R09.12` | `interpolation/R09.12-format-spec.puml` | Regression case for Format Spec. | SVG, preprocessor output | — |
|  | `R09.13` | `interpolation/R09.13-format-spec-alignment.puml` | Regression case for Format Spec Alignment. | SVG, preprocessor output | — |
|  | `R09.14` | `interpolation/R09.14-format-spec-does-not-apply.puml` | (Error) (expected status 400) | — | — |
|  | `R09.15` | `interpolation/R09.15-format-spec-in-a-block.puml` | Regression case for Format Spec In A Block. | SVG, preprocessor output | — |
|  | `R09.16` | `interpolation/R09.16-format-spec-numbers.puml` | Regression case for Format Spec Numbers. | SVG, preprocessor output | — |
|  | `R09.17` | `interpolation/R09.17-format-spec-without-python.puml` | Regression case for Format Spec Without Python. | SVG, preprocessor output | — |
|  | `R09.18` | `interpolation/R09.18-function-call.puml` | Regression case for Function Call. | SVG, preprocessor output | — |
|  | `R09.19` | `interpolation/R09.19-invalid-conversion.puml` | (Error) (expected status 400) | — | — |
|  | `R09.20` | `interpolation/R09.20-legacy-variable-beside.puml` | Regression case for Legacy Variable Beside. | SVG, preprocessor output | — |
|  | `R09.21` | `interpolation/R09.21-line-starts-with-interpolation.puml` | Regression case for Line Starts With Interpolation. | SVG, preprocessor output | — |
|  | `R09.22` | `interpolation/R09.22-nested-format-spec-is-rejected.puml` | (Error) (expected status 400) | — | — |
|  | `R09.23` | `interpolation/R09.23-not-a-python-diagram.puml` | Regression case for Not A Python Diagram. | SVG, preprocessor output | — |
|  | `R09.24` | `interpolation/R09.24-simple.puml` | Regression case for Simple. | SVG, preprocessor output | — |
|  | `R09.25` | `interpolation/R09.25-string-and-fstring.puml` | Regression case for String And Fstring. | SVG, preprocessor output | — |
|  | `R09.26` | `interpolation/R09.26-two-per-line.puml` | Regression case for Two Per Line. | SVG, preprocessor output | — |
|  | `R09.27` | `interpolation/R09.27-undefined-name-is-an-error.puml` | (Error) (expected status 400) | SVG | — |
|  | `R09.28` | `interpolation/R09.28-without-python-line.puml` | Regression case for Without Python Line. | SVG, preprocessor output | — |
| R10 — Language | `R10.01` | `language/R10.01-closure.puml` | Regression case for Closure. | SVG, preprocessor output | — |
|  | `R10.02` | `language/R10.02-closure2.puml` | Regression case for Closure2. | SVG, preprocessor output | — |
|  | `R10.03` | `language/R10.03-comprehension-emit.puml` | Regression case for Comprehension Emit. | SVG, preprocessor output | — |
|  | `R10.04` | `language/R10.04-comprehension-emit2.puml` | Regression case for Comprehension Emit2. | SVG, preprocessor output | — |
|  | `R10.05` | `language/R10.05-dict-iteration-order.puml` | Regression case for Dict Iteration Order. | SVG, preprocessor output | — |
|  | `R10.06` | `language/R10.06-dict-iteration-order2.puml` | Regression case for Dict Iteration Order2. | SVG, preprocessor output | — |
|  | `R10.07` | `language/R10.07-dollar-name-is-not-python.puml` | (Error) (expected status 400) | — | — |
|  | `R10.08` | `language/R10.08-f-string-format.puml` | Regression case for F String Format. | SVG, preprocessor output | — |
|  | `R10.09` | `language/R10.09-f-string-format2.puml` | Regression case for F String Format2. | SVG, preprocessor output | — |
|  | `R10.10` | `language/R10.10-global-in-def.puml` | Regression case for Global In Def. | SVG, preprocessor output | — |
|  | `R10.11` | `language/R10.11-global-in-def2.puml` | Regression case for Global In Def2. | SVG, preprocessor output | — |
|  | `R10.12` | `language/R10.12-int-overflow-is-32-bits.puml` | (Error) (expected status 400) | — | — |
|  | `R10.13` | `language/R10.13-try-except.puml` | Regression case for Try Except. | SVG, preprocessor output | — |
|  | `R10.14` | `language/R10.14-try-except2.puml` | Regression case for Try Except2. | SVG, preprocessor output | — |
|  | `R10.15` | `language/R10.15-unsupported-class.puml` | (Error) (expected status 400) | — | — |
|  | `R10.16` | `language/R10.16-unsupported-with.puml` | (Error) (expected status 400) | — | — |
|  | `R10.17` | `language/R10.17-while-with-colon-is-python.puml` | Regression case for While With Colon Is Python. | SVG, preprocessor output | — |
|  | `R10.18` | `language/R10.18-while-with-colon-is-python2.puml` | Regression case for While With Colon Is Python2. | SVG, preprocessor output | — |
| R11 — Legacy | `R11.01` | `legacy/R11.01-adaml-constant.puml` | Regression case for Adaml Constant. | preprocessor output | — |
|  | `R11.02` | `legacy/R11.02-assignment-without-dollar-and-legacy-call.puml` | Regression case for Assignment Without Dollar And Legacy Call. | preprocessor output | — |
|  | `R11.03` | `legacy/R11.03-assignment-without-dollar-beside-python.puml` | Regression case for Assignment Without Dollar Beside Python. | SVG, preprocessor output | — |
|  | `R11.04` | `legacy/R11.04-assignment-without-dollar-stays-legacy.puml` | Regression case for Assignment Without Dollar Stays Legacy. | preprocessor output | — |
|  | `R11.05` | `legacy/R11.05-assignment-without-dollar-warning.puml` | Regression case for Assignment Without Dollar Warning. | SVG, preprocessor output | — |
|  | `R11.06` | `legacy/R11.06-define-untouched.puml` | Regression case for Define Untouched. | SVG, preprocessor output | — |
|  | `R11.07` | `legacy/R11.07-dollar-variable-stays-legacy.puml` | Regression case for Dollar Variable Stays Legacy. | SVG, preprocessor output | — |
|  | `R11.08` | `legacy/R11.08-emit-does-not-include.puml` | Regression case for Emit Does Not Include. | SVG, preprocessor output | — |
|  | `R11.09` | `legacy/R11.09-function-beside-python-def.puml` | Regression case for Function Beside Python Def. | SVG, preprocessor output | — |
|  | `R11.10` | `legacy/R11.10-include-defines-python.puml` | Regression case for Include Defines Python. | SVG, preprocessor output | — |
|  | `R11.11` | `legacy/R11.11-include-defines-python2.puml` | Regression case for Include Defines Python2. | SVG, preprocessor output | — |
|  | `R11.12` | `legacy/R11.12-include-then-python.puml` | Regression case for Include Then Python. | SVG | — |
|  | `R11.13` | `legacy/R11.13-include-then-python2.puml` | Regression case for Include Then Python2. | SVG | — |
|  | `R11.14` | `legacy/R11.14-legacy-if-beside-python.puml` | Regression case for Legacy If Beside Python. | SVG, preprocessor output | — |
|  | `R11.15` | `legacy/R11.15-legacy-while-without-colon.puml` | Regression case for Legacy While Without Colon. | SVG, preprocessor output | — |
|  | `R11.16` | `legacy/R11.16-pragma-untouched.puml` | Regression case for Pragma Untouched. | SVG, preprocessor output | — |
|  | `R11.17` | `legacy/R11.17-pragma-untouched2.puml` | Regression case for Pragma Untouched2. | SVG, preprocessor output | — |
|  | `R11.18` | `legacy/R11.18-preprocessor-output-not-reprocessed.puml` | Regression case for Preprocessor Output Not Reprocessed. | SVG, preprocessor output | — |
|  | `R11.19` | `legacy/R11.19-procedure-called-with-bang.puml` | Regression case for Procedure Called With Bang. | preprocessor output | — |
|  | `R11.20` | `legacy/R11.20-python-and-legacy-variables-are-separate.puml` | Regression case for Python And Legacy Variables Are Separate. | SVG, preprocessor output | — |
|  | `R11.21` | `legacy/R11.21-question-equal-stays-legacy.puml` | Regression case for Question Equal Stays Legacy. | SVG, preprocessor output | — |
|  | `R11.22` | `legacy/R11.22-return-inside-python-def.puml` | Regression case for Return Inside Python Def. | SVG, preprocessor output | — |
|  | `R11.23` | `legacy/R11.23-theme-untouched.puml` | Regression case for Theme Untouched. | SVG | — |
|  | `R11.24` | `legacy/R11.24-theme-untouched2.puml` | Regression case for Theme Untouched2. | SVG | — |
| R12 — Macro | `R12.01` | `macro/R12.01-arguments-are-strings.puml` | Regression case for Arguments Are Strings. | SVG, preprocessor output | — |
|  | `R12.02` | `macro/R12.02-arguments-are-strings2.puml` | Regression case for Arguments Are Strings2. | SVG, preprocessor output | — |
|  | `R12.03` | `macro/R12.03-arguments-are-strings3.puml` | Regression case for Arguments Are Strings3. | SVG, preprocessor output | — |
|  | `R12.04` | `macro/R12.04-called-from-a-legacy-procedure.puml` | Regression case for Called From A Legacy Procedure. | SVG, preprocessor output | — |
|  | `R12.05` | `macro/R12.05-called-inside-a-python-block.puml` | Regression case for Called Inside A Python Block. | SVG, preprocessor output | — |
|  | `R12.06` | `macro/R12.06-conflict-with-legacy-define.puml` | (Error) (expected status 400) | — | — |
|  | `R12.07` | `macro/R12.07-declared-before-use.puml` | Regression case for Declared Before Use. | SVG, preprocessor output | — |
|  | `R12.08` | `macro/R12.08-declared-on-a-bang-line.puml` | Regression case for Declared On A Bang Line. | SVG, preprocessor output | — |
|  | `R12.09` | `macro/R12.09-duplicate-declaration.puml` | (Error) (expected status 400) | — | — |
|  | `R12.10` | `macro/R12.10-emits-then-returns.puml` | Regression case for Emits Then Returns. | SVG, preprocessor output | — |
|  | `R12.11` | `macro/R12.11-error-inside-a-macro.puml` | (Error) (expected status 400) | — | — |
|  | `R12.12` | `macro/R12.12-explicit-dollar-name.puml` | Regression case for Explicit Dollar Name. | SVG, preprocessor output | — |
|  | `R12.13` | `macro/R12.13-explicit-legacy-name.puml` | Regression case for Explicit Legacy Name. | SVG, preprocessor output | — |
|  | `R12.14` | `macro/R12.14-function-still-callable.puml` | Regression case for Function Still Callable. | SVG, preprocessor output | — |
|  | `R12.15` | `macro/R12.15-inline-value.puml` | Regression case for Inline Value. | SVG, preprocessor output | — |
|  | `R12.16` | `macro/R12.16-interpolation-first.puml` | Regression case for Interpolation First. | SVG, preprocessor output | — |
|  | `R12.17` | `macro/R12.17-invalid-explicit-name.puml` | (Error) (expected status 400) | — | — |
|  | `R12.18` | `macro/R12.18-keyword-arguments-and-defaults.puml` | Regression case for Keyword Arguments And Defaults. | SVG, preprocessor output | — |
|  | `R12.19` | `macro/R12.19-legacy-define-after-macro.puml` | (Error) (expected status 400) | — | — |
|  | `R12.20` | `macro/R12.20-macro-calls-macro-as-python.puml` | Regression case for Macro Calls Macro As Python. | SVG, preprocessor output | — |
|  | `R12.21` | `macro/R12.21-name-followed-directly-by-parenthesis.puml` | Regression case for Name Followed Directly By Parenthesis. | SVG, preprocessor output | — |
|  | `R12.22` | `macro/R12.22-no-arguments.puml` | Regression case for No Arguments. | SVG, preprocessor output | — |
|  | `R12.23` | `macro/R12.23-no-macro-no-change.puml` | Regression case for No Macro No Change. | SVG, preprocessor output | — |
|  | `R12.24` | `macro/R12.24-parentheses-inside-arguments.puml` | Regression case for Parentheses Inside Arguments. | SVG, preprocessor output | — |
|  | `R12.25` | `macro/R12.25-procedure-emits-lines.puml` | Regression case for Procedure Emits Lines. | SVG, preprocessor output | — |
|  | `R12.26` | `macro/R12.26-procedure-with-text-lines.puml` | Regression case for Procedure With Text Lines. | SVG, preprocessor output | — |
|  | `R12.27` | `macro/R12.27-puml-macro-alias.puml` | Regression case for Puml Macro Alias. | SVG, preprocessor output | — |
|  | `R12.28` | `macro/R12.28-quoted-and-bare-arguments.puml` | Regression case for Quoted And Bare Arguments. | SVG, preprocessor output | — |
|  | `R12.29` | `macro/R12.29-replaced-inside-quotes.puml` | Regression case for Replaced Inside Quotes. | SVG, preprocessor output | — |
|  | `R12.30` | `macro/R12.30-result-not-rescanned.puml` | Regression case for Result Not Rescanned. | SVG, preprocessor output | — |
|  | `R12.31` | `macro/R12.31-returns-none-and-emits-nothing.puml` | Regression case for Returns None And Emits Nothing. | SVG, preprocessor output | — |
|  | `R12.32` | `macro/R12.32-several-calls-per-line.puml` | Regression case for Several Calls Per Line. | SVG, preprocessor output | — |
|  | `R12.33` | `macro/R12.33-too-many-arguments.puml` | (Error) (expected status 400) | — | — |
| R13 — Metadata | `R13.01` | `metadata/R13.01-basic.puml` | Regression case for Basic. | SVG, preprocessor output | — |
|  | `R13.02` | `metadata/R13.02-block-text-keeps-indentation.puml` | Regression case for Block Text Keeps Indentation. | SVG, preprocessor output | — |
|  | `R13.03` | `metadata/R13.03-chart-pie-from-header.puml` | Chart Diagram | SVG, preprocessor output | — |
|  | `R13.04` | `metadata/R13.04-duplicate-key-is-an-error.puml` | (Error) (expected status 400) | — | — |
|  | `R13.05` | `metadata/R13.05-get-with-default.puml` | Regression case for Get With Default. | SVG, preprocessor output | — |
|  | `R13.06` | `metadata/R13.06-header-must-be-a-map.puml` | (Error) (expected status 400) | — | — |
|  | `R13.07` | `metadata/R13.07-header-without-python-is-ignored.puml` | (2 participants) | SVG | — |
|  | `R13.08` | `metadata/R13.08-keys-in-document-order.puml` | Regression case for Keys In Document Order. | SVG, preprocessor output | — |
|  | `R13.09` | `metadata/R13.09-nested-map-and-list.puml` | Regression case for Nested Map And List. | SVG, preprocessor output | — |
|  | `R13.10` | `metadata/R13.10-no-header-is-empty-dict.puml` | Regression case for No Header Is Empty Dict. | SVG, preprocessor output | — |
|  | `R13.11` | `metadata/R13.11-values-are-str.puml` | Regression case for Values Are Str. | SVG, preprocessor output | — |
| R14 — Puml | `R14.01` | `puml/R14.01-args-default-is-empty-dict.puml` | Regression case for Args Default Is Empty Dict. | SVG, preprocessor output | — |
|  | `R14.02` | `puml/R14.02-args-default-is-empty-dict2.puml` | Regression case for Args Default Is Empty Dict2. | SVG, preprocessor output | — |
|  | `R14.03` | `puml/R14.03-edition-is-jar-js-or-c.puml` | Regression case for Edition Is Jar Js Or C. | SVG, preprocessor output | — |
|  | `R14.04` | `puml/R14.04-edition-is-jar-js-or-c2.puml` | Regression case for Edition Is Jar Js Or C2. | SVG, preprocessor output | — |
|  | `R14.05` | `puml/R14.05-emit-alias.puml` | Regression case for Emit Alias. | SVG, preprocessor output | — |
|  | `R14.06` | `puml/R14.06-emit-several-lines.puml` | Regression case for Emit Several Lines. | SVG, preprocessor output | — |
|  | `R14.07` | `puml/R14.07-emit-wrong-type.puml` | (Error) (expected status 400) | — | — |
|  | `R14.08` | `puml/R14.08-error-can-be-caught.puml` | Regression case for Error Can Be Caught. | SVG, preprocessor output | — |
|  | `R14.09` | `puml/R14.09-error-can-be-caught2.puml` | Regression case for Error Can Be Caught2. | SVG, preprocessor output | — |
|  | `R14.10` | `puml/R14.10-error-is-reported-on-its-line.puml` | (Error) (expected status 400) | — | — |
|  | `R14.11` | `puml/R14.11-feature-same-as-legacy.puml` | Python gives booleans, the legacy function 1 and 0 (preproc) | SVG, preprocessor output | — |
|  | `R14.12` | `puml/R14.12-file-exists-same-as-legacy.puml` | the result depends on the security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
|  | `R14.13` | `puml/R14.13-getenv-same-as-legacy.puml` | PATH is not read in every security profile, so the test compares with (preproc) | SVG, preprocessor output | — |
|  | `R14.14` | `puml/R14.14-import-of-a-user-module.puml` | (Error) (expected status 400) | — | — |
|  | `R14.15` | `puml/R14.15-import-statement-in-a-block.puml` | Regression case for Import Statement In A Block. | SVG, preprocessor output | — |
|  | `R14.16` | `puml/R14.16-import-statement-in-a-block2.puml` | Regression case for Import Statement In A Block2. | SVG, preprocessor output | — |
|  | `R14.17` | `puml/R14.17-json-dumps.puml` | Regression case for JSON Dumps. | SVG, preprocessor output | — |
|  | `R14.18` | `puml/R14.18-json-dumps2.puml` | Regression case for JSON Dumps2. | SVG, preprocessor output | — |
|  | `R14.19` | `puml/R14.19-json-loads.puml` | Regression case for JSON Loads. | SVG, preprocessor output | — |
|  | `R14.20` | `puml/R14.20-json-loads2.puml` | Regression case for JSON Loads2. | SVG, preprocessor output | — |
|  | `R14.21` | `puml/R14.21-json-loads-error-is-a-value-error.puml` | Regression case for JSON Loads Error Is A Value Error. | SVG, preprocessor output | — |
|  | `R14.22` | `puml/R14.22-json-loads-error-is-a-value-error2.puml` | Regression case for JSON Loads Error Is A Value Error2. | SVG, preprocessor output | — |
|  | `R14.23` | `puml/R14.23-json-round-trip-and-ascii.puml` | Regression case for JSON Round Trip And ASCII. | SVG, preprocessor output | — |
|  | `R14.24` | `puml/R14.24-json-round-trip-and-ascii2.puml` | Regression case for JSON Round Trip And Ascii2. | SVG, preprocessor output | — |
|  | `R14.25` | `puml/R14.25-log-returns-none.puml` | puml.log writes "[Log] ..." on the standard error, as !log does, and gives None (preproc) | SVG, preprocessor output | — |
|  | `R14.26` | `puml/R14.26-math-is-a-global.puml` | Regression case for Math Is A Global. | SVG, preprocessor output | — |
|  | `R14.27` | `puml/R14.27-math-is-a-global2.puml` | Regression case for Math Is A Global2. | SVG, preprocessor output | — |
|  | `R14.28` | `puml/R14.28-print-is-not-emit.puml` | Regression case for Print Is Not Emit. | SVG, preprocessor output | — |
|  | `R14.29` | `puml/R14.29-puml-is-a-global.puml` | Regression case for Puml Is A Global. | SVG, preprocessor output | — |
|  | `R14.30` | `puml/R14.30-random-bad-range.puml` | an empty range is a ValueError (the legacy function fails with a Java exception) (preproc) | SVG, preprocessor output | — |
|  | `R14.31` | `puml/R14.31-random-range.puml` | the draws are not the same from one run to the next, so the test checks the range (preproc) | SVG, preprocessor output | — |
|  | `R14.32` | `puml/R14.32-random-same-as-legacy.puml` | the only draws that are the same every time: one value (preproc) | SVG, preprocessor output | — |
|  | `R14.33` | `puml/R14.33-read-json-file.puml` | the text of a JSON file goes to json.loads (preproc) | SVG, preprocessor output | — |
|  | `R14.34` | `puml/R14.34-read-missing-file.puml` | a file that is not found is a RuntimeError (preproc) | SVG, preprocessor output | — |
|  | `R14.35` | `puml/R14.35-read-newlines.puml` | read_crlf.txt holds "one" CR LF "two" CR "three" LF; as Python reads a text (preproc) | SVG, preprocessor output | — |
|  | `R14.36` | `puml/R14.36-read-text-file.puml` | the file is found like an included one, from the folder of the diagram (preproc) | SVG, preprocessor output | — |
|  | `R14.37` | `puml/R14.37-source-same-as-legacy.puml` | Regression case for Source Same As Legacy. | SVG, preprocessor output | — |
|  | `R14.38` | `puml/R14.38-special-chars-bad-argument.puml` | these functions take no argument, like the legacy ones (preproc) | preprocessor output | — |
|  | `R14.39` | `puml/R14.39-special-chars-same-as-legacy.puml` | the same characters, from %function() and from puml.function() (preproc) | preprocessor output | — |
|  | `R14.40` | `puml/R14.40-theme-read-when-called.puml` | puml.theme() is a function: the theme of a later !theme line is (preproc) | SVG, preprocessor output | — |
|  | `R14.41` | `puml/R14.41-theme-same-as-legacy.puml` | the title is "True 9", puml.theme() is the dict of the metadata of the theme | SVG | — |
|  | `R14.42` | `puml/R14.42-theme-without-theme.puml` | Regression case for Theme Without Theme. | SVG, preprocessor output | — |
|  | `R14.43` | `puml/R14.43-version-and-edition.puml` | Regression case for Version And Edition. | SVG, preprocessor output | — |
|  | `R14.44` | `puml/R14.44-version-and-edition2.puml` | Regression case for Version And Edition2. | SVG, preprocessor output | — |
|  | `R14.45` | `puml/R14.45-version-is-the-legacy-version.puml` | Regression case for Version Is The Legacy Version. | SVG, preprocessor output | — |
|  | `R14.46` | `puml/R14.46-warning-bad-arguments.puml` | no argument, or an argument that is not a str, is a TypeError (preproc) | SVG, preprocessor output | — |
|  | `R14.47` | `puml/R14.47-warning-banner.puml` | a banner with the two lines "be careful" and "second line" above the diagram | SVG | — |
|  | `R14.48` | `puml/R14.48-warning-same-twice.puml` | the same warning twice is shown once (the warnings of a diagram are a set) | SVG | — |
|  | `R14.49` | `puml/R14.49-xargs-after-startuml.puml` | the first line of the diagram, @startuml included, as %xargs() gives (preproc) | SVG, preprocessor output | — |
|  | `R14.50` | `puml/R14.50-xargs-same-as-legacy.puml` | Regression case for Xargs Same As Legacy. | SVG, preprocessor output | — |
| R15 — Recipes | `R15.01` | `recipes/R15.01-splitstr-and-json-set.puml` | each pair of lines is the same value (the legacy prints JSON without spaces, json.dumps with) (preproc) | SVG, preprocessor output | — |
| R16 — Time | `R16.01` | `time/R16.01-clock.puml` | the clock itself is the only thing that changes from one run to the next, so the (preproc) | SVG, preprocessor output | — |
|  | `R16.02` | `time/R16.02-ctime-and-asctime.puml` | the format of the C locale; the day is padded with a space (preproc) | SVG, preprocessor output | — |
|  | `R16.03` | `time/R16.03-gmtime-fields.puml` | year, month, day, hour, minute, second, weekday (Monday is 0), day of the year, 0 (preproc) | SVG, preprocessor output | — |
|  | `R16.04` | `time/R16.04-mktime.puml` | the inverse of gmtime, as if the tuple were UTC (CPython gives these numbers when TZ is UTC) (preproc) | SVG, preprocessor output | — |
|  | `R16.05` | `time/R16.05-mktime-carries.puml` | the fields out of range are carried over, as the C function does (preproc) | SVG, preprocessor output | — |
|  | `R16.06` | `time/R16.06-no-local-time-zone.puml` | there is no local time zone: localtime is gmtime, timezone is 0 (preproc) | SVG, preprocessor output | — |
|  | `R16.07` | `time/R16.07-out-of-range.puml` | the years 1 to 9999 only: a timestamp out of them is an OverflowError (CPython goes further) (preproc) | SVG, preprocessor output | — |
|  | `R16.08` | `time/R16.08-strftime-strict.puml` | not like glibc, a directive that is not in C99 is a ValueError, on every machine (preproc) | SVG, preprocessor output | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
