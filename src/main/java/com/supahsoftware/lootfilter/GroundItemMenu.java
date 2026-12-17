package com.supahsoftware.lootfilter;

import java.util.EnumSet;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;

/**
 * Finds the look of a ground item's right-click menu entry. Shared by the text recoloring and the
 * menu overlay so they always agree.
 */
class GroundItemMenu
{
	private static final Set<MenuAction> GROUND_ITEM_ACTIONS = EnumSet.of(
		MenuAction.GROUND_ITEM_FIRST_OPTION,
		MenuAction.GROUND_ITEM_SECOND_OPTION,
		MenuAction.GROUND_ITEM_THIRD_OPTION,
		MenuAction.GROUND_ITEM_FOURTH_OPTION,
		MenuAction.GROUND_ITEM_FIFTH_OPTION);

	private final GroundItemLookup groundItemLookup;
	private final FilterRuleService filterRuleService;

	@Inject
	GroundItemMenu(GroundItemLookup groundItemLookup, FilterRuleService filterRuleService)
	{
		this.groundItemLookup = groundItemLookup;
		this.filterRuleService = filterRuleService;
	}

	/**
	 * The entry's style, or null if it isn't a ground item or its rule leaves menus alone.
	 */
	LabelStyle styleFor(MenuEntry entry)
	{
		if (!GROUND_ITEM_ACTIONS.contains(entry.getType()))
		{
			return null;
		}
		int itemId = entry.getIdentifier();
		int quantity = groundItemLookup.totalQuantityAt(itemId, entry.getParam0(), entry.getParam1());
		GroundItem item = groundItemLookup.lookup(itemId, quantity);
		return item != null ? filterRuleService.menuStyleFor(filterRuleService.findMatchingRule(item)) : null;
	}
}
