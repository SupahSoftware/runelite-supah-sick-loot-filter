package com.supahsoftware.lootfilter;

/**
 * What a ground item gets once its rule and takeability are known. Shared by the label
 * overlay and the loot beams so they always agree.
 */
public final class ItemVisibility
{
	private ItemVisibility()
	{
	}

	/**
	 * Hidden labels only show (dimmed) while Alt is held: HIDE rules, and items you can't take
	 * when the takeable filter is on.
	 */
	public static boolean isHidden(ItemFilterRule rule, boolean takeable)
	{
		return !takeable || (rule != null && rule.getAction() == ItemFilterRule.Action.HIDE);
	}

	public static boolean hasLootBeam(ItemFilterRule rule, boolean takeable)
	{
		return rule != null && rule.isLootBeam() && !isHidden(rule, takeable);
	}
}
