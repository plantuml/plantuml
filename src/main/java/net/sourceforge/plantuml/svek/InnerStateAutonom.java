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
package net.sourceforge.plantuml.svek;

import java.util.Objects;

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.klimt.UGroup;
import net.sourceforge.plantuml.klimt.UGroupType;
import net.sourceforge.plantuml.klimt.UStroke;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.MinMax;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockMemoized;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.svek.image.EntityImageState;
import net.sourceforge.plantuml.svek.image.EntityImageStateCommon;
import net.sourceforge.plantuml.url.Url;

public final class InnerStateAutonom extends TextBlockMemoized implements IEntityImage {

	private final Entity entity;
	private final IEntityImage im;
	private final TextBlock name;
	private final TextBlock attribute;
	private HColor borderColor;
	private final Url url;
	private final boolean withSymbol;
	private UStroke stroke;
	private final double rounded;
	private final double shadowing;
	private final Style styleDescription;
	private HColor northBackcolor;
	private HColor centerBackColor;
	private HColor southBackcolor;
	private final CompositeStatePadding padding;
	private MinMax bodyContent;

	public InnerStateAutonom(IEntityImage im, Entity group) {
		this.im = Objects.requireNonNull(im);
		this.entity = group;
		final ISkinParam skinParam = group.getSkinParam();

		final StyleBuilder styleBuilder = skinParam.getCurrentStyleBuilder();
		final Style styleName = EntityImageStateCommon.getStyleStateName(group.getStereotype(), styleBuilder);
		final Style style = EntityImageStateCommon.getStyleState(group.getStereotype(), styleBuilder);
		this.styleDescription = EntityImageStateCommon.getStyleStateDescription(group.getStereotype(), styleBuilder);

		this.padding = CompositeStatePadding.of(group.getStereotype(), styleBuilder);
		this.rounded = style.value(PName.RoundCorner).asDouble();
		this.shadowing = style.getShadowing();

		final HColorSet colorSet = skinParam.getIHtmlColorSet();
		final FontConfiguration titleFontConfiguration = styleName.getFontConfiguration(colorSet);
		this.name = group.getDisplay().create(titleFontConfiguration, styleName.getHorizontalAlignment(), skinParam);

		this.attribute = group.getStateDescription(skinParam);

		this.withSymbol = group.getStereotype() != null && group.getStereotype().isWithOOSymbol();
		this.url = group.getUrl99();

		this.stroke = group.getColors().getSpecificLineStroke();
		if (this.stroke == null)
			this.stroke = style.getStroke();

		this.borderColor = group.getColors().getColor(ColorType.LINE);
		if (this.borderColor == null)
			this.borderColor = style.value(PName.LineColor).asColor(colorSet);

		this.northBackcolor = group.getColors().getColor(ColorType.BACK);
		this.centerBackColor = this.northBackcolor;
		this.southBackcolor = this.northBackcolor;

		if (this.northBackcolor == null) {
			this.northBackcolor = styleBuilder
					.getMergedStyle(
							EntityImageStateCommon.STYLE.add(SName.name).withStereotype(group.getStereotype()))
					.value(PName.BackGroundColor).asColor(colorSet);
			this.centerBackColor = styleBuilder.getMergedStyle(EntityImageStateCommon.STYLE.add(SName.description)
					.withStereotype(group.getStereotype())).value(PName.BackGroundColor).asColor(colorSet);
			this.southBackcolor = styleBuilder
					.getMergedStyle(
							EntityImageStateCommon.STYLE.add(SName.body).withStereotype(group.getStereotype()))
					.value(PName.BackGroundColor).asColor(colorSet);
		}

	}

