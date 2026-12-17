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
	public static final String EDIT_TEXT = "edit";
	private static final Color EDIT_BACKGROUND = new Color(20, 20, 20, 200);
	private static final Color EDIT_BORDER = new Color(255, 200, 0);
	private static final Color EDIT_TEXT_COLOR = new Color(255, 200, 0);
	private static final Color MENU_BACKGROUND = new Color(0x5D5447);
	private static final Color MENU_HOVER_COLOR = Color.YELLOW;
	private static final Color TIMER_COLOR = new Color(220, 220, 220);

	private LabelRenderer()
	{
	}

	/**
	 * Draws a label with its text baseline starting at (x, y). Returns the label's box bounds,
	 * whether or not a box was actually drawn.
	 */
	public static Rectangle drawLabel(Graphics2D graphics, int x, int y, String text, LabelStyle style, LabelPadding padding)
	{
		return drawLabel(graphics, x, y, text, style, padding, System.currentTimeMillis());
	}

	/**
	 * As above, with animated effects drawn as they look at time {@code now} (milliseconds).
	 */
	public static Rectangle drawLabel(Graphics2D graphics, int x, int y, String text, LabelStyle style,
		LabelPadding padding, long now)
	{
		FontMetrics fm = graphics.getFontMetrics();
		int textWidth = fm.stringWidth(text);
		Rectangle box = LabelLayout.boxBounds(x, y, textWidth, fm.getAscent(), fm.getHeight(), padding);
		drawInBox(graphics, box, x, y, text, style, now);
		return box;
	}

	/**
	 * Draws over one row of the right-click menu: the option ("Take") in the game's own colors, then
	 * the item's name in its style, whose box fills the row.
	 */
	static void drawMenuRow(Graphics2D graphics, Rectangle row, int x, int y, String option, String target,
		LabelStyle style, boolean hovered, long now)
	{
		// Cover the game's text first, or it would show through a see-through background
		graphics.setColor(MENU_BACKGROUND);
		graphics.fillRect(row.x, row.y, row.width, row.height);

		String prefix = option + " ";
		drawInBox(graphics, row, x + graphics.getFontMetrics().stringWidth(prefix), y, target, style, now);

		graphics.setColor(Color.BLACK);
		graphics.drawString(prefix, x + 1, y + 1);
		graphics.setColor(hovered ? MENU_HOVER_COLOR : Color.WHITE);
		graphics.drawString(prefix, x, y);
	}

	private static void drawInBox(Graphics2D graphics, Rectangle box, int x, int y, String text, LabelStyle style, long now)
	{
		int textWidth = graphics.getFontMetrics().stringWidth(text);

		if (style.getBackground() != null)
		{
			graphics.setColor(style.getBackground());
			EffectRenderer.withAlpha(graphics, EffectRenderer.backgroundStrength(style, now),
				() -> graphics.fillRect(box.x, box.y, box.width, box.height));
		}
		// With a gradient the border (and its effect) shares the text's paint, so both blend the
		// same way. Past the text's ends the paint holds its end colors, so the sides match them.
		Paint textPaint = style.hasGradient()
			? new GradientPaint(x, 0, style.getTextColor(), x + Math.max(1, textWidth), 0, style.getGradientEnd())
			: style.getTextColor();
		Paint previous = graphics.getPaint();

		EffectRenderer.drawBorder(graphics, box, style, style.hasGradient() ? textPaint : style.getEffectColor(), now);

		graphics.setColor(new Color(0, 0, 0, style.getTextColor().getAlpha()));
		graphics.drawString(text, x + 1, y + 1);

		graphics.setPaint(textPaint);
		graphics.drawString(text, x, y);
		graphics.setPaint(previous);
	}

	/**
	 * Draws the despawn timer (e.g. "35s") just right of a label box. Returns the label box
	 * widened to cover the timer, so anything drawn after it lands further right.
	 */
	public static Rectangle drawTimer(Graphics2D graphics, Rectangle labelBox, int baselineY, String text)
	{
		Rectangle timer = LabelLayout.timerBounds(labelBox, graphics.getFontMetrics().stringWidth(text));
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, timer.x + 1, baselineY + 1);
		graphics.setColor(TIMER_COLOR);
		graphics.drawString(text, timer.x, baselineY);
		return labelBox.union(timer);
	}

	/**
	 * Draws the edit box to the right of a label box. Returns its bounds (the click target).
	 */
	public static Rectangle drawEditBox(Graphics2D graphics, Rectangle labelBox, int baselineY, LabelPadding padding)
	{
		FontMetrics fm = graphics.getFontMetrics();
		Rectangle box = LabelLayout.editBoxBounds(labelBox, fm.stringWidth(EDIT_TEXT), padding);

		graphics.setColor(EDIT_BACKGROUND);
		graphics.fillRect(box.x, box.y, box.width, box.height);
		graphics.setColor(EDIT_BORDER);
		graphics.drawRect(box.x, box.y, box.width - 1, box.height - 1);
		graphics.setColor(EDIT_TEXT_COLOR);
		graphics.drawString(EDIT_TEXT, box.x + padding.getHorizontal(), baselineY);

		return box;
	}
}
