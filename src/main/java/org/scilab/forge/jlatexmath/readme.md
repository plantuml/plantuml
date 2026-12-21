# org.scilab.forge.jlatexmath

Vendored copy of **JLaTeXMath**, a Java library that renders LaTeX formulas.

- Upstream: https://github.com/opencollab/jlatexmath
- Version: tag `1.0.7`, commit `cb86da9c5747ba1788fcb913988b98d82cb0bc0d` (2018-04-18)
- Content: the `jlatexmath` core module (156 Java files), including the
  `cyrillic` and `greek` registration classes of the font modules. The
  resources (fonts and XML descriptions) are in
  `src/main/resources/org/scilab/forge/jlatexmath`.
- License: **dual**, `GPL-2.0-or-later WITH Classpath-exception-2.0 OR MIT`, at
  the user's option. Upstream relicensed the library on 2026-12-16 (commit
  [`29c6ed8`](https://github.com/opencollab/jlatexmath/commit/29c6ed83f9caf1e1c9c0a162eca7b5e85f75a129),
  issue [opencollab/jlatexmath#112](https://github.com/opencollab/jlatexmath/issues/112));
  before, it was GPL version 2 or later with the GNU linking exception. The
  headers of the vendored files were replaced by the ones of that commit, word
  for word (only the header changed); the files PlantUML added carry the same
  SPDX identifier. `GreekRegistration.java` and the `language_*.xml`,
  `mappings_greek.xml` and `symbols_greek.xml` files never had the exception:
  they are `GPL-2.0-or-later OR MIT`, as upstream.
  The license texts are next to the resources, so that every jar has them:
  `LICENSE`, `LICENSE-MIT` and `COPYING` in
  `src/main/resources/org/scilab/forge/jlatexmath`.
- Fonts: they keep their own licenses (OFL, Knuth License, public domain, see the
  "Fonts" section of `LICENSE` and `fonts/licences`), except the **Greek** fonts,
  which are GPL version 2 only (see "License variants" below).

## State

Phase 1 vendored the upstream files unmodified. **Phase 2 of `PLAN.md` has
started to modify them**, in small steps that each keep the rendering identical
(checked byte for byte on the corpus, then in `src/test/resources/vega/math` since
step 2c; the PNG baselines of the original renderer are in
`src/test/resources/jlatexmath-corpus`).

Step 2a, drawing through a canvas instead of `java.awt.Graphics2D`:

- added: `TeXGraphics` (the subset of Graphics2D that the boxes use) and
  `Graphics2DTeXGraphics` (the same calls on a real Graphics2D);
- modified: `Box.draw` and its subclasses (`CharBox`, `FramedBox`, `OvalBox`,
  `ShadowBox`, `HorizontalRule`, `OverUnderBox`, `GlueBox`, `StrutBox`,
  `HorizontalBox`, `VerticalBox`, `ReflectBox`, `RotateBox`, `ScaleBox`) take a
  `TeXGraphics`; `TeXIcon.paintIcon` wraps its Graphics2D in one;
- `GraphicsBox`, `GeoGebraLogoBox`, `FcscoreBox` and `JavaFontRenderingBox`
  need AWT (images, Java fonts): they use `TeXGraphics.getGraphics2D()` and draw
  nothing on a canvas that is not AWT. Their removal is planned (phase 3).

Step 2b-2, the glyphs as paths (no AWT font any more for the new canvas):

- added: `GlyphOutlines`, the reader of the `glyphs.bin` files made by
  `tools/generators/jlatexmath-glyphs/GenerateGlyphOutlines.java` (no AWT, no `javax.*`,
  no reflection: it gives the outline of a glyph to a `Sink`, in font units);
- modified: `FontInfo` has `getGlyphs()` (the outlines of its font, read on the
  first use) and `getFontInfo(int)`. `getFont()` stays for the AWT canvas.
- checked by `tools/generators/jlatexmath-glyphs/CheckGlyphOutlines.java`: the 51 fonts
  (base, Cyrillic, Greek) and 5229 glyphs read through `GlyphOutlines` differ
  from the AWT outlines by 0.84% of the area at most.

Step 2b-2, the canvas on `UGraphic`:

- added: `UGraphicTeXGraphics` (in `net.sourceforge.plantuml.math`, so that this
  package does not depend on PlantUML): a `TeXGraphics` that keeps its own
  affine transformation and gives paths to a `UGraphic`;
- modified: `TeXIcon.paint(TeXGraphics, Color, x, y)` draws the formula on any
  canvas (`paintIcon` is unchanged); if no color is given, the canvas keeps its own.
- checked on the 11 `latex-*` formulas of the corpus, PNG and SVG: same size as
  the baselines, same layout and shapes. The pixels are not the same, as
  expected: AWT hints the thin horizontal strokes (the shaft of an extensible
  arrow is one crisp pixel row), the path is not hinted (two grey rows). This
  is kept (step 2d of `PLAN.md`): a vector output has no pixel grid to hint for.

Step 2d, the glyphs that follow each other with the same color are one path:

- `UGraphicTeXGraphics` gathers them, and the rasterizer fills their union.
  Drawn one by one, the pieces of an extensible arrow or brace overlap and their
  shared edge pixels are painted twice (dark dots on the shaft), as the
  strokes of `\not` and of the crossing symbols. Nothing is drawn out of order:
  the glyphs are flushed before any other shape, at a color change and at the
  end of the formula (`flush()`). A glyph that covers the hole of another one
  would fill it (non-zero rule): checked on the corpus and on a formula of about 60 symbols
  that overlap (`\not\in`, `\oint`, `\bigoplus`, accents on letters, ...), no
  difference but the cleaner crossings. The SVG of a formula is one path.
- the points that a font repeats are not drawn twice.

Phase 3, step 3a, what PlantUML does not use is removed (about 2,000 lines, all
of it tied to AWT, to the class loader or to files):

- images, Java fonts, GeoGebra logo, Fcscore: `GraphicsAtom`, `GraphicsBox`,
  `JavaFontRenderingAtom`, `JavaFontRenderingBox`, `GeoGebraLogoAtom`,
  `GeoGebraLogoBox`, `FcscoreAtom`, `FcscoreBox` and their macros
  (`\includegraphics`, `\GeoGebra`, `\jlmText`, `\jlmTextit`, `\jlmTextbf`,
  `\jlmTextitbf`, `\jlmExternalFont`, `\fcscore`);
- the image cache (`cache/JLaTeXMathCache`, `internal/util/Images`);
- the alphabets loaded from a URL or Web Start (`URLAlphabetRegistration`,
  `WebStartAlphabetRegistration`);
- the predefined formulas and commands read from a user XML file
  (`TeXFormulaParser`, `PredefinedTeXFormulaParser`, `TeXFormula.addPredefined*`),
  which worked by reflection;
- the external fonts of `TeXFormula` (`externalFontMap`, `FontInfos`,
  `registerExternalFont`).

Phase 3, step 3a, no more AWT canvas, AWT fonts or Swing:

- removed: `Graphics2DTeXGraphics`, `TeXGraphics.getGraphics2D()`,
  `TeXIcon.paintIcon` (and `implements Icon`: `getIconWidth` and `getIconHeight`
  stay), the image API of `TeXFormula` (`createImage`, `createPNG`,
  `createBufferedImage`, `setDefaultDPI` with `Toolkit`), `registerFonts`,
  `DefaultTeXFontParser.createFont` and every `java.awt.Font`
  (`Char.getFont`, `FontInfo.getFont`);
- the 46 TTF files are not in the jar any more: they moved to
  `tools/generators/jlatexmath-glyphs/ttf`, with the generator and the checker of
  `glyphs.bin` (the generator makes the same three files again).

Phase 3, step 3e, one place for the resources:

- added `TeXResources` (every resource of the library is read with
  `TeXResources.open(class, name)`, from the `TeXResourceProvider` that is installed
  with `setProvider`, and from nothing else: as with `BaseFont.setResourceProvider`
  of OpenPDF, the library has no class loader code, so that the C build, where
  TeaVM's support of the resources does not work, never reaches it) and
  `TeXResourceProvider` (the interface; the name it is given is the whole one,
  without a slash, for instance `org/scilab/forge/jlatexmath/fonts/base/jlm_cmr10.xml`);
  `TeXClassLoaderResources` is the provider of the JVM (the class path), and the C
  build installs one that reads the files embedded in the executable. A program that
  uses the library by itself installs one (`TeXResources.setProvider(new
  TeXClassLoaderResources())`); PlantUML does it in `MathResources`;
- 15 `getResourceAsStream` calls (the four XML parsers, `DefaultTeXFont`,
  `GlyphOutlines`) are `TeXResources.open`;
- removed: the three methods that read a user file by its name with a
  `FileInputStream` (`SymbolAtom.addSymbolAtom(String)`,
  `TeXFormula.addSymbolMappings(String)`, `DefaultTeXFont.addTeXFontDescription(String)`);
  the ones that take an `InputStream` stay;
- checked without any resource in the class path: with a provider that reads
  `src/main/resources`, the formulas (Greek, Cyrillic, `\newcommand`, CJK text)
  have the same sizes and the same glyphs, and the library asks for exactly the 71
  files that the C build embeds (the 68 XML files and the 3 `glyphs.bin`).

Phase 3, step 3d, no `javax.xml` and no `org.w3c.dom` (the TeaVM class library has
neither):

- added `XmlReader` (reads the XML files of the library: elements, attributes,
  comments, `&#NNN;` `&#xHHH;` and the five named references in the values;
  the text between the elements is dropped), with `XmlElement` and
  `XmlNodeList`, which have what the parsers used of `Element` and `NodeList`
  (`getAttribute` gives "" when there is none, `getElementsByTagName` gives all
  the descendants in the order of the file, plus `getChildren` and
  `getAttributeNames`);
- `DefaultTeXFontParser`, `GlueSettingsParser`, `TeXFormulaSettingsParser` and
  `TeXSymbolParser` use them; nothing else changed in them;
- `XmlReaderTest` reads the 68 XML files of the library with the JDK and with
  `XmlReader` and compares the trees (names, attributes, children), the results
  of `getElementsByTagName`, and what the reader skips or refuses.

On the JVM it is also faster: the first formula of a JVM costs about 85 ms
instead of about 300 ms (class initialisation of `TeXFormula` and the first icon).

Phase 3, step 3c, no reflection and no `Character.UnicodeBlock` (neither works in
the TeaVM C build, see `PLAN.md`):

- added `TeXUnicodeBlock` (Basic Latin, Greek, Greek extended, Cyrillic, and
  `OTHER` for all the rest: the blocks that have TeX fonts); the ranges are those
  of `Character.UnicodeBlock`, checked for the 65,536 characters by
  `TeXUnicodeBlockTest`. Used by `AlphabetRegistration` (and the Greek and
  Cyrillic registrations), `DefaultTeXFont` and `TeXParser`;
- `MacroInfo` has no `Method` and no `Class.forName` any more: a command defined
  by a formula (`\newcommand`, `\renewcommand`) is a `MacroHandler`, which
  `NewCommandMacro` implements; the predefined commands are as before;
- `TeXFormula` registers the two alphabets with `new CyrillicRegistration()` and
  `new GreekRegistration()`; with `Class.forName(...).newInstance()` they were
  silently not registered in the C build.

Phase 3, step 3b, no `java.awt` at all in the package:

- added `TeXColor` (an sRGB color with an alpha: the constants, the constructors
  with integers and with floats rounded as AWT does, `decode`; the same results
  and the same exceptions, checked against `java.awt.Color` by `TeXColorTest`),
  and `TeXInsets` (the four sides of a `TeXIcon`);
- `java.awt.Color` is `TeXColor` in `Box`, `ColorAtom`, `FBoxAtom`,
  `FramedBox`, `HorizontalBox`, `HorizontalRule`, `PredefMacros`, `TeXEnvironment`,
  `TeXFormula`, `TeXGraphics`, `TeXIcon`, `TeXParser`; `java.awt.Insets` is
  `TeXInsets` in `TeXIcon`; `RotateBox` has its own small `Point` instead of
  `Point2D.Float`. `javax.xml` (the parsers) and the reflection are what is left
  (steps 3c and 3d).
- in PlantUML, `UGraphicTeXGraphics` and `TeXIconBuilder` use them.

A character that has no TeX glyph (CJK, for instance) was drawn with a Java font
by `JavaFontRenderingAtom`; since step 2c that box drew nothing (a blank gap).
That is fixed by the next step.

Text without a TeX glyph (Chinese, Japanese, Korean, Arabic, emoji... any
character that has no symbol) is drawn by the application that hosts the
library, with its own font:

- added: `TeXTextMeasurer` (the size of a text, for a font size of 1: width,
  height above the baseline, depth), `ForeignTextAtom` and `ForeignTextBox`, and
  `TeXGraphics.drawText(String, double)`;
- modified: `TeXParser.convertCharacter` makes one `ForeignTextAtom` for a run
  of such characters (it stops at a character that has a symbol, at ASCII and at
  an alphabet that has fonts, such as Greek or Cyrillic; a control character is
  still a `ParseException`); `TeXEnvironment` carries the measurer, given by
  `TeXFormula.TeXIconBuilder.setTextMeasurer`. It is a field of the environment,
  not a static one, so that formulas made at the same time can have different
  measurers. Without a measurer a wide character is one em and the others half
  an em.
- in PlantUML, `StringBounderTextMeasurer` measures with the `StringBounder` of
  the diagram and `UGraphicTeXGraphics.drawText` draws a `UText` with the same
  font (sans serif), so the layout is the one of the drawing in every output
  format. A text can be neither rotated nor flipped (UGraphic cannot), and its
  size is a whole number of pixels.

A formula no longer changes the formulas made after it (a bug of upstream, found
by a Vega run in another order): `SymbolAtom.get` returns a copy of the symbol
of the table. `\limits`, `\nolimits` and `\normal` change the atom that they are
given, and `setUnicode` too; it was the shared one, so after a single
`\sum\nolimits` every `\sum` of the JVM had its limits as scripts. What is still
global, as upstream, on purpose: the commands of `\newcommand` and the colors of
`\definecolor` stay defined for the next formulas (a formula that uses `\R`
works after another one has defined it).

Everything else is as upstream. The package is listed in `CLAUDE.md` among the
external packages, so that edits stay deliberate.

## License variants

Since the MIT relicensing, the library is in **every** license variant of
PlantUML (GPL, GPLv2, LGPL, ASL, EPL, BSD, MIT, MIT light, and the MIT npm
package of the JavaScript engine). SJPP keeps the header of every file under
the header of the variant, so the copyright notices and the dual-license notice
that the MIT License asks for stay in the sources, and the license texts are in
the resources of every jar.

The one exception is the **Greek alphabet** (the upright Greek letters typed as
Unicode characters; `\alpha` and the other commands use `cmmi10`, under the
Knuth License, and are in every variant). Its fonts (`fcm*pg.ttf`) are GPL
version 2 only, and `greek/fonts` holds what PlantUML made from them (the glyph
outlines of `glyphs.bin`, the metrics of `jlm_fc*.xml`). So it is only in the
GPL variant:

- the Java sources, by the `// ::remove folder` directive of
  [`greek/package-info.java`](./greek/package-info.java), and the call in
  `TeXFormula`, by a `// ::comment when ...` block;
- the resources, by the `processResources` exclusion in
  `license-variants/build-logic/.../plantuml.license-variant.gradle.kts`;
- in the JavaScript engine, by a script of its own: `jlatexmath-greek.js`
  (generated with `jlatexmath.js` by `JlatexmathJsGenerator`) is only in the GPL
  package, and `JlatexmathResourcesJs.missingScripts()` only asks for it in the
  GPL variant.

Without it, a Greek character in math mode is drawn as before (`cmmi10`, as
`\alpha`), and in text mode (`\text{αβγ}`) as text that no TeX font can draw
(as CJK), with the font of the diagram. The text mappings of
`TeXFormulaSettings.xml` point to the symbols of `symbols_greek.xml`: when such a
symbol is not defined, `TeXParser` gives a `ForeignTextAtom` instead of the
`ParseException` that turned the whole formula into text.
