package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import java.awt.Rectangle;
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
	public void boxWrapsTextWithPadding()
	{
		int pad = LabelLayout.BOX_PADDING;
		Rectangle box = LabelLayout.boxBounds(100, 50, 40, 10, 13);
		assertEquals(new Rectangle(100 - pad, 50 - 10 - pad, 40 + 2 * pad, 13 + 2 * pad), box);
	}

	@Test
	public void adjacentStackedBoxesTouchWithZeroSpacing()
	{
		Rectangle lower = LabelLayout.boxBounds(0, 100, 10, 10, 13);
		Rectangle upper = LabelLayout.boxBounds(0, 100 - LabelLayout.stackOffset(1, 13, 0), 10, 10, 13);
		assertEquals(lower.y, upper.y + upper.height);
	}

	@Test
	public void editBoxSitsRightOfLabelWithSameHeight()
	{
		Rectangle label = new Rectangle(10, 20, 50, 17);
		Rectangle edit = LabelLayout.editBoxBounds(label, 24);
		assertEquals(60 + LabelLayout.EDIT_GAP, edit.x);
		assertEquals(20, edit.y);
		assertEquals(17, edit.height);
		assertEquals(24 + 2 * LabelLayout.BOX_PADDING, edit.width);
	}

	@Test
	public void timerSitsRightOfLabelAndEditBoxFollowsIt()
	{
		Rectangle label = new Rectangle(10, 20, 50, 17);
		Rectangle timer = LabelLayout.timerBounds(label, 15);
		assertEquals(60 + LabelLayout.EDIT_GAP, timer.x);
		assertEquals(20, timer.y);
		assertEquals(17, timer.height);

		Rectangle edit = LabelLayout.editBoxBounds(label.union(timer), 24);
		assertEquals(timer.x + timer.width + LabelLayout.EDIT_GAP, edit.x);
	}

	@Test
	public void negativeSpacingIsTreatedAsZero()
	{
		assertEquals(LabelLayout.stackOffset(2, 12, 0), LabelLayout.stackOffset(2, 12, -4));
	}
}
