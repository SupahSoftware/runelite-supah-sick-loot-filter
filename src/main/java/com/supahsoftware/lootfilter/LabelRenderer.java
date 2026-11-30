package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;

/**
 * Draws ground item labels. Shared by the game overlay and the style preview in the panel.
 */
public final class LabelRenderer
{
	public static final String EDIT_TEXT = "[edit]";
	private static final Color EDIT_BACKGROUND = new Color(20, 20, 20, 200);
	private static final Color EDIT_BORDER = new Color(255, 200, 0);
	private static final Color EDIT_TEXT_COLOR = new Color(255, 200, 0);

	private LabelRenderer()
	{
	}

	/**
	 * Draws a label with its text baseline starting at (x, y). Returns the label's box bounds,
	 * whether or not a box was actually drawn.
	 */
	public static Rectangle drawLabel(Graphics2D graphics, int x, int y, String text, LabelStyle style)
	{
		FontMetrics fm = graphics.getFontMetrics();
		int textWidth = fm.stringWidth(text);
		Rectangle box = LabelLayout.boxBounds(x, y, textWidth, fm.getAscent(), fm.getHeight());

		if (style.getBackground() != null)
		{
			graphics.setColor(style.getBackground());
			graphics.fillRect(box.x, box.y, box.width, box.height);
		}
		if (style.getBorder() != null)
		{
			graphics.setColor(style.getBorder());
			graphics.drawRect(box.x, box.y, box.width - 1, box.height - 1);
		}

		graphics.setColor(new Color(0, 0, 0, style.getTextColor().getAlpha()));
		graphics.drawString(text, x + 1, y + 1);

		if (style.hasGradient())
		{
			Paint previous = graphics.getPaint();
			graphics.setPaint(new GradientPaint(x, 0, style.getTextColor(), x + Math.max(1, textWidth), 0, style.getGradientEnd()));
			graphics.drawString(text, x, y);
			graphics.setPaint(previous);
		}
		else
		{
			graphics.setColor(style.getTextColor());
			graphics.drawString(text, x, y);
		}

		return box;
	}

	/**
	 * Draws the [edit] box to the right of a label box. Returns its bounds (the click target).
	 */
	public static Rectangle drawEditBox(Graphics2D graphics, Rectangle labelBox, int baselineY)
	{
		FontMetrics fm = graphics.getFontMetrics();
		Rectangle box = LabelLayout.editBoxBounds(labelBox, fm.stringWidth(EDIT_TEXT));

		graphics.setColor(EDIT_BACKGROUND);
		graphics.fillRect(box.x, box.y, box.width, box.height);
		graphics.setColor(EDIT_BORDER);
		graphics.drawRect(box.x, box.y, box.width - 1, box.height - 1);
		graphics.setColor(EDIT_TEXT_COLOR);
		graphics.drawString(EDIT_TEXT, box.x + LabelLayout.BOX_PADDING, baselineY);

		return box;
	}
}
