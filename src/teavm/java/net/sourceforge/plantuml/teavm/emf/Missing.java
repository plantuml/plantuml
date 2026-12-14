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
package net.sourceforge.plantuml.teavm.emf;

/**
 * What an EMF instruction that uses a class missing on TeaVM becomes (see
 * {@link EmfClassTransformer}): it throws the error that the JVM throws when
 * a class is missing at run time, so EMF reacts as it does on a JVM without
 * Eclipse. There is one method per kind of value the instruction produced.
 */
public final class Missing {

	private Missing() {
	}

	/**
	 * Replaces, in a catch, an exception class missing on TeaVM: nothing throws it.
	 */
	public static final class NeverThrown extends RuntimeException {
		private NeverThrown() {
		}
	}

	private static LinkageError error(String what) {
		if (what.startsWith("method "))
			return new NoSuchMethodError(what.substring("method ".length()));
		return new NoClassDefFoundError(what);
	}

	public static void none(String what) {
		throw error(what);
	}

	public static Object object(String what) {
		throw error(what);
	}

	public static int intValue(String what) {
		throw error(what);
	}

	public static long longValue(String what) {
		throw error(what);
	}

	public static float floatValue(String what) {
		throw error(what);
	}

	public static double doubleValue(String what) {
		throw error(what);
	}

}
