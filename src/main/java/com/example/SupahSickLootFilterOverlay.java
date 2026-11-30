package com.example;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import lombok.Setter;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class SupahSickLootFilterOverlay extends Overlay
{
	private static final int SCENE_SIZE = 104;

	private final Client client;
	private final SupahSickLootFilterConfig config;
	private final FilterRuleService filterRuleService;
	private final GroundItemLookup groundItemLookup;

	/** While true, hidden items are shown too and every label gets an [edit] box. */
	@Setter
	private volatile boolean altHeld;

	/** [edit] boxes drawn in the last frame, swapped in whole each frame. */
	private volatile List<EditHitbox> editHitboxes = Collections.emptyList();

	@Inject
	public SupahSickLootFilterOverlay(Client client, SupahSickLootFilterConfig config,
		FilterRuleService filterRuleService, GroundItemLookup groundItemLookup)
	{
		this.client = client;
		this.config = config;
		this.filterRuleService = filterRuleService;
		this.groundItemLookup = groundItemLookup;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	/**
	 * The [edit] box under a canvas point, if one was drawn there last frame.
	 */
	public EditHitbox findEditHitbox(java.awt.Point point)
	{
		if (!altHeld)
		{
			return null;
		}
		for (EditHitbox hitbox : editHitboxes)
		{
			if (hitbox.getBounds().contains(point))
			{
				return hitbox;
			}
		}
		return null;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enabled())
		{
			editHitboxes = Collections.emptyList();
			return null;
		}

		boolean showAll = altHeld;
		List<EditHitbox> hitboxes = showAll ? new ArrayList<>() : Collections.emptyList();

		Scene scene = client.getScene();
		Tile[][][] tiles = scene.getTiles();
		int plane = client.getPlane();
		int fontHeight = graphics.getFontMetrics().getHeight();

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

				int stackIndex = 0;
				for (TileItem tileItem : items)
				{
					GroundItem item = groundItemLookup.lookup(tileItem.getId(), tileItem.getQuantity());
					if (item == null)
					{
						continue;
					}

					ItemFilterRule matchedRule = filterRuleService.findMatchingRule(item);
					boolean hidden = matchedRule != null && matchedRule.getAction() == ItemFilterRule.Action.HIDE;
					if (hidden && !showAll)
					{
						continue;
					}

					LabelStyle style = hidden ? LabelStyle.HIDDEN : filterRuleService.styleFor(matchedRule);
					String name = item.getName();
					int quantity = item.getQuantity();
					String displayText = quantity > 1 ? name + " (" + quantity + ")" : name;

					LocalPoint localPoint = tile.getLocalLocation();
					int height = tile.getItemLayer() != null ? tile.getItemLayer().getHeight() : 0;
					Point basePoint = Perspective.getCanvasTextLocation(client, graphics, localPoint, displayText, height + 20);
					if (basePoint == null)
					{
						continue;
					}

					int textX = basePoint.getX();
					int textY = basePoint.getY() - LabelLayout.stackOffset(stackIndex, fontHeight, config.stackSpacing());
					Rectangle labelBox = LabelRenderer.drawLabel(graphics, textX, textY, displayText, style);

					if (showAll)
					{
						Rectangle editBox = LabelRenderer.drawEditBox(graphics, labelBox, textY);
						hitboxes.add(new EditHitbox(editBox, name, matchedRule));
					}

					stackIndex++;
				}
			}
		}

		editHitboxes = hitboxes;
		return null;
	}
}