	public void drawU(UGraphic ug) {
		final XDimension2D text = name.calculateDimension(ug.getStringBounder());
		final XDimension2D attr = attribute.calculateDimension(ug.getStringBounder());
		final XDimension2D total = calculateDimension(ug.getStringBounder());
		final double marginForFields = attr.getHeight() > 0 ? IEntityImage.MARGIN : 0;

		final double nameHeight;
		final double descriptionHeight;
		if (padding.isPadded()) {
			nameHeight = padding.getNameZone(text).getHeight();
			descriptionHeight = padding.getDescriptionZone(attr).getHeight();
		} else {
			nameHeight = IEntityImage.MARGIN + text.getHeight() + IEntityImage.MARGIN_LINE;
			descriptionHeight = attr.getHeight() + marginForFields;
		}

		final RoundedContainer r = new RoundedContainer(borderColor, total, nameHeight, descriptionHeight,
				northBackcolor, centerBackColor, southBackcolor, stroke, rounded, shadowing);

		final UGroup group = new UGroup(entity.getLocation());
		group.put(UGroupType.CLASS, "entity");
		group.put(UGroupType.ID, "entity_" + entity.getName());
		group.put(UGroupType.DATA_ENTITY, entity.getName());
		group.put(UGroupType.DATA_UID, entity.getUid());
		group.put(UGroupType.DATA_QUALIFIED_NAME, entity.getQuark().getQualifiedName());
		ug.startGroup(group);

		if (url != null)
			ug.startUrl(url);

		r.drawU(ug);
		final HorizontalAlignment horizontalAlignment = styleDescription.getHorizontalAlignment();
		if (padding.isPadded()) {
			padding.drawName(ug, name, text, total.getWidth());
			padding.drawDescription(ug.apply(UTranslate.dy(nameHeight)), attribute, attr, horizontalAlignment,
					total.getWidth());
			final ClockwiseTopRightBottomLeft body = padding.getBody();
			final MinMax inner = getBodyContent(ug.getStringBounder());
			im.drawU(ug.apply(new UTranslate(body.getLeft() - inner.getMinX(),
					nameHeight + descriptionHeight + body.getTop() - inner.getMinY())));
		} else {
			name.drawU(ug.apply(new UTranslate((total.getWidth() - text.getWidth()) / 2, IEntityImage.MARGIN)));
			horizontalAlignment.draw(ug, attribute, IEntityImage.MARGIN,
					IEntityImage.MARGIN + text.getHeight() + IEntityImage.MARGIN, total.getWidth());

			final double spaceYforURL = getSpaceYforURL(ug.getStringBounder());
			im.drawU(ug.apply(new UTranslate(IEntityImage.MARGIN, spaceYforURL)));
		}

		if (withSymbol)
			EntityImageState.drawSymbol(ug.apply(borderColor), total.getWidth(), total.getHeight());

		if (url != null)
			ug.closeUrl();

		ug.closeGroup();

	}

	private double getSpaceYforURL(StringBounder stringBounder) {
		final XDimension2D text = name.calculateDimension(stringBounder);
		final XDimension2D attr = attribute.calculateDimension(stringBounder);
		final double marginForFields = attr.getHeight() > 0 ? IEntityImage.MARGIN : 0;
		final double titreHeight = IEntityImage.MARGIN + text.getHeight() + IEntityImage.MARGIN_LINE;
		final double suppY = titreHeight + marginForFields + attr.getHeight();
		return suppY + IEntityImage.MARGIN_LINE;
	}

	/**
	 * What the body padding is measured from, in the coordinates of im. im comes with
	 * margins of its own (6 before and 9 after the inner states, see SvekResult): a
	 * body Padding is measured from the inner states themselves, while the historical
	 * spacing is measured from im, margins included.
	 */
	private MinMax getBodyContent(StringBounder stringBounder) {
		if (bodyContent == null) {
			final XDimension2D dim = im.calculateDimension(stringBounder);
			final MinMax minMax = padding.hasBodyPadding() ? TextBlockUtils.getMinMax(im, stringBounder, false)
					: null;
			if (minMax != null && minMax.getWidth() >= 0 && minMax.getHeight() >= 0)
				bodyContent = minMax;
			else
				bodyContent = MinMax.fromDim(dim);
		}
		return bodyContent;
	}

	public HColor getBackcolor() {
		return null;
	}

	@Override
	public XDimension2D calculateDimensionSlow(StringBounder stringBounder) {
		final XDimension2D img = im.calculateDimension(stringBounder);
		final XDimension2D text = name.calculateDimension(stringBounder);
		final XDimension2D attr = attribute.calculateDimension(stringBounder);

		if (padding.isPadded())
			return padding.getNameZone(text).mergeTB(padding.getDescriptionZone(attr),
					padding.getBodyZone(getBodyContent(stringBounder).getDimension()));

		final XDimension2D dim = text.mergeTB(attr, img);
		final double marginForFields = attr.getHeight() > 0 ? IEntityImage.MARGIN : 0;

		final XDimension2D result = dim.delta(IEntityImage.MARGIN * 2 + 2 * IEntityImage.MARGIN_LINE + marginForFields);

		return result;
	}

	public ShapeType getShapeType() {
		return ShapeType.ROUND_RECTANGLE;
	}

	public Margins getShield(StringBounder stringBounder) {
		return Margins.NONE;
	}

	public boolean isHidden() {
		return im.isHidden();
	}

	public double getOverscanX(StringBounder stringBounder) {
		return 0;
	}

}
