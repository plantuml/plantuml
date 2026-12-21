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
 * With assistance from ChatGPT (OpenAI)
 *
 */
package net.sourceforge.plantuml.png.quant;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;
import java.util.Arrays;

import net.sourceforge.plantuml.png.PngIO;
import net.sourceforge.plantuml.utils.Log;

/**
 * A simple color quantizer based on RGB555 cubes.
 *
 * <p>
 * <b>Process:</b>
 * </p>
 * <ol>
 * <li>Each pixel is mapped to a 15-bit cube index (RGB555).</li>
 * <li>Inside the cube, a 9-bit sub-color index (0–511) is computed.</li>
 * <li>Frequencies of sub-colors are accumulated in each cube.</li>
 * <li>If more than 255 distinct cubes are populated, quantization aborts (since
 * the palette would exceed 256 colors).</li>
 * <li>For each cube, the most frequent sub-color is selected as the
 * representative palette entry.</li>
 * <li>An {@link IndexColorModel} is built and an 8-bit indexed image is
 * generated.</li>
 * </ol>
 * 
 * <p>
 * <b>Comparison to other algorithms:</b>
 * </p>
 * <ul>
 * <li><b>Median Cut:</b> Splits color space adaptively based on variance.
 * Produces better palettes on natural images (gradients, photos), but more
 * expensive computationally.</li>
 * <li><b>Wu's Algorithm:</b> Uses variance minimization and dynamic
 * programming. Produces very high-quality palettes (similar to pngquant), but
 * requires more memory and preprocessing.</li>
 * <li><b>RGB555 Cube Quantizer (this class):</b> Extremely fast, deterministic,
 * and simple. Well-suited for diagrams, icons, or graphics with limited colors.
 * However, palette quality is generally inferior to Wu or Median Cut,
 * especially for gradients and photos.</li>
 * </ul>
 *
 * <p>
 * <b>Advantages:</b>
 * </p>
 * <ul>
 * <li>Very fast: one pass to count, one pass to remap pixels.</li>
 * <li>Simple and predictable (no recursion, no complex math).</li>
 * <li>Guaranteed &lt;= 256 colors (or aborts safely).</li>
 * </ul>
 * 
 * <p>
 * rules for transparency:
 * </p>
 * <ul>
 * <li>any pixel with alpha less than 127 is considered fully transparent and
 * mapped to ARGB 0x00000000.</li>
 * <li>a special cube id is reserved to represent this transparent color.</li>
 * </ul>
 *
 * <p>
 * <b>Limitations:</b>
 * </p>
 * <ul>
 * <li>Rigid partitioning (fixed RGB555 grid) does not adapt to the distribution
 * of colors in the image.</li>
 * <li>Poorer palette quality for continuous-tone images.</li>
 * <li>No dithering: banding artifacts are visible on gradients unless combined
 * with an error-diffusion algorithm (e.g. Floyd–Steinberg).</li>
 * </ul>
 *
 * <p>
 * Ported to C for the TeaVM C build (targets/plantuml-c/native/plantuml_png.c): keep
 * both in step.
 * </p>
 */
public final class Quantify555 {

	// 32*32*32 RGB555 cubes + 1 extra slot for fully transparent color
	private static final int CUBE_COUNT_RGB555 = 32 * 32 * 32; // 0..32767
	private static final int TRANSPARENT_CUBE = CUBE_COUNT_RGB555; // 32768
	private static final int TOTAL_CUBE_SLOTS = CUBE_COUNT_RGB555 + 1;

	private static final int MIN_CUBES_THRESHOLD = 32;

