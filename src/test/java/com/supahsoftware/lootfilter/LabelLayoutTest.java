package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import java.awt.Rectangle;
import org.junit.Test;

public class LabelLayoutTest
{
	private static final LabelPadding PAD = LabelPadding.DEFAULT;

	@Test
	public void defaultPaddingIsEightAcrossFourDown()
	{
		assertEquals(8, PAD.getHorizontal());
		assertEquals(4, PAD.getVertical());
	}

	@Test
	public void negativePaddingCountsAsZero()
	{
		LabelPadding padding = LabelPadding.of(-3, -1);
		assertEquals(0, padding.getHorizontal());
		assertEquals(0, padding.getVertical());
	}

	@Test
	public void firstLabelHasNoOffset()
	{
		assertEquals(0, LabelLayout.stackOffset(0, 12, 5, PAD));
	}

	@Test
	public void offsetGrowsByLineHeightPlusSpacing()
	{
		int line = 12 + 4 * 2;
		assertEquals(line + 3, LabelLayout.stackOffset(1, 12, 3, PAD));
		assertEquals(2 * (line + 3), LabelLayout.stackOffset(2, 12, 3, PAD));
	}

	@Test
	public void horizontalPaddingWidensAndVerticalPaddingHeightens()
	{
		assertEquals(new Rectangle(92, 36, 56, 21), LabelLayout.boxBounds(100, 50, 40, 10, 13, PAD));
		assertEquals(new Rectangle(98, 30, 44, 33), LabelLayout.boxBounds(100, 50, 40, 10, 13, LabelPadding.of(2, 10)));
		assertEquals(new Rectangle(100, 40, 40, 13), LabelLayout.boxBounds(100, 50, 40, 10, 13, LabelPadding.of(0, 0)));
	}

	@Test
	public void onlyVerticalPaddingAffectsStacking()
	{
		assertEquals(LabelLayout.stackOffset(1, 13, 0, LabelPadding.of(0, 5)),
			LabelLayout.stackOffset(1, 13, 0, LabelPadding.of(20, 5)));
		assertEquals(13 + 2 * 5, LabelLayout.stackOffset(1, 13, 0, LabelPadding.of(0, 5)));
	}

	@Test
	public void adjacentStackedBoxesTouchWithZeroSpacing()
	{
		for (LabelPadding pad : new LabelPadding[]{LabelPadding.of(0, 0), PAD, LabelPadding.of(3, 12)})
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
		assertEquals(24 + 2 * 8, edit.width);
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
