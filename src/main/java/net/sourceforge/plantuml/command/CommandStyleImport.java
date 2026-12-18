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
package net.sourceforge.plantuml.command;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Collection;

import net.sourceforge.plantuml.FileSystem;
import net.sourceforge.plantuml.TitledDiagram;
import net.sourceforge.plantuml.annotation.Explain;
import net.sourceforge.plantuml.nio.LoadedFile;
import net.sourceforge.plantuml.nio.PathSystem;
import net.sourceforge.plantuml.regex.IRegex;
import net.sourceforge.plantuml.regex.RegexConcat;
import net.sourceforge.plantuml.regex.RegexLeaf;
import net.sourceforge.plantuml.regex.RegexResult;
import net.sourceforge.plantuml.security.SFile;
import net.sourceforge.plantuml.security.SURL;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.style.StyleLoader;
import net.sourceforge.plantuml.style.parser.StyleParsingException;
import net.sourceforge.plantuml.utils.BlocLines;
import net.sourceforge.plantuml.utils.LineLocation;

public class CommandStyleImport extends SingleLineCommand2<TitledDiagram> {

	private static final Collection<String> FIRST_TOKENS = Arrays.asList("<");

	public static final CommandStyleImport ME = new CommandStyleImport();

	private CommandStyleImport() {
		super(getRegexConcat());
	}

	static IRegex getRegexConcat() {
		return RegexConcat.build(CommandStyleImport.class.getName(), //
				RegexLeaf.start(), //
				new RegexLeaf("\\<style"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("\\w+"), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("="), //
				RegexLeaf.spaceZeroOrMore(), //
				new RegexLeaf("[%q%g]?"), //
				new RegexLeaf(1, "PATH", "([^%q%g]*)"), //
				new RegexLeaf("[%q%g]?"), //
				new RegexLeaf("\\>"), RegexLeaf.end()); //
	}

	@Override
	@Explain
	protected String explainArg(LineLocation location, RegexResult arg) {
		// '<style file=path>' loads a style sheet and merges it into the
		// current styles. No file access is done here: executeArg resolves the
		// path as a URL, a local file or an internal '/skin/' resource, and
		// fails when nothing can be read or parsed. Note that the attribute
		// name before the '=' is not checked.
		final String path = arg.get("PATH", 0);
		if (path.startsWith("http://") || path.startsWith("https://"))
			return "Importing a style sheet from the URL " + path;

		return "Importing a style sheet from the file '" + path + "' (or from the internal '/skin/" + path
				+ "' resource when the file does not exist)";
	}

	@Override
	protected CommandExecutionResult executeArg(TitledDiagram diagram, LineLocation location, RegexResult arg,
			ParserPass currentPass) {
		final String path = arg.get("PATH", 0);
		try {
			BlocLines lines = null;
			if (path.startsWith("http://") || path.startsWith("https://")) {
				SURL url = SURL.create(path);
				try (InputStream remoteInputStream = url.openStream()) {
					if (remoteInputStream != null)
						lines = BlocLines.load(remoteInputStream, location);
				}
			} else {
				final PathSystem pathSystem = diagram.getSkinParam().getPathSystem();
				final Reader hostReader = pathSystem.hasFileLoader() ? openFromHost(pathSystem, path) : null;
				final SFile styleFile = pathSystem.hasFileLoader() ? null : FileSystem.getInstance().getFile(path);
				if (hostReader != null) {
					lines = BlocLines.load(hostReader, location);
				} else if (styleFile != null && styleFile.exists()) {
					lines = BlocLines.load(styleFile, location);
				} else {
					final InputStream internalIs = StyleLoader.class.getResourceAsStream("/skin/" + path);
					if (internalIs != null)
						lines = BlocLines.load(internalIs, location);
				}
			}

			if (lines == null || lines.size() == 0)
				return CommandExecutionResult.error("Cannot read: " + path);

			final StyleBuilder styleBuilder = diagram.getSkinParam().getCurrentStyleBuilder();
			diagram.getSkinParam().muteStyle(StyleLoader.parseStyleText(lines, styleBuilder));

		} catch (MalformedURLException e) {
			return CommandExecutionResult.error("Invalid URL to style definition: " + e.getMessage());
		} catch (StyleParsingException e) {
			return CommandExecutionResult.error("Error in style definition: " + e.getMessage());
		} catch (IOException e) {
			return CommandExecutionResult.error("Cannot read: " + path);
		}
		return CommandExecutionResult.ok();
	}

	// A host that delivers the local files of the diagram is asked first, as for
	// an include; the internal '/skin/' resources stay the fallback. The name is
	// handed over as it is written, against the diagram: a style file has never
	// been looked up in the standard library or in an archive given to !import.
	private static Reader openFromHost(PathSystem pathSystem, String path) throws IOException {
		final LoadedFile file = pathSystem.getFileLoader().load(path, null, PathSystem.KIND_STYLE);
		return file == null ? null : new StringReader(file.getText());
	}

	@Override
	public Collection<String> mandatoryFirstTokensFast() {
		return FIRST_TOKENS;
	}

}
