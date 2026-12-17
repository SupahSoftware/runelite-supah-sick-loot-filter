package com.supahsoftware.lootfilter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import lombok.Getter;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;

/**
 * One rule in the list: a compact row of controls plus an expandable options section.
 */
class RuleRow extends PanelUi.FillWidthPanel
{
	private static final String CUSTOM_STYLE = "Custom";
	private static final String EXPANDED_ARROW = "▴";
	private static final String COLLAPSED_ARROW = "▾";

	interface Listener
	{
		void expandedChanged(ItemFilterRule rule, boolean expanded);

		void deleteRequested(ItemFilterRule rule);
	}

	@Getter
	private final ItemFilterRule rule;
	private final FilterRuleService service;
	private final Listener listener;

	@Getter
	private final JLabel dragHandle = new JLabel("≡");
	/** The field to focus when the rule was just added. */
	@Getter
	private JTextField primaryField;

	private final JButton colorButton;
	private final JPanel optionsPanel;
	private JPanel styleRow;
	private JPanel lootBeamRow;
	private final JComboBox<MenuEntryLook> menuLookPicker = new JComboBox<>();
	private final JPanel customStyleEditor;

	RuleRow(ItemFilterRule rule, FilterRuleService service, ColorPickerManager pickers, boolean expanded, Listener listener)
	{
		super(new BorderLayout());
		this.rule = rule;
		this.service = service;
		this.listener = listener;
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		colorButton = PanelUi.colorSwatch(rule.getColor(), "Text Color", pickers, c ->
		{
			rule.setColor(c);
			service.save();
		});
		colorButton.setBorder(BorderFactory.createEmptyBorder());
		customStyleEditor = PanelUi.styleEditor(rule, false, pickers, service::save);
		optionsPanel = buildOptions();
		optionsPanel.setVisible(expanded);

		add(buildMainRow(expanded), BorderLayout.CENTER);
		add(optionsPanel, BorderLayout.SOUTH);
		refreshStyleControls();
	}

	/**
	 * Style controls only apply to SHOW rules, and the custom ones only when no preset is picked.
	 */
	private void refreshStyleControls()
	{
		boolean show = rule.getAction() == ItemFilterRule.Action.SHOW;
		boolean custom = service.findStyle(rule.getStyleId()) == null;
		colorButton.setVisible(show && custom);
		customStyleEditor.setVisible(show && custom);
		styleRow.setVisible(show);
		lootBeamRow.setVisible(show);
		refreshMenuLookPicker();
		revalidate();
	}

	/**
	 * SHOW and HIDE rules have different menu looks to pick from.
	 */
	private void refreshMenuLookPicker()
	{
		DefaultComboBoxModel<MenuEntryLook> options = new DefaultComboBoxModel<>(
			MenuEntryLook.optionsFor(rule.getAction()).toArray(new MenuEntryLook[0]));
		options.setSelectedItem(rule.menuLook());
		menuLookPicker.setModel(options);
	}

	private JPanel buildMainRow(boolean expanded)
	{
		JPanel row = new JPanel();
		row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setBorder(new EmptyBorder(3, 2, 3, 4));

		dragHandle.setForeground(Color.GRAY);
		dragHandle.setBorder(new EmptyBorder(0, 2, 0, 2));
		if (rule.isDefaultRule())
		{
			// Same width as the handle so the controls line up, but Default can't be moved
			dragHandle.setForeground(ColorScheme.DARKER_GRAY_COLOR);
		}
		else
		{
			dragHandle.setToolTipText("Drag to change priority");
		}
		row.add(dragHandle);
		row.add(PanelUi.hgap());

		if (rule.isDefaultRule())
		{
			addDefaultControls(row);
		}
		else if (rule.getType() == ItemFilterRule.RuleType.GE_VALUE)
		{
			addGeValueControls(row);
		}
		else
		{
			addItemNameControls(row);
		}

		JButton actionButton = PanelUi.toggleButton(rule.getAction().name(), 11f);
		PanelUi.fixSize(actionButton, 38, 22);
		actionButton.setToolTipText("SHOW draws the label in the chosen look, HIDE hides the label but keeps "
			+ "the item in the right-click menu (hold Alt to see hidden labels)");
		actionButton.addActionListener(e ->
		{
			rule.setAction(rule.getAction().flipped());
			actionButton.setText(rule.getAction().name());
			refreshStyleControls();
			service.save();
		});
		row.add(actionButton);
		row.add(PanelUi.hgap());
		row.add(colorButton);
		row.add(PanelUi.hgap());

		JButton expandButton = PanelUi.flatButton(expanded ? EXPANDED_ARROW : COLLAPSED_ARROW, Color.LIGHT_GRAY, "More options");
		PanelUi.fixSize(expandButton, 12, 18);
		expandButton.addActionListener(e ->
		{
			boolean nowExpanded = !optionsPanel.isVisible();
			optionsPanel.setVisible(nowExpanded);
			expandButton.setText(nowExpanded ? EXPANDED_ARROW : COLLAPSED_ARROW);
			listener.expandedChanged(rule, nowExpanded);
		});
		row.add(expandButton);
		return row;
	}

