package net.sourceforge.plantuml.gantt.draw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.klimt.color.ColorMapper;
import net.sourceforge.plantuml.klimt.color.HColors;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.drawing.g2d.UGraphicG2d;
import net.sourceforge.plantuml.sequencediagram.graphic.Segment;

class RectangleTaskTest {

	@Test
	void completionCountsOnlyWorkingSegments() {
		// Three segments of widths 30, 60 and 30, separated by two pauses.
		for (int percent : new int[] { 0, 10, 25, 50, 75, 90, 100 }) {
			BufferedImage image = render(percent, new Segment(30, 40), new Segment(100, 110));
			for (int worked = 3; worked < 120; worked += 6) {
				int x = worked + (worked >= 30 ? 10 : 0) + (worked >= 90 ? 10 : 0);
				Color expected = worked < 120 * percent / 100 ? Color.RED : Color.WHITE;
				assertEquals(expected.getRGB(), image.getRGB(x, 10), percent + "% at x=" + x);
			}
			// The outer corners and the pauses must stay clear of both fills.
			assertEquals(Color.GREEN.getRGB(), image.getRGB(0, 0));
			assertEquals(Color.GREEN.getRGB(), image.getRGB(139, 0));
			assertEquals(Color.GREEN.getRGB(), image.getRGB(35, 10));
			assertEquals(Color.GREEN.getRGB(), image.getRGB(105, 10));
		}
	}

	@Test
	void completionCanEndInsideTheLastRoundedSegment() {
		BufferedImage image = render(50, new Segment(30, 50));
		assertEquals(Color.RED.getRGB(), image.getRGB(75, 10));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(85, 10));
	}

	private BufferedImage render(int percent, Segment... pauses) {
		BufferedImage image = new BufferedImage(141, 21, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setColor(Color.GREEN);
			graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
			UGraphic ug = new UGraphicG2d(HColors.WHITE, ColorMapper.IDENTITY, FileFormat.PNG.getDefaultStringBounder(),
					graphics, 1, FileFormat.PNG);
			RectangleTask task = new RectangleTask(0, 140, 12, percent, Arrays.asList(pauses));
			task.draw(ug.apply(HColors.BLACK).apply(HColors.RED.bg()), 20, HColors.WHITE, false, false);
			return image;
		} finally {
			graphics.dispose();
		}
	}
}
