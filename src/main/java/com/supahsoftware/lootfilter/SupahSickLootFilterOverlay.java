package com.supahsoftware.lootfilter;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import lombok.Setter;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

class SupahSickLootFilterOverlay extends Overlay
{
	/** How far above the tile (in local height units) the first label sits. */
	private static final int LABEL_HEIGHT_OFFSET = 20;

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
	SupahSickLootFilterOverlay(Client client, SupahSickLootFilterConfig config,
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
	EditHitbox findEditHitbox(java.awt.Point point)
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
		boolean editMode = altHeld;
		List<EditHitbox> hitboxes = new ArrayList<>();

		if (config.enabled())
		{
			FrameState frame = new FrameState(editMode,
				LabelPadding.of(config.labelPaddingHorizontal(), config.labelPaddingVertical()),
				config.onlyTakeable() ? client.getVarbitValue(VarbitID.IRONMAN) : Takeability.NORMAL_ACCOUNT,
				config.hoverHighlight() ? mousePoint() : null);
			Tile[][] tiles = client.getScene().getTiles()[client.getPlane()];
			for (int x = 0; x < Constants.SCENE_SIZE; x++)
			{
				for (int y = 0; y < Constants.SCENE_SIZE; y++)
				{
					Tile tile = tiles[x][y];
					if (tile != null && tile.getGroundItems() != null)
					{
						renderTile(graphics, tile, frame, hitboxes);
					}
				}
			}
		}

		editHitboxes = hitboxes;
		return null;
	}

	/**
	 * Draws one tile's labels stacked upwards. In edit mode (Alt held) hidden items are drawn
	 * too and each label gets an [edit] box, recorded in hitboxes.
	 */
	private void renderTile(Graphics2D graphics, Tile tile, FrameState frame, List<EditHitbox> hitboxes)
	{
		int fontHeight = graphics.getFontMetrics().getHeight();
		LabelPadding padding = frame.padding;
		boolean editMode = frame.editMode;
		int zOffset = (tile.getItemLayer() != null ? tile.getItemLayer().getHeight() : 0) + LABEL_HEIGHT_OFFSET;
		int stackIndex = 0;

		for (TileItem tileItem : tile.getGroundItems())
		{
			GroundItem item = groundItemLookup.lookup(tileItem.getId(), tileItem.getQuantity());
			if (item == null)
			{
				continue;
			}

			ItemFilterRule rule = filterRuleService.findMatchingRule(item);
			boolean takeable = Takeability.isTakeable(tileItem.getOwnership(), frame.accountType);
			boolean hidden = ItemVisibility.isHidden(rule, takeable);
			if (hidden && !editMode)
			{
				continue;
			}

			String text = item.getLabelText();
			Point base = Perspective.getCanvasTextLocation(client, graphics, tile.getLocalLocation(), text, zOffset);
			if (base == null)
			{
				continue;
			}

			int textY = base.getY() - LabelLayout.stackOffset(stackIndex++, fontHeight, config.stackSpacing(), padding);
			LabelStyle style = hidden ? LabelStyle.HIDDEN : filterRuleService.styleFor(rule);
			Rectangle labelBox = LabelRenderer.drawLabel(graphics, base.getX(), textY, text, style, padding, frame.mouse);

			if (config.showDespawnTimer())
			{
				int seconds = DespawnTimer.secondsLeft(tileItem.getDespawnTime(), client.getTickCount());
				if (seconds > 0)
				{
					labelBox = LabelRenderer.drawTimer(graphics, labelBox, textY, DespawnTimer.label(seconds));
				}
			}

			if (editMode)
			{
				Rectangle editBox = LabelRenderer.drawEditBox(graphics, labelBox, textY, padding);
				hitboxes.add(new EditHitbox(editBox, item.getName(), rule));
			}
		}
	}

	private java.awt.Point mousePoint()
	{
		Point mouse = client.getMouseCanvasPosition();
		return mouse != null ? new java.awt.Point(mouse.getX(), mouse.getY()) : null;
	}

	/** Settings and input read once per frame instead of once per item. */
	@Value
	private static class FrameState
	{
		boolean editMode;
		LabelPadding padding;
		int accountType;
		/** Where the mouse is, for the hover highlight; null when that's off. */
		java.awt.Point mouse;
	}
}
