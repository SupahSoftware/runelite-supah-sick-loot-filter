package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class DropTrackerTest
{
	private static final WorldPoint HERE = new WorldPoint(3200, 3200, 0);
	private static final WorldPoint THERE = new WorldPoint(3201, 3200, 0);

	private final DropTracker tracker = new DropTracker();

	@Test
	public void theSameItemIsOnlyNewOnce()
	{
		assertTrue(tracker.add(HERE, 526, 300));
		assertFalse(tracker.add(HERE, 526, 300));
		assertFalse(tracker.add(HERE, 526, 301));
		assertFalse(tracker.add(HERE, 526, 299));
	}

	@Test
	public void otherTilesItemsAndLaterDropsAreNew()
	{
		assertTrue(tracker.add(HERE, 526, 300));
		assertTrue(tracker.add(THERE, 526, 300));
		assertTrue(tracker.add(HERE, 995, 300));
		assertTrue(tracker.add(HERE, 526, 310));
		// Both piles of bones come back after a reload
		assertFalse(tracker.add(HERE, 526, 300));
		assertFalse(tracker.add(HERE, 526, 310));
	}

	@Test
	public void itemsThatNeverDespawnAreRemembered()
	{
		assertTrue(tracker.add(HERE, 526, 0));
		tracker.prune(10_000);
		assertFalse(tracker.add(HERE, 526, -1));
	}

	@Test
	public void pruneOnlyForgetsDespawnedItems()
	{
		tracker.add(HERE, 526, 300);
		tracker.add(THERE, 526, 400);
		tracker.prune(350);
		assertTrue(tracker.add(HERE, 526, 300));
		assertFalse(tracker.add(THERE, 526, 400));
	}

	@Test
	public void clearForgetsEverything()
	{
		tracker.add(HERE, 526, 300);
		tracker.clear();
		assertTrue(tracker.add(HERE, 526, 300));
	}
}
