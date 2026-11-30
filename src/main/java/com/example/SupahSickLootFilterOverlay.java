package com.example;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class SupahSickLootFilterOverlay extends Overlay
{
	private static final int SCENE_SIZE = 104;

	private final Client client;
	private final SupahSickLootFilterConfig config;
	private final ItemManager itemManager;
	private final FilterRuleService filterRuleService;

	@Inject
	public SupahSickLootFilterOverlay(Client client, SupahSickLootFilterConfig config,
		ItemManager itemManager, FilterRuleService filterRuleService)
	{
		this.client = client;
		this.config = config;
		this.itemManager = itemManager;
		this.filterRuleService = filterRuleService;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enabled())
		{
			return null;
		}

		Scene scene = client.getScene();
		Tile[][][] tiles = scene.getTiles();
		int plane = client.getPlane();
		int combatLevel = client.getLocalPlayer() != null ? client.getLocalPlayer().getCombatLevel() : 0;

		for (int x = 0; x < SCENE_SIZE; x++)
		{
			for (int y = 0; y < SCENE_SIZE; y++)
			{
				Tile tile = tiles[plane][x][y];
				if (tile == null)
				{
					continue;
				}

				List<TileItem> items = tile.getGroundItems();
				if (items == null || items.isEmpty())
				{
					continue;
				}

				int fontHeight = graphics.getFontMetrics().getHeight();
				int stackIndex = 0;
				for (TileItem item : items)
				{
					String name = itemManager.getItemComposition(item.getId()).getName();
					if (name == null || name.equals("null"))
					{
						continue;
					}

					int quantity = item.getQuantity();
					ItemFilterRule matchedRule = filterRuleService.findMatchingRule(name, quantity, combatLevel);

					if (matchedRule != null && matchedRule.getAction() == ItemFilterRule.Action.HIDE)
					{
						continue;
					}

					LabelStyle style = LabelStyle.forRule(matchedRule);

					String displayText = quantity > 1 ? name + " (" + quantity + ")" : name;
					LocalPoint localPoint = tile.getLocalLocation();
					int height = tile.getItemLayer() != null ? tile.getItemLayer().getHeight() : 0;
					Point basePoint = Perspective.getCanvasTextLocation(client, graphics, localPoint, displayText, height + 20);
					if (basePoint == null)
					{
						continue;
					}

					int yOffset = LabelLayout.stackOffset(stackIndex, fontHeight, config.stackSpacing());
					Point textPoint = new Point(basePoint.getX(), basePoint.getY() - yOffset);
					renderLabel(graphics, textPoint, displayText, style);
					stackIndex++;
				}
			}
		}

		return null;
	}

	private void renderLabel(Graphics2D graphics, Point point, String text, LabelStyle style)
	{
		int x = point.getX();
		int y = point.getY();
		FontMetrics fm = graphics.getFontMetrics();
		int textWidth = fm.stringWidth(text);

		if (style.getBackground() != null || style.getBorder() != null)
		{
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
		}

		graphics.setColor(Color.BLACK);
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
	}
}
