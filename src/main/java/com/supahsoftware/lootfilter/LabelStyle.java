package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.List;
import lombok.Value;

/**
 * How a single ground item label should be drawn. Null colors mean "not drawn".
 */
@Value
public class LabelStyle
{
	public static final LabelStyle DEFAULT = new LabelStyle(Color.WHITE, null, null, null);
	/** Hidden items shown while Alt is held. */
	public static final LabelStyle HIDDEN = new LabelStyle(new Color(140, 140, 140, 170), null, null, null);

	Color textColor;
	/** End color of a left to right gradient, or null for flat text. */
	Color gradientEnd;
	Color border;
	Color background;

	public boolean hasGradient()
	{
		return gradientEnd != null;
	}

	public static LabelStyle of(StyleSource source)
	{
		return new LabelStyle(
			source.getColor(),
			source.isGradient() ? source.getGradientEndColor() : null,
			source.isBorder() ? source.getBorderColor() : null,
			source.isBackground() ? source.getBackgroundColor() : null);
	}

	/**
	 * Resolves the style for an item given the rule it matched (may be null).
	 * Only SHOW rules change the look. A rule pointing at an existing preset uses the preset;
	 * otherwise it uses its own custom styling.
	 */
	public static LabelStyle forRule(ItemFilterRule rule, List<LabelStylePreset> presets)
	{
		if (rule == null || rule.getAction() != ItemFilterRule.Action.SHOW)
		{
			return DEFAULT;
		}

		LabelStylePreset preset = findPreset(presets, rule.getStyleId());
		return of(preset != null ? preset : rule);
	}

	public static LabelStylePreset findPreset(List<LabelStylePreset> presets, String id)
	{
		if (id == null)
		{
			return null;
		}
		for (LabelStylePreset preset : presets)
		{
			if (id.equals(preset.getId()))
			{
				return preset;
			}
		}
		return null;
	}
}
