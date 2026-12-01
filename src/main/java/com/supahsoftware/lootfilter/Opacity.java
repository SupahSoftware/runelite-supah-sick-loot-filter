package com.supahsoftware.lootfilter;

/**
 * Converts between packed ARGB colors and the 0 to 100% opacity the panel's slider shows.
 */
public final class Opacity
{
	private Opacity()
	{
	}

	public static int percent(int argb)
	{
		int alpha = (argb >>> 24) & 0xFF;
		return Math.round(alpha * 100f / 255f);
	}

	public static int withPercent(int argb, int percent)
	{
		int clamped = Math.max(0, Math.min(100, percent));
		int alpha = Math.round(clamped * 255f / 100f);
		return (alpha << 24) | (argb & 0xFFFFFF);
	}

	/**
	 * Swaps in a new RGB color while keeping the existing alpha.
	 */
	public static int keepAlpha(int oldArgb, int newRgb)
	{
		return (oldArgb & 0xFF000000) | (newRgb & 0xFFFFFF);
	}
}
