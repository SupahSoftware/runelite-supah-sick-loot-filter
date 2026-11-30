package com.example;

/**
 * Parsing helpers for text typed into the rule panel.
 */
public final class RuleInputs
{
	public static final int MAX_COMBAT_LEVEL = 126;

	private RuleInputs()
	{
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
