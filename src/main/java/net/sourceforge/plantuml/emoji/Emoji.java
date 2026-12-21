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
package net.sourceforge.plantuml.emoji;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

// ::comment when JAVA8
import org.teavm.jso.JSBody;
import net.sourceforge.plantuml.teavm.c.EmbeddedFiles;
// ::done

import net.sourceforge.plantuml.emoji.data.Dummy;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.log.Logme;
import net.sourceforge.plantuml.svg.parser.ISvgSpriteParser;
import net.sourceforge.plantuml.svg.parser.SvgSpriteParserFactory;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.teavm.js.browser.ScriptLoaderJs;
import net.sourceforge.plantuml.utils.MyCollections;


// Emojji from https://twemoji.twitter.com/
// Shorcut from https://api.github.com/emojis

public class Emoji {

	private final static Map<String, Emoji> ALL = new HashMap<>();

	static {
		// ::comment when JAVA8
		if (TeaVM.isC())
			loadEmbeddedList();
		else
		// ::done
		if (!TeaVM.isTeaVM()) {
			final InputStream is = Dummy.class.getResourceAsStream("emoji.txt");
			if (is != null)
				try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
					String s = null;
					while ((s = br.readLine()) != null)
						new Emoji(s);

				} catch (IOException e) {
					Logme.error(e);
				}
		}
	}

	// ::comment when JAVA8
	// The C build embeds the list (emoji.txt) and the SVG files in the executable
	private static void loadEmbeddedList() {
		final String all = embeddedText("emoji/emoji.txt", false);
		if (all == null)
			return;
		for (String line : all.split("\n")) {
			line = line.trim();
			if (line.length() > 0)
				new Emoji(line);
		}
	}

	private static String embeddedText(String name, boolean firstLineOnly) {
		final byte[] data = EmbeddedFiles.read(name);
		if (data == null)
			return null;
		final StringBuilder sb = new StringBuilder();
		for (byte b : data) {
			if (firstLineOnly && b == '\n')
				break;
			sb.append((char) (b & 0xFF));
		}
		return sb.toString();
	}
	// ::done

	public static Map<String, Emoji> getAll() {
		// ::comment when JAVA8
		if (TeaVM.isTeaVM() && TeaVM.isC() == false)
			return MyCollections.unmodifiableMap(new TreeMap<>(getAllFromJs()));
		// ::done
		return MyCollections.unmodifiableMap(new TreeMap<>(ALL));
	}

	private ISvgSpriteParser parser;

	private final String unicode;
	private final String shortcut;

	private Emoji(String unicode) {
		final int x = unicode.indexOf(';');
		if (x == -1) {
			this.shortcut = null;
		} else {
			this.shortcut = unicode.substring(x + 1);
			if (!TeaVM.isTeaVM() || TeaVM.isC()) {
				ALL.put(this.shortcut, this);
			}
			unicode = unicode.substring(0, x);
		}
		this.unicode = unicode;
		if (!TeaVM.isTeaVM() || TeaVM.isC()) {
			ALL.put(unicode, this);
		}
	}

	public static Emoji retrieve(String name) {
		// ::comment when JAVA8
		if (TeaVM.isTeaVM() && TeaVM.isC() == false)
			return retrieveFromJs(name.toLowerCase(Locale.ENGLISH));
		else
			// ::done
			return ALL.get(name.toLowerCase(Locale.ENGLISH));
	}

	// ::comment when JAVA8
	private static Emoji retrieveFromJs(String name) {
		loadEmojiJsIfNeeded();
		String unicode = jsGetShortcut(name);
		if (unicode == null)
			unicode = name;
		final String svgData = jsGetEmojiSvg(unicode);
		if (svgData == null)
			return null;
		return new Emoji(unicode);
	}
	// ::done

	// ::comment when JAVA8
	private static Map<String, Emoji> allFromJs;

	// The browser builds have no emoji.txt: the same list (every code, and the shortcut of
	// each one) is made from the keys of PLANTUML_EMOJI and PLANTUML_EMOJI_SHORTCUT, once
	// emoji.js is loaded. Until then the list is empty, and the diagram is rendered again
	// once it is (PendingResources).
	private static synchronized Map<String, Emoji> getAllFromJs() {
		if (allFromJs != null)
			return allFromJs;
		loadEmojiJsIfNeeded();
		final String lines = jsListEmoji();
		if (lines == null)
			return new HashMap<>();
		final Map<String, Emoji> result = new HashMap<>();
		for (String line : lines.split("\n")) {
			if (line.length() == 0)
				continue;
			final Emoji emoji = new Emoji(line);
			result.put(emoji.unicode, emoji);
			if (emoji.shortcut != null)
				result.put(emoji.shortcut, emoji);
		}
		allFromJs = result;
		return allFromJs;
	}
	// ::done

	private static volatile boolean emojiJsLoaded = false;

	private static void loadEmojiJsIfNeeded() {
		// ::comment when JAVA8
		if (emojiJsLoaded)
			return;
		// Same as themes (ThemeUtils.loadJsTheme): data that is already registered, by a
		// bundler that inlined emoji.js or by the host (inside a Web Worker, say), is
		// used as is, and emoji.js is only fetched when nothing is there.
		// Never waits: when emoji.js is not loaded yet, this rendering attempt goes on
		// without emoji and is rendered again once it is (PendingResources).
		if (jsHasEmoji() == false && ScriptLoaderJs.require("emoji.js") == false)
			return;
		emojiJsLoaded = true;
		// ::done
	}

	// ::comment when JAVA8
	// The data is read from the global object rather than from window, so that it
	// can be registered where there is no window (a Web Worker). Same lookup as
	// ScriptLoaderJs.getTheme().
	private static final String GLOBAL = "var g = (typeof globalThis !== 'undefined') ? globalThis"
			+ " : ((typeof self !== 'undefined') ? self : this);";

	@JSBody(script = GLOBAL + "return !!(g && g.PLANTUML_EMOJI);")
	private static native boolean jsHasEmoji();

	@JSBody(params = "name", script = GLOBAL + "var s = g && g.PLANTUML_EMOJI_SHORTCUT;"
			+ "return (s && s[name]) ? s[name] : null;")
	private static native String jsGetShortcut(String name);

	@JSBody(params = "unicode", script = GLOBAL + "var e = g && g.PLANTUML_EMOJI;"
			+ "return (e && e[unicode]) ? e[unicode] : null;")
	private static native String jsGetEmojiSvg(String unicode);

	// One "code;shortcut" line per emoji (or "code" alone), as in emoji.txt; null when
	// emoji.js is not loaded
	@JSBody(script = GLOBAL + "var e = g && g.PLANTUML_EMOJI;"
			+ "if (!e) return null;"
			+ "var s = g.PLANTUML_EMOJI_SHORTCUT || {};"
			+ "var byCode = {};"
			+ "for (var k in s) if (Object.prototype.hasOwnProperty.call(s, k)) byCode[s[k]] = k;"
			+ "var out = [];"
			+ "for (var u in e) if (Object.prototype.hasOwnProperty.call(e, u)) out.push(byCode[u] ? u + ';' + byCode[u] : u);"
			+ "return out.join('\\n');")
	private static native String jsListEmoji();
	// ::done

	private synchronized void loadIfNeed() throws IOException {
		if (parser != null)
			return;

		final List<String> data = new ArrayList<String>();
		if (TeaVM.isC()) {
			// ::comment when JAVA8
			final String svgData = embeddedText("emoji/" + unicode + ".svg", true);
			if (svgData != null)
				data.add(svgData);
			// ::done
		} else if (TeaVM.isTeaVM()) {
			// ::comment when JAVA8
			final String svgData = jsGetEmojiSvg(unicode);
			if (svgData != null)
				data.add(svgData);
			// ::done
		} else {
			try (BufferedReader br = new BufferedReader(
					new InputStreamReader(Dummy.class.getResourceAsStream(unicode + ".svg")))) {
				final String singleLine = br.readLine();
				data.add(singleLine);
			}
		}
		this.parser = SvgSpriteParserFactory.create(data, null, null);
	}

	public void drawU(UGraphic ug, double scale, HColor colorForMonochrome) {
		try {
			loadIfNeed();
		} catch (IOException e) {
			Logme.error(e);
		}
		parser.drawU(ug, scale, colorForMonochrome, colorForMonochrome);
	}

	public String getShortcut() {
		return shortcut;
	}

