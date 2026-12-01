package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.api.TileItem;
import org.junit.Test;

public class TakeabilityTest
{
	private static final int IRONMAN = 1;
	private static final int GROUP_IRONMAN = 4;

	@Test
	public void normalAccountsCanTakeAnything()
	{
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_OTHER, Takeability.NORMAL_ACCOUNT));
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_SELF, Takeability.NORMAL_ACCOUNT));
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_NONE, Takeability.NORMAL_ACCOUNT));
	}

	@Test
	public void ironmenCantTakeOtherPlayersItems()
	{
		assertFalse(Takeability.isTakeable(TileItem.OWNERSHIP_OTHER, IRONMAN));
		assertFalse(Takeability.isTakeable(TileItem.OWNERSHIP_OTHER, GROUP_IRONMAN));
	}

	@Test
	public void ironmenCanTakeTheirOwnGroupAndWorldItems()
	{
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_SELF, IRONMAN));
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_NONE, IRONMAN));
		assertTrue(Takeability.isTakeable(TileItem.OWNERSHIP_GROUP, GROUP_IRONMAN));
	}
}
