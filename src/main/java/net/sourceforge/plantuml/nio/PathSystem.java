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
package net.sourceforge.plantuml.nio;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.sourceforge.plantuml.json.Json;
import net.sourceforge.plantuml.json.JsonValue;
import net.sourceforge.plantuml.preproc.Stdlib;
import net.sourceforge.plantuml.security.SFile;
import net.sourceforge.plantuml.security.SURL;

//::comment when JAVA8
import org.teavm.jso.JSObject;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.teavm.c.HttpC;
import net.sourceforge.plantuml.teavm.js.browser.BrowserLog;
import net.sourceforge.plantuml.teavm.js.browser.FileLoaderJs;
import net.sourceforge.plantuml.teavm.js.browser.PendingResources;
import net.sourceforge.plantuml.teavm.js.browser.ScriptLoaderJs;
//::done

// Replacement for FileSystem
//See ImportedFiles
//See TContext::executeInclude
//See PreprocessorUtils

public class PathSystem {

	/**
	 * Request kinds reported to the host's file loader. These values are part of
	 * the <code>PLANTUML_FILE_LOADER</code> contract of the browser engine
	 * (<code>request.kind</code>) and of {@link FileLoader} on the JVM.
	 */
	public static final String KIND_INCLUDE = "include";
	public static final String KIND_INCLUDESUB = "includesub";
	public static final String KIND_THEME = "theme";
	/**
	 * The request kind of a <code>&lt;style file=...&gt;</code>, reported to a
	 * {@link FileLoader} on the JVM only: the browser engine reads no style file.
	 */
	public static final String KIND_STYLE = "style";

	public static PathSystem fetch() {
		// ::comment when JAVA8
		if (TeaVM.isTeaVM())
			return new PathSystem(TeaVM.isC() ? new NFolderIo(new File(".")) : null, new ArrayList<NFolderZip>(),
					true, null);
		// ::done
		return new PathSystem(new NFolderRegular(Paths.get("")), new ArrayList<NFolderZip>(), true, null);
	}

	// Same resolution as for !include (see loadTeaVMStdlib): a library such as
	// material7 only carries a link to the versioned one that holds the data.
	public JsonValue getTeaVMStdlibJson(String path) {
		// ::revert when JAVA8
		// return null;
		if (TeaVM.isC())
			return null;
		path = path.replaceAll("\\.json$", "");
		final String full = path.toLowerCase(Locale.ENGLISH);
		final int slash = full.indexOf('/');
		if (slash == -1)
			return null;

		final String filepath = full.substring(slash + 1);
		final String libname = loadTeaVMStdlib(full.substring(0, slash));
		if (libname == null)
			return null;

		final JSObject data = ScriptLoaderJs.getRaw_PLANTUML_STDLIB_JSON(libname, filepath);
		if (data == null)
			return null;
		final String json = ScriptLoaderJs.stringify(data);
		return Json.parse(json);
		// ::done
	}

