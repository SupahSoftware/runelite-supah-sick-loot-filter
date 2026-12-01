package com.supahsoftware.lootfilter;

import lombok.Value;

/**
 * Space between a label's text and its box edge, in pixels: horizontal on the left and right,
 * vertical on the top and bottom. Negative values count as zero.
 */
@Value
public class LabelPadding
{
	public static final int DEFAULT_HORIZONTAL = 8;
	public static final int DEFAULT_VERTICAL = 4;
	public static final LabelPadding DEFAULT = of(DEFAULT_HORIZONTAL, DEFAULT_VERTICAL);

	int horizontal;
	int vertical;

	public static LabelPadding of(int horizontal, int vertical)
	{
		return new LabelPadding(Math.max(0, horizontal), Math.max(0, vertical));
	}
}
