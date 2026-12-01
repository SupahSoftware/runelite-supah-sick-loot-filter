package com.supahsoftware.lootfilter;

import java.awt.Rectangle;

/**
 * Screen-space layout math for ground item labels.
 */
public final class LabelLayout
{
	/** Horizontal gap between a label's box and whatever sits right of it (timer, [edit] box). */
	public static final int EDIT_GAP = 3;

	private LabelLayout()
	{
	}

	/**
	 * Height of one label line, including room for the box padding so boxed
	 * and unboxed labels in the same stack line up.
	 */
	public static int lineHeight(int fontHeight, LabelPadding padding)
	{
		return fontHeight + padding.getVertical() * 2;
	}

	/**
	 * How far up (in pixels) the label at {@code stackIndex} sits above the first label on its tile.
	 */
	public static int stackOffset(int stackIndex, int fontHeight, int spacing, LabelPadding padding)
	{
		return stackIndex * (lineHeight(fontHeight, padding) + Math.max(0, spacing));
	}

	/**
	 * The box drawn around a label whose text baseline starts at (textX, baselineY).
	 */
	public static Rectangle boxBounds(int textX, int baselineY, int textWidth, int ascent, int fontHeight, LabelPadding padding)
	{
		return new Rectangle(
			textX - padding.getHorizontal(),
			baselineY - ascent - padding.getVertical(),
			textWidth + padding.getHorizontal() * 2,
			lineHeight(fontHeight, padding));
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
	public static Rectangle editBoxBounds(Rectangle labelBox, int editTextWidth, LabelPadding padding)
	{
		return new Rectangle(
			labelBox.x + labelBox.width + EDIT_GAP,
			labelBox.y,
			editTextWidth + padding.getHorizontal() * 2,
			labelBox.height);
	}
}
