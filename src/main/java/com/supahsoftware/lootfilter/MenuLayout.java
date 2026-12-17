package com.supahsoftware.lootfilter;

import java.awt.Rectangle;

/**
 * Where the game draws each row of the open right-click menu.
 */
final class MenuLayout
{
	static final int ROW_HEIGHT = 15;
	/** From the menu's top to its first row: the "Choose Option" title and a divider. */
	private static final int HEADER_HEIGHT = 19;
	private static final int SIDE_BORDER = 2;
	private static final int TEXT_INSET = 3;
	private static final int BASELINE_IN_ROW = 12;

	private MenuLayout()
	{
	}

	/**
	 * The row of the entry at {@code index}. Entries are stored bottom to top: the last is the top row.
	 */
	static Rectangle rowBounds(int menuX, int menuY, int menuWidth, int entryCount, int index)
	{
		int row = entryCount - 1 - index;
		return new Rectangle(menuX + SIDE_BORDER, menuY + HEADER_HEIGHT + row * ROW_HEIGHT,
			menuWidth - SIDE_BORDER * 2, ROW_HEIGHT);
	}

	static int textX(int menuX)
	{
		return menuX + TEXT_INSET;
	}

	static int baseline(Rectangle row)
	{
		return row.y + BASELINE_IN_ROW;
	}
}