	/**
	 * Attempts to quantize an image to &lt;= 256 colors using the Cube555 structure.
	 * 
	 * @param src any {@link BufferedImage}
	 * @return a new {@link BufferedImage} with an indexed color model, or
	 *         {@code null} if quantization is not possible (too many colors)
	 */
	public static BufferedImage packMeIfPossible(BufferedImage src) {

		final int w = src.getWidth();
		final int h = src.getHeight();
		final int pixelCount = w * h;

		Log.info(() -> "Quantify555: starting, image " + w + "x" + h + " (" + pixelCount + " pixels), memory: "
				+ PngIO.getUsedMemoryMB() + " MB");

		try {
			// Step 1: Extract pixels
			final long startExtract = System.currentTimeMillis();
			final long memBeforeExtract = PngIO.getUsedMemoryMB();
			final int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);
			final long extractDuration = System.currentTimeMillis() - startExtract;
			final long memAfterExtract = PngIO.getUsedMemoryMB();
			Log.info(() -> "Quantify555: pixel extraction in " + extractDuration + " ms, memory: " + memBeforeExtract
					+ " -> " + memAfterExtract + " MB (delta: " + (memAfterExtract - memBeforeExtract) + " MB)");

			int nbCubes = 0;

			// Step 2: Fill Cube555 structures with frequency counts
			final long startCubes = System.currentTimeMillis();
			final long memBeforeCubes = PngIO.getUsedMemoryMB();
			final Cube555[] cubes = new Cube555[TOTAL_CUBE_SLOTS];
			for (int argb : pixels) {
				final long packed = cubeAndSub(argb);
				final int cubeIndex = (int) (packed >>> 32);
				final int sub = (int) packed;

				Cube555 cube = cubes[cubeIndex];
				if (cube == null) {
					// Abort if too many distinct cubes are found
					if (nbCubes++ > 255) {
						final int finalNbCubes = nbCubes;
						Log.info(() -> "Quantify555: abort, too many colors (" + finalNbCubes + " cubes)");
						return null;
					}
					cube = new Cube555(cubeIndex);
					cubes[cubeIndex] = cube;
				}

				cube.increment(sub);

			}
			final long cubesDuration = System.currentTimeMillis() - startCubes;
			final long memAfterCubes = PngIO.getUsedMemoryMB();
			final int finalNbCubes = nbCubes;
			Log.info(() -> "Quantify555: cube analysis in " + cubesDuration + " ms, found " + finalNbCubes
					+ " cubes, memory: " + memBeforeCubes + " -> " + memAfterCubes + " MB (delta: "
					+ (memAfterCubes - memBeforeCubes) + " MB)");

			// Abort if there are not enough cubes, risk of over-quantization
			if (nbCubes < MIN_CUBES_THRESHOLD) {
				Log.info(() -> "Quantify555: abort, not enough distinct colors (" + finalNbCubes + " < "
						+ MIN_CUBES_THRESHOLD + ")");
				return null;
			}

			// Step 3: Build the final indexed image
			final long startBuild = System.currentTimeMillis();
			final long memBeforeBuild = PngIO.getUsedMemoryMB();
			final BufferedImage result = buildIndexedImageFromCubes(src, cubes, pixels);
			final long buildDuration = System.currentTimeMillis() - startBuild;
			final long memAfterBuild = PngIO.getUsedMemoryMB();
			Log.info(() -> "Quantify555: indexed image built in " + buildDuration + " ms, memory: " + memBeforeBuild
					+ " -> " + memAfterBuild + " MB (delta: " + (memAfterBuild - memBeforeBuild) + " MB)");

			return result;

		} catch (Throwable t) {
			// Swallowing all throwables is intentional here: any unexpected failure
			// during pixel extraction or packing (including OutOfMemoryError or JVM-level
			// errors) prevents safe recovery. Returning null signals that the packed
			// representation could not be produced.
			Log.info(() -> "Quantify555: exception caught: " + t.getClass().getSimpleName() + " - " + t.getMessage());
			return null;
		}
	}

	public static boolean isTransparent(int argb) {
		return ((argb >>> 24) & 0xFF) < 127;
	}

	/**
	 * Builds an indexed image from the set of populated cubes.
	 *
	 * @param src    original ARGB image
	 * @param cubes  array of Cube555 (null for empty cubes)
	 * @param pixels source ARGB pixels in row-major order
	 * @return an indexed (8-bit) {@link BufferedImage}
	 */
	private static BufferedImage buildIndexedImageFromCubes(BufferedImage src, Cube555[] cubes, int[] pixels) {
		final int w = src.getWidth();
		final int h = src.getHeight();

		// Step 1: Build the palette from all non-empty cubes
		final int[] cubeToPal = new int[TOTAL_CUBE_SLOTS];
		Arrays.fill(cubeToPal, -1);

		final int[] palARGB = new int[256];
		int palSize = 0;

		for (Cube555 c : cubes) {
			if (c == null)
				continue;
			final int sub = c.best(); // most frequent sub-color (0..511)
			final int argb = representativeARGB(c.rgb555, sub);
			cubeToPal[c.rgb555] = palSize;
			palARGB[palSize++] = argb;
		}

		if (palSize == 0)
			throw new IllegalStateException();

		final IndexColorModel icm = buildICM(palARGB, palSize);

		// Step 2: Create output indexed image
		final BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_INDEXED, icm);
		final WritableRaster raster = dst.getRaster();

		// Step 3: Replace each pixel in the source with its palette index
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				final int argb = pixels[y * w + x];
				final int cubeIndex = getCubeIndex(argb);
				final int p = cubeToPal[cubeIndex];
				if (p < 0)
					throw new IllegalStateException();

				raster.setSample(x, y, 0, p);
			}
		}
		return dst;
	}

	/**
	 * Builds an {@link IndexColorModel} from a palette of ARGB colors.
	 * 
	 * @param palARGB array of ARGB colors
	 * @param palSize number of colors actually used
	 * @return an {@link IndexColorModel} suitable for TYPE_BYTE_INDEXED
	 */
	public static IndexColorModel buildICM(final int[] palARGB, final int palSize) {
		final byte[] r = new byte[palSize];
		final byte[] g = new byte[palSize];
		final byte[] b = new byte[palSize];
		final byte[] a = new byte[palSize];

		for (int i = 0; i < palSize; i++) {
			final int argb = palARGB[i];
			a[i] = (byte) ((argb >>> 24) & 0xFF);
			r[i] = (byte) ((argb >>> 16) & 0xFF);
			g[i] = (byte) ((argb >>> 8) & 0xFF);
			b[i] = (byte) (argb & 0xFF);
		}

		return new IndexColorModel(8, palSize, r, g, b, a);
	}

	/**
	 * Reconstructs an ARGB color from a cube index (RGB555) and a sub-color index
	 * (9 bits).
	 * <p>
	 * Conversion: r8 = (r5 << 3) | rLow3, etc. Alpha is set to 255 (opaque).
	 * </p>
	 *
	 * @param cubeIndex cube index (15-bit RGB555)
	 * @param sub512    sub-color index (0..511)
	 * @return reconstructed ARGB color
	 */
	private static int representativeARGB(int cubeIndex, int sub512) {

		if (cubeIndex == TRANSPARENT_CUBE)
			return 0x00000000; // fully transparent black

		final int r5 = (cubeIndex >>> 10) & 0x1F;
		final int g5 = (cubeIndex >>> 5) & 0x1F;
		final int b5 = cubeIndex & 0x1F;

		final int rLow3 = (sub512 >>> 6) & 0x07;
		final int gLow3 = (sub512 >>> 3) & 0x07;
		final int bLow3 = sub512 & 0x07;

		final int r8 = (r5 << 3) | rLow3;
		final int g8 = (g5 << 3) | gLow3;
		final int b8 = (b5 << 3) | bLow3;

		return (0xFF << 24) | (r8 << 16) | (g8 << 8) | b8;
	}

	/**
	 * Computes both the cube index (RGB555) and sub-color index (9-bit) in a
	 * single pass over the ARGB components.
	 * <p>
	 * Returns a packed {@code long}: cube index in the upper 32 bits,
	 * sub-color index in the lower 32 bits.
	 * </p>
	 *
	 * @param argb 32-bit ARGB color
	 * @return packed long: {@code (cubeIndex << 32) | subColorIndex}
	 */
	private static long cubeAndSub(int argb) {

		if (isTransparent(argb))
			return ((long) TRANSPARENT_CUBE << 32);

		final int r8 = (argb >>> 16) & 0xFF;
		final int g8 = (argb >>> 8) & 0xFF;
		final int b8 = argb & 0xFF;

		// Upper 5 bits of each channel -> cube index (15-bit RGB555)
		final int cubeIndex = ((r8 >>> 3) << 10) | ((g8 >>> 3) << 5) | (b8 >>> 3);

		// Lower 3 bits of each channel -> sub-color index (9-bit)
		final int sub = ((r8 & 0x07) << 6) | ((g8 & 0x07) << 3) | (b8 & 0x07);

		return ((long) cubeIndex << 32) | sub;
	}

	private static int getCubeIndex(int argb) {

		if (isTransparent(argb))
			return TRANSPARENT_CUBE;

		final int r5 = (argb >>> 19) & 0x1F; // bits 23..19
		final int g5 = (argb >>> 11) & 0x1F; // bits 15..11
		final int b5 = (argb >>> 3) & 0x1F; // bits 7..3
		return (r5 << 10) | (g5 << 5) | b5;
	}

}