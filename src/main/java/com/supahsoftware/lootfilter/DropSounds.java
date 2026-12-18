package com.supahsoftware.lootfilter;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.gameval.VarbitID;

/**
 * Plays the drop sound of the style a new ground item ends up with. Drops are collected as they
 * appear and judged once per game tick, when their tile is complete, so a pile of loot plays one
 * sound: that of the rule highest in the list. Everything runs on the client thread.
 */
@Singleton
class DropSounds
{
	private final Client client;
	private final SupahSickLootFilterConfig config;
	private final FilterRuleService filterRuleService;
	private final GroundItemLookup groundItemLookup;
	private final SoundLibrary soundLibrary;

	private final DropTracker tracker = new DropTracker();
	private final List<Drop> newDrops = new ArrayList<>();

	@Value
	private static class Drop
	{
		Tile tile;
		int itemId;
		int ownership;
	}

	@Inject
	DropSounds(Client client, SupahSickLootFilterConfig config, FilterRuleService filterRuleService,
		GroundItemLookup groundItemLookup, SoundLibrary soundLibrary)
	{
		this.client = client;
		this.config = config;
		this.filterRuleService = filterRuleService;
		this.groundItemLookup = groundItemLookup;
		this.soundLibrary = soundLibrary;
	}

	void itemSpawned(Tile tile, TileItem item)
	{
		if (tracker.add(tile.getWorldLocation(), item.getId(), item.getDespawnTime()))
		{
			newDrops.add(new Drop(tile, item.getId(), item.getOwnership()));
		}
	}

	/** Stackable drops can land on an existing pile, which only makes it bigger. */
	void quantityChanged(Tile tile, TileItem item, int oldQuantity, int newQuantity)
	{
		tracker.add(tile.getWorldLocation(), item.getId(), item.getDespawnTime());
		if (newQuantity > oldQuantity)
		{
			newDrops.add(new Drop(tile, item.getId(), item.getOwnership()));
		}
	}

	void update()
	{
		tracker.prune(client.getTickCount());
		if (newDrops.isEmpty())
		{
			return;
		}

		int accountType = config.onlyTakeable() ? client.getVarbitValue(VarbitID.IRONMAN) : Takeability.NORMAL_ACCOUNT;
		ItemFilterRule best = null;
		for (Drop drop : newDrops)
		{
			best = RuleOrder.higherPriority(filterRuleService.getRules(), best, soundRuleFor(drop, accountType));
		}
		newDrops.clear();
		if (best != null)
		{
			soundLibrary.play(ItemVisibility.dropSound(best, filterRuleService.getStyles(), true));
		}
	}

	/** Forgets drops waiting for the next tick. */
	void skipNewDrops()
	{
		newDrops.clear();
	}

	void clear()
	{
		newDrops.clear();
		tracker.clear();
	}

	/**
	 * The rule a drop matched, judged on its whole pile like its label is. Null if it's silent.
	 */
	private ItemFilterRule soundRuleFor(Drop drop, int accountType)
	{
		List<TileItem> items = drop.getTile().getGroundItems();
		if (items == null)
		{
			return null;
		}
		boolean takeable = Takeability.isTakeable(drop.getOwnership(), accountType);
		for (ItemGroups.Group group : GroundItemLookup.groupsOn(items, accountType))
		{
			if (group.getItemId() != drop.getItemId() || group.isTakeable() != takeable)
			{
				continue;
			}
			GroundItem item = groundItemLookup.lookup(group.getItemId(), group.getTotalQuantity());
			ItemFilterRule rule = item != null ? filterRuleService.findMatchingRule(item) : null;
			return ItemVisibility.dropSound(rule, filterRuleService.getStyles(), takeable) != null ? rule : null;
		}
		return null;
	}
}
