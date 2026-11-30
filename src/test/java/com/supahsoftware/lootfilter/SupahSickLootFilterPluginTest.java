package com.supahsoftware.lootfilter;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class SupahSickLootFilterPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(SupahSickLootFilterPlugin.class);
		RuneLite.main(args);
	}
}