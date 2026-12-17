package com.supahsoftware.lootfilter;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.Text;

/**
 * Redraws ground item rows of the open right-click menu whose look needs more than a text color,
 * since the game's own menu can only do colored text.
 */
class MenuEntryOverlay extends Overlay
{
	private final Client client;
	private final SupahSickLootFilterConfig config;
	private final GroundItemMenu groundItemMenu;

	@Inject
	MenuEntryOverlay(Client client, SupahSickLootFilterConfig config, GroundItemMenu groundItemMenu)
	{
		this.client = client;
		this.config = config;
		this.groundItemMenu = groundItemMenu;
		setPosition(OverlayPosition.DYNAMIC);
		// The only layer drawn after the menu
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		// A menu too tall for the screen scrolls, so its rows aren't where MenuLayout expects.
		// Those entries keep the plain text color.
		if (!config.enabled() || !client.isMenuOpen() || client.isMenuScrollable())
		{
			return null;
		}

		Menu menu = client.getMenu();
		MenuEntry[] entries = menu.getMenuEntries();
		Point mouse = client.getMouseCanvasPosition();
		Shape previousClip = graphics.getClip();
		graphics.setFont(FontManager.getRunescapeBoldFont());
		// Keeps the glow from spilling out of the menu
		graphics.clipRect(menu.getMenuX(), menu.getMenuY(), menu.getMenuWidth(), menu.getMenuHeight());

		for (int i = 0; i < entries.length; i++)
		{
			LabelStyle style = groundItemMenu.styleFor(entries[i]);
			if (style == null || style.isPlainText())
			{
				continue;
			}
			Rectangle row = MenuLayout.rowBounds(menu.getMenuX(), menu.getMenuY(), menu.getMenuWidth(), entries.length, i);
			boolean hovered = mouse != null && row.contains(mouse.getX(), mouse.getY());
			LabelRenderer.drawMenuRow(graphics, row, MenuLayout.textX(menu.getMenuX()), MenuLayout.baseline(row),
				Text.removeTags(entries[i].getOption()), Text.removeTags(entries[i].getTarget()), style, hovered,
				System.currentTimeMillis());
		}

		graphics.setClip(previousClip);
		return null;
	}
}
