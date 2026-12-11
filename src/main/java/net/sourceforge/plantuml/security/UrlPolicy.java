/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2025, Arnaud Roques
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
package net.sourceforge.plantuml.security;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.StringUtils;

/**
 * Decides which URL a diagram may read, working on the string of the URL only
 * (no java.net, no DNS), for the C build. Its allowlist rule,
 * {@link #isInAllowList(String)}, is also the one of {@link SURL} on the JVM.
 * <p>
 * It applies the rules of {@link SURL#isUrlOk()} and of {@link URLCheck} on the
 * JVM. What needs the network is left to the native code: the refusal of the
 * hosts that resolve to an inner address (loopback, link-local, private), which is
 * told to it through {@link #isInnerAddressAllowed(String)}.
 */
public final class UrlPolicy {

	/**
	 * Regex to remove the UserInfo part from a URL.
	 */
	private static final Pattern PATTERN_USERINFO = Pattern.compile("(^https?://)([-_0-9a-zA-Z]+@)([^@]*)$");

	private UrlPolicy() {
	}

	/**
	 * Whether the security profile lets a diagram read this URL.
	 */
	public static boolean isAllowed(String url) {
		if (url == null)
			return false;

		final SecurityProfile profile = SecurityUtils.getSecurityProfile();
		if (profile == SecurityProfile.SANDBOX)
			// In SANDBOX, we cannot read any URL
			return false;

		if (isInAllowList(url))
			return true;

		if (profile == SecurityProfile.LEGACY)
			return isForbidden(cleanPath(url)) == false;

		if (profile == SecurityProfile.INSECURE)
			return true;

		if (profile == SecurityProfile.INTERNET || profile == SecurityProfile.INTERNET_WITH_DOTSVG) {
			if (isForbidden(cleanPath(url)))
				return false;

			final int port = getPort(url);
			// Using INTERNET profile, port 80 and 443 are ok
			return port == 80 || port == 443 || port == -1;
		}
		return false;
	}

	/**
	 * Whether the host may resolve to an inner address: only in INSECURE, and for
	 * the URL of the allowlist, as on the JVM.
	 */
	public static boolean isInnerAddressAllowed(String url) {
		return SecurityUtils.getSecurityProfile() == SecurityProfile.INSECURE || isInAllowList(url);
	}

	/**
	 * Whether an entry of {@code plantuml.allowlist.url} covers this URL. This is
	 * the rule of the JVM too: {@link SURL} calls it.
	 * <p>
	 * An entry covers a URL with the same scheme, the same host and the same port
	 * (80 and 443 being the ports of http and https when none is written), whose
	 * path starts with the path of the entry, on a segment boundary:
	 * {@code https://example.com/repo} covers {@code https://example.com/repo/a.puml}
	 * but neither {@code https://example.com.attacker.invalid/},
	 * {@code https://example.com:8443/} nor {@code https://example.com/repository}.
	 * An entry that is not an absolute URL covers nothing.
	 */
	static boolean isInAllowList(String url) {
		if (url == null)
			return false;

		final String full = normalizeForAllowList(url);
		// Thanks to Agasthya Kasturi
		if (full.contains("@"))
			return false;

		final String env = SecurityUtils.getenv(SecurityUtils.ALLOWLIST_URL);
		if (env == null)
			return false;

		for (String allow : StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(env).split(";")) {
			// An empty entry would allow every URL
			if (allow.trim().isEmpty())
				continue;

			if (isCoveredBy(full, normalizeForAllowList(allow)))
				return true;
		}
		return false;
	}

	private static String normalizeForAllowList(String url) {
		// Remove user information, because we don't like to store user/password or
		// userTokens in allow-list
		return removeUserInfoFromUrlPath(url.trim()).toLowerCase(Locale.ENGLISH);
	}

	/**
	 * Whether the URL {@code full} is covered by the allowlist entry
	 * {@code allow}, both already normalized.
	 */
	private static boolean isCoveredBy(String full, String allow) {
		final String scheme = getScheme(allow);
		if (scheme == null || scheme.equals(getScheme(full)) == false)
			return false;

		final String host = getHost(allow);
		if (host == null || host.isEmpty() || host.equals(getHost(full)) == false)
			return false;

		final int port = getEffectivePort(allow, scheme);
		if (port == -2 || port != getEffectivePort(full, scheme))
			return false;

		final String path = getPathQueryFragment(allow);
		final String fullPath = getPathQueryFragment(full);
		if (hasDotSegment(fullPath))
			return false;

		if (fullPath.startsWith(path) == false)
			return false;

		if (path.endsWith("/") || fullPath.length() == path.length())
			return true;

		final char next = fullPath.charAt(path.length());
		return next == '/' || next == '?' || next == '#';
	}

