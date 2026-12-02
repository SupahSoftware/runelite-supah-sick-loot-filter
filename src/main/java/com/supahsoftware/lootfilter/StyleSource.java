package com.supahsoftware.lootfilter;

import java.awt.Color;

/**
 * Anything that carries label styling: a rule with its own custom look, or a predefined style.
 * Lets the panel's style editor and {@link LabelStyle} treat both the same way.
 */
public interface StyleSource
{
	Color getColor();

	void setColor(Color color);

	boolean isGradient();

	void setGradient(boolean gradient);

	Color getGradientEndColor();

	void setGradientRgb(int rgb);

	boolean isBorder();

	void setBorder(boolean border);

	Color getBorderColor();

	void setBorderRgb(int rgb);

	boolean isBackground();

	void setBackground(boolean background);

	Color getBackgroundColor();

	void setBackgroundArgb(int argb);

	LabelEffect getEffect();

	void setEffect(LabelEffect effect);
}
