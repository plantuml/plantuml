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
 */
package net.sourceforge.plantuml.preproc;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.FileUtils;
import net.sourceforge.plantuml.command.CommandFactorySprite;
import net.sourceforge.plantuml.klimt.sprite.Sprite;
import net.sourceforge.plantuml.nio.PathSystem;
import net.sourceforge.plantuml.svg.parser.SvgSpriteParserFactory;

/**
 * The sprites of the standard library in the browser build:
 * <code>sprite $x #lib#file:name</code> and <code>sprite $x :lib:file:name</code>.
 * <p>
 * On the JVM and in the C build they come from the <code>sprite.spm</code> and
 * <code>svg.spm</code> channels of the library ({@link Stdlib#readSprite},
 * {@link Stdlib#readSvgSprite}). The bundles of the browser
 * (<code>&lt;lib&gt;.min.js</code>) have no such channels, but the files of the
 * library declare these sprites as plain text (<code>sprite $name [48x48/16] {</code>,
 * <code>sprite $name &lt;svg ...&gt;</code>): they are read from there. A library
 * is indexed once, the first time one of its sprites is asked for.
 */
public final class StdlibSpritesTeaVM {

	// sprite $name <svg ...> (the SVG may go on over the next lines, up to </svg>)
	private static final Pattern SVG_START = Pattern.compile("^sprite\\s+\\$?([^\\s\\[{<]+)\\s+(<svg\\b.*)$");

	// sprite $name [16x16/16] {   sprite $name [16x16/16z] DATA   sprite $name {
	private static final Pattern BITMAP_START = Pattern.compile(
			"^sprite\\s+\\$?([^\\s\\[{<]+)\\s*(?:\\[(\\d+)x(\\d+)/(?:(\\d+)(z)?|(color))\\])?\\s*(?:(\\{)|([-_A-Za-z0-9]+))$");

	private static final Map<String, Index> INDEXES = new HashMap<>();

	private StdlibSpritesTeaVM() {
	}

	/**
	 * <code>sprite $x :lib:file:name</code>.
	 *
	 * @param exported <code>file:name</code>, as the key of the SVG in svg.spm
	 * @return the sprite, a {@link StdlibSpriteMissing} if the library does not
	 *         have it, or <code>null</code> if the library cannot be read
	 */
	public static Sprite svgSprite(PathSystem pathSystem, String lib, String exported) throws IOException {
		final Index index = index(pathSystem, lib);
		if (index == null)
			return null;

		final List<String> svg = index.svgs.get(key(exported));
		if (svg == null)
			return new StdlibSpriteMissing(":" + index.libname + ":" + exported);

		return SvgSpriteParserFactory.create(svg, null, null);
	}

	/**
	 * <code>sprite $x #lib#file:name</code>.
	 *
	 * @param exported <code>file:name</code>, as the key of the sprite in
	 *                 sprite.spm
	 * @return the sprite, a {@link StdlibSpriteMissing} if the library does not
	 *         have it, or <code>null</code> if the library cannot be read
	 */
	public static Sprite sprite(PathSystem pathSystem, String lib, String exported) throws IOException {
		final Index index = index(pathSystem, lib);
		if (index == null)
			return null;

		final Bitmap bitmap = index.bitmaps.get(key(exported));
		final Sprite result = bitmap == null ? null
				: CommandFactorySprite.buildSprite(bitmap.width, bitmap.height, bitmap.levels, bitmap.compressed,
						bitmap.color, bitmap.data);
		if (result == null)
			return new StdlibSpriteMissing("#" + index.libname + "#" + exported);

		return result;
	}

	// the files of a bundle are in lower case, the name of the sprite is kept as it is
	private static String key(String exported) {
		final int colon = exported.lastIndexOf(':');
		if (colon == -1)
			return exported;
		return exported.substring(0, colon).toLowerCase(Locale.ENGLISH) + exported.substring(colon);
	}

	private static Index index(PathSystem pathSystem, String lib) throws IOException {
		final String key = lib.toLowerCase(Locale.ENGLISH);
		synchronized (INDEXES) {
			final Index cached = INDEXES.get(key);
			if (cached != null)
				return cached;
		}
		// null while the bundle is not loaded: nothing is cached, this rendering
		// attempt is discarded and made again once the bundle is there
		final List<String> names = pathSystem.getTeaVMStdlibFileNames(lib);
		if (names == null)
			return null;

		final Index result = new Index(names.get(0));
		for (String file : names.subList(1, names.size())) {
			final InputStream is = pathSystem.getTeaVMStdlibInputStream("<" + result.libname + "/" + file + ">");
			if (is != null)
				result.read(file, FileUtils.readText(is));
		}
		synchronized (INDEXES) {
			INDEXES.put(key, result);
		}
		return result;
	}

	private static final class Bitmap {
		private String width;
		private String height;
		private String levels;
		private boolean compressed;
		private boolean color;
		private final List<String> data = new ArrayList<>();
	}

	private static final class Index {

		private final String libname;
		// "file:name" (the file in lower case) -> lines of the SVG
		private final Map<String, List<String>> svgs = new HashMap<>();
		// "file:name" (the file in lower case) -> declaration of the sprite
		private final Map<String, Bitmap> bitmaps = new HashMap<>();

		Index(String libname) {
			this.libname = libname;
		}

		void read(String file, String text) {
			final String[] lines = text.split("\n");
			for (int i = 0; i < lines.length; i++) {
				final String line = lines[i].trim();
				if (line.startsWith("sprite") == false)
					continue;

				final Matcher svg = SVG_START.matcher(line);
				if (svg.matches()) {
					final List<String> content = new ArrayList<>();
					String current = svg.group(2);
					content.add(current);
					while (current.contains("</svg>") == false && i + 1 < lines.length) {
						current = lines[++i].trim();
						content.add(current);
					}
					final String key = file.toLowerCase(Locale.ENGLISH) + ":" + svg.group(1);
					if (svgs.containsKey(key) == false)
						svgs.put(key, content);
					continue;
				}

				final Matcher bitmap = BITMAP_START.matcher(line);
				if (bitmap.matches() == false)
					continue;

				final Bitmap result = new Bitmap();
				result.width = bitmap.group(2);
				result.height = bitmap.group(3);
				result.levels = bitmap.group(4);
				result.compressed = bitmap.group(5) != null;
				result.color = bitmap.group(6) != null;
				if (bitmap.group(7) == null) {
					result.data.add(bitmap.group(8));
				} else {
					while (i + 1 < lines.length) {
						final String data = lines[++i].trim();
						if (data.equals("}") || data.matches("end\\s?sprite"))
							break;
						if (data.length() > 0)
							result.data.add(data);
					}
				}
				final String key = file.toLowerCase(Locale.ENGLISH) + ":" + bitmap.group(1);
				if (bitmaps.containsKey(key) == false)
					bitmaps.put(key, result);
			}
		}
	}

}
