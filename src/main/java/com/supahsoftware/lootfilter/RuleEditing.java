package com.supahsoftware.lootfilter;

import java.util.List;

/**
 * Rule list edits triggered from outside the panel's own controls.
 */
public final class RuleEditing
{
	private RuleEditing()
	{
	}

	/**
	 * New rules go at the top, so they take priority over everything already there.
	 */
	public static ItemFilterRule addNewRule(List<ItemFilterRule> rules, ItemFilterRule.RuleType type)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setType(type);
		rules.add(0, rule);
		return rule;
	}

	/**
	 * What [edit] on a ground item should open: the rule that decided its look if there is one
	 * (and it still exists), otherwise a brand new item name rule for exactly that item. Items that
	 * only hit the Default rule get a new rule too, since editing Default would restyle everything.
	 */
	public static ItemFilterRule findOrCreateForEdit(List<ItemFilterRule> rules, ItemFilterRule matched, String itemName)
	{
		if (matched != null && !matched.isDefaultRule() && RuleOrder.indexOf(rules, matched) >= 0)
		{
			return matched;
		}

		ItemFilterRule rule = addNewRule(rules, ItemFilterRule.RuleType.ITEM_NAME);
		rule.setItemName(itemName);
		return rule;
	}
}
