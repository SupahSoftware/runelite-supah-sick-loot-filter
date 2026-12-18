package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A named, reusable label look (e.g. "Ultra rare") that rules can point at by id.
 */
@Data
@NoArgsConstructor
public class LabelStylePreset implements StyleSource
{
	/** Id of the permanent "Default" style: white text in a white border. */
	public static final String DEFAULT_ID = "default";
	public static final String DEFAULT_NAME = "Default";

	private String id = UUID.randomUUID().toString();
	private String name = "";
	private int colorRgb = 0xFFFF00;
	private boolean gradient = false;
	private int gradientRgb = 0xFF8000;
	private boolean border = false;
	private int borderRgb = 0xFFFFFF;
	private boolean background = false;
	private int backgroundArgb = 0x96000000;
	// Animated effect on the label box, see LabelEffect.
	private LabelEffect effect = LabelEffect.NONE;
	// Draw a loot beam for every rule using this style. Off leaves it up to each rule.
	private boolean lootBeam = false;
	// Right-click menu look for every SHOW rule using this style. Null leaves it up to each rule.
	private MenuEntryLook menuLook = null;
	// File name of the sound to play when an item drops, see SoundLibrary. Null for none.
	private String dropSound = null;

	public static LabelStylePreset createDefault()
	{
		LabelStylePreset style = new LabelStylePreset();
		style.setId(DEFAULT_ID);
		style.setName(DEFAULT_NAME);
		style.setColorRgb(0xFFFFFF);
		style.setBorder(true);
		style.setBorderRgb(0xFFFFFF);
		return style;
	}

	/** Whether this style decides the menu look, rather than leaving it to the rules using it. */
	public boolean setsMenuLook()
	{
		return MenuEntryLook.optionsFor(ItemFilterRule.Action.SHOW).contains(menuLook);
	}

	public boolean isDefaultStyle()
	{
		return DEFAULT_ID.equals(id);
	}

	@Override
	public Color getColor()
	{
		return new Color(colorRgb);
	}

	@Override
	public void setColor(Color color)
	{
		colorRgb = color.getRGB() & 0xFFFFFF;
	}

	@Override
	public Color getGradientEndColor()
	{
		return new Color(gradientRgb);
	}

	@Override
	public Color getBorderColor()
	{
		return new Color(borderRgb);
	}

	@Override
	public Color getBackgroundColor()
	{
		return new Color(backgroundArgb, true);
	}

	@Override
	public String toString()
	{
		return name.isEmpty() ? "(unnamed style)" : name;
	}
}