	/**
	 * The scheme of the URL, {@code null} if it does not start with
	 * {@code scheme://}.
	 */
	private static String getScheme(String url) {
		final int end = url.indexOf("://");
		if (end <= 0)
			return null;

		final String scheme = url.substring(0, end);
		if (scheme.matches("[a-z][-+.a-z0-9]*") == false)
			return null;

		return scheme;
	}

	/**
	 * The port of the URL, the one of the scheme if none is written, -2 if it is
	 * not a number.
	 */
	private static int getEffectivePort(String url, String scheme) {
		final int port = getPort(url);
		if (port != -1)
			return port;

		if (scheme.equals("http"))
			return 80;

		if (scheme.equals("https"))
			return 443;

		return -1;
	}

	/**
	 * What follows the authority, starting with {@code /} ({@code /} alone if
	 * nothing follows it).
	 */
	private static String getPathQueryFragment(String url) {
		final int start = url.indexOf("://") + 3;
		int end = start;
		while (end < url.length()) {
			final char c = url.charAt(end);
			if (c == '/' || c == '?' || c == '#')
				break;
			end++;
		}
		final String rest = url.substring(end);
		if (rest.startsWith("/"))
			return rest;

		return "/" + rest;
	}

	/**
	 * Whether the path holds a {@code .} or {@code ..} segment, written plainly or
	 * percent-encoded, which could leave the path of an allowlist entry once the
	 * server resolves it.
	 */
	private static boolean hasDotSegment(String pathQueryFragment) {
		String path = pathQueryFragment;
		final int query = path.indexOf('?');
		if (query != -1)
			path = path.substring(0, query);

		final int fragment = path.indexOf('#');
		if (fragment != -1)
			path = path.substring(0, fragment);

		for (String segment : path.replace("%2e", ".").replace("%2f", "/").replace("%5c", "/").replace('\\', '/')
				.split("/"))
			if (segment.equals(".") || segment.equals(".."))
				return true;

		return false;
	}

	/**
	 * Same as the one of SURL.
	 */
	private static String cleanPath(String path) {
		// Remove user information, because we don't like to store user/password or
		// userTokens in allow-list
		path = removeUserInfoFromUrlPath(path);
		path = path.trim().toLowerCase(Locale.ENGLISH);
		// We simplify/normalize the url, removing default ports
		path = path.replace(":80/", "");
		path = path.replace(":443/", "");
		return path;
	}

	private static String removeUserInfoFromUrlPath(String url) {
		final Matcher matcher = PATTERN_USERINFO.matcher(url);
		if (matcher.find())
			return matcher.replaceFirst("$1$3");

		return url;
	}

	/**
	 * Same checks as {@link URLCheck#isURLforbidden(String)}, without the one that
	 * needs a DNS lookup.
	 */
	private static boolean isForbidden(String full) {
		// Thanks to Agasthya Kasturi
		if (full.contains("@"))
			return true;
		if (full.startsWith("https://") == false && full.startsWith("http://") == false)
			return true;
		if (full.matches("^https?://[-#.0-9:\\[\\]+]+/.*"))
			return true;
		if (full.matches("^https?://[^.]+/.*"))
			return true;
		if (full.matches("^https?://[^.]+$"))
			return true;

		final String host = getHost(full);
		if (host == null || host.isEmpty() || host.contains(".") == false)
			return true;

		// Additional check for IP addresses or invalid host patterns
		if (host.matches("^[-#.0-9:\\[\\]+]+$"))
			return true;

		// The JVM refuses a host that changes when it is URL decoded
		return host.contains("%");
	}

	/**
	 * The part of the URL between {@code ://} and the first {@code /}, {@code ?} or
	 * {@code #}, without its user information.
	 */
	private static String getAuthority(String url) {
		final int start = url.indexOf("://");
		if (start == -1)
			return null;

		int end = start + 3;
		while (end < url.length()) {
			final char c = url.charAt(end);
			if (c == '/' || c == '?' || c == '#')
				break;
			end++;
		}
		final String authority = url.substring(start + 3, end);
		final int at = authority.lastIndexOf('@');
		return at == -1 ? authority : authority.substring(at + 1);
	}

	private static String getHost(String url) {
		final String authority = getAuthority(url);
		if (authority == null)
			return null;

		if (authority.startsWith("[")) {
			final int close = authority.indexOf(']');
			return close == -1 ? null : authority.substring(0, close + 1);
		}
		final int colon = authority.indexOf(':');
		return colon == -1 ? authority : authority.substring(0, colon);
	}

	/**
	 * The port of the URL, -1 if it is not written, -2 if it is not a number.
	 */
	private static int getPort(String url) {
		final String authority = getAuthority(url);
		if (authority == null)
			return -2;

		final int colon = authority.startsWith("[") ? authority.indexOf("]:") + 1 : authority.indexOf(':');
		if (colon <= 0)
			return -1;

		final String port = authority.substring(colon + 1);
		if (port.isEmpty())
			return -1;

		try {
			return Integer.parseInt(port);
		} catch (NumberFormatException e) {
			return -2;
		}
	}

}
