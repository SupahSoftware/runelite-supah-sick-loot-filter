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
		Rectangle box = LabelRenderer.drawLabel(g, 40, 30, "Dragon bones", style, LabelPadding.DEFAULT);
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

	@Test
	public void hoveredLabelIsShadedAndOthersAreNot()
	{
		LabelStyle plain = new LabelStyle(Color.WHITE, null, null, null);
		BufferedImage hovered = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		BufferedImage idle = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);

		Graphics2D g = hovered.createGraphics();
		Rectangle box = LabelRenderer.drawLabel(g, 40, 30, "Shrimps", plain, LabelPadding.DEFAULT, new java.awt.Point(41, 30 - 2));
		g.dispose();
		g = idle.createGraphics();
		LabelRenderer.drawLabel(g, 40, 30, "Shrimps", plain, LabelPadding.DEFAULT, new java.awt.Point(0, 0));
		g.dispose();

		// A corner of the box: inside the padding, so no text is drawn there
		int x = box.x + 1;
		int y = box.y + 1;
		assertEquals(LabelStyle.HOVER_DARKEN.getAlpha(), (hovered.getRGB(x, y) >>> 24) & 0xFF);
		assertEquals(0, (idle.getRGB(x, y) >>> 24) & 0xFF);
	}
}
