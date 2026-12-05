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
package net.sourceforge.plantuml;

import java.io.IOException;
import java.io.OutputStream;

import net.sourceforge.plantuml.api.ImageDataSimple;
import net.sourceforge.plantuml.cli.GlobalConfig;
import net.sourceforge.plantuml.cli.GlobalConfigKey;
import net.sourceforge.plantuml.core.AbstractDiagram;
import net.sourceforge.plantuml.core.ImageData;
import net.sourceforge.plantuml.core.TextBlockExporter;
import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.crash.CrashReportHandler;
import net.sourceforge.plantuml.crash.GraphvizCrash;
import net.sourceforge.plantuml.error.PSystemError;
import net.sourceforge.plantuml.error.PSystemUnsupported;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.drawing.raster.RasterCanvas;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils;
import net.sourceforge.plantuml.log.Logme;
import net.sourceforge.plantuml.preproc.OptionKey;
import net.sourceforge.plantuml.preproc.PreprocessingArtifact;
import net.sourceforge.plantuml.stats.StatsUtilsIncrement;
import net.sourceforge.plantuml.svek.IEntityImage;
import net.sourceforge.plantuml.teavm.TeaVM;

public abstract class UgDiagram extends AbstractDiagram {

	public UgDiagram(UmlSource source, PreprocessingArtifact preprocessing) {
		super(source, preprocessing);
	}

	public abstract TextBlock getTextBlock(int num, FileFormatOption fileFormatOption) throws Exception;

	public TextBlock addChrome(int index, TextBlock result) {
		return result;
	}

	@Override
	final public ImageData exportDiagram(OutputStream os, int index, FileFormatOption fileFormatOption)
			throws IOException {

		// ::comment when JAVA8
		if (TeaVM.isC())
			return exportDiagramC(os, index, fileFormatOption);
		// ::done

		final FileFormat fileFormat = fileFormatOption.getFileFormat();
		ImageData specialResult = null;
		if (fileFormat.isXmi())
			specialResult = exportXmi(os, fileFormat);
		else if (fileFormat == FileFormat.SCXML)
			specialResult = exportScxml(os);
		else if (fileFormat == FileFormat.GRAPHML)
			specialResult = exportGraphml(os);
		else if (fileFormat == FileFormat.ATXT || fileFormat == FileFormat.UTXT)
			specialResult = exportTxt(os, index, fileFormat);
		if (specialResult != null)
			return specialResult;

		final long now = System.currentTimeMillis();
		try {
			if (GlobalConfig.getInstance().boolValue(GlobalConfigKey.SIMULATE_RENDER_CRASH_FOR_TESTS))
				throw new IllegalStateException(
						"Simulated rendering crash (GlobalConfigKey.SIMULATE_RENDER_CRASH_FOR_TESTS) - for unit tests only");
			return getExporter(index, fileFormatOption).exportTo(os);
		} catch (Throwable e) {
			Logme.error(e);
			exportCrashReport(os, fileFormatOption, e);
			return ImageDataSimple.error(e);
		} finally {
			if (!TeaVM.isTeaVM()) {
				if (GlobalConfig.getInstance().boolValue(GlobalConfigKey.ENABLE_STATS))
					StatsUtilsIncrement.onceMoreGenerate(System.currentTimeMillis() - now, getClass(),
							fileFormatOption.getFileFormat());

			}
		}
	}

	// ::comment when JAVA8
	/**
	 * What {@link #exportDiagram} does in the TeaVM C build. There is no AWT there,
	 * and TeaVM compiles every method a reachable method calls, whatever the file
	 * format: the special formats (XMI, SCXML, GraphML) and the crash report are
	 * left out, and {@link TextBlockExporter#exportTo} only writes SVG, PNG and
	 * text. The other formats are refused by the command line before the diagram is
	 * exported, see {@code Run}.
	 * <p>
	 * Text (ATXT, UTXT): the diagrams that have their own text renderer (sequence
	 * diagrams) use it, the others are drawn by {@code UGraphicTxt}, as on the JVM.
	 */
	private ImageData exportDiagramC(OutputStream os, int index, FileFormatOption fileFormatOption) {
		try {
			final FileFormat fileFormat = fileFormatOption.getFileFormat();
			if (fileFormat == FileFormat.ATXT || fileFormat == FileFormat.UTXT)
				return exportText(os, index, fileFormat);
			return getExporter(index, fileFormatOption).exportTo(os);
		} catch (Throwable e) {
			Logme.error(e);
			// As on the JVM: the image says that PlantUML has crashed, instead of an empty file
			try {
				exportCrashReport(os, fileFormatOption, e);
			} catch (Throwable e2) {
				Logme.error(e2);
			}
			return ImageDataSimple.error(e);
		}
	}
	// ::done

