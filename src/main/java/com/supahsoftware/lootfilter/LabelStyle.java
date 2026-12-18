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
	/** Never null. */
	LabelEffect effect;

	public LabelStyle(Color textColor, Color gradientEnd, Color border, Color background, LabelEffect effect)
	{
		this.textColor = textColor;
		this.gradientEnd = gradientEnd;
		this.border = border;
		this.background = background;
		this.effect = LabelEffect.orNone(effect);
	}

	/** A style without an effect. */
	public LabelStyle(Color textColor, Color gradientEnd, Color border, Color background)
	{
		this(textColor, gradientEnd, border, background, LabelEffect.NONE);
	}

	public boolean hasGradient()
	{
		return gradientEnd != null;
	}

	public boolean isAnimated()
	{
		return effect != LabelEffect.NONE;
	}

	/** Whether this is nothing more than a flat text color. */
	public boolean isPlainText()
	{
		return !hasGradient() && border == null && background == null && !isAnimated();
	}

	/**
	 * The color effects use when there's no gradient: the border's, or the text's without one.
	 */
	public Color getEffectColor()
	{
		return border != null ? border : textColor;
	}

	public static LabelStyle of(StyleSource source)
	{
		return new LabelStyle(
			source.getColor(),
			source.isGradient() ? source.getGradientEndColor() : null,
			source.isBorder() ? source.getBorderColor() : null,
			source.isBackground() ? source.getBackgroundColor() : null,
			source.getEffect());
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

		LabelStylePreset preset = presetFor(rule, presets);
		return of(preset != null ? preset : rule);
	}

	/**
	 * The preset a rule takes its look from, or null if it uses its own. HIDE rules never use one.
	 */
	public static LabelStylePreset presetFor(ItemFilterRule rule, List<LabelStylePreset> presets)
	{
		return rule.getAction() == ItemFilterRule.Action.SHOW ? findPreset(presets, rule.getStyleId()) : null;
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
