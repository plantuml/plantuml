# ASCII rendering fixtures

This directory contains Vega regression fixtures for text-based rendering. The `.puml` inputs cover diagrams rendered as ASCII or Unicode text; files such as `.atxt`, `.utxt`, and `.txt` hold expected text output, with SVG references where applicable.

Each fixture is discovered by `test.vega.VegaTest`. Keep an input and its expected outputs together so text-rendering differences remain easy to review.