package com.supahsoftware.lootfilter;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;

/**
 * Sidebar panel with two tabs: Rules and Styles.
 */
public class SupahSickLootFilterPanel extends PluginPanel
{
	private static final String RULES = "Rules";
	private static final String STYLES = "Styles";

	private final RulesTab rulesTab;
	private final StylesTab stylesTab;
	private final CardLayout cards = new CardLayout();
	private final JPanel cardPanel = new JPanel(cards);
	private final JButton rulesButton = tabButton(RULES);
	private final JButton stylesButton = tabButton(STYLES);
	private final JLabel groundItemsWarning = buildGroundItemsWarning();

	public SupahSickLootFilterPanel(FilterRuleService service, ColorPickerManager pickers, SoundLibrary sounds,
		Supplier<LabelPadding> labelPadding)
	{
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(10, 5, 10, 5));

		rulesTab = new RulesTab(service, pickers);
		// Rule style pickers list the styles, so rebuild rules whenever styles change
		stylesTab = new StylesTab(service, pickers, sounds, labelPadding, rulesTab::rebuild);

		JPanel tabBar = new JPanel(new GridLayout(1, 2, 4, 0));
		tabBar.setBackground(ColorScheme.DARK_GRAY_COLOR);
		tabBar.setBorder(new EmptyBorder(0, 0, 8, 0));
		tabBar.add(rulesButton);
		tabBar.add(stylesButton);
		rulesButton.addActionListener(e -> showTab(RULES));
		stylesButton.addActionListener(e -> showTab(STYLES));
		JPanel top = new JPanel(new BorderLayout(0, 8));
		top.setBackground(ColorScheme.DARK_GRAY_COLOR);
		top.add(groundItemsWarning, BorderLayout.NORTH);
		top.add(tabBar, BorderLayout.CENTER);
		top.add(new TransferBar(service, this::reload), BorderLayout.SOUTH);
		add(top, BorderLayout.NORTH);

		cardPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		cardPanel.add(rulesTab, RULES);
		cardPanel.add(stylesTab, STYLES);
		add(cardPanel, BorderLayout.CENTER);

		showTab(RULES);
	}

	/**
	 * Called from the in-game edit button.
	 */
	public void editRuleFor(ItemFilterRule matched, String itemName)
	{
		showTab(RULES);
		rulesTab.editRuleFor(matched, itemName);
	}

	public void setGroundItemsWarningVisible(boolean visible)
	{
		groundItemsWarning.setVisible(visible);
		revalidate();
	}

	/**
	 * Rebuilds both tabs from the service, e.g. after a profile switch.
	 */
	public void reload()
	{
		rulesTab.rebuild();
		stylesTab.rebuild();
	}

	/**
	 * Re-lays out the style previews, e.g. after a label padding setting changes.
	 */
	public void refreshPreviews()
	{
		stylesTab.revalidate();
		stylesTab.repaint();
	}

	private void showTab(String name)
	{
		cards.show(cardPanel, name);
		styleTab(rulesButton, RULES.equals(name));
		styleTab(stylesButton, STYLES.equals(name));
	}

	/**
	 * Plain buttons rather than toggle buttons: the look and feel forces white text on selected
	 * toggle buttons, which is hard to read on orange.
	 */
	private static void styleTab(JButton button, boolean selected)
	{
		button.setBackground(selected ? ColorScheme.BRAND_ORANGE : ColorScheme.DARKER_GRAY_COLOR);
		button.setForeground(selected ? ColorScheme.DARKER_GRAY_COLOR : Color.LIGHT_GRAY);
	}

	private static JLabel buildGroundItemsWarning()
	{
		JLabel label = new JLabel("<html><b>Ground Items is on</b>, so labels are drawn twice. "
			+ "Turn it off in RuneLite's plugin list.</html>");
		label.setOpaque(true);
		label.setBackground(new Color(120, 80, 0));
		label.setForeground(Color.WHITE);
		label.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 3, 0, 0, ColorScheme.BRAND_ORANGE),
			new EmptyBorder(6, 6, 6, 6)));
		label.setVisible(false);
		return label;
	}

	private static JButton tabButton(String text)
	{
		JButton button = new JButton(text);
		button.setFocusPainted(false);
		button.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		return button;
	}
}
