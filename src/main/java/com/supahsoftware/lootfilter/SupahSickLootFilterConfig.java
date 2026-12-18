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
	String PADDING_HORIZONTAL_KEY = "labelPaddingHorizontal";
	String PADDING_VERTICAL_KEY = "labelPaddingVertical";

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

	@Range(max = 20)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = PADDING_HORIZONTAL_KEY,
		name = "Horizontal padding",
		description = "Space left and right of a label's text, inside its box",
		position = 2
	)
	default int labelPaddingHorizontal()
	{
		return LabelPadding.DEFAULT_HORIZONTAL;
	}

	@Range(max = 20)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = PADDING_VERTICAL_KEY,
		name = "Vertical padding",
		description = "Space above and below a label's text, inside its box",
		position = 3
	)
	default int labelPaddingVertical()
	{
		return LabelPadding.DEFAULT_VERTICAL;
	}

	@ConfigItem(
		keyName = "showDespawnTimer",
		name = "Show despawn timer",
		description = "Show the seconds left before each item disappears, next to its label",
		position = 4
	)
	default boolean showDespawnTimer()
	{
		return false;
	}

	@ConfigItem(
		keyName = "onlyTakeable",
		name = "Only takeable items",
		description = "Ironmen and group ironmen: hide labels and loot beams (and mute drop sounds) of items you can't pick up "
			+ "(other players' drops). Hold Alt to still see them dimmed. Does nothing on regular accounts.",
		position = 5
	)
	default boolean onlyTakeable()
	{
		return false;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "dropSoundVolume",
		name = "Drop sound volume",
		description = "Volume of the drop sounds set on your styles. 0 turns them off.",
		position = 6
	)
	default int dropSoundVolume()
	{
		return 100;
	}
}
