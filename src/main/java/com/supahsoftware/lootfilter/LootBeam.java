package com.supahsoftware.lootfilter;

import java.awt.Color;
import net.runelite.api.Animation;
import net.runelite.api.Client;
import net.runelite.api.JagexColor;
import net.runelite.api.Model;
import net.runelite.api.ModelData;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.callback.ClientThread;

/**
 * One loot beam standing on a tile. Uses the game's own beam model and animation, recolored the
 * same way RuneLite's Ground Items plugin colors its "Modern" beam (whose class isn't public).
 * Create, recolor and remove on the client thread.
 */
class LootBeam
{
	private static final int MODEL = 43330;
	private static final int ANIMATION = 9260;
	/** The two colors in the beam model that get swapped for the beam color. */
	private static final short INNER_COLOR = 26432;
	private static final short OUTER_COLOR = 26584;

	private final Client client;
	private final ClientThread clientThread;
	private final RuneLiteObject object;
	private Color color;

	LootBeam(Client client, ClientThread clientThread, LocalPoint location, int plane, Color color)
	{
		this.client = client;
		this.clientThread = clientThread;
		this.object = client.createRuneLiteObject();
		this.color = color;
		loadModel();
		object.setShouldLoop(true);
		object.setLocation(location, plane);
		object.setActive(true);
	}

	Color getColor()
	{
		return color;
	}

	void setColor(Color color)
	{
		if (!color.equals(this.color))
		{
			this.color = color;
			loadModel();
		}
	}

	void remove()
	{
		object.setActive(false);
	}

	/**
	 * Model data may not be loaded from the cache yet, so keep retrying on later client ticks.
	 */
	private void loadModel()
	{
		clientThread.invoke(() ->
		{
			Model model = buildModel(client, color);
			if (model == null)
			{
				return false;
			}
			Animation animation = client.loadAnimation(ANIMATION);
			object.setAnimation(animation);
			object.setModel(model);
			return true;
		});
	}

	private static Model buildModel(Client client, Color color)
	{
		ModelData data = client.loadModelData(MODEL);
		if (data == null)
		{
			return null;
		}

		short hsl = JagexColor.rgbToHSL(color.getRGB(), 1.0d);
		int hue = JagexColor.unpackHue(hsl);
		int saturation = JagexColor.unpackSaturation(hsl);
		int luminance = JagexColor.unpackLuminance(hsl);
		int innerSaturation = saturation > 2 ? saturation - 1 : saturation;

		return data.cloneColors()
			.recolor(INNER_COLOR, JagexColor.packHSL(hue, innerSaturation, luminance))
			.recolor(OUTER_COLOR, JagexColor.packHSL(hue, saturation, Math.min(luminance + 24, 127)))
			.light(139, 2643, -50, -10, -50);
	}
}
