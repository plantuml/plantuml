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
package net.sourceforge.plantuml.activitydiagram3.ftile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.sourceforge.plantuml.activitydiagram3.Instruction;
import net.sourceforge.plantuml.activitydiagram3.InstructionList;
import net.sourceforge.plantuml.activitydiagram3.LinkRendering;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorAddNote;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorAddUrl;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorAssembly;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorCreateGroup;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorCreateParallel;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorIf;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorRepeat;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorSwitch;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.FtileFactoryDelegatorWhile;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.UGraphicInterceptorAllSwimlanes;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.UGraphicInterceptorOneSwimlane;
import net.sourceforge.plantuml.activitydiagram3.ftile.vcompact.VCompactFactory;
import net.sourceforge.plantuml.activitydiagram3.gtile.GConnection;
import net.sourceforge.plantuml.activitydiagram3.gtile.Gtile;
import net.sourceforge.plantuml.decoration.Rainbow;
import net.sourceforge.plantuml.klimt.LineBreakStrategy;
import net.sourceforge.plantuml.klimt.UChange;
import net.sourceforge.plantuml.klimt.UShape;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.color.ColorType;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.NoSuchColorException;
import net.sourceforge.plantuml.klimt.compress.CompressionMode;
import net.sourceforge.plantuml.klimt.compress.SlotFinder;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.drawing.LimitFinder;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.drawing.UGraphicDelegator;
import net.sourceforge.plantuml.klimt.font.FontConfiguration;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.klimt.geom.MinMax;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.klimt.shape.UDrawable;
import net.sourceforge.plantuml.klimt.shape.URectangle;
import net.sourceforge.plantuml.preproc.OptionKey;
import net.sourceforge.plantuml.skin.Pragma;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleBuilder;
import net.sourceforge.plantuml.style.StyleSignatureBasic;
import net.sourceforge.plantuml.style.Styleable;
import net.sourceforge.plantuml.svek.UGraphicForSnake;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.utils.MathUtils;

public class Swimlanes implements TextBlock, Styleable {

	private final ISkinParam skinParam;
	private final Pragma pragma;

	private final List<Swimlane> swimlanesRaw = new ArrayList<>();
	private final List<Swimlane> swimlanesSpecial = new ArrayList<>();
	private final List<LaneDivider> dividers = new ArrayList<>();
	private Swimlane currentSwimlane = null;

	private final Instruction root = InstructionList.empty();
	private Instruction currentInstruction = root;

	private LinkRendering nextLinkRenderer = LinkRendering.none();
	private Style style;

	private List<Swimlane> swimlanes() {
		return Collections.unmodifiableList(swimlanesRaw);
	}

	private List<Swimlane> swimlanesSpecial() {
		if (swimlanesSpecial.size() == 0) {
			swimlanesSpecial.addAll(swimlanesRaw);
			final Swimlane last = new Swimlane("", Integer.MAX_VALUE, pragma);
			last.setMinMax(MinMax.getEmpty(true));
			swimlanesSpecial.add(last);
		}
		return Collections.unmodifiableList(swimlanesSpecial);
	}

	public StyleSignatureBasic getStyleSignature() {
		return StyleSignatureBasic.of(SName.root, SName.element, SName.activityDiagram, SName.swimlane);
	}

	public Swimlanes(ISkinParam skinParam, Pragma pragma) {
		this.skinParam = skinParam;
		this.pragma = pragma;
	}

	protected Style getStyle() {
		if (style == null)
			this.style = getStyleSignature().getMergedStyle(skinParam.getCurrentStyleBuilder());

		return style;
	}

	private FtileFactory getFtileFactory(StringBounder stringBounder) {
		FtileFactory factory = new VCompactFactory(skinParam, stringBounder);
		factory = new FtileFactoryDelegatorAddUrl(factory);
		factory = new FtileFactoryDelegatorAssembly(factory);
		factory = new FtileFactoryDelegatorIf(factory, pragma);
		factory = new FtileFactoryDelegatorSwitch(factory);
		factory = new FtileFactoryDelegatorWhile(factory);
		factory = new FtileFactoryDelegatorRepeat(factory);
		factory = new FtileFactoryDelegatorCreateParallel(factory);
		factory = new FtileFactoryDelegatorAddNote(factory);
		factory = new FtileFactoryDelegatorCreateGroup(factory);
		return factory;
	}

