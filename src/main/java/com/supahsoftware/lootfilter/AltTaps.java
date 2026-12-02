package com.supahsoftware.lootfilter;

/**
 * Tracks Alt presses: two quick taps hide every label, and the next Alt press of any kind brings
 * them back. Times are in milliseconds. Key repeat (presses while already down) is ignored.
 */
class AltTaps
{
	/** Longest a press can be held and still count as a tap. */
	static final long TAP_MAX_MS = 300;
	/** Longest gap between the first tap's release and the second press. */
	static final long DOUBLE_TAP_WINDOW_MS = 300;

	private static final long NONE = Long.MIN_VALUE;

	private boolean down;
	private boolean hidden;
	/** The current press already did something (hid or showed), so its release isn't a tap. */
	private boolean pressUsed;
	private long pressedAt = NONE;
	private long lastTapEnd = NONE;

	boolean isHidden()
	{
		return hidden;
	}

	void press(long now)
	{
		if (down)
		{
			return;
		}
		down = true;
		pressedAt = now;

		if (hidden)
		{
			hidden = false;
			pressUsed = true;
			lastTapEnd = NONE;
		}
		else if (lastTapEnd != NONE && now - lastTapEnd <= DOUBLE_TAP_WINDOW_MS)
		{
			hidden = true;
			pressUsed = true;
			lastTapEnd = NONE;
		}
	}

	void release(long now)
	{
		if (!down)
		{
			return;
		}
		down = false;

		if (pressUsed)
		{
			pressUsed = false;
			return;
		}
		lastTapEnd = now - pressedAt <= TAP_MAX_MS ? now : NONE;
	}

	/**
	 * Forgets a press in progress (e.g. the window lost focus mid-press). Labels stay as they are.
	 */
	void reset()
	{
		down = false;
		pressUsed = false;
		lastTapEnd = NONE;
	}
}
