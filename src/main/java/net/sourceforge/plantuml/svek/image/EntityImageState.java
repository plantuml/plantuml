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

import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.klimt.UGroup;
import net.sourceforge.plantuml.klimt.UGroupType;
import net.sourceforge.plantuml.klimt.UStroke;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.creole.CreoleMode;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.UEllipse;
import net.sourceforge.plantuml.klimt.shape.ULine;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.svek.RoundedContainer;

public class EntityImageState extends EntityImageStateCommon {

	final private TextBlock fields;
//	final private HorizontalAlignment horizontalAlignmentFields;

	final private static int MIN_WIDTH = 50;
	final private static int MIN_HEIGHT = 50;

	final private boolean withSymbol;

	final static private double smallRadius = 3;
	final static private double smallLine = 3;
	final static private double smallMarginX = 7;
	final static private double smallMarginY = 4;

	final private Style styleName;
	final private Style styleDescription;
	final private Style style;

	/**
	 * The style paddings of the name and of the description compartments, null when
	 * no style declares one (or only "root" does, see Style#getPaddingNotFromRoot):
	 * when both are null, the state keeps its historical spacing (issue #2622).
	 */
	final private ClockwiseTopRightBottomLeft namePadding;
	final private ClockwiseTopRightBottomLeft descriptionPadding;

	/**
	 * The historical spacing of the name: 5 above and below it, centered in a box 20
	 * wider than the text.
	 */
	private static final ClockwiseTopRightBottomLeft DEFAULT_NAME_PADDING = ClockwiseTopRightBottomLeft
			.topRightBottomLeft(MARGIN, 2 * MARGIN, MARGIN_LINE, 2 * MARGIN);

	public EntityImageState(Entity entity) {
		super(entity);

		final Stereotype stereotype = entity.getStereotype();

		this.withSymbol = stereotype != null && stereotype.isWithOOSymbol();
		final Display list = Display.create(entity.getBodier().getRawBody());

		final StyleBuilder styleBuilder = getSkinParam().getCurrentStyleBuilder();
		this.style = styleBuilder.getMergedStyle(STYLE.withStereotype(getEntity().getStereotype()));
		this.styleName = styleBuilder
				.getMergedStyle(STYLE.add(SName.name).withStereotype(getEntity().getStereotype()));
		this.styleDescription = styleBuilder
				.getMergedStyle(STYLE.add(SName.description).withStereotype(getEntity().getStereotype()));

		final FontConfiguration fieldsFontConfiguration = styleDescription
				.getFontConfiguration(getSkinParam().getIHtmlColorSet());

		this.fields = list.create8(fieldsFontConfiguration, styleDescription.getHorizontalAlignment(), getSkinParam(),
				CreoleMode.FULL, getStyleState().wrapWidth());

		this.namePadding = styleName.getPaddingNotFromRoot(styleBuilder);
		this.descriptionPadding = styleDescription.getPaddingNotFromRoot(styleBuilder);
	}

	private boolean isPadded() {
		return namePadding != null || descriptionPadding != null;
	}

	private ClockwiseTopRightBottomLeft getNamePadding() {
		if (namePadding == null)
			return DEFAULT_NAME_PADDING;
		return namePadding;
	}

	private double getHeightSymbol() {
		if (withSymbol)
			return 2 * smallRadius + smallMarginY;
		return 0;
	}

	/**
	 * With a style padding, the name compartment is the name inside the name padding,
	 * and the description compartment the description inside the description padding.
	 * A compartment whose style declares none keeps its historical spacing.
	 */
	private XDimension2D calculateDimensionPadded(StringBounder stringBounder) {
		final XDimension2D dimName = name.calculateDimension(stringBounder);
		final XDimension2D dimFields = fields.calculateDimension(stringBounder);
		final ClockwiseTopRightBottomLeft np = getNamePadding();

		final double widthName = dimName.getWidth() + np.getLeft() + np.getRight();
		final double heightName = dimName.getHeight() + np.getTop() + np.getBottom();

		final double widthFields;
		final double heightFields;
		if (descriptionPadding == null) {
			widthFields = dimFields.getWidth() + 2 * MARGIN + 2 * MARGIN_LINE;
			heightFields = dimFields.getHeight() + MARGIN_LINE + MARGIN;
		} else {
			widthFields = dimFields.getWidth() + descriptionPadding.getLeft() + descriptionPadding.getRight();
			heightFields = dimFields.getHeight() + descriptionPadding.getTop() + descriptionPadding.getBottom();
		}

		final XDimension2D result = new XDimension2D(Math.max(widthName, widthFields),
				heightName + heightFields + getHeightSymbol());
		return result.atLeast(MIN_WIDTH, MIN_HEIGHT);
	}

