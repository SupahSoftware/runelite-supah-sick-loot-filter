package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class OpacityTest
{
	@Test
	public void percentReadsTheAlphaChannel()
	{
		assertEquals(0, Opacity.percent(0x00123456));
		assertEquals(100, Opacity.percent(0xFF123456));
		assertEquals(59, Opacity.percent(0x96000000));
	}

	@Test
	public void withPercentKeepsTheColorAndClamps()
	{
		assertEquals(0xFF123456, Opacity.withPercent(0x00123456, 100));
		assertEquals(0x00123456, Opacity.withPercent(0xFF123456, 0));
		assertEquals(0xFF123456, Opacity.withPercent(0x00123456, 150));
		assertEquals(0x00123456, Opacity.withPercent(0xFF123456, -5));
		assertEquals(50, Opacity.percent(Opacity.withPercent(0xFF000000, 50)));
	}

	@Test
	public void keepAlphaSwapsOnlyTheColor()
	{
		assertEquals(0x96FF0000, Opacity.keepAlpha(0x96000000, 0xFFFF0000));
	}
}
