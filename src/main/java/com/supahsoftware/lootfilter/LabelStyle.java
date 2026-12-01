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

	/** Hover shade over light or see-through labels: a soft darkening. */
	static final Color HOVER_DARKEN = new Color(0, 0, 0, 90);
	/** Hover shade over a dark background: a soft lightening, since darker wouldn't show. */
	static final Color HOVER_LIGHTEN = new Color(255, 255, 255, 45);
	/** Backgrounds at least this opaque (0 to 255) count as a real background for the hover shade. */
	private static final int SOLID_ENOUGH = 100;
	/** Backgrounds darker than this (perceived brightness, 0 to 255) get the lightening shade. */
	private static final int DARK_BELOW = 110;

	public boolean hasGradient()
	{
		return gradientEnd != null;
	}

	/**
	 * The translucent color laid over the label box while the mouse is over it.
	 */
	public Color hoverShade()
	{
		boolean darkBackground = background != null
			&& background.getAlpha() >= SOLID_ENOUGH
			&& brightness(background) < DARK_BELOW;
		return darkBackground ? HOVER_LIGHTEN : HOVER_DARKEN;
	}

	static int brightness(Color color)
	{
		return (color.getRed() * 299 + color.getGreen() * 587 + color.getBlue() * 114) / 1000;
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
