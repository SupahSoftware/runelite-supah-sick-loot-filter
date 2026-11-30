package com.supahsoftware.lootfilter;

import java.awt.Rectangle;
import lombok.Value;

/**
 * A clickable [edit] box drawn this frame, and what clicking it should open.
 */
@Value
public class EditHitbox
{
	Rectangle bounds;
	String itemName;
	/** The rule that decided this label's look, or null if none matched. */
	ItemFilterRule rule;
}
