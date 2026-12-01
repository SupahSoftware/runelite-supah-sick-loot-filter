package com.supahsoftware.lootfilter;

import net.runelite.api.TileItem;

/**
 * Whether you could pick an item up, matching the Ground Items plugin's "Takeable" filter:
 * ironmen (all kinds) can't take items that belong to another player. Group ironmen's
 * group drops count as their own.
 */
public final class Takeability
{
	/** Value of the account type varbit for a regular (non-ironman) account. */
	public static final int NORMAL_ACCOUNT = 0;

	private Takeability()
	{
	}

	public static boolean isTakeable(int ownership, int accountType)
	{
		return ownership != TileItem.OWNERSHIP_OTHER || accountType == NORMAL_ACCOUNT;
	}
}
