package com.supahsoftware.lootfilter;

import java.awt.Rectangle;

/**
 * Screen-space layout math for ground item labels. {@code padding} is the space between the
 * label text and its (optional) box edge, in pixels; negative values count as zero.
 */
public final class LabelLayout
{
	/** Padding used until the user changes it in the plugin's settings. */
	public static final int DEFAULT_PADDING = 6;

	/** Horizontal gap between a label's box and whatever sits right of it (timer, [edit] box). */
	public static final int EDIT_GAP = 3;

	private LabelLayout()
	{
	}

	/**
	 * Height of one label line, including room for the box padding so boxed
	 * and unboxed labels in the same stack line up.
	 */
	public static int lineHeight(int fontHeight, int padding)
	{
		return fontHeight + pad(padding) * 2;
	}

	/**
	 * How far up (in pixels) the label at {@code stackIndex} sits above the first label on its tile.
	 */
	public static int stackOffset(int stackIndex, int fontHeight, int spacing, int padding)
	{
		return stackIndex * (lineHeight(fontHeight, padding) + Math.max(0, spacing));
	}

	/**
	 * The box drawn around a label whose text baseline starts at (textX, baselineY).
	 */
	public static Rectangle boxBounds(int textX, int baselineY, int textWidth, int ascent, int fontHeight, int padding)
	{
		int pad = pad(padding);
		return new Rectangle(
			textX - pad,
			baselineY - ascent - pad,
			textWidth + pad * 2,
			lineHeight(fontHeight, pad));
	}

	/**
	 * The despawn timer text sits just right of the label box, sharing its height.
	 */
	public static Rectangle timerBounds(Rectangle labelBox, int timerTextWidth)
	{
		return new Rectangle(labelBox.x + labelBox.width + EDIT_GAP, labelBox.y, timerTextWidth, labelBox.height);
	}

	/**
	 * The [edit] box sits just right of the label box (or of whatever follows it), same height.
	 */
	public static Rectangle editBoxBounds(Rectangle labelBox, int editTextWidth, int padding)
	{
		return new Rectangle(
			labelBox.x + labelBox.width + EDIT_GAP,
			labelBox.y,
			editTextWidth + pad(padding) * 2,
			labelBox.height);
	}

	static int pad(int padding)
	{
		return Math.max(0, padding);
	}
}
