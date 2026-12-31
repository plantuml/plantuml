/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2026, Arnaud Roques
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
 * Original Author:  kolulu23
 * Contribution: The-Lum
 * 
 */
package net.sourceforge.plantuml.packetdiag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.TitledDiagram;
import net.sourceforge.plantuml.core.DiagramDescription;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.preproc.PreprocessingArtifact;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleQueries;
import net.sourceforge.plantuml.teavm.TeaVM;

/**
 * PlantUML diagram implementation for the {@code packetdiag} syntax (bit/field-based packet layout).
 * <p>
 * This diagram collects packet items in declaration order, computes a row-based layout constrained by a
 * configured frame width (number of bits per row), and renders the result as a {@link TextBlock}.
 * Items that do not fit in the remaining space of a row are split across rows.
 * </p>
 * <p>
 * The diagram also renders a scale/bit indicator line above the grid. The scale can be customized through:
 * </p>
 * <ul>
 *   <li>{@code colWidth}: number of bits per row (frame width),</li>
 *   <li>{@code scaleInterval}: numbering interval for indicators (defaults to half of {@code colWidth}),</li>
 *   <li>{@code scaleDirection}: left-to-right (LTR) or right-to-left (RTL),</li>
 *   <li>{@code sameHeight}: optionally forces all blocks in a row to share the row maximum height.</li>
 * </ul>
 */
public class PacketDiagram extends TitledDiagram {
	/**
	 * Default number of bits per row (frame width) when no explicit width is provided.
	 */
	public static final int DEFAULT_COL_WIDTH = 16;

	/**
	 * Packet width in a row
	 */
	private int colWidth = DEFAULT_COL_WIDTH;

	/**
	 * The width in px of one bit, used as scale
	 */
	private double bitWidth = 24D;

	/**
	 * The height in px of one bit, used as scale
	 */
	private double bitHeight = 32D;

	/**
	 * Bit interval for showing indicator number
	 */
	private int scaleInterval = colWidth / 2;

	/**
	 * Default scale interval is the half of {@link #colWidth}. By calling
	 * {@link #updateScaleInterval(int)} user can override this setting.
	 */
	private boolean useDefaultScaleInterval = true;

	/**
	 * When true, all blocks in a row are forced to the same height (the row
	 * maximum). Defaults to false to match the original blockdiag behavior.
	 */
	private boolean sameHeight = false;

	/**
	 * Packet grow direction
	 */
	private ScaleDirection scaleDirection = ScaleDirection.LTR;

	/**
	 * All packets the diagram would draw in declaration order
	 */
	private final List<PacketItem> packetItems = new ArrayList<>();

	/**
	 * All packets rearranged per row for drawing
	 */
	private List<List<PacketBlock>> packetGrid = new ArrayList<>();

	/**
	 * Indicator drawing in order
	 */
	private List<PacketIndicator> packetIndicators = new ArrayList<>();

	/**
	 * Current overall style config for the diagram
	 */
	private Style style;

	public PacketDiagram(UmlSource source, PreprocessingArtifact preprocessing) {
		super(source, DiagramType.PACKET, null, preprocessing);
	}

