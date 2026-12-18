package com.supahsoftware.lootfilter;

import java.util.List;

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

	/**
	 * A visible item gets a beam when its rule or the style that rule uses asks for one.
	 */
	public static boolean hasLootBeam(ItemFilterRule rule, List<LabelStylePreset> presets, boolean takeable)
	{
		if (rule == null || isHidden(rule, takeable))
		{
			return false;
		}
		LabelStylePreset preset = LabelStyle.presetFor(rule, presets);
		return rule.isLootBeam() || (preset != null && preset.isLootBeam());
	}
}
