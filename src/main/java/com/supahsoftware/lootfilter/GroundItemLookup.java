package com.supahsoftware.lootfilter;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.Player;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.client.game.ItemManager;

/**
 * Builds {@link GroundItem}s from game data. Call on the client thread.
 */
@Singleton
class GroundItemLookup
{
	private final Client client;
	private final ItemManager itemManager;

	@Inject
	GroundItemLookup(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	/**
	 * Returns null for items without a usable name.
	 */
	GroundItem lookup(int itemId, int quantity)
	{
		String name = itemManager.getItemComposition(itemId).getName();
		if (name == null || name.equals("null"))
		{
			return null;
		}

		long unitPrice = itemManager.getItemPrice(itemManager.canonicalize(itemId));
		Player player = client.getLocalPlayer();
		int combatLevel = player != null ? player.getCombatLevel() : 0;
		return new GroundItem(name, quantity, unitPrice, combatLevel);
	}

	boolean isStackable(int itemId)
	{
		return itemManager.getItemComposition(itemId).isStackable();
	}

	/**
	 * A tile's items with separate piles of the same item merged, see {@link ItemGroups}.
	 */
	static List<ItemGroups.Group> groupsOn(List<TileItem> items, int accountType)
	{
		List<ItemGroups.Pile> piles = new ArrayList<>(items.size());
		for (TileItem item : items)
		{
			piles.add(new ItemGroups.Pile(item.getId(), item.getQuantity(), item.getDespawnTime(),
				Takeability.isTakeable(item.getOwnership(), accountType)));
		}
		return ItemGroups.group(piles);
	}

	/**
	 * Total quantity of an item across all its piles on a scene tile, or 1 if it can't be found.
	 * Matches what the grouped label is judged on.
	 */
	int totalQuantityAt(int itemId, int sceneX, int sceneY)
	{
		if (sceneX < 0 || sceneY < 0 || sceneX >= Constants.SCENE_SIZE || sceneY >= Constants.SCENE_SIZE)
		{
			return 1;
		}

		Tile tile = client.getScene().getTiles()[client.getPlane()][sceneX][sceneY];
		List<TileItem> items = tile != null ? tile.getGroundItems() : null;
		long total = 0;
		if (items != null)
		{
			for (TileItem item : items)
			{
				if (item.getId() == itemId)
				{
					total += item.getQuantity();
				}
			}
		}
		return total > 0 ? (int) Math.min(total, Integer.MAX_VALUE) : 1;
	}
}
