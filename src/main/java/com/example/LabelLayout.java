package com.example;

/**
 * Screen-space layout math for ground item labels.
 */
public final class LabelLayout
{
	/** Padding between label text and its (optional) box edge, in pixels. */
	public static final int BOX_PADDING = 2;

	private LabelLayout()
	{
	}

	/**
	 * Height of one label line, including room for the box padding so boxed
	 * and unboxed labels in the same stack line up.
	 */
	public static int lineHeight(int fontHeight)
	{
		return fontHeight + BOX_PADDING * 2;
	}

	/**
	 * How far up (in pixels) the label at {@code stackIndex} sits above the first label on its tile.
	 */
	public static int stackOffset(int stackIndex, int fontHeight, int spacing)
	{
		return stackIndex * (lineHeight(fontHeight) + Math.max(0, spacing));
	}
}
