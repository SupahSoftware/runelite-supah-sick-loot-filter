package com.supahsoftware.lootfilter;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;

/**
 * Read-only check on RuneLite's built-in Ground Items plugin. With both on, labels are drawn twice.
 * We only ever look: Plugin Hub rules don't allow changing another plugin's state or config.
 */
@Singleton
class GroundItemsCheck
{
	private static final String GROUND_ITEMS_NAME = "Ground Items";
	/** RuneLite stores each plugin's on/off state as runelite.&lt;classname lowercased&gt;. */
	private static final String RUNELITE_GROUP = "runelite";
	private static final String GROUND_ITEMS_KEY = "grounditemsplugin";

	private final PluginManager pluginManager;
	private Plugin groundItems;

	@Inject
	GroundItemsCheck(PluginManager pluginManager)
	{
		this.pluginManager = pluginManager;
	}

	boolean isGroundItemsEnabled()
	{
		Plugin plugin = find();
		return plugin != null && pluginManager.isPluginEnabled(plugin);
	}

	/**
	 * Whether a config change is Ground Items being switched on or off.
	 */
	static boolean isGroundItemsToggle(String group, String key)
	{
		return RUNELITE_GROUP.equals(group) && GROUND_ITEMS_KEY.equals(key);
	}

	/**
	 * Only worth warning about while our filter is actually drawing labels.
	 */
	static boolean shouldWarn(boolean filterEnabled, boolean groundItemsEnabled)
	{
		return filterEnabled && groundItemsEnabled;
	}

	private Plugin find()
	{
		if (groundItems == null)
		{
			for (Plugin plugin : pluginManager.getPlugins())
			{
				PluginDescriptor descriptor = plugin.getClass().getAnnotation(PluginDescriptor.class);
				if (descriptor != null && descriptor.name().equals(GROUND_ITEMS_NAME))
				{
					groundItems = plugin;
					break;
				}
			}
		}
		return groundItems;
	}
}
