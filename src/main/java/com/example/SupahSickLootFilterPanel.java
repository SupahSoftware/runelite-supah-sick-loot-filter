package com.example;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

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
	private final JToggleButton rulesButton = tabButton(RULES);
	private final JToggleButton stylesButton = tabButton(STYLES);

	public SupahSickLootFilterPanel(FilterRuleService service)
	{
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(10, 5, 10, 5));

		rulesTab = new RulesTab(service);
		// Rule style pickers list the styles, so rebuild rules whenever styles change
		stylesTab = new StylesTab(service, rulesTab::rebuild);

		JPanel tabBar = new JPanel(new GridLayout(1, 2, 4, 0));
		tabBar.setBackground(ColorScheme.DARK_GRAY_COLOR);
		tabBar.setBorder(new EmptyBorder(0, 0, 8, 0));
		ButtonGroup group = new ButtonGroup();
		group.add(rulesButton);
		group.add(stylesButton);
		tabBar.add(rulesButton);
		tabBar.add(stylesButton);
		rulesButton.addActionListener(e -> showTab(RULES));
		stylesButton.addActionListener(e -> showTab(STYLES));
		add(tabBar, BorderLayout.NORTH);

		cardPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		cardPanel.add(rulesTab, RULES);
		cardPanel.add(stylesTab, STYLES);
		add(cardPanel, BorderLayout.CENTER);

		showTab(RULES);
	}

	/**
	 * Called from the in-game [edit] button.
	 */
	public void editRuleFor(ItemFilterRule matched, String itemName)
	{
		showTab(RULES);
		rulesTab.editRuleFor(matched, itemName);
	}

	/**
	 * Rebuilds both tabs from the service, e.g. after a profile switch.
	 */
	public void reload()
	{
		rulesTab.rebuild();
		stylesTab.rebuild();
	}

	private void showTab(String name)
	{
		cards.show(cardPanel, name);
		rulesButton.setSelected(RULES.equals(name));
		stylesButton.setSelected(STYLES.equals(name));
		updateTabColors();
	}

	private void updateTabColors()
	{
		for (JToggleButton button : new JToggleButton[]{rulesButton, stylesButton})
		{
			button.setBackground(button.isSelected() ? ColorScheme.BRAND_ORANGE : ColorScheme.DARKER_GRAY_COLOR);
			button.setForeground(button.isSelected() ? Color.BLACK : Color.LIGHT_GRAY);
		}
	}

	private static JToggleButton tabButton(String text)
	{
		JToggleButton button = new JToggleButton(text);
		button.setFocusPainted(false);
		button.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		return button;
	}
}
