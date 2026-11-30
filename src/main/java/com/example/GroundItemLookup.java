package com.example;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.Player;
import net.runelite.client.game.ItemManager;

/**
 * Builds {@link GroundItem}s from game data. Call on the client thread.
 */
@Singleton
public class GroundItemLookup
{
	private final Client client;
	private final ItemManager itemManager;

	@Inject
	public GroundItemLookup(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	/**
	 * Returns null for items without a usable name.
	 */
	public GroundItem lookup(int itemId, int quantity)
	{
		ItemComposition composition = itemManager.getItemComposition(itemId);
		String name = composition.getName();
		if (name == null || name.equals("null"))
		{
			return null;
		}

		long unitPrice = itemManager.getItemPrice(itemManager.canonicalize(itemId));
		Player player = client.getLocalPlayer();
		int combatLevel = player != null ? player.getCombatLevel() : 0;
		return new GroundItem(name, quantity, unitPrice, combatLevel);
	}
}
