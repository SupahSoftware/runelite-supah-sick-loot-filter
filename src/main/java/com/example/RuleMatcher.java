package com.example;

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
	 * Returns the first rule that matches the item, or null if none do.
	 */
	public static ItemFilterRule findMatchingRule(List<ItemFilterRule> rules, String itemName, int quantity, int combatLevel)
	{
		for (ItemFilterRule rule : rules)
		{
			if (matches(rule, itemName, quantity, combatLevel))
			{
				return rule;
			}
		}
		return null;
	}

	static boolean matches(ItemFilterRule rule, String itemName, int quantity, int combatLevel)
	{
		String pattern = rule.getItemName();
		if (pattern == null || pattern.isEmpty())
		{
			return false;
		}

		if (!nameMatches(itemName, pattern))
		{
			return false;
		}

		if (!compare(rule.getComparator(), quantity, rule.getQuantity()))
		{
			return false;
		}

		return rule.getCombatLevel() <= 0 || compare(rule.getLevelComparator(), combatLevel, rule.getCombatLevel());
	}

	static boolean compare(ItemFilterRule.Comparator comparator, int actual, int threshold)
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