	/**
	 * Writes the image of the crash report ("PlantUML has crashed") in place of the
	 * diagram whose export threw the exception.
	 */
	private void exportCrashReport(OutputStream os, FileFormatOption fileFormatOption, Throwable e)
			throws IOException {
		final CrashReportHandler report = new CrashReportHandler(e, getMetadata(), getFlashData());
		report.anErrorHasOccurred(e, getFlashData());
		report.addProperties();
		report.addEmptyLine();
		report.youShouldSendThisDiagram();
		report.addEmptyLine();
		report.exportDiagramError(fileFormatOption, seed(), os);
	}

	/**
	 * Exports the image as text (ATXT or UTXT) without referencing the drivers of
	 * the other formats, for the TeaVM builds (C and browser): the diagrams that
	 * have their own text renderer (sequence diagrams, WBS, Gantt...) use it, the
	 * others are drawn by {@code UGraphicTxt}, as on the JVM.
	 */
	public ImageData exportText(OutputStream os, int index, FileFormat fileFormat) throws Exception {
		if (fileFormat != FileFormat.ATXT && fileFormat != FileFormat.UTXT)
			throw new IllegalArgumentException("Not a text format: " + fileFormat);
		final ImageData txt = exportTxt(os, index, fileFormat);
		if (txt != null)
			return txt;
		return getExporter(index, new FileFormatOption(fileFormat)).exportTxtTo(os);
	}

	public boolean isHandwritten() {
		if (getPreprocessingArtifact().getOption().isTrue(OptionKey.HANDWRITTEN))
			return true;
		return false;
	}

	protected TextBlockExporter getExporter(int index, FileFormatOption fileFormatOption) throws Exception {
		TextBlock result = getTextBlock(index, fileFormatOption);

		final int status = computeStatus(result);

		result = addChrome(index, result);

		final HColor backColor = calculateBackColor();
		if (backColor != null)
			result = TextBlockUtils.addBackcolor(result, backColor);

		final ColorMapper mutedMapper = muteColorMapper(fileFormatOption.getColorMapper());
		final FileFormatOption effectiveFormat = fileFormatOption.withColorMapper(mutedMapper);

		final TextBlockExporter.Builder builder = TextBlockExporter.builder(result, effectiveFormat, isHandwritten());
		if (this instanceof TitledDiagram)
			builder.styled((TitledDiagram) this);
		else
			builder.scale(getScale()) //
					.metadata(fileFormatOption.isWithMetadata() ? getMetadata() : null) //
					.seed(seed()) //
					.warningOrError(getWarningOrError()) //
					.margin(getDefaultMargins());

		builder.status(status);

		return builder.build();
	}

	/**
	 * Exports the first image as SVG, as {@link #exportDiagram} does for
	 * {@link FileFormat#SVG} (without its crash report), but without referencing
	 * the drivers of the other formats: for the TeaVM C build, see
	 * {@link TextBlockExporter#exportSvgTo}.
	 */
	public ImageData exportSvg(OutputStream os) throws Exception {
		return getExporter(0, new FileFormatOption(FileFormat.SVG)).exportSvgTo(os);
	}

	/**
	 * Exports one image as SVG (plain or deterministic), with the given options,
	 * without referencing the drivers of the other formats: for the Vega tests
	 * run on the browser engine, see {@link TextBlockExporter#exportSvgTo}.
	 */
	public ImageData exportSvg(OutputStream os, int index, FileFormatOption fileFormatOption) throws Exception {
		return getExporter(index, fileFormatOption).exportSvgTo(os);
	}

	/**
	 * Exports the first image as PNG without AWT, on a {@link RasterCanvas} the
	 * factory creates: for the TeaVM C build, see
	 * {@link TextBlockExporter#exportPngTo}.
	 */
	public ImageData exportPng(OutputStream os, RasterCanvas.Factory factory) throws Exception {
		return getExporter(0, new FileFormatOption(FileFormat.PNG)).exportPngTo(os, factory);
	}

	private int computeStatus(TextBlock textBlock) {
		if (this instanceof PSystemUnsupported)
			return FileImageData.ERROR;
		if (this instanceof PSystemError)
			return FileImageData.ERROR;
		if (textBlock instanceof GraphvizCrash)
			return FileImageData.CRASH;
		if (textBlock instanceof IEntityImage && ((IEntityImage) textBlock).isCrash())
			return FileImageData.CRASH;
		return 0;
	}

}
