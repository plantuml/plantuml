package net.sourceforge.plantuml.klimt.awt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

/**
 * PngEncoderLossless embeds the raster images in the SVG of the browser engine:
 * javax.imageio must read back exactly the same pixels, the color of the
 * transparent and translucent pixels included.
 */
class PngEncoderLosslessTest {

	@Test
	void rgbaPixelsAreKeptExactly() throws IOException {
		final int width = 37;
		final int height = 23;
		final int[] argb = new int[width * height];
		final Random random = new Random(42);
		for (int i = 0; i < argb.length; i++)
			argb[i] = random.nextInt();
		// the colors that a canvas would lose
		argb[0] = 0x00FFFFFF;
		argb[1] = 0x01FEDCBA;
		argb[2] = 0xD12D2D2D;

		final BufferedImage image = decode(PngEncoderLossless.encode(argb, width, height, false));
		assertEquals(width, image.getWidth());
		assertEquals(height, image.getHeight());
		for (int y = 0; y < height; y++)
			for (int x = 0; x < width; x++)
				assertEquals(argb[y * width + x], image.getRGB(x, y), "pixel " + x + "," + y);
	}

	@Test
	void opaqueImageIgnoresAlpha() throws IOException {
		final int[] argb = { 0x00123456, 0x80ABCDEF, 0xFF000000, 0x7FFFFFFF };
		final BufferedImage image = decode(PngEncoderLossless.encode(argb, 2, 2, true));
		assertEquals(0xFF123456, image.getRGB(0, 0));
		assertEquals(0xFFABCDEF, image.getRGB(1, 0));
		assertEquals(0xFF000000, image.getRGB(0, 1));
		assertEquals(0xFFFFFFFF, image.getRGB(1, 1));
	}

	private static BufferedImage decode(byte[] png) throws IOException {
		return ImageIO.read(new ByteArrayInputStream(png));
	}

}