//	public static void main(String[] args) throws IOException {
//		final String outputFile = (args.length > 0) ? args[0]
//				: "targets/plantuml-js/generated/emoji.js";
//
//		try (PrintWriter pw = new PrintWriter(new FileWriter(outputFile))) {
//			pw.println("// emoji.js - Generated by Emoji.main()");
//			pw.println("// Do not edit manually");
//			pw.println("(function () {");
//			pw.println("window.PLANTUML_EMOJI = window.PLANTUML_EMOJI || {};");
//			pw.println("window.PLANTUML_EMOJI_SHORTCUT = window.PLANTUML_EMOJI_SHORTCUT || {};");
//			pw.println();
//
//			final InputStream is = Dummy.class.getResourceAsStream("emoji.txt");
//			if (is == null)
//				throw new IOException("Cannot find emoji.txt resource");
//
//			int count = 0;
//			try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
//				String line;
//				while ((line = br.readLine()) != null) {
//					line = line.trim();
//					if (line.isEmpty())
//						continue;
//
//					final String unicode;
//					final String shortcut;
//					final int semi = line.indexOf(';');
//					if (semi == -1) {
//						unicode = line;
//						shortcut = null;
//					} else {
//						unicode = line.substring(0, semi);
//						shortcut = line.substring(semi + 1);
//					}
//
//					final String svgContent = readSvgResource(unicode);
//					if (svgContent == null) {
//						System.err.println("WARNING: No SVG found for " + unicode);
//						continue;
//					}
//
//					pw.println("window.PLANTUML_EMOJI[\"" + unicode + "\"]=\""
//							+ escapeForJs(svgContent) + "\";");
//
//					if (shortcut != null)
//						pw.println("window.PLANTUML_EMOJI_SHORTCUT[\"" + shortcut + "\"]=\""
//								+ unicode + "\";");
//
//					count++;
//				}
//			}
//
//			pw.println();
//			pw.println("})();");
//			System.out.println("Generated " + outputFile + " with " + count + " emojis.");
//		}
//	}
//
//	private static String readSvgResource(String unicode) {
//		final InputStream svgStream = Dummy.class.getResourceAsStream(unicode + ".svg");
//		if (svgStream == null)
//			return null;
//
//		try (BufferedReader br = new BufferedReader(new InputStreamReader(svgStream))) {
//			return br.readLine();
//		} catch (IOException e) {
//			System.err.println("ERROR reading " + unicode + ".svg: " + e.getMessage());
//			return null;
//		}
//	}
//
//	private static String escapeForJs(String s) {
//		return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
//	}

}
