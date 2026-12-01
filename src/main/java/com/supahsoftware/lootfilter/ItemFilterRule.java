package com.supahsoftware.lootfilter;

import com.google.gson.annotations.SerializedName;
import java.awt.Color;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ItemFilterRule implements StyleSource
{
	private RuleType type = RuleType.ITEM_NAME;

	// ITEM_NAME rules: name pattern plus stack quantity condition
	private String itemName = "";
	private Comparator comparator = Comparator.GREATER_THAN;
	private int quantity = 1;

	// GE_VALUE rules: whole stack value (GE price x quantity) condition
	private Comparator geComparator = Comparator.GREATER_THAN;
	private long geValue = 0;

	private Action action = Action.SHOW;

	// Draw a loot beam (in the label's text color) on the item's tile. SHOW rules only.
	private boolean lootBeam = false;

	// Text color. Stored as separate channels (unlike the packed colors below) to stay
	// compatible with rules saved by earlier versions.
	private int colorR = 255;
	private int colorG = 255;
	private int colorB = 0;

	// Combat level condition. A level of 0 or less means "any level".
	private Comparator levelComparator = Comparator.GREATER_THAN;
	private int combatLevel = 0;

	// Id of a predefined LabelStylePreset. Null (or an id that no longer exists) means the
	// rule's own custom styling below is used.
	private String styleId = null;

	// Custom label styling, only used by SHOW rules. Colors are packed RGB (ARGB for background).
	private boolean gradient = false;
	private int gradientRgb = 0xFF8000;
	private boolean border = false;
	private int borderRgb = 0xFFFFFF;
	private boolean background = false;
	private int backgroundArgb = 0x96000000;

	public boolean isDefaultRule()
	{
		return type == RuleType.DEFAULT;
	}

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

		public Comparator flipped()
		{
			return this == GREATER_THAN ? LESS_THAN : GREATER_THAN;
		}

		@Override
		public String toString()
		{
			return symbol;
		}
	}

	public enum RuleType
	{
		ITEM_NAME("Item name"),
		GE_VALUE("GE value"),
		/** The permanent catch-all rule at the bottom of the list. Matches every item. */
		DEFAULT("Default");

		private final String label;

		RuleType(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	public enum Action
	{
		HIDE,
		// Older saves used TINT (and before that HIGHLIGHT) for this action.
		@SerializedName(value = "SHOW", alternate = {"TINT", "HIGHLIGHT"})
		SHOW;

		public Action flipped()
		{
			return this == SHOW ? HIDE : SHOW;
		}
	}
}
