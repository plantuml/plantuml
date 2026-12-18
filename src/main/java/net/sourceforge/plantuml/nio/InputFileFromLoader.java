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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Adapts a {@link LoadedFile}, the value a {@link FileLoader} returns, to the
 * engine's {@link InputFile}. The delivered text is never decoded with the
 * charset of the diagram: a reader hands it over as it is, and the stream an
 * include reads holds it in UTF-8, which the include reads back as UTF-8. Its
 * folder is no directory, only the file's identifier: the names written in the
 * file are handed to the loader with it as <code>from</code>.
 */
final class InputFileFromLoader implements InputFile {

	private final LoadedFile file;

	InputFileFromLoader(LoadedFile file) {
		this.file = file;
	}

	String getId() {
		return file.getId();
	}

	@Override
	public InputStream newInputStream() {
		return new ByteArrayInputStream(file.getText().getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public Reader getReader(Charset charset) {
		// The host delivered text, not bytes: there is nothing to decode.
		return new StringReader(file.getText());
	}

	@Override
	public NFolder getParentFolder() {
		return new Folder(file.getId());
	}

	/**
	 * Where the names written in a delivered file are resolved: by the loader,
	 * with the file's identifier as <code>from</code>.
	 */
	static final class Folder implements NFolder {

		private final String from;

		private Folder(String from) {
			this.from = from;
		}

		String getFrom() {
			return from;
		}

		@Override
		public InputFile getInputFile(Path nameOrPath) throws IOException {
			throw new IOException("No path is resolved through a file delivered by a file loader");
		}

		@Override
		public NFolder getSubfolder(Path nameOrPath) throws IOException {
			throw new IOException("No path is resolved through a file delivered by a file loader");
		}
	}

}
