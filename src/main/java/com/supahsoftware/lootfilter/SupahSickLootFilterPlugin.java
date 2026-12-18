package com.supahsoftware.lootfilter;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.GameState;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.FocusChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemQuantityChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "Supah Sick Loot Filter",
	// Our Plugin Hub name. RuneLite names the folder for our drop sounds after it.
	internalName = "supah-sick-loot-filter",
	description = "Filter and restyle ground item labels with priority rules",
	tags = {"ground", "items", "loot", "filter", "highlight", "hide", "value"}
)
public class SupahSickLootFilterPlugin extends Plugin
{
	@Inject
	private SupahSickLootFilterConfig config;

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
	private GroundItemMenu groundItemMenu;

	@Inject
	private MenuEntryOverlay menuEntryOverlay;

	@Inject
	private GroundItemsCheck groundItemsCheck;

	@Inject
	private FilterRuleService filterRuleService;

	@Inject
	private ColorPickerManager colorPickerManager;

	@Inject
	private ClientThread clientThread;

	@Inject
	private LootBeams lootBeams;

	@Inject
	private DropSounds dropSounds;

	@Inject
	private SoundLibrary soundLibrary;

	private NavigationButton navButton;
	private SupahSickLootFilterPanel panel;
	private EditModeInput editModeInput;

	@Override
	protected void startUp() throws IOException
	{
		soundLibrary.setFolder(getPluginDirectory());
		filterRuleService.load();
		panel = new SupahSickLootFilterPanel(filterRuleService, colorPickerManager, soundLibrary,
			() -> LabelPadding.of(config.labelPaddingHorizontal(), config.labelPaddingVertical()));
		navButton = NavigationButton.builder()
			.tooltip("Supah Sick Loot Filter")
			.icon(createIcon())
			.priority(5)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		overlayManager.add(overlay);
		overlayManager.add(menuEntryOverlay);
		editModeInput = new EditModeInput(keyManager, mouseManager, overlay, this::openEditor);
		editModeInput.register();

		updateGroundItemsWarning();
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(overlay);
		overlayManager.remove(menuEntryOverlay);
		editModeInput.unregister();
		clientThread.invokeLater(lootBeams::clear);
		clientThread.invokeLater(dropSounds::clear);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (config.enabled())
		{
			lootBeams.update();
			dropSounds.update();
		}
		else
		{
			lootBeams.clear();
			dropSounds.skipNewDrops();
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		dropSounds.itemSpawned(event.getTile(), event.getItem());
	}

	@Subscribe
	public void onItemQuantityChanged(ItemQuantityChanged event)
	{
		dropSounds.quantityChanged(event.getTile(), event.getItem(), event.getOldQuantity(), event.getNewQuantity());
	}

	/**
	 * Beams belong to the loaded scene, so drop them whenever it goes away (loading, hopping, logout).
	 * Drops already heard are remembered while loading, since the same items come right back.
	 */
	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			lootBeams.clear();
		}
		if (event.getGameState() == GameState.HOPPING || event.getGameState() == GameState.LOGIN_SCREEN)
		{
			dropSounds.clear();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		boolean ourToggle = event.getGroup().equals(SupahSickLootFilterConfig.CONFIG_GROUP)
			&& event.getKey().equals(SupahSickLootFilterConfig.ENABLED_KEY);
		if (ourToggle || GroundItemsCheck.isGroundItemsToggle(event.getGroup(), event.getKey()))
		{
			updateGroundItemsWarning();
		}
		if (event.getGroup().equals(SupahSickLootFilterConfig.CONFIG_GROUP)
			&& (event.getKey().equals(SupahSickLootFilterConfig.PADDING_HORIZONTAL_KEY)
				|| event.getKey().equals(SupahSickLootFilterConfig.PADDING_VERTICAL_KEY)))
		{
			SwingUtilities.invokeLater(panel::refreshPreviews);
		}
	}

	/**
	 * With Ground Items on too, every label is drawn twice. We can't switch it off for the user
	 * (Plugin Hub rules), so the panel asks them to.
	 */
	private void updateGroundItemsWarning()
	{
		boolean warn = GroundItemsCheck.shouldWarn(config.enabled(), groundItemsCheck.isGroundItemsEnabled());
		SwingUtilities.invokeLater(() -> panel.setGroundItemsWarningVisible(warn));
	}

	/**
	 * Colors the item's name in its menu entry, as its rule asks. Anything fancier than a text
	 * color is drawn by {@link MenuEntryOverlay} once the menu is open.
	 */
	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.enabled())
		{
			return;
		}

		MenuEntry menuEntry = event.getMenuEntry();
		LabelStyle style = groundItemMenu.styleFor(menuEntry);
		if (style != null)
		{
			menuEntry.setTarget(ColorUtil.wrapWithColorTag(Text.removeTags(menuEntry.getTarget()), style.getTextColor()));
		}
	}

	@Subscribe
	public void onFocusChanged(FocusChanged event)
	{
		if (!event.isFocused())
		{
			editModeInput.releaseAlt();
		}
	}

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		filterRuleService.load();
		SwingUtilities.invokeLater(panel::reload);
	}

	private void openEditor(EditHitbox hitbox)
	{
		clientToolbar.openPanel(navButton);
		panel.editRuleFor(hitbox.getRule(), hitbox.getItemName());
	}

	private static BufferedImage createIcon()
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