	@Override
	public XDimension2D calculateDimensionSlow(StringBounder stringBounder) {
		if (isPadded())
			return calculateDimensionPadded(stringBounder);

		final XDimension2D dim = name.calculateDimension(stringBounder)
				.mergeTB(fields.calculateDimension(stringBounder));
		double heightSymbol = 0;
		if (withSymbol)
			heightSymbol += 2 * smallRadius + smallMarginY;

		final XDimension2D result = dim.delta(MARGIN * 2 + 2 * MARGIN_LINE + heightSymbol);
		return result.atLeast(MIN_WIDTH, MIN_HEIGHT);
	}

	final public void drawU(UGraphic ug) {
		final UGroup group = new UGroup(getEntity().getLocation());
		group.put(UGroupType.CLASS, "entity");
		group.put(UGroupType.ID, "entity_" + getEntity().getName());
		group.put(UGroupType.DATA_ENTITY, getEntity().getName());
		group.put(UGroupType.DATA_UID, getEntity().getUid());
		group.put(UGroupType.DATA_QUALIFIED_NAME, getEntity().getQuark().getQualifiedName());
		ug.startGroup(group);
		if (url != null)
			ug.startUrl(url);

		final StringBounder stringBounder = ug.getStringBounder();
		final XDimension2D dimTotal = calculateDimension(stringBounder);
		final XDimension2D dimName = name.calculateDimension(stringBounder);

		final UStroke stroke = style.getStroke(lineConfig.getColors());

		ug = applyColor(ug, getStyleState());
		ug = ug.apply(stroke);

		final HColorSet colorSet = getSkinParam().getIHtmlColorSet();
		final double yLine;
		if (isPadded())
			yLine = getNamePadding().getTop() + dimName.getHeight() + getNamePadding().getBottom();
		else
			yLine = MARGIN + dimName.getHeight() + MARGIN_LINE;

		HColor northBackcolor = styleName.value(PName.BackGroundColor).asColor(colorSet);
		HColor southBackcolor = styleDescription.value(PName.BackGroundColor).asColor(colorSet);

		if (northBackcolor.equals(southBackcolor)) {
			ug.draw(getShape(dimTotal));
		} else {
			final double corner = getStyleState().value(PName.RoundCorner).asDouble();
			final double shadowing = getStyleState().getShadowing();

			final RoundedContainer r = new RoundedContainer(getBorderColor(), dimTotal, yLine, 0, northBackcolor,
					southBackcolor, southBackcolor, stroke, corner, shadowing);
			r.drawU(ug);
		}

		ug.apply(UTranslate.dy(yLine)).draw(ULine.hline(dimTotal.getWidth()));

		if (withSymbol) {
			final double xSymbol = dimTotal.getWidth();
			final double ySymbol = dimTotal.getHeight();
			drawSymbol(ug, xSymbol, ySymbol);
		}

		if (isPadded()) {
			drawPadded(ug, dimTotal, dimName, yLine);
		} else {
			final double xDesc = (dimTotal.getWidth() - dimName.getWidth()) / 2;
			final double yDesc = MARGIN;
			this.name.drawU(ug.apply(new UTranslate(xDesc, yDesc)));

			final double xFields = MARGIN;
			final double yFields = yLine + MARGIN_LINE;
			this.styleDescription.getHorizontalAlignment().draw(ug, fields, xFields, yFields, dimTotal.getWidth());
		}

		if (url != null)
			ug.closeUrl();

		ug.closeGroup();
	}

	private void drawPadded(UGraphic ug, XDimension2D dimTotal, XDimension2D dimName, double yLine) {
		final double width = dimTotal.getWidth();
		final ClockwiseTopRightBottomLeft np = getNamePadding();
		final double xName = np.getLeft() + (width - np.getLeft() - np.getRight() - dimName.getWidth()) / 2;
		this.name.drawU(ug.apply(new UTranslate(xName, np.getTop())));

		final HorizontalAlignment alignment = this.styleDescription.getHorizontalAlignment();
		if (descriptionPadding == null) {
			alignment.draw(ug, fields, MARGIN, yLine + MARGIN_LINE, width);
			return;
		}
		final double left = descriptionPadding.getLeft();
		final double inner = width - left - descriptionPadding.getRight();
		final double widthFields = fields.calculateDimension(ug.getStringBounder()).getWidth();
		final double xFields = left + alignment.getPosition(widthFields, inner);
		this.fields.drawU(ug.apply(new UTranslate(xFields, yLine + descriptionPadding.getTop())));
	}

	public static void drawSymbol(UGraphic ug, double xSymbol, double ySymbol) {
		xSymbol -= 4 * smallRadius + smallLine + smallMarginX;
		ySymbol -= 2 * smallRadius + smallMarginY;
		final UEllipse small = UEllipse.build(2 * smallRadius, 2 * smallRadius);
		ug.apply(new UTranslate(xSymbol, ySymbol)).draw(small);
		ug.apply(new UTranslate(xSymbol + smallLine + 2 * smallRadius, ySymbol)).draw(small);
		ug.apply(new UTranslate(xSymbol + 2 * smallRadius, ySymbol + smallLine)).draw(ULine.hline(smallLine));
	}

}
