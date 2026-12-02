package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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

	private static Rectangle drawAt(BufferedImage image, LabelStyle style, long now)
	{
		Graphics2D g = image.createGraphics();
		Rectangle box = LabelRenderer.drawLabel(g, 40, 30, "Dragon bones", style, LabelPadding.DEFAULT, now);
		g.dispose();
		return box;
	}

	private static LabelStyle withEffect(LabelEffect effect, Color border)
	{
		return new LabelStyle(Color.RED, null, border, null, effect);
	}

	private static int alpha(BufferedImage image, int x, int y)
	{
		return image.getRGB(x, y) >>> 24;
	}

	@Test
	public void marchingAntsLeaveGapsInTheTopEdge()
	{
		BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(image, withEffect(LabelEffect.ANTS, Color.GREEN), 0);

		int lit = 0;
		for (int x = box.x; x < box.x + box.width; x++)
		{
			if (pixel(image, x, box.y) == 0x00FF00)
			{
				lit++;
			}
		}
		assertTrue(lit > 0);
		assertTrue(lit < box.width - 2);
	}

	@Test
	public void antsWithoutABorderUseTheTextColor()
	{
		BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(image, withEffect(LabelEffect.ANTS, null), 0);
		boolean found = false;
		for (int x = box.x; x < box.x + box.width; x++)
		{
			found |= pixel(image, x, box.y) == 0xFF0000;
		}
		assertTrue(found);
	}

	@Test
	public void glowDrawsOutsideTheBox()
	{
		BufferedImage plain = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(plain, withEffect(LabelEffect.NONE, Color.GREEN), 0);
		assertEquals(0, alpha(plain, box.x - 1, box.y + box.height / 2));

		BufferedImage glowing = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		drawAt(glowing, withEffect(LabelEffect.GLOW, Color.GREEN), 0);
		int midY = box.y + box.height / 2;
		assertTrue(alpha(glowing, box.x - 1, midY) > alpha(glowing, box.x - 3, midY));
		assertTrue(alpha(glowing, box.x - 3, midY) > 0);
		assertEquals(0, alpha(glowing, box.x - 4, midY));
	}

	@Test
	public void pulseDimsTheBorderHalfwayThrough()
	{
		BufferedImage bright = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(bright, withEffect(LabelEffect.PULSE, Color.GREEN), 0);
		BufferedImage dim = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		drawAt(dim, withEffect(LabelEffect.PULSE, Color.GREEN), EffectMath.PULSE_PERIOD_MS / 2);

		int midY = box.y + box.height / 2;
		assertEquals(255, alpha(bright, box.x, midY));
		assertTrue(alpha(dim, box.x, midY) < 100);
	}

	@Test
	public void tracerHeadStartsAtTheTopLeftAndMoves()
	{
		BufferedImage start = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(start, withEffect(LabelEffect.TRACER, null), 0);
		assertEquals(255, alpha(start, box.x, box.y));
		// Without a border, the far side of the box is untouched while the head is at the start
		assertEquals(0, alpha(start, box.x + box.width - 1, box.y + box.height / 2));

		BufferedImage later = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		drawAt(later, withEffect(LabelEffect.TRACER, null), EffectMath.TRACER_LAP_MS / 2);
		assertTrue(alpha(later, box.x, box.y) < 255);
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
