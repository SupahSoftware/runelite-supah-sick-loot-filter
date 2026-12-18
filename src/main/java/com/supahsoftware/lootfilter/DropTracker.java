package com.supahsoftware.lootfilter;

import java.util.HashSet;
import java.util.Set;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/**
 * Tells a fresh drop from one that was already there. The game reports every ground item again
 * when the scene reloads or you walk back into range, and those shouldn't play their sound twice.
 */
class DropTracker
{
	/** The despawn tick of one item can come back slightly off after a reload. */
	private static final int TICK_TOLERANCE = 1;

	@Value
	private static class Drop
	{
		WorldPoint location;
		int itemId;
		int despawnTick;
	}

	private final Set<Drop> seen = new HashSet<>();

	/**
	 * Remembers a ground item. Returns false if it was seen before.
	 *
	 * @param despawnTick the game tick it despawns on, 0 or less if it never does
	 */
	boolean add(WorldPoint location, int itemId, int despawnTick)
	{
		int tick = Math.max(0, despawnTick);
		boolean isNew = true;
		for (int t = tick - TICK_TOLERANCE; t <= tick + TICK_TOLERANCE; t++)
		{
			isNew &= !seen.contains(new Drop(location, itemId, t));
		}
		seen.add(new Drop(location, itemId, tick));
		return isNew;
	}

	/** Forgets items that have despawned by now. */
	void prune(int currentTick)
	{
		seen.removeIf(drop -> drop.getDespawnTick() > 0 && drop.getDespawnTick() + TICK_TOLERANCE < currentTick);
	}

	void clear()
	{
		seen.clear();
	}
}
