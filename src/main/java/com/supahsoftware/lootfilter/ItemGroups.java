package com.supahsoftware.lootfilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Value;

/**
 * Merges separate piles of the same item on one tile into a single group, so five Trout get one
 * label instead of five. Piles you can take and piles you can't are kept apart.
 */
final class ItemGroups
{
	private ItemGroups()
	{
	}

	@Value
	static class Pile
	{
		int itemId;
		int quantity;
		/** Game tick the pile despawns on, 0 or less if it never does. */
		int despawnTick;
		boolean takeable;
	}

	@Value
	static class Group
	{
		int itemId;
		boolean takeable;
		int totalQuantity;
		int pileCount;
		/** The earliest despawn tick of its piles, 0 if none of them despawn. */
		int soonestDespawnTick;
	}

	/**
	 * Groups piles in the order each item first appears.
	 */
	static List<Group> group(List<Pile> piles)
	{
		Map<List<Object>, Builder> builders = new LinkedHashMap<>();
		for (Pile pile : piles)
		{
			List<Object> key = Arrays.asList(pile.getItemId(), pile.isTakeable());
			builders.computeIfAbsent(key, k -> new Builder(pile.getItemId(), pile.isTakeable())).add(pile);
		}

		List<Group> groups = new ArrayList<>(builders.size());
		for (Builder builder : builders.values())
		{
			groups.add(builder.build());
		}
		return groups;
	}

	/**
	 * What a group's label says. Stackable items show the summed quantity, e.g. "Coins (300)";
	 * other items show how many piles there are, e.g. "Trout x5". A single item is just its name.
	 */
	static String labelText(String name, int totalQuantity, int pileCount, boolean stackable)
	{
		if (stackable)
		{
			return totalQuantity > 1 ? name + " (" + totalQuantity + ")" : name;
		}
		return pileCount > 1 ? name + " x" + pileCount : name;
	}

	private static final class Builder
	{
		private final int itemId;
		private final boolean takeable;
		private long quantity;
		private int piles;
		private int soonest;

		Builder(int itemId, boolean takeable)
		{
			this.itemId = itemId;
			this.takeable = takeable;
		}

		void add(Pile pile)
		{
			quantity += pile.getQuantity();
			piles++;
			int tick = pile.getDespawnTick();
			if (tick > 0 && (soonest <= 0 || tick < soonest))
			{
				soonest = tick;
			}
		}

		Group build()
		{
			return new Group(itemId, takeable, (int) Math.min(quantity, Integer.MAX_VALUE), piles, soonest);
		}
	}
}
