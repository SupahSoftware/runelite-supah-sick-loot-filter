package com.supahsoftware.lootfilter;

/**
 * Turns an item's despawn tick into the whole seconds left on the ground.
 */
public final class DespawnTimer
{
	private static final int MILLIS_PER_TICK = 600;

	private DespawnTimer()
	{
	}

	/**
	 * Seconds until the item despawns, rounded up, or -1 when the item doesn't despawn
	 * (world spawns) or its time is already up.
	 */
	public static int secondsLeft(int despawnTick, int currentTick)
	{
		int ticks = despawnTick - currentTick;
		if (despawnTick <= 0 || ticks <= 0)
		{
			return -1;
		}
		return (ticks * MILLIS_PER_TICK + 999) / 1000;
	}

	public static String label(int seconds)
	{
		return seconds + "s";
	}
}
