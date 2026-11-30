# Error and information message fixtures

This directory contains diagrams that exercise message rendering, including supporter-message variants, rule selection, missing-clock behavior, and text output. The `.puml` files are paired with expected `.svg` or `.utxt` output.

The fixtures are run by `test.vega.VegaTest`; preserve the message variants as separate cases so each behavior stays independently reviewable.