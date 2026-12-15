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
package net.sourceforge.plantuml.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Collection;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.utils.BlocLines;

/**
 * {@link StyleBuilder#getMergedStyleQualified}, as the class diagram uses it for its per-type
 * selectors (issue #2592): "interface" refines "class" only when declared under "classDiagram"
 * or "class", because the same word alone already styles the component interfaces, in skins,
 * themes and converted skinparams.
 */
class StyleBuilderQualifiedTest {

	private static final StyleQuery CLASS = StyleQueries.CLASSDIAG_CLASS;

	private static StyleBuilder builderFrom(String skinText) throws Exception {
		final Collection<Style> styles = StyleLoader.parseStyleText(BlocLines.getWithNewlines(skinText),
				new AutomaticCounterBasic());
		return new StyleBuilder().muteStyle(styles);
	}

	private static String background(StyleBuilder builder, SName qualifier) {
		return builder.getMergedStyleQualified(CLASS, qualifier, SName.classDiagram, SName.class_)
				.value(PName.BackGroundColor).asString();
	}

	@Test
	void aDeclarationUnderTheDiagramRefinesTheClassOne() throws Exception {
		final StyleBuilder builder = builderFrom("" //
				+ "classDiagram {\n  class {\n    BackGroundColor gray\n  }\n}\n" //
				+ "classDiagram {\n  interface {\n    BackGroundColor yellow\n  }\n}\n");

		assertEquals("yellow", background(builder, SName.interface_));
		assertEquals("gray", background(builder, SName.enum_));
		assertEquals("gray", background(builder, null));
	}

	@Test
	void aDeclarationNestedInClassCountsToo() throws Exception {
		final StyleBuilder builder = builderFrom("" //
				+ "class {\n  BackGroundColor gray\n  interface {\n    BackGroundColor yellow\n  }\n}\n");

		assertEquals("yellow", background(builder, SName.interface_));
	}

	@Test
	void aDeclarationOutOfScopeIsIgnored() throws Exception {
		// What a theme's "skinparam interfaceBackgroundColor red" becomes: meant for the
		// component interfaces, it must leave the class diagram alone.
		final StyleBuilder builder = builderFrom("" //
				+ "classDiagram {\n  class {\n    BackGroundColor gray\n  }\n}\n" //
				+ "interface {\n  BackGroundColor red\n}\n" //
				+ "element {\n  interface {\n    BackGroundColor red\n  }\n}\n");

		assertEquals("gray", background(builder, SName.interface_));
	}

	@Test
	void aTypeDeclarationWeighsTheSameAsTheClassOne() throws Exception {
		// Neither is more specific than the other: the later one wins, as between any two.
		final StyleBuilder builder = builderFrom("" //
				+ "classDiagram {\n  interface {\n    BackGroundColor yellow\n  }\n}\n" //
				+ "classDiagram {\n  class {\n    BackGroundColor gray\n  }\n}\n");

		assertEquals("gray", background(builder, SName.interface_));
	}

	@Test
	void noQualifierIsThePlainMergedStyle() throws Exception {
		final StyleBuilder builder = builderFrom("classDiagram {\n  class {\n    BackGroundColor gray\n  }\n}\n");

		assertSame(builder.getMergedStyle(CLASS),
				builder.getMergedStyleQualified(CLASS, null, SName.classDiagram, SName.class_));
	}

}
