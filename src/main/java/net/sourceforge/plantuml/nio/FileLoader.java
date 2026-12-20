/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2026, Arnaud Roques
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
 */
package net.sourceforge.plantuml.nio;

import java.io.IOException;

/**
 * Delivers the local text files a diagram names, in place of the file system.
 * <p>
 * A host that knows where a diagram comes from (an editor, a documentation
 * build, a server rendering diagrams stored in a repository) hands a loader to
 * {@link net.sourceforge.plantuml.SourceStringReader}. It is then asked for the
 * file of
 * <ul>
 * <li><code>!include</code>, <code>!include_once</code>,
 * <code>!include_many</code> and <code>!includesub</code>, a selector
 * (<code>file!1</code>, <code>file!ID</code>) split off;</li>
 * <li><code>!theme NAME from DIR</code> with a local <code>DIR</code>, and
 * <code>!theme NAME</code> when no bundled theme has that name;</li>
 * <li><code>&lt;style file=...&gt;</code>;</li>
 * <li><code>puml.read()</code> of a Python script.</li>
 * </ul>
 * For these, the engine reads no local file itself: whatever the security
 * profile, the host decides which files may be read, and the engine does not
 * check what it delivers. A loader is no sandbox, though. A URL and a
 * standard-library path (<code>&lt;...&gt;</code>) keep their own routes, and
 * so do the archives given to <code>!import</code>,
 * <code>%load_json()</code>, <code>%file_exists()</code> and images: these
 * still read the file system, under the security profile. An archive named in
 * a delivered file is looked up as if it were named in the diagram.
 * A file of the standard library includes from the standard library, while the
 * names written in a file included by URL are resolved as those of the file
 * that includes it. <code>%filename()</code>
 * and <code>%dirpath()</code> keep naming the diagram given to the reader, not
 * a delivered file.
 * <p>
 * The loader may be asked for the same file more than once in a rendering: a
 * style file, for instance, once for each kind of diagram the engine tries. A
 * host that fetches its files from afar caches them.
 * <p>
 * A loader belongs to the reader it is given to. An embedded diagram
 * (<code>{{ ... }}</code>) asks the loader of the diagram it is drawn in, with
 * <code>from</code> <code>null</code>. A host that shares one loader between
 * readers rendered in parallel makes it thread-safe.
 * <p>
 * This is the Java counterpart of <code>PLANTUML_FILE_LOADER</code> of the
 * browser engine, with the same arguments.
 */
@FunctionalInterface
public interface FileLoader {

	/**
	 * Delivers a file.
	 *
	 * @param path the file name as the directive writes it, after variables are
	 *             expanded and a selector is split off; for
	 *             <code>!theme NAME from DIR</code>,
	 *             <code>DIR/puml-theme-NAME.puml</code>, and for
	 *             <code>!theme NAME</code>, <code>puml-theme-NAME.puml</code>.
	 *             The engine resolves nothing.
	 * @param from <code>null</code> for a name written in the diagram itself,
	 *             otherwise the identifier of the delivered file it is written
	 *             in, against which a relative name is resolved. A local theme
	 *             keeps its caller's <code>from</code> for the names in its
	 *             body, as it does when read from the file system, and a style
	 *             file is always resolved against the diagram.
	 * @param kind {@link PathSystem#KIND_INCLUDE} (also for
	 *             <code>puml.read()</code>), {@link PathSystem#KIND_INCLUDESUB},
	 *             {@link PathSystem#KIND_THEME} or {@link PathSystem#KIND_STYLE}.
	 *             It tells which directive asks; the host delivers the whole
	 *             file either way.
	 * @return the file, or <code>null</code> when there is none. An include, an
	 *         includesub or a theme then still looks the name up in the
	 *         archives given to <code>!import</code>, and a style file among the
	 *         internal skins; failing that, the directive reports an error, in
	 *         its own words.
	 * @throws IOException when the file cannot be read, which the directive
	 *                     reports as an error as well, as it does an unchecked
	 *                     exception of the loader
	 */
	LoadedFile load(String path, String from, String kind) throws IOException;

}
