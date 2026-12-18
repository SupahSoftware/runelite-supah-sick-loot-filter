package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;

/**
 * Keeps one loot beam on every tile whose items a beam rule matched, in the label's text color.
 * {@link #update()} reconciles the beams with the scene once per game tick; everything runs on
 * the client thread.
 */
@Singleton
class LootBeams
{
	private final Client client;
	private final ClientThread clientThread;
	private final SupahSickLootFilterConfig config;
	private final FilterRuleService filterRuleService;
	private final GroundItemLookup groundItemLookup;

	private final Map<WorldPoint, LootBeam> beams = new HashMap<>();

	@Inject
	LootBeams(Client client, ClientThread clientThread, SupahSickLootFilterConfig config,
		FilterRuleService filterRuleService, GroundItemLookup groundItemLookup)
	{
		this.client = client;
		this.clientThread = clientThread;
		this.config = config;
		this.filterRuleService = filterRuleService;
		this.groundItemLookup = groundItemLookup;
	}

	void update()
	{
		Map<WorldPoint, Tile> wanted = new HashMap<>();
		Map<WorldPoint, Color> colors = new HashMap<>();
		int accountType = config.onlyTakeable() ? client.getVarbitValue(VarbitID.IRONMAN) : Takeability.NORMAL_ACCOUNT;

		Tile[][] tiles = client.getScene().getTiles()[client.getPlane()];
		for (int x = 0; x < Constants.SCENE_SIZE; x++)
		{
			for (int y = 0; y < Constants.SCENE_SIZE; y++)
			{
				Tile tile = tiles[x][y];
				if (tile == null || tile.getGroundItems() == null)
				{
					continue;
				}
				ItemFilterRule rule = beamRuleFor(tile.getGroundItems(), accountType);
				if (rule != null)
				{
					WorldPoint point = tile.getWorldLocation();
					wanted.put(point, tile);
					colors.put(point, filterRuleService.styleFor(rule).getTextColor());
				}
			}
		}

		for (Iterator<Map.Entry<WorldPoint, LootBeam>> it = beams.entrySet().iterator(); it.hasNext(); )
		{
			Map.Entry<WorldPoint, LootBeam> entry = it.next();
			if (!wanted.containsKey(entry.getKey()))
			{
				entry.getValue().remove();
				it.remove();
			}
		}
		for (Map.Entry<WorldPoint, Tile> entry : wanted.entrySet())
		{
			Color color = colors.get(entry.getKey());
			LootBeam beam = beams.get(entry.getKey());
			if (beam != null)
			{
				beam.setColor(color);
			}
			else
			{
				Tile tile = entry.getValue();
				beams.put(entry.getKey(), new LootBeam(client, clientThread, tile.getLocalLocation(), tile.getPlane(), color));
			}
		}
	}

	void clear()
	{
		beams.values().forEach(LootBeam::remove);
		beams.clear();
	}

	/**
	 * The rule that decides a tile's beam: of the items there that get one, the rule highest in
	 * the list wins.
	 */
	private ItemFilterRule beamRuleFor(List<TileItem> items, int accountType)
	{
		List<ItemFilterRule> rules = filterRuleService.getRules();
		ItemFilterRule best = null;
		for (ItemGroups.Group group : GroundItemLookup.groupsOn(items, accountType))
		{
			GroundItem item = groundItemLookup.lookup(group.getItemId(), group.getTotalQuantity());
			if (item == null)
			{
				continue;
			}
			ItemFilterRule rule = filterRuleService.findMatchingRule(item);
			if (ItemVisibility.hasLootBeam(rule, filterRuleService.getStyles(), group.isTakeable()))
			{
				best = RuleOrder.higherPriority(rules, best, rule);
			}
		}
		return best;
	}
}