	@Override
	public TextBlock getTextBlock(int num, FileFormatOption fileFormatOption) {

		return new TextBlock() {
			@Override
			public XDimension2D calculateDimension(StringBounder stringBounder) {
				double indicatorTotalWidth = 0D;
				double indicatorMaxHeight = 0D;
				for (PacketIndicator indicator : packetIndicators) {
					XDimension2D iDim = indicator.calculateDimension(stringBounder);
					indicatorTotalWidth = indicatorTotalWidth + bitWidth;
					indicatorMaxHeight = Math.max(iDim.getHeight(), indicatorMaxHeight);
				}

				double gridMaxWidth = 0D;
				double gridTotalHeight = 0D;
				for (List<PacketBlock> blocks : packetGrid) {
					double rowWidth = 0D;
					double rowHeight = 0D;
					for (PacketBlock block : blocks) {
						TextBlock tb = block.getShapeTextBlock(stringBounder, bitWidth, bitHeight);
						XDimension2D dim = tb.calculateDimension(stringBounder);
						rowWidth += dim.getWidth();
						rowHeight = dim.getHeight();
					}
					gridMaxWidth = Math.max(gridMaxWidth, rowWidth);
					gridTotalHeight += rowHeight;
				}

				final double totalWidth = Math.max(indicatorTotalWidth, gridMaxWidth);
				final double totalHeight = indicatorMaxHeight + gridTotalHeight;
				return new XDimension2D(totalWidth, totalHeight);
			}

			@Override
			public void drawU(UGraphic ug) {
				double maxWidth = 0D;
				double maxHeight = 0D;

				for (PacketIndicator indicator : packetIndicators) {
					indicator.drawU(ug);
					ug = ug.apply(new UTranslate(bitWidth, 0D));

					XDimension2D iDim = indicator.calculateDimension(ug.getStringBounder());
					maxWidth = maxWidth + bitWidth;
					maxHeight = Math.max(iDim.getHeight(), maxHeight);
				}
				ug = ug.apply(new UTranslate(-maxWidth, maxHeight));

				// Draw packets
				for (List<PacketBlock> blocks : packetGrid) {
					double totalWidth = 0D;
					double drawHeight = 0D;
					for (PacketBlock block : blocks) {
						TextBlock tb = block.getShapeTextBlock(ug.getStringBounder(), bitWidth, bitHeight);
						XDimension2D dim = tb.calculateDimension(ug.getStringBounder());

						totalWidth += dim.getWidth();
						drawHeight = dim.getHeight();
						tb.drawU(ug);
						ug = ug.apply(new UTranslate(dim.getWidth(), 0D));
					}
					ug = ug.apply(new UTranslate(-totalWidth, drawHeight));
				}
			}
		};
	}

	/**
	 * Returns the Diagram Description.
	 *
	 * @return the Diagram Description: "Packet Diagram"
	 */
	@Override
	public DiagramDescription getDescription() {
		return new DiagramDescription("Packet Diagram");
	}

	@Override
	public String checkFinalError() {
		build();
		return super.checkFinalError();
	}

	boolean isUseDefaultScaleInterval() {
		return useDefaultScaleInterval;
	}

	/**
	 * Returns the number of bits rendered per row (the packet/frame width).
	 *
	 * @return the frame width in bits
	 */
	public int getColWidth() {
		return colWidth;
	}

	/**
	 * Sets the number of bits rendered per row (the packet/frame width).
	 * <p>
	 * Values {@code <= 0} are ignored.
	 * </p>
	 *
	 * @param colWidth the frame width in bits
	 */
	public void setColWidth(int colWidth) {
		if (colWidth > 0)
			this.colWidth = colWidth;
	}

	/**
	 * Bit interval for showing full length indicator
	 */
	int getFullIndicatorInterval() {
		return colWidth >= 4 ? colWidth / 4 : colWidth;
	}

	/**
	 * Overrides the indicator numbering interval (in bits).
	 * <p>
	 * The provided value is clamped to {@code [1..colWidth]}. Once called with a valid value, the diagram no longer
	 * uses its default interval (which is {@code colWidth / 2}).
	 * </p>
	 *
	 * @param value numbering interval in bits (must be {@code > 0})
	 */
	public void updateScaleInterval(int value) {
		if (value > 0) {
			this.scaleInterval = Math.min(value, this.colWidth);
			this.useDefaultScaleInterval = false;
		}
	}

	/**
	 * Updates the height of a single bit cell (in pixels), used as the vertical scale for blocks.
	 * <p>
	 * Negative values are treated as {@code 0}.
	 * </p>
	 *
	 * @param nodeHeight bit height in pixels
	 */
	public void updateNodeHeight(int nodeHeight) {
		this.bitHeight = Math.max(nodeHeight, 0);
	}

	void setScaleDirection(ScaleDirection scaleDirection) {
		this.scaleDirection = scaleDirection;
	}

