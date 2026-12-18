package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Keeps the permanent Default style and Default rule in place (exactly one of each) and the rules
 * in their sections: item name rules first, then GE value rules to catch what those didn't match,
 * then the Default rule for everything else.
 */
public final class DefaultEntries
{
	private DefaultEntries()
	{
	}

	/**
	 * Adds whatever is missing, drops duplicate Default rules and puts the rules in section order.
	 * Rules keep their order within a section.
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

		List<ItemFilterRule> geValueRules = rules.stream().filter(ItemFilterRule::isGeValueRule).collect(Collectors.toList());
		rules.removeIf(ItemFilterRule::isGeValueRule);
		rules.addAll(geValueRules);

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
