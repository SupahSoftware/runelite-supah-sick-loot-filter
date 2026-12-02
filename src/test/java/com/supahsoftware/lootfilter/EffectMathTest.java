package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;
import java.awt.geom.Point2D;
import org.junit.Test;

public class EffectMathTest
{
	private static final float EPSILON = 0.001f;
	/** Drawn as drawRect(10, 20, 10, 5), so the border is 10 wide and 5 tall: 30 around. */
	private static final Rectangle BOX = new Rectangle(10, 20, 11, 6);

	private static void assertPoint(float x, float y, Point2D.Float p)
	{
		assertEquals(x, p.x, EPSILON);
		assertEquals(y, p.y, EPSILON);
	}

	@Test
	public void perimeterFollowsTheDrawnBorder()
	{
		assertEquals(30f, EffectMath.perimeter(BOX), EPSILON);
		assertEquals(0f, EffectMath.perimeter(new Rectangle(0, 0, 0, 0)), EPSILON);
	}

	@Test
	public void pointsGoClockwiseFromTheTopLeft()
	{
		assertPoint(10, 20, EffectMath.pointOnBorder(BOX, 0));
		assertPoint(15, 20, EffectMath.pointOnBorder(BOX, 5));
		assertPoint(20, 20, EffectMath.pointOnBorder(BOX, 10));
		assertPoint(20, 23, EffectMath.pointOnBorder(BOX, 13));
		assertPoint(16, 25, EffectMath.pointOnBorder(BOX, 19));
		assertPoint(10, 23, EffectMath.pointOnBorder(BOX, 27));
	}

	@Test
	public void distancesWrapBothWays()
	{
		assertPoint(15, 20, EffectMath.pointOnBorder(BOX, 35));
		assertPoint(10, 23, EffectMath.pointOnBorder(BOX, -3));
	}

	@Test
	public void emptyBoxDoesNotBlowUp()
	{
		assertPoint(3, 4, EffectMath.pointOnBorder(new Rectangle(3, 4, 0, 0), 12));
	}

	@Test
	public void tracerLapsOnce()
	{
		assertEquals(0f, EffectMath.tracerProgress(0), EPSILON);
		assertEquals(0.5f, EffectMath.tracerProgress(EffectMath.TRACER_LAP_MS / 2), EPSILON);
		assertEquals(0f, EffectMath.tracerProgress(EffectMath.TRACER_LAP_MS), EPSILON);
	}

	@Test
	public void tracerTapersFromHeadToTail()
	{
		assertEquals(EffectMath.TRACER_HEAD_WIDTH, EffectMath.tracerWidth(1f), EPSILON);
		assertEquals(EffectMath.TRACER_END_WIDTH, EffectMath.tracerWidth(0f), EPSILON);
		assertTrue(EffectMath.tracerWidth(0.5f) < EffectMath.tracerWidth(0.6f));
		assertEquals(EffectMath.TRACER_HEAD_WIDTH, EffectMath.tracerWidth(7f), EPSILON);
	}

	@Test
	public void breathingStaysInRange()
	{
		long period = 1000;
		assertEquals(1f, EffectMath.breathe(0, period, 0.3f), EPSILON);
		assertEquals(0.3f, EffectMath.breathe(500, period, 0.3f), EPSILON);
		for (long t = 0; t < 2000; t += 37)
		{
			float b = EffectMath.breathe(t, period, 0.3f);
			assertTrue(b >= 0.3f - EPSILON && b <= 1f + EPSILON);
		}
	}

	@Test
	public void antsMarchAndRepeat()
	{
		float cycle = EffectMath.ANT_DASH + EffectMath.ANT_GAP;
		long cycleMs = (long) (cycle * 1000 / EffectMath.ANT_SPEED);
		assertNotEquals(EffectMath.antPhase(0), EffectMath.antPhase(100), EPSILON);
		assertEquals(EffectMath.antPhase(0) % cycle, EffectMath.antPhase(cycleMs) % cycle, 0.01f);
		for (long t = 0; t < 5000; t += 41)
		{
			float phase = EffectMath.antPhase(t);
			assertTrue(phase > 0 && phase <= cycle);
		}
	}
}
