package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AltTapsTest
{
	private final AltTaps taps = new AltTaps();

	private void tap(long at)
	{
		taps.press(at);
		taps.release(at + 50);
	}

	@Test
	public void doubleTapHides()
	{
		tap(0);
		taps.press(200);
		assertTrue(taps.isHidden());
	}

	@Test
	public void singleTapDoesNothing()
	{
		tap(0);
		assertFalse(taps.isHidden());
	}

	@Test
	public void slowSecondTapDoesNothing()
	{
		tap(0);
		tap(50 + AltTaps.DOUBLE_TAP_WINDOW_MS + 1);
		assertFalse(taps.isHidden());
	}

	@Test
	public void holdingAltIsNotATap()
	{
		taps.press(0);
		taps.release(AltTaps.TAP_MAX_MS + 1);
		taps.press(AltTaps.TAP_MAX_MS + 100);
		assertFalse(taps.isHidden());
	}

	@Test
	public void keyRepeatWhileHeldIsIgnored()
	{
		taps.press(0);
		taps.press(30);
		taps.press(60);
		assertFalse(taps.isHidden());
	}

	@Test
	public void anyPressBringsLabelsBack()
	{
		tap(0);
		tap(200);
		assertTrue(taps.isHidden());

		taps.press(5_000);
		assertFalse(taps.isHidden());
	}

	@Test
	public void thePressThatShowsLabelsDoesNotStartADoubleTap()
	{
		tap(0);
		tap(200);
		tap(5_000);
		taps.press(5_150);
		assertFalse(taps.isHidden());
	}

	@Test
	public void releasingTheHidingPressKeepsLabelsHidden()
	{
		tap(0);
		taps.press(200);
		taps.release(2_000);
		assertTrue(taps.isHidden());
	}

	@Test
	public void resetForgetsAHalfDoneDoubleTapButKeepsLabelsHidden()
	{
		tap(0);
		taps.reset();
		taps.press(200);
		assertFalse(taps.isHidden());

		taps.release(250);
		taps.press(400);
		assertTrue(taps.isHidden());
		taps.reset();
		assertTrue(taps.isHidden());
	}
}
