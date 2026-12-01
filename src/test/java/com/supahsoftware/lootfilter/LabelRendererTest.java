package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class LabelRendererTest
{
	private static int pixel(BufferedImage image, int x, int y)
	{
		return image.getRGB(x, y) & 0xFFFFFF;
	}

	private static Rectangle draw(BufferedImage image, LabelStyle style)
	{
		Graphics2D g = image.createGraphics();
		Rectangle box = LabelRenderer.drawLabel(g, 40, 30, "Dragon bones", style, LabelLayout.DEFAULT_PADDING);
		g.dispose();
		return box;
	}

	@Test
	public void borderFollowsTheTextGradient()
	{
		BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = draw(image, new LabelStyle(Color.RED, Color.BLUE, Color.GREEN, null));

		int midY = box.y + box.height / 2;
		assertEquals(0xFF0000, pixel(image, box.x, midY));
		assertEquals(0x0000FF, pixel(image, box.x + box.width - 1, midY));
	}

	@Test
	public void borderUsesItsOwnColorWithoutAGradient()
	{
		BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = draw(image, new LabelStyle(Color.RED, null, Color.GREEN, null));

		int midY = box.y + box.height / 2;
		assertEquals(0x00FF00, pixel(image, box.x, midY));
		assertEquals(0x00FF00, pixel(image, box.x + box.width - 1, midY));
	}
}
