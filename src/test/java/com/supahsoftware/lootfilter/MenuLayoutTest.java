package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import java.awt.Rectangle;
import org.junit.Test;

public class MenuLayoutTest
{
	@Test
	public void lastEntryIsTheTopRow()
	{
		assertEquals(new Rectangle(102, 219, 146, 15), MenuLayout.rowBounds(100, 200, 150, 3, 2));
	}

	@Test
	public void firstEntryIsTheBottomRow()
	{
		Rectangle row = MenuLayout.rowBounds(100, 200, 150, 3, 0);
		assertEquals(new Rectangle(102, 249, 146, 15), row);
		assertEquals(261, MenuLayout.baseline(row));
	}
}
