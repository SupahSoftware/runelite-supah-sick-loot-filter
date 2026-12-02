package com.supahsoftware.lootfilter;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * An animated effect on a label's box. Effects use the border's look: the gradient when one is
 * on, else the border color, else the text color.
 */
@Getter
@RequiredArgsConstructor
public enum LabelEffect
{
	NONE("None"),
	/** A dashed border whose dashes crawl around the box. */
	ANTS("Marching ants"),
	/** A bright comet with a fading tail running around the border. */
	TRACER("Tracer"),
	/** A soft halo just outside the box. */
	GLOW("Glow"),
	/** The border and background breathe brighter and dimmer. */
	PULSE("Pulse");

	private final String displayName;

	/** Old saved styles have no effect, and an unknown one (from a newer version) loads as null. */
	static LabelEffect orNone(LabelEffect effect)
	{
		return effect != null ? effect : NONE;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
