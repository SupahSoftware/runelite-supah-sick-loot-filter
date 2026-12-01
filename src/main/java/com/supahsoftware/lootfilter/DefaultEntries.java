package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.List;

/**
 * Keeps the permanent Default style and Default rule in place: exactly one of each, with the
 * Default rule always last so it only catches items no other rule matched.
 */
public final class DefaultEntries
{
	private DefaultEntries()
	{
	}

	/**
	 * Adds whatever is missing, drops duplicate Default rules and moves the Default rule to the end.
	 */
	public static void ensure(List<ItemFilterRule> rules, List<LabelStylePreset> styles)
	{
		LabelStylePreset style = LabelStyle.findPreset(styles, LabelStylePreset.DEFAULT_ID);
		if (style == null)
		{
			styles.add(0, LabelStylePreset.createDefault());
		}
		else
		{
			style.setName(LabelStylePreset.DEFAULT_NAME);
		}

		ItemFilterRule defaultRule = null;
		for (ItemFilterRule rule : rules)
		{
			if (rule.isDefaultRule())
			{
				defaultRule = rule;
				break;
			}
		}
		rules.removeIf(ItemFilterRule::isDefaultRule);
		rules.add(defaultRule != null ? defaultRule : createDefaultRule());
	}

	static ItemFilterRule createDefaultRule()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setType(ItemFilterRule.RuleType.DEFAULT);
		rule.setStyleId(LabelStylePreset.DEFAULT_ID);
		rule.setColor(Color.WHITE);
		return rule;
	}
}