	/**
	 * The bundles have the files without their extension, as
	 * Stdlib.getPumlResource looks them up on the JVM: !include
	 * &lt;osa2/Common.puml&gt; is &lt;osa2/Common&gt;.
	 */
	public InputStream getTeaVMStdlibInputStream(String path) {
		// ::revert when JAVA8
		// return null;
		if (TeaVM.isC()) {
			final byte[] content = Stdlib.getPumlResource(path.substring(1, path.length() - 1));
			return content == null ? null : new ByteArrayInputStream(content);
		}
		String full = path.substring(1, path.length() - 1).toLowerCase(Locale.ENGLISH);
		if (full.endsWith(".puml"))
			full = full.substring(0, full.length() - ".puml".length());
		final int slash = full.indexOf('/');
		if (slash == -1)
			return null;

		final String filepath = full.substring(slash + 1);
		final String libname = loadTeaVMStdlib(full.substring(0, slash));
		if (libname == null)
			return null;

		final JSObject data = ScriptLoaderJs.getRaw_PLANTUML_STDLIB(libname, filepath);
		if (data == null)
			return null;
		final String content = ScriptLoaderJs.joinLines(data);
		return new ByteArrayInputStream(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
		// ::done
	}

	/**
	 * The browser build: the names of the files of a library of the standard
	 * library, read from its bundle (loaded if needed, following its link as for
	 * !include), with the name of the library that holds them. <code>null</code>
	 * when the bundle cannot be loaded (yet), and always outside the browser.
	 *
	 * @return the name of the library first, then the relative paths of its files
	 */
	public List<String> getTeaVMStdlibFileNames(String lib) {
		// ::revert when JAVA8
		// return null;
		if (TeaVM.isC())
			return null;
		final String libname = loadTeaVMStdlib(lib.toLowerCase(Locale.ENGLISH));
		if (libname == null)
			return null;

		final List<String> result = new ArrayList<>();
		result.add(libname);
		for (String name : ScriptLoaderJs.getStdlibFileNames(libname).split("\n"))
			if (name.length() > 0)
				result.add(name);
		return result;
		// ::done
	}

	/**
	 * The identifier the browser host gave to a file its file loader delivered,
	 * which is what an include strategy compares for such a file; <code>null</code>
	 * for any other file, and always on the JVM, which never reaches the browser
	 * classes.
	 */
	public String getTeaVMFileId(InputFile file) {
		// ::revert when JAVA8
		// return null;
		if (TeaVM.isC())
			return file instanceof InputFileIo ? ((InputFileIo) file).getId()
					: file instanceof InputFileBytes ? ((InputFileBytes) file).getId() : null;

		return FileLoaderJs.getId(file);
		// ::done
	}

	/**
	 * Whether the running rendering of the browser engine has already missed a
	 * resource it has to ask JavaScript for (a file of the host, a support
	 * script, a stdlib bundle): it is then an attempt that will be discarded and
	 * rendered again once the resources are there (see
	 * <code>PendingResources</code>). An include that fails in such an attempt
	 * is skipped rather than stopping the preprocessing, so that the includes
	 * after it are still read, and every file of one level is asked for in the
	 * same round. Always <code>false</code> on the JVM.
	 */
	public static boolean isDiscardedTeaVMAttempt() {
		// ::revert when JAVA8
		// return false;
		if (TeaVM.isTeaVM() == false || TeaVM.isC())
			return false;

		return PendingResources.hasMissing();
		// ::done
	}

	/**
	 * This path system with the host's file loader out of reach. The browser
	 * build evaluates a standard-library file or a bundled theme in it: those
	 * are the engine's own, so a relative include written in one of them is not
	 * handed to the host as if the diagram had written it. The host is reached
	 * again when the caller restores the previous path system.
	 */
	public PathSystem withoutHostFiles() {
		return new PathSystem(currentFolder, importedFolders, false, fileLoader);
	}

	// ::comment when JAVA8
	/**
	 * Loads the bundle <code>&lt;libname&gt;.min.js</code> and, when its info
	 * carries a <code>link</code> (e.g. material7 -&gt; material7.4.47), the
	 * bundle it points to.
	 *
	 * @param libname the library name, lower case
	 * @return the name of the library that actually holds the data, or
	 *         <code>null</code> if a bundle could not be loaded (unknown library,
	 *         network error, refused by a PLANTUML_STDLIB_LOADER hook). The
	 *         caller then reports an ordinary "cannot include" error instead of
	 *         letting the loader's exception abort the whole rendering.
	 */
	private String loadTeaVMStdlib(String libname) {
		if (loadTeaVMStdlibBundle(libname) == false)
			return null;

		final String link = getInfo(libname).get("link");
		if (link == null)
			return libname;

		BrowserLog.consoleLog(getClass(), "Following link to " + link);
		if (loadTeaVMStdlibBundle(link) == false)
			return null;

		return link;
	}

	private boolean loadTeaVMStdlibBundle(String libname) {
		try {
			// Never waits: when the bundle is not loaded yet, this rendering attempt
			// fails the include and is rendered again once it is (PendingResources).
			return ScriptLoaderJs.require(libname + ".min.js");
		} catch (RuntimeException e) {
			ScriptLoaderJs
					.consoleWarn("PlantUML: cannot load stdlib bundle " + libname + ".min.js: " + e.getMessage());
			return false;
		}
	}

	private Map<String, String> getInfo(final String libname) {
		final JSObject info = ScriptLoaderJs.getRaw_PLANTUML_STDLIB_INFO(libname);
		final Map<String, String> map = new HashMap<>();
		if (info != null) {
			final String keys = ScriptLoaderJs.getObjectKeys(info);
			for (String key : keys.split(",")) {
				final String value = ScriptLoaderJs.getStringProperty(info, key);
				BrowserLog.consoleLog(getClass(), "info[" + libname + "] " + key + " = " + value);
				map.put(key, value);
			}
		} else {
			BrowserLog.consoleLog(getClass(), "No info found for " + libname);
		}
		return map;
	}
	// ::done

	private final NFolder currentFolder;

	/**
	 * Archives registered with <code>!import</code>. The list is deliberately
	 * shared between all the PathSystem derived from the same root (when the
	 * current directory changes while including a file), so that an import stays
	 * effective for the rest of the diagram, whatever the include depth.
	 */
	private final List<NFolderZip> importedFolders;

	/**
	 * Whether the browser host's file loader may be asked for a local file. False
	 * while a standard-library file or a bundled theme is being evaluated (see
	 * {@link #withoutHostFiles()}); meaningless on the JVM.
	 */
	private final boolean hostFiles;

	/**
	 * The host's loader for local files on the JVM (see {@link FileLoader}), or
	 * <code>null</code> to read them from the file system.
	 */
	private final FileLoader fileLoader;

	private PathSystem(NFolder currentFolder, List<NFolderZip> importedFolders, boolean hostFiles,
			FileLoader fileLoader) {
		this.currentFolder = currentFolder;
		this.importedFolders = importedFolders;
		this.hostFiles = hostFiles;
		this.fileLoader = fileLoader;
	}

	/**
	 * This path system with the local files read by the given loader instead of
	 * the file system; <code>null</code> reads them from the file system again.
	 */
	public PathSystem withFileLoader(FileLoader loader) {
		return new PathSystem(currentFolder, importedFolders, hostFiles, loader);
	}

	public boolean hasFileLoader() {
		return fileLoader != null;
	}

	/** The loader given to {@link #withFileLoader(FileLoader)}, or <code>null</code>. */
	public FileLoader getFileLoader() {
		return fileLoader;
	}

	/**
	 * The identifier of a file the host delivered, which is what an include
	 * strategy compares for such a file: the one a {@link FileLoader} gave it, or
	 * the one the browser host gave it; <code>null</code> for any other file.
	 */
	public String getFileId(InputFile file) {
		if (file instanceof InputFileFromLoader)
			return ((InputFileFromLoader) file).getId();
		return getTeaVMFileId(file);
	}

	public PathSystem changeCurrentDirectory(NFolder newCurrentDir) {
		// ::comment when JAVA8
		if (TeaVM.isC())
			return new PathSystem(newCurrentDir, importedFolders, hostFiles, fileLoader);
		if (TeaVM.isTeaVM())
			return this;
		// ::done

		return new PathSystem(newCurrentDir, importedFolders, hostFiles, fileLoader);
	}

	public PathSystem changeCurrentDirectory(SFile newCurrentDir) throws IOException {
		// ::comment when JAVA8
		if (TeaVM.isC())
			return newCurrentDir == null ? this
					: new PathSystem(new NFolderIo(newCurrentDir.conv()), importedFolders, hostFiles, fileLoader);
		if (TeaVM.isTeaVM())
			return this;
		// ::done

		if (newCurrentDir == null)
			return this;

		final Path path = newCurrentDir.toPath();
		if (path == null)
			return this;

		final NFolder folder = currentFolder.getSubfolder(path);
		return new PathSystem(folder, importedFolders, hostFiles, fileLoader);
	}

	public PathSystem withCurrentDir(NFolder parentFile) {
		return new PathSystem(parentFile, importedFolders, hostFiles, fileLoader);
	}

	public NFolder getCurrentDir() {
		return currentFolder;
	}

	@Override
	public String toString() {
		return currentFolder.toString();
	}

	public InputFile getInputFile(String path) throws IOException {
		return getInputFile(path, KIND_INCLUDE);
	}

	/**
	 * Reads a file, telling the host whether it is requested by an include, an
	 * includesub or a theme. The kind is informational: the host returns
	 * the whole file and the engine applies the directive to it.
	 * <p>
	 * On the JVM, the host is the {@link FileLoader} given to
	 * {@link #withFileLoader(FileLoader)}. Without one, there is no host to tell,
	 * so the kind is ignored.
	 *
	 * @param kind {@link #KIND_INCLUDE}, {@link #KIND_INCLUDESUB} or
	 *             {@link #KIND_THEME}; a style file asks the loader directly
	 */
	public InputFile getInputFile(String path, String kind) throws IOException {
		// ::comment when JAVA8
		// The browser build has no file system: a local file is whatever the host's
		// file loader delivers, or null when there is none. A URL and a
		// standard-library path keep their own routes (TContext handles both
		// before coming here), and the engine's own files have no host to ask.
		if (TeaVM.isTeaVM()) {
			if (TeaVM.isC())
				return getInputFileInC(path);
			if (hostFiles == false || path.startsWith("http://") || path.startsWith("https://")
					|| (path.startsWith("<") && path.endsWith(">")))
				return null;
			return FileLoaderJs.getInputFile(path, currentFolder, kind);
		}
		// ::done

		if (path.startsWith("http://") || path.startsWith("https://")) {
			final SURL url = SURL.create(path);
			if (url == null)
				throw new IOException("Cannot open URL " + path);
			return new InputFileUrl(url);
		}

		if (path.startsWith("<") && path.endsWith(">")) {
			final String full = path.substring(1, path.length() - 1).toLowerCase(Locale.ENGLISH);
			final String libname = full.substring(0, full.indexOf('/'));
			final String filepath = full.substring(libname.length() + 1);
			return new InputFileStdlib(Stdlib.retrieve(libname), Paths.get(filepath));
		}

		if (fileLoader != null && isLocalFolder(currentFolder))
			return getInputFileFromLoader(path, kind);

		if (path.startsWith("::")) {
			// non-standard syntax: resolve from process launch directory
			String rel = path.substring(2); // remove leading "::"
			// allow both ::/foo.puml and ::./foo.puml
			if (rel.startsWith("/"))
				rel = rel.substring(1);
			final Path target = Paths.get("").toAbsolutePath().resolve(rel).normalize();
			final SFile result = SFile.fromFile(target.toFile());
			if (result.isFileOk())
				return result;
			return null;
		}
		if (path.startsWith("~/")) {
			// Expand to the user's home directory
			final String home = System.getProperty("user.home");
			final Path homePath = Paths.get(home).resolve(path.substring(2)).normalize();
			final SFile result = SFile.fromFile(homePath.toFile());
			if (result.isFileOk())
				return result;
			return null;
		}

		final InputFile result = currentFolder.getInputFile(Paths.get(path));
		// NFolderZip never returns null, so check that the entry really exists
		final boolean missingInCurrentArchive = currentFolder instanceof NFolderZip
				&& ((NFolderZip) currentFolder).contains(Paths.get(path)) == false;
		if (result != null && missingInCurrentArchive == false)
			return result;

		// Not found from the current directory: look inside the archives given to
		// !import, using the path as is (relative to the root of each archive).
		for (NFolderZip imported : importedFolders)
			if (imported.contains(Paths.get(path)))
				return imported.getInputFile(Paths.get(path));

		// null for a regular folder; for an archive, an InputFile that reports the
		// missing entry when read
		return result;
	}

	/**
	 * Whether the names written where the engine reads now are local files of
	 * the host: in the diagram, or in a file the loader delivered. The files of
	 * the standard library and of an archive keep resolving among their own.
	 */
	private static boolean isLocalFolder(NFolder folder) {
		return folder instanceof NFolderRegular || folder instanceof InputFileFromLoader.Folder;
	}

	/**
	 * A file of the file system, looked up as {@link #getInputFile(String)} does
	 * without a {@link FileLoader}: what <code>!import</code> reads, as an archive
	 * is binary and a loader delivers text. In a file the loader delivered, which
	 * has no folder on the file system, it is looked up as in the diagram.
	 */
	public InputFile getInputFileOfFileSystem(String path) throws IOException {
		return new PathSystem(fileSystemFolder(), importedFolders, hostFiles, null).getInputFile(path);
	}

	private NFolder fileSystemFolder() {
		if (currentFolder instanceof InputFileFromLoader.Folder)
			return ((InputFileFromLoader.Folder) currentFolder).getFileSystemFolder();
		return currentFolder;
	}

	/**
	 * Asks the {@link FileLoader} for a file. An unchecked exception of the
	 * loader is reported as an {@link IOException}, so that the directive reports
	 * it as an error, as it does when a file cannot be read.
	 */
	public LoadedFile loadFromFileLoader(String path, String from, String kind) throws IOException {
		try {
			return fileLoader.load(path, from, kind);
		} catch (RuntimeException e) {
			throw new IOException(e);
		}
	}

	private InputFile getInputFileFromLoader(String path, String kind) throws IOException {
		final String from = currentFolder instanceof InputFileFromLoader.Folder
				? ((InputFileFromLoader.Folder) currentFolder).getFrom()
				: null;
		final LoadedFile loaded = loadFromFileLoader(path, from, kind);
		if (loaded != null)
			return new InputFileFromLoader(loaded, fileSystemFolder());

		for (NFolderZip imported : importedFolders)
			if (imported.contains(Paths.get(path)))
				return imported.getInputFile(Paths.get(path));

		return null;
	}

	// ::comment when JAVA8
	/**
	 * The C build reads a local file from the folder of the diagram, with java.io,
	 * or from an archive given to !import, and a URL with the native HTTP client. A
	 * standard-library path is not available there.
	 */
	private InputFile getInputFileInC(String path) {
		if (path.startsWith("http://") || path.startsWith("https://")) {
			// The security profile and the allowlist are checked by HttpC
			final byte[] data = HttpC.get(path);
			return data == null ? null : new InputFileBytes(data, currentFolder, path);
		}

		if (path.startsWith("<") && path.endsWith(">"))
			return null;

		if (currentFolder instanceof NFolderIo) {
			final InputFile result = ((NFolderIo) currentFolder).getInputFile(path);
			if (result != null)
				return result;
		} else if (currentFolder instanceof NFolderZip) {
			// Inside an archive (a file included from an !import): relative to it
			try {
				if (((NFolderZip) currentFolder).contains(path))
					return ((NFolderZip) currentFolder).getInputFile(path);
			} catch (IOException e) {
				return null;
			}
		}

		// Then the archives given to !import, with the path relative to their root
		try {
			for (NFolderZip imported : importedFolders)
				if (imported.contains(path))
					return imported.getInputFile(path);
		} catch (IOException e) {
			return null;
		}
		return null;
	}
	// ::done

	public static void main(String[] args) {
		System.out.println(PathSystem.fetch());
	}

	public void addImportFile(SFile file) {
		addImportFile(file.conv());
	}

	public void addImportFile(File file) {
		final NFolderZip zip = new NFolderZip(file);
		for (NFolderZip already : importedFolders)
			if (already.toString().equals(zip.toString()))
				return;
		importedFolders.add(zip);
	}

}
