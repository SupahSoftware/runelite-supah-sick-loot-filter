package com.supahsoftware.lootfilter;

import java.awt.Rectangle;
import java.awt.geom.Point2D;

/**
 * Timing and geometry for the animated label effects. Times are in milliseconds.
 */
final class EffectMath
{
	/** Dash and gap length of the marching ants, in pixels. */
	static final float ANT_DASH = 4f;
	static final float ANT_GAP = 3f;
	/** How fast the ants march, in pixels per second. */
	static final float ANT_SPEED = 20f;

	/** One lap of the tracer around the box. */
	static final long TRACER_LAP_MS = 1800;
	/** The tracer's tail, as a share of the box's perimeter. */
	static final float TRACER_TAIL = 0.35f;
	/** The tracer's width at its head, tapering to {@link #TRACER_END_WIDTH} at the end of the tail. */
	static final float TRACER_HEAD_WIDTH = 3f;
	static final float TRACER_END_WIDTH = 0.6f;

	/** One full breath of the pulse and glow. */
	static final long PULSE_PERIOD_MS = 1400;
	static final float PULSE_MIN = 0.3f;
	static final long GLOW_PERIOD_MS = 2400;
	static final float GLOW_MIN = 0.6f;

	private EffectMath()
	{
	}

	/**
	 * Dash phase for the ants. It falls over time, which moves the dashes clockwise.
	 */
	static float antPhase(long now)
	{
		float cycle = ANT_DASH + ANT_GAP;
		float travelled = (now % 100_000L) * ANT_SPEED / 1000f;
		return cycle - (travelled % cycle);
	}

	/**
	 * Where the tracer's head is, as a share (0 to 1) of one lap.
	 */
	static float tracerProgress(long now)
	{
		return (now % TRACER_LAP_MS) / (float) TRACER_LAP_MS;
	}

	/**
	 * How wide the tracer is at a point along it, from 0 (the end of the tail) to 1 (the head).
	 */
	static float tracerWidth(float alongTail)
	{
		float t = Math.max(0f, Math.min(1f, alongTail));
		return TRACER_END_WIDTH + (TRACER_HEAD_WIDTH - TRACER_END_WIDTH) * t;
	}

	/**
	 * A smooth breath between {@code min} and 1, starting at 1.
	 */
	static float breathe(long now, long periodMs, float min)
	{
		double angle = 2 * Math.PI * (now % periodMs) / periodMs;
		float wave = (float) ((Math.cos(angle) + 1) / 2);
		return min + (1 - min) * wave;
	}

	/**
	 * Distance around the border of a box drawn with drawRect(x, y, w - 1, h - 1).
	 */
	static float perimeter(Rectangle box)
	{
		return 2f * (Math.max(0, box.width - 1) + Math.max(0, box.height - 1));
	}

	/**
	 * The point a given distance clockwise around the border from the top left corner. Distances
	 * wrap, so negative ones count back from the top left corner.
	 */
	static Point2D.Float pointOnBorder(Rectangle box, float distance)
	{
		float w = Math.max(0, box.width - 1);
		float h = Math.max(0, box.height - 1);
		float total = 2 * (w + h);
		if (total <= 0)
		{
			return new Point2D.Float(box.x, box.y);
		}

		float d = distance % total;
		if (d < 0)
		{
			d += total;
		}

		if (d < w)
		{
			return new Point2D.Float(box.x + d, box.y);
		}
		d -= w;
		if (d < h)
		{
			return new Point2D.Float(box.x + w, box.y + d);
		}
		d -= h;
		if (d < w)
		{
			return new Point2D.Float(box.x + w - d, box.y + h);
		}
		d -= w;
		return new Point2D.Float(box.x, box.y + h - d);
	}
}
