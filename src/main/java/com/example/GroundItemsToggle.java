package com.example;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;

/**
 * Turns RuneLite's built-in Ground Items plugin off while the filter is on, so labels aren't drawn twice.
 */
@Slf4j
@Singleton
class GroundItemsToggle
{
	private static final String GROUND_ITEMS_NAME = "Ground Items";

	private final PluginManager pluginManager;
	private Plugin groundItems;

	@Inject
	GroundItemsToggle(PluginManager pluginManager)
	{
		this.pluginManager = pluginManager;
	}

	void setEnabled(boolean enabled)
	{
		Plugin plugin = find();
		if (plugin == null || pluginManager.isPluginEnabled(plugin) == enabled)
		{
			return;
		}

		log.debug("{} Ground Items plugin", enabled ? "Re-enabling" : "Disabling");
		pluginManager.setPluginEnabled(plugin, enabled);
		try
		{
			if (enabled)
			{
				pluginManager.startPlugin(plugin);
			}
			else
			{
				pluginManager.stopPlugin(plugin);
			}
		}
		catch (Exception e)
		{
			log.warn("Failed to {} Ground Items plugin", enabled ? "start" : "stop", e);
		}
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
