package com.example;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.events.FocusChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Supah Sick Loot Filter"
)
public class SupahSickLootFilterPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private SupahSickLootFilterConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private SupahSickLootFilterOverlay overlay;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private KeyManager keyManager;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private GroundItemLookup groundItemLookup;

	@Inject
	private FilterRuleService filterRuleService;

	private NavigationButton navButton;
	private SupahSickLootFilterPanel panel;
	private Plugin groundItemsPlugin;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Supah Sick Loot Filter started!");

		filterRuleService.load();
		panel = new SupahSickLootFilterPanel(filterRuleService);

		final BufferedImage icon = createIcon();
		navButton = NavigationButton.builder()
			.tooltip("Supah Sick Loot Filter")
			.icon(icon)
			.priority(5)
			.panel(panel)
			.build();

		clientToolbar.addNavigation(navButton);
		overlayManager.add(overlay);
		keyManager.registerKeyListener(altListener);
		mouseManager.registerMouseListener(editClickListener);

		if (config.enabled())
		{
			disableGroundItems();
		}
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Supah Sick Loot Filter stopped!");
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(overlay);
		keyManager.unregisterKeyListener(altListener);
		mouseManager.unregisterMouseListener(editClickListener);
		overlay.setAltHeld(false);
		enableGroundItems();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!event.getGroup().equals(SupahSickLootFilterConfig.CONFIG_GROUP))
		{
			return;
		}

		if (event.getKey().equals("enabled"))
		{
			if (config.enabled())
			{
				disableGroundItems();
			}
			else
			{
				enableGroundItems();
			}
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.enabled())
		{
			return;
		}

		MenuAction type = event.getMenuEntry().getType();
		if (type != MenuAction.GROUND_ITEM_FIRST_OPTION
			&& type != MenuAction.GROUND_ITEM_SECOND_OPTION
			&& type != MenuAction.GROUND_ITEM_THIRD_OPTION
			&& type != MenuAction.GROUND_ITEM_FOURTH_OPTION
			&& type != MenuAction.GROUND_ITEM_FIFTH_OPTION)
		{
			return;
		}

		MenuEntry menuEntry = event.getMenuEntry();
		int itemId = menuEntry.getIdentifier();
		int quantity = getGroundItemQuantity(itemId, event.getActionParam0(), event.getActionParam1());
		GroundItem item = groundItemLookup.lookup(itemId, quantity);
		if (item == null)
		{
			return;
		}

		ItemFilterRule matched = filterRuleService.findMatchingRule(item);
		if (matched == null)
		{
			return;
		}

		if (matched.getAction() == ItemFilterRule.Action.HIDE)
		{
			client.setMenuEntries(removeEntry(client.getMenuEntries(), menuEntry));
		}
		else if (matched.getAction() == ItemFilterRule.Action.SHOW)
		{
			String cleanTarget = Text.removeTags(menuEntry.getTarget());
			Color color = filterRuleService.styleFor(matched).getTextColor();
			menuEntry.setTarget(ColorUtil.wrapWithColorTag(cleanTarget, color));
		}
	}

	@Subscribe
	public void onFocusChanged(FocusChanged event)
	{
		if (!event.isFocused())
		{
			overlay.setAltHeld(false);
		}
	}

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		filterRuleService.load();
		SwingUtilities.invokeLater(panel::reload);
	}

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
				overlay.setAltHeld(true);
			}
		}

		@Override
		public void keyReleased(KeyEvent e)
		{
			if (e.getKeyCode() == KeyEvent.VK_ALT)
			{
				overlay.setAltHeld(false);
			}
		}
	};

	private final MouseAdapter editClickListener = new MouseAdapter()
	{
		// Set when a press landed on an [edit] box, so its release and click are swallowed too.
		// A click event only follows if the mouse didn't move, so the release hands off to it.
		private boolean swallowing;
		private boolean swallowClick;

		@Override
		public MouseEvent mousePressed(MouseEvent e)
		{
			swallowClick = false;
			if (!config.enabled() || !SwingUtilities.isLeftMouseButton(e))
			{
				return e;
			}

			EditHitbox hitbox = overlay.findEditHitbox(e.getPoint());
			if (hitbox == null)
			{
				return e;
			}

			swallowing = true;
			e.consume();
			SwingUtilities.invokeLater(() ->
			{
				clientToolbar.openPanel(navButton);
				panel.editRuleFor(hitbox.getRule(), hitbox.getItemName());
			});
			return e;
		}

		@Override
		public MouseEvent mouseReleased(MouseEvent e)
		{
			if (swallowing)
			{
				swallowing = false;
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

	private int getGroundItemQuantity(int itemId, int sceneX, int sceneY)
	{
		Scene scene = client.getScene();
		Tile[][][] tiles = scene.getTiles();
		int plane = client.getPlane();

		if (sceneX < 0 || sceneY < 0 || sceneX >= 104 || sceneY >= 104)
		{
			return 1;
		}

		Tile tile = tiles[plane][sceneX][sceneY];
		if (tile == null)
		{
			return 1;
		}

		List<TileItem> items = tile.getGroundItems();
		if (items == null)
		{
			return 1;
		}

		for (TileItem item : items)
		{
			if (item.getId() == itemId)
			{
				return item.getQuantity();
			}
		}

		return 1;
	}

	private MenuEntry[] removeEntry(MenuEntry[] entries, MenuEntry toRemove)
	{
		List<MenuEntry> filtered = new ArrayList<>();
		for (MenuEntry entry : entries)
		{
			if (entry != toRemove)
			{
				filtered.add(entry);
			}
		}
		return filtered.toArray(new MenuEntry[0]);
	}

	private Plugin findGroundItemsPlugin()
	{
		if (groundItemsPlugin == null)
		{
			for (Plugin plugin : pluginManager.getPlugins())
			{
				if (plugin.getClass().getAnnotation(PluginDescriptor.class).name().equals("Ground Items"))
				{
					groundItemsPlugin = plugin;
					break;
				}
			}
		}
		return groundItemsPlugin;
	}

	private void disableGroundItems()
	{
		Plugin plugin = findGroundItemsPlugin();
		if (plugin != null && pluginManager.isPluginEnabled(plugin))
		{
			log.debug("Disabling Ground Items plugin");
			pluginManager.setPluginEnabled(plugin, false);
			try
			{
				pluginManager.stopPlugin(plugin);
			}
			catch (Exception e)
			{
				log.warn("Failed to stop Ground Items plugin", e);
			}
		}
	}

	private void enableGroundItems()
	{
		Plugin plugin = findGroundItemsPlugin();
		if (plugin != null && !pluginManager.isPluginEnabled(plugin))
		{
			log.debug("Re-enabling Ground Items plugin");
			pluginManager.setPluginEnabled(plugin, true);
			try
			{
				pluginManager.startPlugin(plugin);
			}
			catch (Exception e)
			{
				log.warn("Failed to start Ground Items plugin", e);
			}
		}
	}

	private BufferedImage createIcon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(255, 215, 0));
		g.fillRect(2, 4, 12, 10);
		g.setColor(new Color(200, 160, 0));
		g.drawRect(2, 4, 12, 10);
		g.setColor(Color.WHITE);
		g.fillRect(5, 1, 6, 4);
		g.dispose();
		return image;
	}

	@Provides
	SupahSickLootFilterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SupahSickLootFilterConfig.class);
	}
}
