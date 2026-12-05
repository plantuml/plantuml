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
package net.sourceforge.plantuml.klimt.awt;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import java.util.zip.Deflater;

/**
 * Encodes ARGB pixels as a PNG, in plain Java, without loss: 8 bits per channel,
 * RGBA (or RGB for an opaque image), no palette, not interlaced.
 * <p>
 * The browser engine needs it to embed a raster image in an SVG: there is no
 * javax.imageio there, and the {@code toDataURL} of a canvas is not lossless (the
 * canvas stores premultiplied colors, so the color of a transparent or translucent
 * pixel is lost or rounded). The pixels written here are exactly the ones of the
 * image, as with javax.imageio on the JVM.
 */
public final class PngEncoderLossless {

	private static final byte[] SIGNATURE = { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' };

	private PngEncoderLossless() {
	}

	/**
	 * @param argb   the pixels, row by row, as 0xAARRGGBB (not premultiplied)
	 * @param opaque whether the alpha channel is ignored (RGB instead of RGBA)
	 */
	public static byte[] encode(int[] argb, int width, int height, boolean opaque) {
		final int channels = opaque ? 3 : 4;
		final int stride = 1 + width * channels;
		final byte[] raw = new byte[stride * height];
		int p = 0;
		for (int y = 0; y < height; y++) {
			raw[p++] = 0; // filter: none
			for (int x = 0; x < width; x++) {
				final int index = y * width + x;
				final int c = index < argb.length ? argb[index] : 0;
				raw[p++] = (byte) (c >>> 16);
				raw[p++] = (byte) (c >>> 8);
				raw[p++] = (byte) c;
				if (opaque == false)
					raw[p++] = (byte) (c >>> 24);
			}
		}

		final ByteArrayOutputStream header = new ByteArrayOutputStream();
		writeInt(header, width);
		writeInt(header, height);
		header.write(8); // bit depth
		header.write(opaque ? 2 : 6); // color type: RGB or RGBA
		header.write(0); // compression
		header.write(0); // filter
		header.write(0); // interlace

		final ByteArrayOutputStream result = new ByteArrayOutputStream();
		result.write(SIGNATURE, 0, SIGNATURE.length);
		writeChunk(result, "IHDR", header.toByteArray());
		writeChunk(result, "IDAT", deflate(raw));
		writeChunk(result, "IEND", new byte[0]);
		return result.toByteArray();
	}

	private static byte[] deflate(byte[] data) {
		final Deflater deflater = new Deflater();
		try {
			deflater.setInput(data);
			deflater.finish();
			final ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(64, data.length / 4));
			final byte[] buffer = new byte[8192];
			while (deflater.finished() == false) {
				final int n = deflater.deflate(buffer);
				out.write(buffer, 0, n);
			}
			return out.toByteArray();
		} finally {
			deflater.end();
		}
	}

	private static void writeChunk(ByteArrayOutputStream out, String type, byte[] data) {
		final byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
		writeInt(out, data.length);
		out.write(typeBytes, 0, typeBytes.length);
		out.write(data, 0, data.length);
		final CRC32 crc = new CRC32();
		crc.update(typeBytes);
		crc.update(data);
		writeInt(out, (int) crc.getValue());
	}

	private static void writeInt(ByteArrayOutputStream out, int value) {
		out.write(value >>> 24);
		out.write(value >>> 16);
		out.write(value >>> 8);
		out.write(value);
	}

}
