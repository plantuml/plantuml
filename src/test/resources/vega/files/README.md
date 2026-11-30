# General rendering fixtures

This directory collects cross-cutting rendering cases that do not belong to a single diagram family. Topics include annotations, box-drawing characters, icons, indentation, connectors, legacy dark rendering, and ASCII/Unicode behavior on Windows.

`.puml` files are the inputs; neighboring `.svg`, `.utxt`, or `.atxt` files are expected outputs where provided. Vega checks them with `test.vega.VegaTest`.