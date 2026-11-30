package com.supahsoftware.lootfilter;

import lombok.Value;

/**
 * What the matcher needs to know about one ground item stack, plus who is looking at it.
 */
@Value
public class GroundItem
{
	String name;
	int quantity;
	/** GE price of a single item. 0 when untradeable or unknown. */
	long unitPrice;
	/** Combat level of the local player, 0 if unknown. */
	int combatLevel;

	public long getStackValue()
	{
		return unitPrice * quantity;
	}

	/**
	 * What the ground label says, e.g. "Coins (500)". Single items show just the name.
	 */
	public String getLabelText()
	{
		return quantity > 1 ? name + " (" + quantity + ")" : name;
	}
}