	public void swimlane(String name, HColor color, Display label) {
		swimlane(name, color, label, false);
	}

	public void swimlane(String name, HColor color, Display label, boolean horizontal) {
		currentSwimlane = getOrCreate(name, horizontal);
		if (color != null)
			currentSwimlane.setSpecificColorTOBEREMOVED(ColorType.BACK, color);

		if (Display.isNull(label) == false)
			currentSwimlane.setDisplay(label);
	}

	private Swimlane getOrCreate(String name) {
		return getOrCreate(name, false);
	}

	private Swimlane getOrCreate(String name, boolean horizontal) {
		for (Swimlane s : swimlanes())
			if (s.getName().equals(name))
				return s;

		final Swimlane result = new Swimlane(name, swimlanesRaw.size(), pragma, horizontal);
		swimlanesRaw.add(result);
		return result;
	}

	private boolean isHorizontal() {
		for (Swimlane s : swimlanes())
			if (s.isHorizontal())
				return true;
		return false;
	}

	private static class HorizontalNode {
		final Ftile tile;
		final Swimlane lane;
		final XDimension2D dim;
		double x;
		double y;

		HorizontalNode(Ftile tile, Swimlane lane, XDimension2D dim) {
			this.tile = tile;
			this.lane = lane;
			this.dim = dim;
		}

		double right() {
			return x + dim.getWidth();
		}

		double centerY() {
			return y + dim.getHeight() / 2.0;
		}
	}

	private boolean isLeafFtile(Ftile tile) {
		final String name = tile.getClass().getSimpleName();
		return name.startsWith("FtileBox") || name.contains("Circle") || name.contains("Diamond")
						|| name.contains("Goto") || name.contains("Label");
	}

	private List<HorizontalNode> collectHorizontalNodes(UGraphic ug, TextBlock full,
					final StringBounder stringBounder) {
		final List<HorizontalNode> nodes = new ArrayList<>();
		final UGraphic collector = new UGraphicDelegator(ug) {
			@Override
			public void draw(UShape shape) {
				if (shape instanceof Ftile) {
					final Ftile tile = (Ftile) shape;
					final Swimlane in = tile.getSwimlaneIn();
					final Swimlane out = tile.getSwimlaneOut();
					final Swimlane lane = in != null ? in : out;
					if (lane != null && (in != null && in == out) && isLeafFtile(tile)) {
						nodes.add(new HorizontalNode(tile, in, tile.calculateDimension(stringBounder)));
					}
					else
						tile.drawU(this);
				}
				// else: ignore — Connection and other shapes aren't needed for collection
			}

			@Override
			public UGraphic apply(UChange change) {
				return this;
			}
		};
		full.drawU(collector);
		return nodes;
	}

	private static class IgnoreConnections extends UGraphicDelegator {
		IgnoreConnections(UGraphic ug) {
			super(ug);
		}

		@Override
		public void draw(UShape shape) {
			if (shape instanceof Connection)
				return; // internal connections are replaced by our own snakes
			if (shape instanceof UDrawable) {
				((UDrawable) shape).drawU(this);
				return;
			}
			getUg().draw(shape);
		}

		@Override
		public UGraphic apply(UChange change) {
			return new IgnoreConnections(getUg().apply(change));
		}
	}

	class Cross extends UGraphicDelegator {

		private Cross(UGraphic ug) {
			super(ug);
		}

		@Override
		public void draw(UShape shape) {
			if (shape instanceof Ftile) {
				final Ftile tile = (Ftile) shape;
				tile.drawU(this);
			} else if (shape instanceof Connection) {
				final Connection connection = (Connection) shape;
				final Ftile tile1 = connection.getFtile1();
				final Ftile tile2 = connection.getFtile2();

				if (tile1 == null || tile2 == null)
					return;

				final Swimlane lane1 = tile1.getSwimlaneOut();
				final Swimlane lane2 = tile2.getSwimlaneIn();

				if (lane1 != lane2 && lane1 != null && lane2 != null) {
					final ConnectionCross connectionCross = new ConnectionCross(connection);
					connectionCross.drawU(getUg());
				}

			} else if (shape instanceof Gtile) {
				final Gtile tile = (Gtile) shape;
				tile.drawU(this);
			} else if (shape instanceof GConnection) {
				final GConnection connection = (GConnection) shape;
				connection.drawTranslatable(getUg());
			}
		}

		public UGraphic apply(UChange change) {
			return new Cross(getUg().apply(change));
		}

	}

