# Crash regression fixtures

This directory keeps inputs for failure-prone rendering paths: parsing, drawing, and finalization. The `crash-not-crashing` fixture also has a reference SVG; the other inputs exercise the corresponding stages without requiring a visual baseline.

These cases are run by `test.vega.VegaTest` to help ensure problematic diagrams do not crash PlantUML.