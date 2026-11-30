package com.example;

import java.awt.Color;
import lombok.Value;

/**
 * How a single ground item label should be drawn. Null colors mean "not drawn".
 */
@Value
public class LabelStyle
{
	public static final LabelStyle DEFAULT = new LabelStyle(Color.WHITE, null, null, null);

	Color textColor;
	/** End color of a left to right gradient, or null for flat text. */
	Color gradientEnd;
	Color border;
	Color background;

	public boolean hasGradient()
	{
		return gradientEnd != null;
	}

	/**
	 * Resolves the style for an item given the rule it matched (may be null).
	 * Only SHOW rules change the look; anything else gets the default white label.
	 */
	public static LabelStyle forRule(ItemFilterRule rule)
	{
		if (rule == null || rule.getAction() != ItemFilterRule.Action.SHOW)
		{
			return DEFAULT;
		}

		return new LabelStyle(
			rule.getColor(),
			rule.isGradient() ? rule.getGradientEndColor() : null,
			rule.isBorder() ? rule.getBorderColor() : null,
			rule.isBackground() ? rule.getBackgroundColor() : null);
	}
}
