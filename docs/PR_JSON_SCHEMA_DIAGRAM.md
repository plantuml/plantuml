# PR: JSON Schema diagram (`@startjsonschema`)

## Title
Add JSON Schema diagram (`@startjsonschema`)

## Description
Implements https://github.com/plantuml/plantuml/issues/1358.

A new `@startjsonschema` diagram type renders a [JSON Schema](https://json-schema.org/) as a class diagram.
The schema is translated into class diagram source and rendered by the existing class diagram engine,
so layout, skinparams, `<style>`, themes and every output format work unchanged.

## Example

Source ([`docs/jsonschema/order.puml`](jsonschema/order.puml), schema in
[`docs/jsonschema/order.schema.json`](jsonschema/order.schema.json)):

```
@startjsonschema
title Order schema
!include order.schema.json
@endjsonschema
```

Result:

![Order schema rendered by @startjsonschema](jsonschema/order.svg)

## Mapping rules

| JSON Schema | Diagram |
|---|---|
| Root schema, each `definitions` / `$defs` entry | A class |
| `properties` | Fields `name : type`, required properties in **bold** |
| `$ref` | Arrow to the referenced class, with multiplicity `1`, `0..1` or `*` |
| Inline object property | Its own class (`Parent.prop`), linked by composition |
| String `enum` definition | `enum` |
| `allOf` with `$ref` | Inheritance; inline `allOf` members are merged into the class |
| `oneOf` / `anyOf` | Union type, e.g. `number \| Money`, with arrows to referenced classes |
| `type: ["string", "null"]`, `format` | `string \| null`, `string(date-time)` |
| `additionalProperties` schema | `[key: string] : Type` |
| `"$ref": "#"` | Self-reference arrow |
| External `$ref` (other file / URL) | Stub class marked `<<external>>` |

Lines placed before the JSON document (`title`, `skinparam`, `<style>`, `left to right direction`,
`hide` ...) are passed through to the class diagram. Invalid JSON is reported on the faulty line.

## Generating diagrams from JSON Schema files

The schema does not need to be copied into the diagram.

### One wrapper file per schema

`!include` reads the schema file (the path is relative to the `.puml` file):

```
@startjsonschema
!include order.schema.json
@endjsonschema
```

```bash
java -jar plantuml.jar -tsvg order.puml
```

### Many schema files, no wrapper files (bash)

Wrap each schema on the fly and pipe it to PlantUML. One SVG is written next to each schema:

```bash
for f in schemas/*.json; do
  { echo "@startjsonschema"; cat "$f"; echo; echo "@endjsonschema"; } \
    | java -jar plantuml.jar -tsvg -pipe > "${f%.json}.svg"
done
```

Recursively, for a whole tree of schemas:

```bash
find schemas -name '*.json' | while read -r f; do
  { echo "@startjsonschema"; cat "$f"; echo; echo "@endjsonschema"; } \
    | java -jar plantuml.jar -tsvg -pipe > "${f%.json}.svg"
done
```

### Many schema files (PowerShell)

```powershell
Get-ChildItem schemas -Filter *.json -Recurse | ForEach-Object {
  $src = "@startjsonschema`n" + (Get-Content $_.FullName -Raw) + "`n@endjsonschema"
  $src | java -jar plantuml.jar -tsvg -pipe | Set-Content ($_.FullName -replace '\.json$', '.svg')
}
```

### Adding a title or layout options

Anything before the JSON is passed through, so the loop can add options:

```bash
{ echo "@startjsonschema"; echo "title $(basename "$f")"; echo "left to right direction";
  cat "$f"; echo; echo "@endjsonschema"; } | java -jar plantuml.jar -tsvg -pipe > "${f%.json}.svg"
```

For large schemas (the SARIF 2.1.0 schema renders about 50 classes), prefer SVG: PNG output is limited to 4096 px.

## Limitations
- `$ref` to other files is not followed; the target is shown as an `<<external>>` stub.
- `description` is not displayed, and `pattern` is shown as a placeholder.

## Tests
- `JsonSchemaToClassDiagramTest`: unit tests for the mapping rules.
- `DiagramTypeTest`: `@startjsonschema` detection (checked before `@startjson`).
