package com.supahsoftware.lootfilter;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(SupahSickLootFilterConfig.CONFIG_GROUP)
public interface SupahSickLootFilterConfig extends Config
{
	String CONFIG_GROUP = "supahsicklootfilter";
	String RULES_KEY = "filterRules";
	String STYLES_KEY = "labelStyles";
	String ENABLED_KEY = "enabled";
	String LABEL_PADDING_KEY = "labelPadding";

	@ConfigItem(
		keyName = ENABLED_KEY,
		name = "Enable Filter",
		description = "Enable the Supah Sick Loot Filter"
	)
	default boolean enabled()
	{
		return true;
	}

	@Range(max = 30)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "stackSpacing",
		name = "Stack spacing",
		description = "Extra vertical space between labels when several items share a tile",
		position = 1
	)
	default int stackSpacing()
	{
		return 1;
	}

	@Range(max = 15)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = LABEL_PADDING_KEY,
		name = "Label padding",
		description = "Space between a label's text and the edge of its box",
		position = 2
	)
	default int labelPadding()
	{
		return LabelLayout.DEFAULT_PADDING;
	}

	@ConfigItem(
		keyName = "showDespawnTimer",
		name = "Show despawn timer",
		description = "Show the seconds left before each item disappears, next to its label",
		position = 3
	)
	default boolean showDespawnTimer()
	{
		return false;
	}
}
