package com.example;

import com.google.gson.annotations.SerializedName;
import java.awt.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemFilterRule
{
	private String itemName = "";
	private Comparator comparator = Comparator.GREATER_THAN;
	private int quantity = 1;
	private Action action = Action.SHOW;
	private int colorR = 255;
	private int colorG = 255;
	private int colorB = 0;

	// Combat level condition. A level of 0 or less means "any level".
	private Comparator levelComparator = Comparator.GREATER_THAN;
	private int combatLevel = 0;

	// Label styling, only used by SHOW rules. Colors are packed RGB (ARGB for background).
	private boolean gradient = false;
	private int gradientRgb = 0xFF8000;
	private boolean border = false;
	private int borderRgb = 0xFFFFFF;
	private boolean background = false;
	private int backgroundArgb = 0x96000000;

	public Color getColor()
	{
		return new Color(colorR, colorG, colorB);
	}

	public Color getGradientEndColor()
	{
		return new Color(gradientRgb);
	}

	public Color getBorderColor()
	{
		return new Color(borderRgb);
	}

	public Color getBackgroundColor()
	{
		return new Color(backgroundArgb, true);
	}

	public void setColor(Color color)
	{
		this.colorR = color.getRed();
		this.colorG = color.getGreen();
		this.colorB = color.getBlue();
	}

	public enum Comparator
	{
		GREATER_THAN(">="),
		LESS_THAN("<=");

		private final String symbol;

		Comparator(String symbol)
		{
			this.symbol = symbol;
		}

		@Override
		public String toString()
		{
			return symbol;
		}
	}

	public enum Action
	{
		HIDE,
		// Older saves used TINT (and before that HIGHLIGHT) for this action.
		@SerializedName(value = "SHOW", alternate = {"TINT", "HIGHLIGHT"})
		SHOW
	}
}
