package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * How a rule changes the right-click menu entry of the items it matches.
 */
@RequiredArgsConstructor
public enum MenuEntryLook
{
	/** HIDE rules: grey the item's name out. */
	GRAY("Gray"),
	/** SHOW rules: the label's text color on the item's name. */
	RECOLOR("Recolor label"),
	/** SHOW rules: the label's text color and background. */
	RECOLOR_WITH_BACKGROUND("Recolor label and bg"),
	/** SHOW rules: everything the ground label has (gradient, border, background, effect). */
	FULL("Full effect"),
	/** Leave the entry the way the game draws it. */
	DEFAULT("Default");

	static final Color GRAY_COLOR = new Color(160, 160, 160);

	private static final List<MenuEntryLook> SHOW_OPTIONS = Collections.unmodifiableList(
		Arrays.asList(RECOLOR, RECOLOR_WITH_BACKGROUND, FULL, DEFAULT));
	private static final List<MenuEntryLook> HIDE_OPTIONS = Collections.unmodifiableList(
		Arrays.asList(GRAY, DEFAULT));

	private final String displayName;

	/** What a rule with this action can pick from. The first one is preselected. */
	static List<MenuEntryLook> optionsFor(ItemFilterRule.Action action)
	{
		return action == ItemFilterRule.Action.HIDE ? HIDE_OPTIONS : SHOW_OPTIONS;
	}

	/**
	 * The look a rule ends up with: its style's if that sets one, otherwise its own.
	 */
	static MenuEntryLook lookFor(ItemFilterRule rule, List<LabelStylePreset> presets)
	{
		LabelStylePreset preset = LabelStyle.presetFor(rule, presets);
		return preset != null && preset.setsMenuLook() ? preset.getMenuLook() : rule.menuLook();
	}

	/**
	 * The style for a matched item's menu entry, or null to leave the entry alone.
	 */
	static LabelStyle styleFor(ItemFilterRule rule, List<LabelStylePreset> presets)
	{
		if (rule == null)
		{
			return null;
		}

		LabelStyle label = LabelStyle.forRule(rule, presets);
		switch (lookFor(rule, presets))
		{
			case GRAY:
				return new LabelStyle(GRAY_COLOR, null, null, null);
			case RECOLOR:
				return new LabelStyle(label.getTextColor(), null, null, null);
			case RECOLOR_WITH_BACKGROUND:
				return new LabelStyle(label.getTextColor(), null, null, label.getBackground());
			case FULL:
				return label;
			default:
				return null;
		}
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
