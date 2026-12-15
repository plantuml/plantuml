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
package net.sourceforge.plantuml.svek.image;

import java.util.List;

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.abel.EntityPortion;
import net.sourceforge.plantuml.abel.LeafType;
import net.sourceforge.plantuml.cucadiagram.PortionShower;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.creole.CreoleMode;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.FontParam;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.font.UFont;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.VerticalAlignment;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.CircledCharacter;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockGeneric;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.skin.SkinParamUtils;
import net.sourceforge.plantuml.skin.VisibilityModifier;
import net.sourceforge.plantuml.skin.rose.Rose;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleQueries;
import net.sourceforge.plantuml.style.StyleQuery;
import net.sourceforge.plantuml.svek.AbstractEntityImage;
import net.sourceforge.plantuml.svek.HeaderLayout;
import net.sourceforge.plantuml.svek.ShapeType;
import net.sourceforge.plantuml.text.Guillemet;

public class EntityImageClassHeader extends AbstractEntityImage {

	final private HeaderLayout headerLayout;

	@Override
	public StyleQuery getStyleQuery() {
		return StyleQueries.CLASSDIAG_CLASS_HEADER;
	}

	private FontConfiguration getStereotypeFontConfiguration(Stereotype stereotype) {
		final Style styleStereo = EntityImageClass.getMergedStyle(getSkinParam().getCurrentStyleBuilder(),
				StyleQueries.CLASSDIAG_CLASS.add(SName.stereotype).forStereotypeItself(stereotype),
				getEntity().getLeafType());
		return styleStereo.getFontConfiguration(getSkinParam().getIHtmlColorSet());
	}

	public EntityImageClassHeader(Entity entity, PortionShower portionShower) {
		super(entity);

		final boolean italic = entity.getLeafType() == LeafType.ABSTRACT_CLASS
				|| entity.getLeafType() == LeafType.INTERFACE;

		final Stereotype stereotype = entity.getStereotype();
		final boolean displayGenericWithOldFashion = getSkinParam().displayGenericWithOldFashion();
		final String generic = displayGenericWithOldFashion ? null : entity.getGeneric();

		final Style styleHeader = EntityImageClass.getMergedStyle(getSkinParam().getCurrentStyleBuilder(),
				getStyleQuery() //
						.withStereotype(stereotype) //
						.withStereostyles(entity.getStereostyles()),
				entity.getLeafType());

		// null: the historical margins, carried by each block (issue #2622)
		final ClockwiseTopRightBottomLeft padding = styleHeader
				.getPaddingNotFromRoot(getSkinParam().getCurrentStyleBuilder());

		FontConfiguration fontConfigurationName = FontConfiguration.create(getSkinParam(), styleHeader,
				entity.getColors());
		if (italic)
			fontConfigurationName = fontConfigurationName.italic();

		Display display = entity.getDisplay();
		if (displayGenericWithOldFashion && entity.getGeneric() != null)
			display = display.addGeneric(entity.getGeneric());

		TextBlock name = display.create8(fontConfigurationName, HorizontalAlignment.CENTER, getSkinParam(),
				CreoleMode.FULL_BUT_UNDERSCORE, styleHeader.wrapWidth());
		final VisibilityModifier modifier = entity.getVisibilityModifier();
		if (modifier != null) {
			final Rose rose = new Rose();
			final HColor back = rose.getHtmlColor(getSkinParam(), modifier.getBackground());
			final HColor fore = rose.getHtmlColor(getSkinParam(), modifier.getForeground());

			final TextBlock uBlock = TextBlockUtils.withMargin(
					modifier.getUBlock(getSkinParam().classAttributeIconSize(), fore, back, false), 0, 0, 4, 0);

			name = TextBlockUtils.mergeLR(uBlock, name, VerticalAlignment.CENTER);
		}
		if (padding == null)
			name = TextBlockUtils.withMargin(name, 3, 3, 0, 0);

		TextBlock stereo;
		final List<String> stereotypeLabels = portionShower.getVisibleStereotypeLabels(entity);
		if (stereotype == null || stereotype.getLabel(Guillemet.DOUBLE_COMPARATOR) == null
				|| stereotypeLabels.isEmpty()) {
			stereo = null;
		} else {
			stereo = Display.create(stereotypeLabels).create(getStereotypeFontConfiguration(stereotype),
					HorizontalAlignment.CENTER, getSkinParam());
			if (padding == null)
				stereo = TextBlockUtils.withMargin(stereo, 1, 0);
		}

		TextBlock genericBlock;
		if (generic == null) {
			genericBlock = null;
		} else {
			final Style styleGeneric = EntityImageClass.getMergedStyle(getSkinParam().getCurrentStyleBuilder(),
					StyleQueries.CLASSDIAG_CLASS_GENERIC //
							.withStereotype(stereotype) //
							.withStereostyles(entity.getStereostyles()),
					entity.getLeafType());

			genericBlock = Display.getWithNewlines(getSkinParam().getPragma(), generic).create(
					getStereotypeFontConfiguration(stereotype), HorizontalAlignment.CENTER, getSkinParam());
			genericBlock = TextBlockUtils.withMargin(genericBlock, 1, 1);

			final HColor classBackground = styleGeneric.value(PName.BackGroundColor)
					.asColor(getSkinParam().getIHtmlColorSet());
			final HColor classBorder = styleGeneric.value(PName.LineColor).asColor(getSkinParam().getIHtmlColorSet());

			genericBlock = new TextBlockGeneric(genericBlock, classBackground, classBorder);
			genericBlock = TextBlockUtils.withMargin(genericBlock, 1, 1);
		}

		TextBlock circledCharacter;
		if (portionShower.showPortion(EntityPortion.CIRCLED_CHARACTER, (Entity) getEntity())) {
			circledCharacter = getCircledCharacter(entity, getSkinParam());
			if (padding == null)
				circledCharacter = TextBlockUtils.withMargin(circledCharacter, 4, 0, 5, 5);
		} else {
			circledCharacter = null;
		}

		this.headerLayout = new HeaderLayout(circledCharacter, stereo, name, genericBlock, padding);
	}

