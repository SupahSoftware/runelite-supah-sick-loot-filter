package com.supahsoftware.lootfilter;

import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseManager;

/**
 * Holding Alt puts the overlay in edit mode, and double tapping it hides every label until the
 * next Alt press. Clicking an edit box hands its hitbox to a callback
 * (on the Swing thread) and keeps the click from reaching the game.
 */
class EditModeInput
{
	private final KeyManager keyManager;
	private final MouseManager mouseManager;
	private final SupahSickLootFilterOverlay overlay;
	private final Consumer<EditHitbox> onEdit;

	EditModeInput(KeyManager keyManager, MouseManager mouseManager, SupahSickLootFilterOverlay overlay, Consumer<EditHitbox> onEdit)
	{
		this.keyManager = keyManager;
		this.mouseManager = mouseManager;
		this.overlay = overlay;
		this.onEdit = onEdit;
	}

	void register()
	{
		keyManager.registerKeyListener(altListener);
		mouseManager.registerMouseListener(clickListener);
	}

	void unregister()
	{
		keyManager.unregisterKeyListener(altListener);
		mouseManager.unregisterMouseListener(clickListener);
		releaseAlt();
	}

	/**
	 * Treats Alt as released, e.g. when the window loses focus. Hidden labels stay hidden.
	 */
	void releaseAlt()
	{
		altTaps.reset();
		overlay.setAltHeld(false);
	}

	private final AltTaps altTaps = new AltTaps();

	private final KeyListener altListener = new KeyListener()
	{
		@Override
		public void keyTyped(KeyEvent e)
		{
		}

		@Override
		public void keyPressed(KeyEvent e)
		{
			if (e.getKeyCode() == KeyEvent.VK_ALT)
			{
				altTaps.press(e.getWhen());
				overlay.setLabelsHidden(altTaps.isHidden());
				overlay.setAltHeld(true);
			}
		}

		@Override
		public void keyReleased(KeyEvent e)
		{
			if (e.getKeyCode() == KeyEvent.VK_ALT)
			{
				altTaps.release(e.getWhen());
				overlay.setAltHeld(false);
			}
		}
	};

	private final MouseAdapter clickListener = new MouseAdapter()
	{
		// A press on an edit box swallows its release too, and the release hands off to the
		// click event (which only fires if the mouse didn't move in between).
		private boolean swallowRelease;
		private boolean swallowClick;

		@Override
		public MouseEvent mousePressed(MouseEvent e)
		{
			swallowClick = false;
			if (!SwingUtilities.isLeftMouseButton(e))
			{
				return e;
			}

			EditHitbox hitbox = overlay.findEditHitbox(e.getPoint());
			if (hitbox != null)
			{
				swallowRelease = true;
				e.consume();
				SwingUtilities.invokeLater(() -> onEdit.accept(hitbox));
			}
			return e;
		}

		@Override
		public MouseEvent mouseReleased(MouseEvent e)
		{
			if (swallowRelease)
			{
				swallowRelease = false;
				swallowClick = true;
				e.consume();
			}
			return e;
		}

		@Override
		public MouseEvent mouseClicked(MouseEvent e)
		{
			if (swallowClick)
			{
				swallowClick = false;
				e.consume();
			}
			return e;
		}
	};
}
