package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class ItemGroupsTest
{
	private static final int TROUT = 333;
	private static final int COINS = 995;

	private static ItemGroups.Pile pile(int id, int quantity, int despawnTick)
	{
		return new ItemGroups.Pile(id, quantity, despawnTick, true);
	}

	@Test
	public void separatePilesOfOneItemBecomeOneGroup()
	{
		List<ItemGroups.Group> groups = ItemGroups.group(Arrays.asList(
			pile(TROUT, 1, 300), pile(TROUT, 1, 200), pile(TROUT, 1, 250)));

		assertEquals(1, groups.size());
		ItemGroups.Group trout = groups.get(0);
		assertEquals(3, trout.getPileCount());
		assertEquals(3, trout.getTotalQuantity());
		assertEquals(200, trout.getSoonestDespawnTick());
	}

	@Test
	public void differentItemsStayApartInFirstSeenOrder()
	{
		List<ItemGroups.Group> groups = ItemGroups.group(Arrays.asList(
			pile(COINS, 100, 0), pile(TROUT, 1, 0), pile(COINS, 200, 0)));

		assertEquals(2, groups.size());
		assertEquals(COINS, groups.get(0).getItemId());
		assertEquals(300, groups.get(0).getTotalQuantity());
		assertEquals(TROUT, groups.get(1).getItemId());
	}

	@Test
	public void takeableAndUntakeablePilesStayApart()
	{
		List<ItemGroups.Group> groups = ItemGroups.group(Arrays.asList(
			new ItemGroups.Pile(TROUT, 1, 0, true), new ItemGroups.Pile(TROUT, 1, 0, false)));

		assertEquals(2, groups.size());
		assertTrue(groups.get(0).isTakeable());
		assertFalse(groups.get(1).isTakeable());
	}

	@Test
	public void soonestDespawnSkipsPilesThatNeverDespawn()
	{
		ItemGroups.Group mixed = ItemGroups.group(Arrays.asList(pile(TROUT, 1, 0), pile(TROUT, 1, 400))).get(0);
		assertEquals(400, mixed.getSoonestDespawnTick());

		ItemGroups.Group spawns = ItemGroups.group(Arrays.asList(pile(TROUT, 1, 0), pile(TROUT, 1, -1))).get(0);
		assertEquals(0, spawns.getSoonestDespawnTick());
	}

	@Test
	public void hugeTotalsDoNotOverflow()
	{
		ItemGroups.Group coins = ItemGroups.group(Arrays.asList(
			pile(COINS, Integer.MAX_VALUE, 0), pile(COINS, Integer.MAX_VALUE, 0))).get(0);
		assertEquals(Integer.MAX_VALUE, coins.getTotalQuantity());
	}

	@Test
	public void labels()
	{
		assertEquals("Trout x5", ItemGroups.labelText("Trout", 5, 5, false));
		assertEquals("Trout", ItemGroups.labelText("Trout", 1, 1, false));
		assertEquals("Coins (300)", ItemGroups.labelText("Coins", 300, 3, true));
		assertEquals("Coins (100)", ItemGroups.labelText("Coins", 100, 1, true));
		assertEquals("Coins", ItemGroups.labelText("Coins", 1, 1, true));
	}
}