	/**
	 * Public command-facing API to set the scale direction using a textual value.
	 * <p>
	 * Accepted values are {@code "LTR"} and {@code "RTL"} (case-insensitive). Unknown or {@code null} values fall back
	 * to {@link ScaleDirection#LTR}.
	 * </p>
	 *
	 * @param dir the direction string (e.g. {@code "LTR"} or {@code "RTL"})
	 */
	public void setScaleDirection(String dir) {
		if (dir == null) {
			this.scaleDirection = ScaleDirection.LTR;
			return;
		}
		try {
			this.scaleDirection = ScaleDirection.valueOf(dir.toUpperCase(Locale.ENGLISH));
		} catch (IllegalArgumentException e) {
			this.scaleDirection = ScaleDirection.LTR;
		}
	}

	/**
	 * When enabled, forces all blocks within the same row to share the maximum height found in that row.
	 * <p>
	 * This is disabled by default to match the original blockdiag behavior.
	 * </p>
	 *
	 * @param sameHeight {@code true} to enforce a uniform row height, {@code false} otherwise
	 */
	public void setSameHeight(boolean sameHeight) {
		this.sameHeight = sameHeight;
	}

	void addPacketItem(PacketItem packetItem) {
		packetItems.add(packetItem);
	}

	/**
	 * Public command-facing API to add a packet item defined by an explicit bit range.
	 *
	 * @param start        start bit index (inclusive)
	 * @param end          end bit index (inclusive)
	 * @param height       requested block height (in bit units, as interpreted by the renderer)
	 * @param desc         label/description to display inside the block (may be {@code null})
	 * @param textRotation text rotation to apply to the block label
	 */
	public void addPacketItemRange(int start, int end, int height, String desc, int textRotation) {
		final PacketItem packetItem = PacketItem.ofRange(start, end, height, desc);
		packetItem.textRotation = textRotation;
		this.packetItems.add(packetItem);
	}

	/**
	 * Returns the merged style used to render this diagram.
	 * <p>
	 * The style is computed lazily and cached for subsequent calls.
	 * </p>
	 *
	 * @return the current diagram {@link Style}
	 */
	private Style getStyle() {
		if (style == null) {
			style = getSkinParam().getCurrentStyleBuilder()
					.getMergedStyle(StyleQueries.PACKETDIAG);
		}
		return style;
	}

	/**
	 * Returns the last packet's end bit-position from the packet frame. If the
	 * system currently contains no packet, return empty.
	 *
	 * @return an {@link Optional} containing the last packet end position, or {@link Optional#empty()} if no items exist
	 */
	public Optional<Integer> getLastPacketEnd() {
		return packetItems.isEmpty() ? Optional.empty() : Optional.of(packetItems.get(packetItems.size() - 1).bitEnd);
	}

	private void build() {
		if (isUseDefaultScaleInterval()) {
			updateScaleInterval(getColWidth() / 2);
		}
		adjustLayout();
		adjustColWidth();
		adjustIndicators();
		adjustBitWidth();
	}

	/**
	 * Keeps column width under control
	 */
	void adjustColWidth() {
		if (!this.packetGrid.isEmpty()) {
			int maxWidth = this.packetGrid.get(0).stream().mapToInt(PacketBlock::getWidth).sum();
			// A first row of zero-width fields only (`len = 0`) keeps the frame of an
			// empty diagram, instead of a zero column width that divides by zero
			if (maxWidth > 0)
				this.colWidth = Math.min(maxWidth, this.colWidth);
		}
	}

	void adjustIndicators() {
		final int fullLengthInterval = getFullIndicatorInterval();
		IntStream idxStream = IntStream.iterate(0, i -> i + 1).limit(colWidth + 1);
		if (scaleDirection == ScaleDirection.RTL) {
			idxStream = IntStream.iterate(colWidth, i -> i - 1).limit(colWidth + 1);
		}
		this.packetIndicators = idxStream.mapToObj(i -> {
			boolean full = remainder(i, fullLengthInterval) == 0;
			boolean numbered = remainder(i, scaleInterval) == 0;
			return new PacketIndicator(full, numbered, i, getStyle(), getSkinParam());
		}).collect(Collectors.toList());
	}

	/**
	 * Same as {@code a % b}, but a zero divisor always throws the
	 * {@link ArithmeticException} of the JVM: TeaVM's Wasm GC backend turns an
	 * integer remainder by zero into a trap, which Java code cannot catch.
	 */
	private static int remainder(int a, int b) {
		if (b == 0)
			throw new ArithmeticException("/ by zero");
		return a % b;
	}

