package com.supahsoftware.lootfilter;

import lombok.Value;

/**
 * What the matcher needs to know about one ground item (all its piles on a tile together).
 */
@Value
public class GroundItem
{
	String name;
	int quantity;
	/** GE price of a single item. 0 when untradeable or unknown. */
	long unitPrice;

	public long getStackValue()
	{
		return unitPrice * quantity;
	}
}
