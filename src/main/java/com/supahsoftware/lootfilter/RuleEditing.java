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
	 * New rules go at the top of their section, so they take priority over the others in it. For
	 * GE value rules that's below every item name rule, see {@link DefaultEntries}.
	 */
	public static ItemFilterRule addNewRule(List<ItemFilterRule> rules, ItemFilterRule.RuleType type)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setType(type);
		rules.add(type == ItemFilterRule.RuleType.GE_VALUE ? geValueSectionStart(rules) : 0, rule);
		return rule;
	}

	private static int geValueSectionStart(List<ItemFilterRule> rules)
	{
		for (int i = 0; i < rules.size(); i++)
		{
			if (rules.get(i).isGeValueRule() || rules.get(i).isDefaultRule())
			{
				return i;
			}
		}
		return rules.size();
	}

	/**
	 * What edit on a ground item should open: the rule that decided its look if there is one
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
