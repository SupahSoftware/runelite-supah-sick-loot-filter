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

	@Test
	public void menuRowFillsTheRowAndHighlightsTheOptionOnHover()
	{
		Rectangle row = new Rectangle(10, 10, 180, 15);
		LabelStyle style = new LabelStyle(Color.RED, null, Color.GREEN, Color.BLUE);
		for (boolean hovered : new boolean[]{false, true})
		{
			BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = image.createGraphics();
			LabelRenderer.drawMenuRow(g, row, 11, 22, "Take", "Dragon bones", style, hovered, 0);
			g.dispose();

			assertEquals(0x00FF00, pixel(image, row.x, row.y));
			assertEquals(0x0000FF, pixel(image, row.x + row.width - 3, row.y + 3));
			assertEquals(0, image.getRGB(row.x + row.width, row.y));
			assertEquals(hovered, contains(image, 0xFFFF00));
			assertEquals(!hovered, contains(image, 0xFFFFFF));
			assertTrue(contains(image, 0xFF0000));
		}
	}

	private static boolean contains(BufferedImage image, int rgb)
	{
		for (int x = 0; x < image.getWidth(); x++)
		{
			for (int y = 0; y < image.getHeight(); y++)
			{
				if (pixel(image, x, y) == rgb)
				{
					return true;
				}
			}
		}
		return false;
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
	public void tracerIsWideAtTheHeadAndTapersDownTheTail()
	{
		// Find where the head sits halfway along the top edge, and time a frame for it
		BufferedImage probe = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Rectangle box = drawAt(probe, withEffect(LabelEffect.NONE, null), 0);
		float perimeter = EffectMath.perimeter(box);
		int headX = box.x + (box.width - 1) / 2;
		long now = (long) ((headX - box.x) / perimeter * EffectMath.TRACER_LAP_MS);

		BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		drawAt(image, withEffect(LabelEffect.TRACER, null), now);

		// Three pixels thick at the head: just outside, on and just inside the top edge
		assertTrue(alpha(image, headX - 1, box.y - 1) > 100);
		assertTrue(alpha(image, headX - 1, box.y) > 200);
		assertTrue(alpha(image, headX - 1, box.y + 1) > 100);

		// Far down the tail it's thin and faint
		int tailX = headX - Math.round(perimeter * EffectMath.TRACER_TAIL) + 3;
		assertTrue(alpha(image, tailX, box.y) < 60);
		assertEquals(0, alpha(image, tailX, box.y - 1));

		// Without a border, the far side of the box is untouched
		assertEquals(0, alpha(image, box.x + box.width - 1, box.y + box.height - 1));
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
