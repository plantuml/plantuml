#import "plantuml.typ": plantuml, render

#set page(width: 17cm, height: auto, margin: 1cm)
#set text(size: 10pt)

= PlantUML in Typst

Every diagram below is rendered during the compilation by `plantuml.wasm`: PlantUML
itself, compiled from Java to C by TeaVM, then to WebAssembly.

#plantuml(```
@startuml
actor User
User -> Typst : compile
Typst -> "plantuml.wasm" as P : render(source, "-tsvg")
P --> Typst : SVG
Typst --> User : PDF
@enduml
```)

#grid(columns: 2, gutter: 1em,
  plantuml(```
  @startuml
  abstract class Shape {
    +area() : double
  }
  Shape <|-- Circle
  Shape <|-- Rectangle
  @enduml
  ```),
  plantuml(```
  @startuml
  start
  :read the source;
  if (valid?) then (yes)
    :layout;
  else (no)
    :draw the error;
  endif
  stop
  @enduml
  ```),
)

#plantuml(```
@startuml
!pragma layout elk
package Typst {
  class Document
  class Plugin
}
class "plantuml.wasm" as Wasm
Document --> Plugin : plugin()
Plugin --> Wasm : render()
Wasm ..> Document : image
@enduml
```)

#plantuml(```
@startmindmap
* PlantUML
** TeaVM C
*** WebAssembly
**** Typst
left side
** JVM
** JavaScript
@endmindmap
```, format: "png", width: 60%)

#plantuml(```
@startuml
:<latex>\int_0^1 x^2\,dx = \frac{1}{3}</latex>;
@enduml
```)

#raw(str(render("@startuml\nTypst -> PlantUML : text\n@enduml", format: "utxt")), block: true)
