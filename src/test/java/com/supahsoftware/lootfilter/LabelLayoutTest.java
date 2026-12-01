package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import java.awt.Rectangle;
import org.junit.Test;

public class LabelLayoutTest
{
	private static final int PAD = LabelLayout.DEFAULT_PADDING;

	@Test
	public void defaultPaddingIsSix()
	{
		assertEquals(6, LabelLayout.DEFAULT_PADDING);
	}

	@Test
	public void firstLabelHasNoOffset()
	{
		assertEquals(0, LabelLayout.stackOffset(0, 12, 5, PAD));
	}

	@Test
	public void offsetGrowsByLineHeightPlusSpacing()
	{
		int line = 12 + PAD * 2;
		assertEquals(line + 3, LabelLayout.stackOffset(1, 12, 3, PAD));
		assertEquals(2 * (line + 3), LabelLayout.stackOffset(2, 12, 3, PAD));
	}

	@Test
	public void boxWrapsTextWithPadding()
	{
		Rectangle box = LabelLayout.boxBounds(100, 50, 40, 10, 13, PAD);
		assertEquals(new Rectangle(100 - PAD, 50 - 10 - PAD, 40 + 2 * PAD, 13 + 2 * PAD), box);
	}

	@Test
	public void customPaddingChangesBoxAndStacking()
	{
		assertEquals(new Rectangle(98, 38, 44, 17), LabelLayout.boxBounds(100, 50, 40, 10, 13, 2));
		assertEquals(new Rectangle(90, 30, 60, 33), LabelLayout.boxBounds(100, 50, 40, 10, 13, 10));
		assertEquals(13 + 2 * 10, LabelLayout.stackOffset(1, 13, 0, 10));
	}

	@Test
	public void zeroOrNegativePaddingHugsTheText()
	{
		Rectangle zero = new Rectangle(100, 40, 40, 13);
		assertEquals(zero, LabelLayout.boxBounds(100, 50, 40, 10, 13, 0));
		assertEquals(zero, LabelLayout.boxBounds(100, 50, 40, 10, 13, -3));
		assertEquals(13, LabelLayout.lineHeight(13, -3));
	}

	@Test
	public void adjacentStackedBoxesTouchWithZeroSpacing()
	{
		for (int pad : new int[]{0, PAD, 12})
		{
			Rectangle lower = LabelLayout.boxBounds(0, 100, 10, 10, 13, pad);
			Rectangle upper = LabelLayout.boxBounds(0, 100 - LabelLayout.stackOffset(1, 13, 0, pad), 10, 10, 13, pad);
			assertEquals(lower.y, upper.y + upper.height);
		}
	}

	@Test
	public void editBoxSitsRightOfLabelWithSameHeight()
	{
		Rectangle label = new Rectangle(10, 20, 50, 17);
		Rectangle edit = LabelLayout.editBoxBounds(label, 24, PAD);
		assertEquals(60 + LabelLayout.EDIT_GAP, edit.x);
		assertEquals(20, edit.y);
		assertEquals(17, edit.height);
		assertEquals(24 + 2 * PAD, edit.width);
		assertEquals(24 + 2 * 3, LabelLayout.editBoxBounds(label, 24, 3).width);
	}

	@Test
	public void timerSitsRightOfLabelAndEditBoxFollowsIt()
	{
		Rectangle label = new Rectangle(10, 20, 50, 17);
		Rectangle timer = LabelLayout.timerBounds(label, 15);
		assertEquals(60 + LabelLayout.EDIT_GAP, timer.x);
		assertEquals(20, timer.y);
		assertEquals(17, timer.height);

		Rectangle edit = LabelLayout.editBoxBounds(label.union(timer), 24, PAD);
		assertEquals(timer.x + timer.width + LabelLayout.EDIT_GAP, edit.x);
	}

	@Test
	public void negativeSpacingIsTreatedAsZero()
	{
		assertEquals(LabelLayout.stackOffset(2, 12, 0, PAD), LabelLayout.stackOffset(2, 12, -4, PAD));
	}
}
