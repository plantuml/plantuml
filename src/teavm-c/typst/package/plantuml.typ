// PlantUML in Typst: the diagrams are rendered by PlantUML itself, compiled
// from Java to C by TeaVM, then to WebAssembly (see README.md).

#let _plugin = plugin("plantuml.wasm")

/// The text of a diagram given as a string or as a raw block.
#let _text(source) = if type(source) == content and source.has("text") { source.text } else { source }

/// Renders a diagram with PlantUML and returns the bytes of the result.
/// - format: "svg" (default), "png", "pdf", "txt" or "utxt"
/// - options: more options of the command line of PlantUML, e.g. ("-darkmode",)
#let render(source, format: "svg", options: ()) = {
  let arguments = ("-t" + format,) + options
  _plugin.render(bytes(_text(source)), bytes(arguments.join("\n")))
}

/// Displays a diagram as an image: format "svg" (default) or "png".
/// The other named arguments (width, height, alt, fit...) are those of image().
/// (No "pdf" here: PlantUML writes PDF 2.0, which Typst cannot embed in a PDF;
/// render(..., format: "pdf") still gives the bytes of the PDF.)
#let plantuml(source, format: "svg", options: (), ..args) = {
  assert(format in ("svg", "png"), message: "plantuml(): format must be svg or png (render() gives the other formats)")
  image(render(source, format: format, options: options), format: format, ..args)
}