	private TextBlock getCircledCharacter(Entity entity, ISkinParam skinParam) {
		final Stereotype stereotype = entity.getStereotype();
		if (stereotype != null && stereotype.getSprite(skinParam) != null)
			return stereotype.getSprite(skinParam);

		final UFont font = SkinParamUtils.getFont(getSkinParam(), FontParam.CIRCLED_CHARACTER, null);

		final LeafType leafType = entity.getLeafType();

		final Style style = skinParam.getCurrentStyleBuilder().getMergedStyle(spotStyleSignature(leafType));
		final HColor spotBorder = style.value(PName.LineColor).asColor(skinParam.getIHtmlColorSet());
		final HColor spotBackColor = style.value(PName.BackGroundColor).asColor(skinParam.getIHtmlColorSet());

		final HColor fontColor = style.value(PName.FontColor).asColor(skinParam.getIHtmlColorSet());

		if (stereotype != null && stereotype.getCharacter() != 0)
			return new CircledCharacter(stereotype.getCharacter(), getSkinParam().getCircledCharacterRadius(), font,
					stereotype.getHtmlColor() == null ? spotBackColor : stereotype.getHtmlColor(), spotBorder,
					fontColor);

		char circledChar = 0;
		if (stereotype != null)
			circledChar = getSkinParam().getCircledCharacter(stereotype);

		if (circledChar == 0)
			circledChar = getCircledChar(leafType);

		return new CircledCharacter(circledChar, getSkinParam().getCircledCharacterRadius(), font, spotBackColor,
				spotBorder, fontColor);
	}

	private StyleQuery spotStyleSignature(LeafType leafType) {
		switch (leafType) {
		case ANNOTATION:
			return StyleQueries.SPOT_ANNOTATION;
		case ABSTRACT_CLASS:
			return StyleQueries.SPOT_ABSTRACT_CLASS;
		case CLASS:
			return StyleQueries.SPOT_CLASS;
		case INTERFACE:
			return StyleQueries.SPOT_INTERFACE;
		case ENUM:
			return StyleQueries.SPOT_ENUM;
		case ENTITY:
			return StyleQueries.SPOT_ENTITY;
		case PROTOCOL:
			return StyleQueries.SPOT_PROTOCOL;
		case STRUCT:
			return StyleQueries.SPOT_STRUCT;
		case EXCEPTION:
			return StyleQueries.SPOT_EXCEPTION;
		case METACLASS:
			return StyleQueries.SPOT_META_CLASS;
		case STEREOTYPE:
			return StyleQueries.SPOT_STEREOTYPE;
		case DATACLASS:
			return StyleQueries.SPOT_DATA_CLASS;
		case RECORD:
			return StyleQueries.SPOT_RECORD;
		}
		throw new IllegalStateException();
	}

	private char getCircledChar(LeafType leafType) {
		switch (leafType) {
		case ANNOTATION:
			return '@';
		case ABSTRACT_CLASS:
			return 'A';
		case CLASS:
			return 'C';
		case INTERFACE:
			return 'I';
		case ENUM:
			return 'E';
		case ENTITY:
			return 'E';
		case PROTOCOL:
			return 'P';
		case STRUCT:
			return 'S';
		case EXCEPTION:
			return 'X';
		case METACLASS:
			return 'M';
		case STEREOTYPE:
			return 'S';
		case DATACLASS:
			return 'D';
		case RECORD:
			return 'R';
		}
		assert false;
		return '?';
	}

	@Override
	public XDimension2D calculateDimensionSlow(StringBounder stringBounder) {
		return headerLayout.getDimension(stringBounder);
	}

	final public void drawU(UGraphic ug) {
		throw new UnsupportedOperationException();
	}

	public void drawU(UGraphic ug, double width, double height) {
		headerLayout.drawU(ug, width, height);
	}

	public ShapeType getShapeType() {
		return ShapeType.RECTANGLE;
	}

}
