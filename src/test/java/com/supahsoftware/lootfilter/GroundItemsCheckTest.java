package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GroundItemsCheckTest
{
	@Test
	public void warnsOnlyWhenBothAreOn()
	{
		assertTrue(GroundItemsCheck.shouldWarn(true, true));
		assertFalse(GroundItemsCheck.shouldWarn(true, false));
		assertFalse(GroundItemsCheck.shouldWarn(false, true));
		assertFalse(GroundItemsCheck.shouldWarn(false, false));
	}

	@Test
	public void recognizesGroundItemsToggleConfigKey()
	{
		assertTrue(GroundItemsCheck.isGroundItemsToggle("runelite", "grounditemsplugin"));
		assertFalse(GroundItemsCheck.isGroundItemsToggle("runelite", "xptrackerplugin"));
		assertFalse(GroundItemsCheck.isGroundItemsToggle("grounditems", "grounditemsplugin"));
	}
}
