package com.supahsoftware.lootfilter;

import java.util.List;

/**
 * Pure rule matching logic, kept free of RuneLite services so it can be unit tested.
 */
public final class RuleMatcher
{
	private RuleMatcher()
	{
	}

	/**
	 * Returns the first rule (in list order, i.e. priority) that matches the item, or null.
	 */
	public static ItemFilterRule findMatchingRule(List<ItemFilterRule> rules, GroundItem item)
	{
		for (ItemFilterRule rule : rules)
		{
			if (matches(rule, item))
			{
				return rule;
			}
		}
		return null;
	}

	static boolean matches(ItemFilterRule rule, GroundItem item)
	{
		if (rule.isDefaultRule())
		{
			return true;
		}

		boolean conditionMet;
		if (rule.getType() == ItemFilterRule.RuleType.GE_VALUE)
		{
			conditionMet = compare(rule.getGeComparator(), item.getStackValue(), rule.getGeValue());
		}
		else
		{
			String pattern = rule.getItemName();
			conditionMet = pattern != null && !pattern.isEmpty()
				&& nameMatches(item.getName(), pattern)
				&& compare(rule.getComparator(), item.getQuantity(), rule.getQuantity());
		}

		if (!conditionMet)
		{
			return false;
		}

		return rule.getCombatLevel() <= 0 || compare(rule.getLevelComparator(), item.getCombatLevel(), rule.getCombatLevel());
	}

	static boolean compare(ItemFilterRule.Comparator comparator, long actual, long threshold)
	{
		if (comparator == ItemFilterRule.Comparator.LESS_THAN)
		{
			return actual <= threshold;
		}
		return actual >= threshold;
	}

	/**
	 * A pattern containing * or ? must match the whole name (glob style).
	 * A plain pattern matches any name that contains it. Both ignore case.
	 */
	public static boolean nameMatches(String itemName, String pattern)
	{
		String name = itemName.toLowerCase();
		String pat = pattern.toLowerCase();

		if (pat.indexOf('*') < 0 && pat.indexOf('?') < 0)
		{
			return name.contains(pat);
		}

		return globMatches(name, pat);
	}

	private static boolean globMatches(String text, String pattern)
	{
		int t = 0;
		int p = 0;
		int starP = -1;
		int starT = 0;

		while (t < text.length())
		{
			if (p < pattern.length() && (pattern.charAt(p) == '?' || pattern.charAt(p) == text.charAt(t)))
			{
				t++;
				p++;
			}
			else if (p < pattern.length() && pattern.charAt(p) == '*')
			{
				starP = p++;
				starT = t;
			}
			else if (starP >= 0)
			{
				p = starP + 1;
				t = ++starT;
			}
			else
			{
				return false;
			}
		}

		while (p < pattern.length() && pattern.charAt(p) == '*')
		{
			p++;
		}
		return p == pattern.length();
	}
}
