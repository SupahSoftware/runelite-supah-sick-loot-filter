package com.supahsoftware.lootfilter;

/**
 * Parsing helpers for text typed into the rule panel.
 */
public final class RuleInputs
{
	private static final int MAX_COMBAT_LEVEL = 126;

	private RuleInputs()
	{
	}

	/**
	 * Stack quantity typed into a rule. Blank or unparseable means 1, negatives become 0.
	 */
	public static int parseQuantity(String text)
	{
		if (text == null || text.trim().isEmpty())
		{
			return 1;
		}
		try
		{
			return Math.max(0, Integer.parseInt(text.trim()));
		}
		catch (NumberFormatException e)
		{
			return 1;
		}
	}

	/**
	 * GE value typed into a rule. Digits only (commas are ignored so "1,000,000" works).
	 * Blank or unparseable means 0, negatives become 0.
	 */
	public static long parseGeValue(String text)
	{
		if (text == null)
		{
			return 0;
		}
		String cleaned = text.trim().replace(",", "");
		if (cleaned.isEmpty())
		{
			return 0;
		}
		try
		{
			return Math.max(0, Long.parseLong(cleaned));
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}

	/**
	 * Blank or unparseable text means "any level" (0). Values are clamped to 0..126.
	 */
	public static int parseCombatLevel(String text)
	{
		if (text == null || text.trim().isEmpty())
		{
			return 0;
		}

		try
		{
			int level = Integer.parseInt(text.trim());
			return Math.max(0, Math.min(MAX_COMBAT_LEVEL, level));
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}
}