	/**
	 * Rearranges packets into one grid, split long packets if it went out of the
	 * row
	 */
	void adjustLayout() {
		List<List<PacketBlock>> grid = new ArrayList<>();
		List<PacketBlock> currRow = createPacketRow();
		int remainRowWidth = colWidth;
		for (PacketItem packet : packetItems) {
			Optional<PacketItem> op = fitPacketInRow(packet, remainRowWidth, currRow);
			if (op.isPresent()) {
				remainRowWidth = colWidth;
				grid.add(currRow);
				currRow = createPacketRow();

				PacketItem p = op.get();
				int rowCnt = p.width / remainRowWidth;
				int remain = p.width % remainRowWidth;
				for (int i = 0; i < rowCnt; i++) {
					PacketBlock pb = p.toPacketBlock(remainRowWidth, true, true, getSkinParam());
					grid.add(createPacketRow(pb));
				}
				if (remain > 0) {
					PacketBlock pb = p.toPacketBlock(remainRowWidth, true, false, getSkinParam());
					currRow.add(pb);
					remainRowWidth -= remain;
				} else {
					grid.get(grid.size() - 1).get(0).openRight(false);
				}
			} else {
				remainRowWidth -= packet.width;
				if (remainRowWidth == 0) {
					remainRowWidth = colWidth;
					grid.add(currRow);
					currRow = createPacketRow();
				}
			}
		}
		if (!currRow.isEmpty()) {
			grid.add(currRow);
		}
		grid.forEach(blocks -> {
			if (sameHeight) {
				final int maxH = blocks.stream().map(PacketBlock::getHeight).max(Integer::compare).orElse(1);
				blocks.forEach(blk -> blk.setHeight(maxH));
			}
			if (scaleDirection == ScaleDirection.RTL)
				Collections.reverse(blocks);
		});

		this.packetGrid = grid;
	}

	/**
	 * Adjust the draw width for one bit based on font size
	 */
	void adjustBitWidth() {
		final double bitScale = 3.0;
		this.bitWidth = getStyle().value(PName.FontSize).asDouble() * bitScale;
	}

	private static List<PacketBlock> createPacketRow(PacketBlock... pbs) {
		ArrayList<PacketBlock> row = new ArrayList<>();
		Collections.addAll(row, pbs);
		return row;
	}

	private Optional<PacketItem> fitPacketInRow(PacketItem packet, int remainRowWidth, List<PacketBlock> row) {
		if (TeaVM.a())
			assert remainRowWidth > 0;
		int overflow = packet.width - remainRowWidth;
		if (overflow > 0) {
			int margin = packet.width - remainRowWidth;
			int bitEnd = packet.bitEnd - margin;
			row.add(packet.toPacketBlock(remainRowWidth, false, true, getSkinParam()));
			return Optional.of(new PacketItem(margin, packet.height, bitEnd, packet.bitEnd, packet.desc));
		} else {
			row.add(packet.toPacketBlock(getSkinParam()));
			return Optional.empty();
		}
	}

	enum ScaleDirection {
		/**
		 * Left to right
		 */
		LTR,
		/**
		 * Right to left
		 */
		RTL
	}

	static class PacketItem {
		final int width;
		final int height;
		final int bitStart;
		final int bitEnd;
		final String desc;
		int textRotation;

		private PacketItem(int width, int height, int bitStart, int bitEnd, String desc) {
			this.width = width;
			this.height = height;
			this.bitStart = bitStart;
			this.bitEnd = bitEnd;
			this.desc = desc == null ? "" : desc;
		}

		static PacketItem ofRange(int start, int end, int height, String desc) {
			int width = end - start + 1;
			return new PacketItem(width, height, start, end, desc);
		}

		PacketBlock toPacketBlock(ISkinParam skinParam) {
			return new PacketBlock(width, height, desc, skinParam);
		}

		PacketBlock toPacketBlock(int newWidth, boolean openLeft, boolean openRight, ISkinParam skinParam) {
			return new PacketBlock(Math.min(newWidth, width), height, desc, skinParam, openLeft, openRight);
		}
	}
}
