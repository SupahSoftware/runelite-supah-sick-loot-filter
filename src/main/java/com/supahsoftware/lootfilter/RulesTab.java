package com.supahsoftware.lootfilter;

import java.awt.BorderLayout;
import java.awt.Container;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import javax.swing.BoxLayout;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;

/**
 * The rule list: priority ordered (first match wins), searchable, drag to reorder.
 */
class RulesTab extends JPanel implements RuleRow.Listener
{
	private final FilterRuleService service;
	private final ColorPickerManager pickers;
	private final List<ItemFilterRule> rules;
	private final RuleListPanel listPanel;
	private final JTextField searchField;

	// Identity set: ItemFilterRule's equals() is value based, and two rules can look identical.
	private final Set<ItemFilterRule> expandedRules = Collections.newSetFromMap(new IdentityHashMap<>());

	private String searchQuery = "";
	/** A rule to scroll to (and focus, if it's blank) after the next rebuild. */
	private ItemFilterRule revealAfterRebuild;

	RulesTab(FilterRuleService service, ColorPickerManager pickers)
	{
		this.service = service;
		this.pickers = pickers;
		this.rules = service.getRules();
		this.listPanel = new RuleListPanel(rules, this::moveRule);

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPopupMenu addMenu = new JPopupMenu();
		for (ItemFilterRule.RuleType type : ItemFilterRule.RuleType.values())
		{
			if (type == ItemFilterRule.RuleType.DEFAULT)
			{
				continue;
			}
			JMenuItem item = new JMenuItem(type.toString());
			item.addActionListener(e -> addRule(type));
			addMenu.add(item);
		}

		searchField = PanelUi.fillWidth(PanelUi.textField("Search rules...", "", null, text ->
		{
			searchQuery = text.toLowerCase();
			rebuild();
		}));

		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.add(PanelUi.header("Loot Filter Rules", "Add a rule", button -> addMenu.show(button, 0, button.getHeight())));
		header.add(PanelUi.vgap(5));
		header.add(searchField);
		header.add(PanelUi.vgap(3));
		header.add(PanelUi.hint("First matching rule wins. Drag ≡ to reorder."));
		header.add(PanelUi.hint("GE value rules go after item rules."));
		header.add(PanelUi.vgap(2));

		add(header, BorderLayout.NORTH);
		add(listPanel, BorderLayout.CENTER);
		rebuild();
	}

	/**
	 * Opens the rule behind an edit click (or a new rule for the item), collapsing everything else.
	 */
	void editRuleFor(ItemFilterRule matched, String itemName)
	{
		ItemFilterRule rule = RuleEditing.findOrCreateForEdit(rules, matched, itemName);
		service.save();

		expandedRules.clear();
		expandedRules.add(rule);
		revealAfterRebuild = rule;
		if (searchField.getText().isEmpty())
		{
			rebuild();
		}
		else
		{
			searchField.setText(""); // triggers rebuild
		}
	}

	void rebuild()
	{
		listPanel.clearRows();
		RuleRow reveal = null;
		for (ItemFilterRule rule : rules)
		{
			if (matchesSearch(rule))
			{
				RuleRow row = new RuleRow(rule, service, pickers, expandedRules.contains(rule), this);
				listPanel.addRow(row);
				if (rule == revealAfterRebuild)
				{
					reveal = row;
				}
			}
		}
		if (rules.size() == 1)
		{
			listPanel.add(PanelUi.vgap(6));
			listPanel.add(PanelUi.hint("Press + to add a rule above Default."));
		}
		listPanel.finishRows();
		revalidate();
		repaint();

		revealAfterRebuild = null;
		if (reveal != null)
		{
			reveal(reveal);
		}
	}

	@Override
	public void expandedChanged(ItemFilterRule rule, boolean expanded)
	{
		if (expanded)
		{
			expandedRules.add(rule);
		}
		else
		{
			expandedRules.remove(rule);
		}
		listPanel.revalidate();
		listPanel.repaint();
	}

	@Override
	public void deleteRequested(ItemFilterRule rule)
	{
		int index = RuleOrder.indexOf(rules, rule);
		if (index >= 0)
		{
			rules.remove(index);
			expandedRules.remove(rule);
			service.save();
			rebuild();
		}
	}

	private void addRule(ItemFilterRule.RuleType type)
	{
		revealAfterRebuild = RuleEditing.addNewRule(rules, type);
		service.save();
		rebuild();
	}

	private void moveRule(ItemFilterRule moving, ItemFilterRule before)
	{
		if (RuleOrder.moveBefore(rules, moving, before))
		{
			// Keep GE value rules below item name rules, and Default last
			service.ensureDefaults();
			service.save();
		}
		rebuild();
	}

	private boolean matchesSearch(ItemFilterRule rule)
	{
		if (rule.isDefaultRule())
		{
			return true;
		}
		String text = rule.getType() == ItemFilterRule.RuleType.GE_VALUE ? "ge value" : rule.getItemName().toLowerCase();
		return text.contains(searchQuery);
	}

	/**
	 * Scrolls a freshly built row into view, and focuses its main field if it's still blank.
	 */
	private void reveal(RuleRow row)
	{
		SwingUtilities.invokeLater(() ->
		{
			// edit opens the sidebar in the same moment, so force layout first; otherwise
			// the row may still have zero size and the scroll lands in the wrong place.
			Container root = SwingUtilities.getRootPane(this);
			if (root != null)
			{
				root.validate();
			}
			listPanel.scrollTo(row.getRule());
			JTextField field = row.getPrimaryField();
			if (field != null && field.getText().isEmpty())
			{
				field.requestFocusInWindow();
			}
		});
	}
}
