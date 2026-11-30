package com.example;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LabelLayoutTest
{
	@Test
	public void firstLabelHasNoOffset()
	{
		assertEquals(0, LabelLayout.stackOffset(0, 12, 5));
	}

	@Test
	public void offsetGrowsByLineHeightPlusSpacing()
	{
		int line = 12 + LabelLayout.BOX_PADDING * 2;
		assertEquals(line + 3, LabelLayout.stackOffset(1, 12, 3));
		assertEquals(2 * (line + 3), LabelLayout.stackOffset(2, 12, 3));
	}

	@Test
	public void negativeSpacingIsTreatedAsZero()
	{
		assertEquals(LabelLayout.stackOffset(2, 12, 0), LabelLayout.stackOffset(2, 12, -4));
	}
}
