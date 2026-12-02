package com.supahsoftware.lootfilter;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.Point2D;

/**
 * Draws a label box's border with its animated effect, if any. See {@link LabelEffect}.
 */
final class EffectRenderer
{
	/** Glow rings just outside the box, innermost first. */
	private static final float[] GLOW_RINGS = {0.55f, 0.3f, 0.12f};

	private EffectRenderer()
	{
	}

	/**
	 * How strongly the background is drawn right now: the pulse dims it along with the border.
	 */
	static float backgroundStrength(LabelStyle style, long now)
	{
		return style.getEffect() == LabelEffect.PULSE
			? EffectMath.breathe(now, EffectMath.PULSE_PERIOD_MS, EffectMath.PULSE_MIN)
			: 1f;
	}

	/**
	 * Draws the border (if the style has one) and the effect. {@code paint} is the border's look:
	 * the text gradient, the border color, or the text color when there's no border.
	 */
	static void drawBorder(Graphics2D g, Rectangle box, LabelStyle style, Paint paint, long now)
	{
		Paint previousPaint = g.getPaint();
		g.setPaint(paint);
		boolean border = style.getBorder() != null;

		switch (style.getEffect())
		{
			case ANTS:
				drawAnts(g, box, now);
				break;
			case TRACER:
				if (border)
				{
					outline(g, box, 0);
				}
				drawTracer(g, box, now);
				break;
			case GLOW:
				drawGlow(g, box, now);
				if (border)
				{
					outline(g, box, 0);
				}
				break;
			case PULSE:
				withAlpha(g, EffectMath.breathe(now, EffectMath.PULSE_PERIOD_MS, EffectMath.PULSE_MIN), () -> outline(g, box, 0));
				break;
			default:
				if (border)
				{
					outline(g, box, 0);
				}
		}
		g.setPaint(previousPaint);
	}

	private static void drawAnts(Graphics2D g, Rectangle box, long now)
	{
		Stroke previous = g.getStroke();
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
			new float[]{EffectMath.ANT_DASH, EffectMath.ANT_GAP}, EffectMath.antPhase(now)));
		outline(g, box, 0);
		g.setStroke(previous);
	}

	/**
	 * A comet: pixels along the border behind the head, fading out over the tail.
	 */
	private static void drawTracer(Graphics2D g, Rectangle box, long now)
	{
		float perimeter = EffectMath.perimeter(box);
		if (perimeter <= 0)
		{
			return;
		}
		float head = EffectMath.tracerProgress(now) * perimeter;
		int tail = Math.max(4, Math.round(perimeter * EffectMath.TRACER_TAIL));

		for (int i = tail - 1; i >= 0; i--)
		{
			Point2D.Float p = EffectMath.pointOnBorder(box, head - i);
			float strength = 1f - i / (float) tail;
			int size = i < 3 ? 2 : 1;
			withAlpha(g, strength * strength, () -> g.fillRect(Math.round(p.x), Math.round(p.y), size, size));
		}
	}

	private static void drawGlow(Graphics2D g, Rectangle box, long now)
	{
		float breath = EffectMath.breathe(now, EffectMath.GLOW_PERIOD_MS, EffectMath.GLOW_MIN);
		for (int i = 0; i < GLOW_RINGS.length; i++)
		{
			int grow = i + 1;
			withAlpha(g, GLOW_RINGS[i] * breath, () -> outline(g, box, grow));
		}
	}

	/** The box outline, grown outwards by {@code grow} pixels on every side. */
	private static void outline(Graphics2D g, Rectangle box, int grow)
	{
		g.drawRect(box.x - grow, box.y - grow, box.width - 1 + grow * 2, box.height - 1 + grow * 2);
	}

	/**
	 * Runs a draw with its alpha scaled, on top of whatever transparency is already set.
	 */
	static void withAlpha(Graphics2D g, float alpha, Runnable draw)
	{
		Composite previous = g.getComposite();
		float base = previous instanceof AlphaComposite ? ((AlphaComposite) previous).getAlpha() : 1f;
		g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, base * alpha))));
		draw.run();
		g.setComposite(previous);
	}
}