	private void addItemNameControls(JPanel row)
	{
		primaryField = PanelUi.fillWidth(PanelUi.textField("Item name", rule.getItemName(),
			"Matches anywhere in the name. Use * and ? to match the whole name, e.g. \"rune *\"",
			text -> save(r -> r.setItemName(text))));
		row.add(primaryField);
		row.add(PanelUi.hgap());
	}

	private void addDefaultControls(JPanel row)
	{
		JLabel label = new JLabel("Default (everything else)");
		label.setForeground(Color.LIGHT_GRAY);
		label.setToolTipText("Always last: decides the look of every item no rule above matched");
		label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		row.add(label);
		row.add(Box.createHorizontalGlue());
		row.add(PanelUi.hgap());
	}

	private void addGeValueControls(JPanel row)
	{
		JLabel label = new JLabel("GE");
		label.setForeground(Color.LIGHT_GRAY);
		label.setToolTipText("Whole stack GE value (price x quantity)");
		row.add(label);
		row.add(PanelUi.hgap());

		row.add(PanelUi.comparatorToggle(rule.getGeComparator(), c -> save(r -> r.setGeComparator(c)), "Stack value condition"));
		row.add(PanelUi.hgap());

		primaryField = PanelUi.fillWidth(PanelUi.digitsOnly(PanelUi.textField("value",
			rule.getGeValue() > 0 ? String.valueOf(rule.getGeValue()) : "",
			"Whole stack GE value in coins (price x quantity)",
			text -> save(r -> r.setGeValue(RuleInputs.parseGeValue(text))))));
		row.add(primaryField);
		row.add(PanelUi.hgap());
	}

	private JPanel buildOptions()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(new EmptyBorder(0, 14, 4, 4));

		if (rule.getType() == ItemFilterRule.RuleType.ITEM_NAME)
		{
			panel.add(buildQuantityRow());
		}

		styleRow = PanelUi.optionRow("Style");
		styleRow.add(buildStylePicker());
		panel.add(styleRow);

		lootBeamRow = PanelUi.optionRow("Loot beam");
		JCheckBox lootBeam = PanelUi.checkBox(rule.isLootBeam(), "Draw a loot beam in the label's text color on matching items");
		lootBeam.addActionListener(e -> save(r -> r.setLootBeam(lootBeam.isSelected())));
		lootBeamRow.add(lootBeam);
		panel.add(lootBeamRow);

		panel.add(customStyleEditor);
		addMenuLookControls(panel);

		if (!rule.isDefaultRule())
		{
			panel.add(buildDeleteRow());
		}
		return panel;
	}

	/**
	 * The label gets its own line: next to the dropdown it wouldn't fit the sidebar.
	 */
	private void addMenuLookControls(JPanel panel)
	{
		panel.add(PanelUi.optionRow("Right click menu entry"));
		menuLookPicker.setToolTipText("How matching items look in the right-click menu. Default leaves them as the game draws them.");
		menuLookPicker.setAlignmentX(Component.LEFT_ALIGNMENT);
		menuLookPicker.setPreferredSize(new Dimension(110, 22));
		menuLookPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		menuLookPicker.addActionListener(e -> save(r -> r.pickMenuLook((MenuEntryLook) menuLookPicker.getSelectedItem())));
		panel.add(menuLookPicker);
	}

	private JPanel buildQuantityRow()
	{
		JPanel quantityRow = PanelUi.optionRow("Quantity");
		quantityRow.add(PanelUi.comparatorToggle(rule.getComparator(), c -> save(r -> r.setComparator(c)), "Stack quantity condition"));
		quantityRow.add(PanelUi.hgap());
		JTextField quantity = PanelUi.textField("1", rule.getQuantity() > 0 ? String.valueOf(rule.getQuantity()) : "",
			"Stack quantity, e.g. <= 1000 coins", text -> save(r -> r.setQuantity(RuleInputs.parseQuantity(text))));
		PanelUi.fixSize(quantity, 80, 20);
		quantityRow.add(quantity);
		return quantityRow;
	}

	private JPanel buildDeleteRow()
	{
		JPanel deleteRow = new JPanel(new BorderLayout());
		deleteRow.setOpaque(false);
		deleteRow.setBorder(new EmptyBorder(4, 0, 0, 0));
		deleteRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JButton delete = PanelUi.flatButton("Delete rule", new Color(200, 80, 80), "Delete this rule");
		delete.addActionListener(e -> listener.deleteRequested(rule));
		deleteRow.add(delete, BorderLayout.EAST);
		return deleteRow;
	}

	private JComponent buildStylePicker()
	{
		JComboBox<Object> picker = new JComboBox<>();
		picker.addItem(CUSTOM_STYLE);
		service.getStyles().forEach(picker::addItem);
		LabelStylePreset current = service.findStyle(rule.getStyleId());
		picker.setSelectedItem(current != null ? current : CUSTOM_STYLE);
		picker.setToolTipText("Use a predefined style from the Styles tab, or a custom look for this rule");
		PanelUi.fixSize(picker, 110, 22);
		picker.addActionListener(e ->
		{
			Object selected = picker.getSelectedItem();
			rule.setStyleId(selected instanceof LabelStylePreset ? ((LabelStylePreset) selected).getId() : null);
			refreshStyleControls();
			service.save();
		});
		return picker;
	}

	private void save(Consumer<ItemFilterRule> edit)
	{
		edit.accept(rule);
		service.save();
	}
}
