package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DespawnTimerTest
{
	@Test
	public void ticksBecomeWholeSecondsRoundedUp()
	{
		assertEquals(60, DespawnTimer.secondsLeft(1100, 1000));
		assertEquals(1, DespawnTimer.secondsLeft(1001, 1000));
		assertEquals(2, DespawnTimer.secondsLeft(1002, 1000));
		assertEquals(36, DespawnTimer.secondsLeft(1059, 999));
	}

	@Test
	public void noTimerForWorldSpawnsOrExpiredItems()
	{
		assertEquals(-1, DespawnTimer.secondsLeft(0, 1000));
		assertEquals(-1, DespawnTimer.secondsLeft(-1, 1000));
		assertEquals(-1, DespawnTimer.secondsLeft(1000, 1000));
		assertEquals(-1, DespawnTimer.secondsLeft(990, 1000));
	}

	@Test
	public void labelIsSecondsWithAnS()
	{
		assertEquals("35s", DespawnTimer.label(35));
	}
}
