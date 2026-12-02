/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 * 
 *
 */
package net.sourceforge.plantuml.jsonschema;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.sourceforge.plantuml.ErrorUml;
import net.sourceforge.plantuml.ErrorUmlType;
import net.sourceforge.plantuml.Previous;
import net.sourceforge.plantuml.classdiagram.ClassDiagramFactory;
import net.sourceforge.plantuml.command.PSystemAbstractFactory;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.error.PSystemErrorUtils;
import net.sourceforge.plantuml.json.Json;
import net.sourceforge.plantuml.json.JsonValue;
import net.sourceforge.plantuml.json.ParseException;
import net.sourceforge.plantuml.nio.PathSystem;
import net.sourceforge.plantuml.preproc.PreprocessingArtifact;
import net.sourceforge.plantuml.text.StringLocated;
import net.sourceforge.plantuml.utils.LineLocation;

/**
 * Factory for <code>@startjsonschema</code> diagrams.
 * <p>
 * Lines placed before the JSON document (title, skinparam, &lt;style&gt;,
 * <code>left to right direction</code>, <code>hide</code>...) are passed
 * through unchanged. The JSON Schema itself is translated into a class diagram
 * by {@link JsonSchemaToClassDiagram} and rendered by the class diagram
 * engine.
 */
public class JsonSchemaDiagramFactory extends PSystemAbstractFactory {

	public JsonSchemaDiagramFactory() {
		super(DiagramType.JSONSCHEMA);
	}

	@Override
	public Diagram createSystem(PathSystem pathSystem, UmlSource source, Previous previous,
			PreprocessingArtifact preprocessing) {
		final List<StringLocated> all = new ArrayList<>();
		for (Iterator<StringLocated> it = source.iterator2(); it.hasNext();)
			all.add(it.next());
		if (all.size() < 2)
			return null;

		final StringLocated startLine = all.get(0);
		final List<StringLocated> body = all.subList(1, all.size() - 1);

		final List<StringLocated> header = new ArrayList<>();
		final StringBuilder json = new StringBuilder();
		final List<StringLocated> jsonLines = new ArrayList<>();
		StringLocated firstJsonLine = null;
		boolean inStyle = false;
		for (StringLocated line : body) {
			final String trimmed = line.getString().trim();
			if (firstJsonLine == null) {
				if (trimmed.startsWith("<style"))
					inStyle = true;
				if (inStyle == false && trimmed.startsWith("{")) {
					firstJsonLine = line;
				} else {
					// Also closes a style written on a single line
					if (trimmed.contains("</style>"))
						inStyle = false;
					header.add(line);
					continue;
				}
			}
			json.append(line.getString()).append('\n');
			jsonLines.add(line);
		}

		if (firstJsonLine == null)
			return error(source, startLine, all, "No JSON Schema found", preprocessing);

		final JsonValue schema;
		try {
			schema = Json.parse(json.toString());
		} catch (ParseException e) {
			final int index = Math.max(0, Math.min(e.getLocation().line - 1, jsonLines.size() - 1));
			return error(source, jsonLines.get(index), all, "Invalid JSON: " + e.getMessage(), preprocessing);
		}
		if (schema.isObject() == false)
			return error(source, firstJsonLine, all, "A JSON Schema must be an object", preprocessing);

		final LineLocation loc = firstJsonLine.getLocation();
		final List<StringLocated> uml = new ArrayList<>();
		uml.add(new StringLocated("@startuml", startLine.getLocation()));
		uml.add(new StringLocated("hide circle", loc));
		uml.add(new StringLocated("hide empty methods", loc));
		uml.add(new StringLocated("hide empty fields", loc));
		uml.addAll(header);
		for (String s : new JsonSchemaToClassDiagram(schema.asObject()).convert())
			uml.add(new StringLocated(s, loc));
		uml.add(new StringLocated("@enduml", all.get(all.size() - 1).getLocation()));

		// The raw source is kept, so that the metadata embedded in the image gives
		// back the @startjsonschema diagram and not the generated class diagram
		final List<StringLocated> raw = source.getRawSource().isEmpty() ? all : source.getRawSource();
		return new ClassDiagramFactory().createSystem(pathSystem, UmlSource.createWithRaw(uml, false, raw),
				previous, preprocessing);
	}

	private Diagram error(UmlSource source, StringLocated line, List<StringLocated> trace, String message,
			PreprocessingArtifact preprocessing) {
		final ErrorUml err = new ErrorUml(ErrorUmlType.SYNTAX_ERROR, message, 0, line, getDiagramType());
		// The trace stops at the faulty line, so that the error is reported there
		final int index = trace.indexOf(line);
		final List<StringLocated> upToError = index >= 0 ? trace.subList(0, index + 1) : trace;
		return PSystemErrorUtils.buildV2(source, err, null, new ArrayList<>(upToError), preprocessing);
	}

}