	private boolean sizeComputed;

	private void ensureSizeComputed(StringBounder stringBounder) {
		if (sizeComputed == false) {
			sizeComputed = true;
			if (swimlanes().size() > 1) {
				try {
					final SlotFinder ug = SlotFinder.create(CompressionMode.ON_Y, stringBounder);
					final TextBlock full = root.createFtile(getFtileFactory(stringBounder));
					computeSizeInternal(ug, full);
				} catch (NoSuchColorException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public final void drawU(UGraphic ug) {
		try {
			ensureSizeComputed(ug.getStringBounder());

			if (Gtile.USE_GTILE) {
				drawGtile(ug);
				return;
			}

			TextBlock full = root.createFtile(getFtileFactory(ug.getStringBounder()));
			final Style style = skinParam.getCurrentStyleBuilder().getMergedStyle(
							StyleSignatureBasic.of(SName.root, SName.element, SName.activityDiagram, SName.goto_));
			final HColor gotoColor = style.value(PName.LineColor).asColor(skinParam.getIHtmlColorSet());
			final boolean isDebug = Boolean.parseBoolean(skinParam.options().getValue(OptionKey.DEBUG));

			ug = new UGraphicForSnake(ug);
			if (swimlanes().size() > 1) {
				drawWhenSwimlanes(ug, full);
			} else {
				// BUG42
				full = new TextBlockInterceptorUDrawable(full, gotoColor, isDebug);
				full.drawU(ug);
				ug.flushUg();
			}
		} catch (NoSuchColorException e) {
			e.printStackTrace();
		}
	}

	private void drawGtile(UGraphic ug) {
		TextBlock full = root.createGtile(skinParam, ug.getStringBounder());

		final Style style = skinParam.getCurrentStyleBuilder().getMergedStyle(
						StyleSignatureBasic.of(SName.root, SName.element, SName.activityDiagram, SName.goto_));
		final HColor gotoColor = style.value(PName.LineColor).asColor(skinParam.getIHtmlColorSet());
		final boolean isDebug = true;

		ug = new UGraphicForSnake(ug);
		if (swimlanes().size() > 1) {
			drawWhenSwimlanes(ug, full);
		} else {
			full = new TextBlockInterceptorUDrawable(full, gotoColor, isDebug);
			full.drawU(ug);
			ug.flushUg();
		}

	}

	private TextBlock getTitle(Swimlane swimlane) {
		final HorizontalAlignment horizontalAlignment = HorizontalAlignment.LEFT;
		final FontConfiguration fontConfiguration = getStyle().getFontConfiguration(skinParam.getIHtmlColorSet());

		LineBreakStrategy wrap = getWrap();
		if (wrap.isAuto())
			wrap = new LineBreakStrategy("" + ((int) swimlane.getActualWidth()));

		return swimlane.getDisplay().create9(fontConfiguration, horizontalAlignment, skinParam, wrap);
	}

	private LineBreakStrategy getWrap() {
		LineBreakStrategy wrap = skinParam.swimlaneWrapTitleWidth();
		if (wrap == LineBreakStrategy.NONE)
			wrap = style.wrapWidth();

		return wrap;
	}

	private UTranslate getTitleHeightTranslate(final StringBounder stringBounder) {
		if (isHorizontal())
			return new UTranslate(0, 0);
		double titlesHeight = getTitlesHeight(stringBounder);
		return UTranslate.dy(titlesHeight > 0 ? titlesHeight + 5 : 0);
	}

	private double getTitlesHeight(StringBounder stringBounder) {
		double titlesHeight = 0;
		for (Swimlane swimlane : swimlanes()) {
			final TextBlock swTitle = getTitle(swimlane);
			titlesHeight = Math.max(titlesHeight, swTitle.calculateDimension(stringBounder).getHeight());
		}
		return titlesHeight;
	}

	private double getTitlesWidth(StringBounder stringBounder) {
		double titlesWidth = 0;
		for (Swimlane swimlane : swimlanes()) {
			final TextBlock swTitle = getTitle(swimlane);
			titlesWidth = Math.max(titlesWidth, swTitle.calculateDimension(stringBounder).getWidth());
		}
		return titlesWidth > 0 ? titlesWidth + 10 : 0;
	}

	private void drawWhenSwimlanes(UGraphic ug, TextBlock full) {
		if (isHorizontal()) {
			drawWhenSwimlanesHorizontal(ug, full);
			return;
		}
		final StringBounder stringBounder = ug.getStringBounder();
		final UTranslate titleHeightTranslate = getTitleHeightTranslate(stringBounder);

		drawTitlesBackground(ug);

		final XDimension2D dimensionFull = full.calculateDimension(stringBounder);
		int i = 0;
		if (TeaVM.a())
			assert dividers.size() == swimlanes().size() + 1;
		for (Swimlane swimlane : swimlanesSpecial()) {
			final LaneDivider divider1 = dividers.get(i);

			final double xpos = swimlane.getTranslate().getDx() + swimlane.getMinMax().getMinX();
			final HColor back = swimlane.getColors().getColor(ColorType.BACK);
			if (back != null && back.isTransparent() == false) {
				final LaneDivider divider2 = dividers.get(i + 1);
				final UGraphic background = ug.apply(back.bg()).apply(back)
								.apply(UTranslate.dx(xpos - divider1.getX2()));
				final double width = swimlane.getActualWidth() + divider1.getX2() + divider2.getX1();
				final double height = dimensionFull.getHeight() + titleHeightTranslate.getDy();
				background.draw(URectangle.build(width, height).ignoreForCompressionOnX().ignoreForCompressionOnY());
			}

			full.drawU(new UGraphicInterceptorOneSwimlane(ug, swimlane, swimlanes()).apply(swimlane.getTranslate())
							.apply(getTitleHeightTranslate(stringBounder)));

			final double dividerWith = divider1.calculateDimension(stringBounder).getWidth();
			divider1.drawU(ug.apply(UTranslate.dx(xpos - dividerWith)));
			i++;
		}

		final Cross cross = new Cross(ug.apply(getTitleHeightTranslate(stringBounder)));
		full.drawU(cross);
		cross.flushUg();

		drawTitles(ug);

	}

	private void drawWhenSwimlanesHorizontal(UGraphic ug, TextBlock full) {
		final StringBounder stringBounder = ug.getStringBounder();
		final List<HorizontalNode> nodes = collectHorizontalNodes(ug, full, stringBounder);
		final double titleColWidth = getTitlesWidth(stringBounder);
		final double hGap = 35.0;

		double totalFlowWidth = 0;
		for (HorizontalNode n : nodes)
			totalFlowWidth += n.dim.getWidth() + hGap;
		final double totalWidth = Math.max(titleColWidth + totalFlowWidth + 20, titleColWidth + 80);

		int i = 0;
		if (TeaVM.a())
			assert dividers.size() == swimlanes().size() + 1;

		for (Swimlane swimlane : swimlanesSpecial()) {
			final LaneDivider divider1 = dividers.get(i);
			final double yTop = swimlane.getTranslate().getDy();
			final double rowHeight = swimlane.getActualWidth();

			final HColor back = swimlane.getColors().getColor(ColorType.BACK);
			if (back != null && back.isTransparent() == false) {
				final UGraphic background = ug.apply(back.bg()).apply(back).apply(UTranslate.dy(yTop));
				background.draw(
								URectangle.build(totalWidth, rowHeight).ignoreForCompressionOnX().ignoreForCompressionOnY());
			}

			divider1.drawU(ug.apply(UTranslate.dy(yTop - divider1.getHeight())));
			i++;
		}

		final UGraphic nodeUg = new IgnoreConnections(ug);
		double cursorX = titleColWidth + 15.0;
		for (HorizontalNode n : nodes) {
			final double rowTop = n.lane.getTranslate().getDy();
			final double rowHeight = n.lane.getActualWidth();
			n.x = cursorX;
			n.y = rowTop + (rowHeight - n.dim.getHeight()) / 2.0;
			n.tile.drawU(nodeUg.apply(new UTranslate(n.x, n.y)));
			cursorX += n.dim.getWidth() + hGap;
		}

		final HColor lineColor = getStyle().value(PName.LineColor).asColor(skinParam.getIHtmlColorSet());
		final Rainbow rainbow = Rainbow.fromColor(lineColor, null);
		for (int idx = 0; idx < nodes.size() - 1; idx++) {
			final HorizontalNode a = nodes.get(idx);
			final HorizontalNode b = nodes.get(idx + 1);
			final Snake snake = Snake.create(skinParam, rainbow, skinParam.arrows().asToRight());
			final double x1 = a.right();
			final double y1 = a.centerY();
			final double x2 = b.x;
			final double y2 = b.centerY();

			if (a.lane == b.lane) {
				snake.addPoint(x1, y1);
				snake.addPoint(x2, y2);
			} else {
				final double midX = (x1 + x2) / 2.0;
				snake.addPoint(x1, y1);
				snake.addPoint(midX, y1);
				snake.addPoint(midX, y2);
				snake.addPoint(x2, y2);
			}
			ug.draw(snake);
		}

		drawTitlesHorizontal(ug);
		ug.flushUg();
	}

	private void drawTitlesBackground(UGraphic ug) {
		final HColor color = getStyle().value(PName.BackGroundColor).asColor(skinParam.getIHtmlColorSet());

		if (color != null) {
			final double titleHeight = getTitlesHeight(ug.getStringBounder());
			double fullWidth = swimlanesSpecial().get(swimlanesSpecial().size() - 1).getTranslate().getDx() - 2 * 5 - 1;
			final URectangle back = URectangle.build(fullWidth, titleHeight).ignoreForCompressionOnX()
							.ignoreForCompressionOnY();
			ug.apply(UTranslate.dx(5)).apply(color.bg()).apply(color).draw(back);
		}
	}

	private void drawTitles(UGraphic ug) {
		for (Swimlane swimlane : swimlanes()) {
			final TextBlock swTitle = getTitle(swimlane);
			final double x2 = swimlane.getTranslate().getDx() + swimlane.getMinMax().getMinX();
			final CenteredText centeredText = new CenteredText(swTitle, getWidthWithoutTitle(swimlane));
			ug.apply(UTranslate.dx(x2)).draw(centeredText);
		}
	}

	private void drawTitlesHorizontal(UGraphic ug) {
		for (Swimlane swimlane : swimlanes()) {
			final TextBlock swTitle = getTitle(swimlane);
			final double yTop = swimlane.getTranslate().getDy();
			swTitle.drawU(ug.apply(UTranslate.dx(5).compose(UTranslate.dy(yTop))));
		}
	}

	private void computeDrawingWidths(UGraphic ug, TextBlock full) {
		final StringBounder stringBounder = ug.getStringBounder();
		final Map<Swimlane, LimitFinder> finders = new LinkedHashMap<>();
		final Map<Swimlane, UGraphic> swimlaneToUg = new LinkedHashMap<>();
		for (Swimlane swimlane : swimlanes()) {
			final LimitFinder limitFinder = LimitFinder.create(stringBounder, false);
			finders.put(swimlane, limitFinder);
			swimlaneToUg.put(swimlane, new UGraphicForSnake(limitFinder));
		}
		final UGraphicInterceptorAllSwimlanes interceptor = new UGraphicInterceptorAllSwimlanes(swimlaneToUg,
						swimlanes(), stringBounder);
		full.drawU(interceptor);
		interceptor.flushUg();
		for (Swimlane swimlane : swimlanes())
			swimlane.setMinMax(finders.get(swimlane).getMinMax());
	}

	private void computeSizeInternal(UGraphic ug, TextBlock full) {
		computeDrawingWidths(ug, full);
		if (isHorizontal()) {
			computeSizeInternalHorizontal(ug, full);
			return;
		}

		double min = skinParam.swimlaneWidth();

		if (min == ISkinParam.SWIMLANE_WIDTH_SAME)
			for (Swimlane swimlane : swimlanes())
				min = Math.max(min, getWidthWithoutTitle(swimlane));

		final StringBounder stringBounder = ug.getStringBounder();

		for (int i = 0; i < swimlanesSpecial().size(); i++) {
			final Swimlane swimlane = swimlanesSpecial().get(i);
			final double swimlaneActualWidth = MathUtils.max(min, getWidthWithoutTitle(swimlane));
			swimlane.setWidth(swimlaneActualWidth);
		}

		final UTranslate titleHeightTranslate = getTitleHeightTranslate(stringBounder);
		final XDimension2D dimensionFull = full.calculateDimension(stringBounder);

		dividers.clear();
		double xpos = 0;
		for (int i = 0; i < swimlanesSpecial().size(); i++) {
			final Swimlane swimlane = swimlanesSpecial().get(i);
			double x1 = getHalfMissingSpace(stringBounder, i, min);
			double x2 = getHalfMissingSpace(stringBounder, i + 1, min);
			final LaneDivider laneDivider = new LaneDivider(skinParam, x1, x2,
							dimensionFull.getHeight() + titleHeightTranslate.getDy());
			dividers.add(laneDivider);

			final double xx = xpos + laneDivider.getWidth() - swimlane.getMinMax().getMinX()
							+ (swimlane.getActualWidth() - getWidthWithoutTitle(swimlane)) / 2.0;
			swimlane.setTranslate(UTranslate.dx(xx));

			xpos += swimlane.getActualWidth() + laneDivider.getWidth();
		}
		if (TeaVM.a())
			assert dividers.size() == swimlanes().size() + 1;
	}

	private void computeSizeInternalHorizontal(UGraphic ug, TextBlock full) {
		final StringBounder stringBounder = ug.getStringBounder();
		final List<HorizontalNode> nodes = collectHorizontalNodes(ug, full, stringBounder);
		final double titleColWidth = getTitlesWidth(stringBounder);
		final double hGap = 35.0;
		final double vPad = 20.0;

		final Map<Swimlane, Double> maxHeights = new LinkedHashMap<>();
		for (Swimlane s : swimlanes())
			maxHeights.put(s, 30.0);

		double totalFlowWidth = 0;
		for (HorizontalNode n : nodes) {
			maxHeights.put(n.lane, Math.max(maxHeights.get(n.lane), n.dim.getHeight()));
			totalFlowWidth += n.dim.getWidth() + hGap;
		}
		final double totalWidth = Math.max(titleColWidth + totalFlowWidth + 20, titleColWidth + 80);

		for (int i = 0; i < swimlanesSpecial().size(); i++) {
			final Swimlane swimlane = swimlanesSpecial().get(i);
			final boolean isTrailingSentinel = i == swimlanesSpecial().size() - 1;
			final double laneHeight = isTrailingSentinel ? 0.0 : maxHeights.get(swimlane) + 2 * vPad;
			swimlane.setWidth(laneHeight);
		}

		dividers.clear();
		double ypos = 0;
		for (int i = 0; i < swimlanesSpecial().size(); i++) {
			final Swimlane swimlane = swimlanesSpecial().get(i);
			final LaneDivider laneDivider = new LaneDivider(skinParam, 5, 5, totalWidth, true);
			dividers.add(laneDivider);

			final double yy = ypos + laneDivider.getHeight();
			swimlane.setTranslate(UTranslate.dx(titleColWidth).compose(UTranslate.dy(yy)));

			ypos += swimlane.getActualWidth() + laneDivider.getHeight();
		}
		if (TeaVM.a())
			assert dividers.size() == swimlanes().size() + 1;
	}

	public double getHalfMissingSpace(StringBounder stringBounder, int i, double min) {
		if (i == 0 || i > swimlanesSpecial().size())
			return 5;

		final Swimlane swimlane = swimlanesSpecial().get(i - 1);
		final double swimlaneActualWidth = Math.max(min, getWidthWithoutTitle(swimlane));
		final double titleWidth = getTitle(swimlane).calculateDimension(stringBounder).getWidth();
		if (titleWidth <= swimlaneActualWidth)
			return 5;

		if (TeaVM.a())
			assert titleWidth > swimlaneActualWidth;
		return Math.max(5, 5 + (titleWidth - swimlaneActualWidth) / 2);
	}

	private double getWidthWithoutTitle(Swimlane swimlane) {
		return swimlane.getMinMax().getWidth();
	}

	public XDimension2D calculateDimension(StringBounder stringBounder) {
		ensureSizeComputed(stringBounder);
		return getMinMax(stringBounder).getDimension();
	}

	public Instruction getCurrent() {
		return currentInstruction;
	}

	public void setCurrent(Instruction current) {
		this.currentInstruction = current;
	}

	public LinkRendering nextLinkRenderer() {
		return nextLinkRenderer;
	}

	public void setNextLinkRenderer(LinkRendering link) {
		this.nextLinkRenderer = Objects.requireNonNull(link);
	}

	public Swimlane getCurrentSwimlane() {
		return currentSwimlane;
	}

	private MinMax cachedMinMax;

	@Override
	public MinMax getMinMax(StringBounder stringBounder) {
		if (cachedMinMax == null)
			cachedMinMax = TextBlockUtils.getMinMax(this, stringBounder, false);

		return cachedMinMax;
	}

	public StyleBuilder getCurrentStyleBuilder() {
		return skinParam.getCurrentStyleBuilder();
	}
}