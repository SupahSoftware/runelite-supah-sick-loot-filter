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
	private String id = UUID.randomUUID().toString();
	private String name = "";
	private int colorRgb = 0xFFFF00;
	private boolean gradient = false;
	private int gradientRgb = 0xFF8000;
	private boolean border = false;
	private int borderRgb = 0xFFFFFF;
	private boolean background = false;
	private int backgroundArgb = 0x96000000;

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
