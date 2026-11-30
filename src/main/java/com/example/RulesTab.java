package com.example;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;

/**
 * The rule list: priority ordered (first match wins), drag to reorder.
 */
class RulesTab extends JPanel
{
	private static final String CUSTOM_STYLE = "Custom";
	private static final Color DROP_LINE = new Color(255, 200, 0);

	private final FilterRuleService service;
	private final List<ItemFilterRule> rules;
	private final RuleListPanel listPanel = new RuleListPanel();
	private final PanelUi.HintTextField searchField = new PanelUi.HintTextField("Search rules...");

	// Identity set: ItemFilterRule's equals() is value based, and two rules can look identical.
	private final Set<ItemFilterRule> expandedRules = Collections.newSetFromMap(new IdentityHashMap<>());
	/** Rows currently shown, in display order, for drag and drop hit testing. */
	private final List<RowEntry> rowEntries = new ArrayList<>();

	private String searchQuery = "";
	private JComponent focusAfterRebuild;
	private ItemFilterRule scrollToAfterRebuild;

	private ItemFilterRule dragging;
	private int dropLineY = -1;

	RulesTab(FilterRuleService service)
	{
		this.service = service;
		this.rules = service.getRules();

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel title = new JLabel("Loot Filter Rules");
		title.setForeground(Color.WHITE);
		titleRow.add(title, BorderLayout.WEST);

		JButton addButton = new JButton("+");
		addButton.setToolTipText("Add a rule");
		JPopupMenu addMenu = new JPopupMenu();
		for (ItemFilterRule.RuleType type : ItemFilterRule.RuleType.values())
		{
			JMenuItem item = new JMenuItem(type.toString());
			item.addActionListener(e -> addRule(type));
			addMenu.add(item);
		}
		addButton.addActionListener(e -> addMenu.show(addButton, 0, addButton.getHeight()));
		titleRow.add(addButton, BorderLayout.EAST);
		header.add(titleRow);
		header.add(Box.createRigidArea(new Dimension(0, 5)));

		PanelUi.styleInput(searchField);
		searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		searchField.setAlignmentX(Component.LEFT_ALIGNMENT);
		searchField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			searchQuery = searchField.getText().toLowerCase();
			rebuild();
		}));
		header.add(searchField);
		header.add(Box.createRigidArea(new Dimension(0, 3)));
		header.add(PanelUi.hint("First matching rule wins. Drag ≡ to reorder."));
		header.add(Box.createRigidArea(new Dimension(0, 2)));

		add(header, BorderLayout.NORTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(listPanel, BorderLayout.CENTER);

		rebuild();
	}

	/**
	 * Opens the rule behind an [edit] click (or a new rule for the item), collapsing everything else.
	 */
	void editRuleFor(ItemFilterRule matched, String itemName)
	{
		ItemFilterRule rule = RuleEditing.findOrCreateForEdit(rules, matched, itemName);
		service.save();

		expandedRules.clear();
		expandedRules.add(rule);
		scrollToAfterRebuild = rule;
		if (!searchField.getText().isEmpty())
		{
			searchField.setText(""); // triggers rebuild
		}
		else
		{
			rebuild();
		}
	}

	private void addRule(ItemFilterRule.RuleType type)
	{
		ItemFilterRule rule = RuleEditing.addNewRule(rules, type);
		service.save();
		scrollToAfterRebuild = rule;
		rebuild();
	}

	private void removeRule(ItemFilterRule rule)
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

	private boolean matchesSearch(ItemFilterRule rule)
	{
		if (searchQuery.isEmpty())
		{
			return true;
		}
		String text = rule.getType() == ItemFilterRule.RuleType.GE_VALUE ? "ge value" : rule.getItemName().toLowerCase();
		return text.contains(searchQuery);
	}

	void rebuild()
	{
		listPanel.removeAll();
		rowEntries.clear();

		for (ItemFilterRule rule : rules)
		{
			if (!matchesSearch(rule))
			{
				continue;
			}
			JPanel row = buildRuleRow(rule);
			listPanel.add(Box.createRigidArea(new Dimension(0, 3)));
			listPanel.add(row);
			rowEntries.add(new RowEntry(row, rule));
		}

		if (rules.isEmpty())
		{
			listPanel.add(Box.createRigidArea(new Dimension(0, 6)));
			listPanel.add(PanelUi.hint("No rules yet. Press + to add one."));
		}

		listPanel.add(Box.createVerticalGlue());
		revalidate();
		repaint();

		if (focusAfterRebuild != null)
		{
			JComponent focus = focusAfterRebuild;
			focusAfterRebuild = null;
			SwingUtilities.invokeLater(focus::requestFocusInWindow);
		}

		if (scrollToAfterRebuild != null)
		{
			ItemFilterRule target = scrollToAfterRebuild;
			scrollToAfterRebuild = null;
			SwingUtilities.invokeLater(() ->
			{
				// [edit] opens the sidebar in the same moment, so force layout first; otherwise
				// the row may still have zero size and the scroll lands in the wrong place.
				java.awt.Container root = SwingUtilities.getRootPane(this);
				if (root != null)
				{
					root.validate();
				}
				for (RowEntry entry : rowEntries)
				{
					if (entry.rule == target)
					{
						entry.row.scrollRectToVisible(new java.awt.Rectangle(0, 0, entry.row.getWidth(), entry.row.getHeight()));
						break;
					}
				}
			});
		}
	}

	private JPanel buildRuleRow(ItemFilterRule rule)
	{
		JPanel wrapper = new JPanel(new BorderLayout())
		{
			@Override
			public Dimension getMaximumSize()
			{
				return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
			}
		};
		wrapper.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel row = new JPanel();
		row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setBorder(new EmptyBorder(3, 2, 3, 4));

		row.add(buildDragHandle(rule));
		row.add(gap());

		if (rule.getType() == ItemFilterRule.RuleType.GE_VALUE)
		{
			addGeValueControls(row, rule);
		}
		else
		{
			addItemNameControls(row, rule);
		}

		// Text color swatch: only for SHOW rules using their own custom look
		JButton colorButton = PanelUi.colorSwatch(rule.getColor(), "Text Color", false, c ->
		{
			rule.setColor(c);
			service.save();
		});
		colorButton.setBorder(BorderFactory.createEmptyBorder());

		// Expandable options under the row
		boolean expanded = expandedRules.contains(rule);
		JPanel styleOptions = PanelUi.styleEditor(rule, false, service::save);
		JPanel optionsPanel = buildOptionsPanel(rule, styleOptions, colorButton);
		optionsPanel.setVisible(expanded);
		Runnable refreshVisibility = () ->
		{
			boolean show = rule.getAction() == ItemFilterRule.Action.SHOW;
			boolean custom = LabelStyle.findPreset(service.getStyles(), rule.getStyleId()) == null;
			colorButton.setVisible(show && custom);
			styleOptions.setVisible(show && custom);
			optionsPanel.revalidate();
		};
		refreshVisibility.run();
		optionsPanel.putClientProperty("refresh", refreshVisibility);

		JButton actionBtn = PanelUi.toggleButton(rule.getAction().name(), 11f);
		PanelUi.fixSize(actionBtn, 38, 22);
		actionBtn.setToolTipText("SHOW draws the label in the chosen look, HIDE hides the label but keeps the item in the right-click menu (hold Alt to see hidden labels)");
		actionBtn.addActionListener(e ->
		{
			rule.setAction(rule.getAction() == ItemFilterRule.Action.HIDE ? ItemFilterRule.Action.SHOW : ItemFilterRule.Action.HIDE);
			actionBtn.setText(rule.getAction().name());
			refreshVisibility.run();
			((Runnable) optionsPanel.getClientProperty("refreshStylePicker")).run();
			wrapper.revalidate();
			service.save();
		});
		row.add(actionBtn);
		row.add(gap());
		row.add(colorButton);
		row.add(gap());

		JButton optionsButton = PanelUi.flatButton(expanded ? "▴" : "▾", Color.LIGHT_GRAY, "More options");
		PanelUi.fixSize(optionsButton, 12, 18);
		optionsButton.addActionListener(e ->
		{
			boolean nowExpanded = !optionsPanel.isVisible();
			if (nowExpanded)
			{
				expandedRules.add(rule);
			}
			else
			{
				expandedRules.remove(rule);
			}
			optionsPanel.setVisible(nowExpanded);
			optionsButton.setText(nowExpanded ? "▴" : "▾");
			listPanel.revalidate();
			listPanel.repaint();
		});
		row.add(optionsButton);

		wrapper.add(row, BorderLayout.CENTER);
		wrapper.add(optionsPanel, BorderLayout.SOUTH);
		return wrapper;
	}

	private void addItemNameControls(JPanel row, ItemFilterRule rule)
	{
		JTextField nameField = new PanelUi.HintTextField("Item name");
		nameField.setText(rule.getItemName());
		nameField.setToolTipText("Matches anywhere in the name. Use * and ? to match the whole name, e.g. \"rune *\"");
		PanelUi.styleInput(nameField);
		nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		nameField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			rule.setItemName(nameField.getText());
			service.save();
		}));
		if (scrollToAfterRebuild == rule && rule.getItemName().isEmpty())
		{
			focusAfterRebuild = nameField;
		}
		row.add(nameField);
		row.add(gap());

		row.add(comparatorButton(rule.getComparator(), c ->
		{
			rule.setComparator(c);
			service.save();
		}, "Stack quantity condition"));
		row.add(gap());

		JTextField qtyField = new PanelUi.HintTextField("1");
		qtyField.setText(rule.getQuantity() > 0 ? String.valueOf(rule.getQuantity()) : "");
		qtyField.setToolTipText("Stack quantity");
		PanelUi.styleInput(qtyField);
		PanelUi.fixSize(qtyField, 32, 22);
		qtyField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			rule.setQuantity(RuleInputs.parseQuantity(qtyField.getText()));
			service.save();
		}));
		row.add(qtyField);
		row.add(gap());
	}

	private void addGeValueControls(JPanel row, ItemFilterRule rule)
	{
		JLabel label = new JLabel("GE");
		label.setForeground(Color.LIGHT_GRAY);
		label.setToolTipText("Whole stack GE value (price x quantity)");
		row.add(label);
		row.add(gap());

		row.add(comparatorButton(rule.getGeComparator(), c ->
		{
			rule.setGeComparator(c);
			service.save();
		}, "Stack value condition"));
		row.add(gap());

		JTextField valueField = new PanelUi.HintTextField("value");
		valueField.setText(rule.getGeValue() > 0 ? String.valueOf(rule.getGeValue()) : "");
		valueField.setToolTipText("Whole stack GE value in coins (price x quantity)");
		PanelUi.styleInput(valueField);
		valueField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		((javax.swing.text.AbstractDocument) valueField.getDocument()).setDocumentFilter(new DigitsOnlyFilter());
		valueField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			rule.setGeValue(RuleInputs.parseGeValue(valueField.getText()));
			service.save();
		}));
		if (scrollToAfterRebuild == rule && rule.getGeValue() == 0)
		{
			focusAfterRebuild = valueField;
		}
		row.add(valueField);
		row.add(gap());
	}

	private JButton comparatorButton(ItemFilterRule.Comparator initial, java.util.function.Consumer<ItemFilterRule.Comparator> onChange, String tooltip)
	{
		ItemFilterRule.Comparator[] current = {initial};
		JButton btn = PanelUi.toggleButton(initial.toString(), 16f);
		PanelUi.fixSize(btn, 24, 22);
		btn.setToolTipText(tooltip);
		btn.addActionListener(e ->
		{
			current[0] = current[0] == ItemFilterRule.Comparator.GREATER_THAN
				? ItemFilterRule.Comparator.LESS_THAN
				: ItemFilterRule.Comparator.GREATER_THAN;
			btn.setText(current[0].toString());
			onChange.accept(current[0]);
		});
		return btn;
	}

	private JPanel buildOptionsPanel(ItemFilterRule rule, JPanel styleOptions, JButton colorButton)
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(new EmptyBorder(0, 14, 4, 4));

		// Combat level condition
		JPanel levelRow = PanelUi.optionRow("Combat level");
		levelRow.add(comparatorButton(rule.getLevelComparator(), c ->
		{
			rule.setLevelComparator(c);
			service.save();
		}, "Combat level condition"));
		levelRow.add(gap());
		JTextField levelField = new PanelUi.HintTextField("any");
		levelField.setText(rule.getCombatLevel() > 0 ? String.valueOf(rule.getCombatLevel()) : "");
		levelField.setToolTipText("Only apply this rule when your combat level matches. Blank means any level.");
		PanelUi.styleInput(levelField);
		PanelUi.fixSize(levelField, 36, 20);
		levelField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			rule.setCombatLevel(RuleInputs.parseCombatLevel(levelField.getText()));
			service.save();
		}));
		levelRow.add(levelField);
		panel.add(levelRow);

		// Predefined style picker (SHOW rules only)
		JPanel styleRow = PanelUi.optionRow("Style");
		JComboBox<Object> stylePicker = new JComboBox<>();
		stylePicker.addItem(CUSTOM_STYLE);
		for (LabelStylePreset preset : service.getStyles())
		{
			stylePicker.addItem(preset);
		}
		LabelStylePreset current = LabelStyle.findPreset(service.getStyles(), rule.getStyleId());
		stylePicker.setSelectedItem(current != null ? current : CUSTOM_STYLE);
		stylePicker.setToolTipText("Use a predefined style from the Styles tab, or a custom look for this rule");
		stylePicker.setMaximumSize(new Dimension(110, 22));
		stylePicker.setPreferredSize(new Dimension(110, 22));
		stylePicker.addActionListener(e ->
		{
			Object selected = stylePicker.getSelectedItem();
			rule.setStyleId(selected instanceof LabelStylePreset ? ((LabelStylePreset) selected).getId() : null);
			((Runnable) panel.getClientProperty("refresh")).run();
			service.save();
		});
		styleRow.add(stylePicker);
		panel.add(styleRow);
		panel.putClientProperty("refreshStylePicker",
			(Runnable) () -> styleRow.setVisible(rule.getAction() == ItemFilterRule.Action.SHOW));
		styleRow.setVisible(rule.getAction() == ItemFilterRule.Action.SHOW);

		panel.add(styleOptions);

		JPanel deleteRow = new JPanel(new BorderLayout());
		deleteRow.setOpaque(false);
		deleteRow.setBorder(new EmptyBorder(4, 0, 0, 0));
		deleteRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JButton deleteButton = PanelUi.flatButton("Delete rule", new Color(200, 80, 80), "Delete this rule");
		deleteButton.addActionListener(e -> removeRule(rule));
		deleteRow.add(deleteButton, BorderLayout.EAST);
		panel.add(deleteRow);

		return panel;
	}

	private JLabel buildDragHandle(ItemFilterRule rule)
	{
		JLabel handle = new JLabel("≡");
		handle.setForeground(Color.GRAY);
		handle.setToolTipText("Drag to change priority");
		handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		handle.setBorder(new EmptyBorder(0, 2, 0, 2));
		MouseAdapter drag = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				dragging = rule;
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				if (dragging == null)
				{
					return;
				}
				Point p = SwingUtilities.convertPoint(handle, e.getPoint(), listPanel);
				dropLineY = dropTarget(p.y).lineY;
				listPanel.repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				if (dragging == null)
				{
					return;
				}
				Point p = SwingUtilities.convertPoint(handle, e.getPoint(), listPanel);
				ItemFilterRule moving = dragging;
				dragging = null;
				dropLineY = -1;
				if (RuleOrder.moveBefore(rules, moving, dropTarget(p.y).before))
				{
					service.save();
				}
				rebuild();
			}
		};
		handle.addMouseListener(drag);
		handle.addMouseMotionListener(drag);
		return handle;
	}

	/**
	 * Where a drop at y (in list coordinates) would land: before which rule, and where to draw the line.
	 */
	private DropTarget dropTarget(int y)
	{
		for (RowEntry entry : rowEntries)
		{
			if (y < entry.row.getY() + entry.row.getHeight() / 2)
			{
				return new DropTarget(entry.rule, entry.row.getY() - 2);
			}
		}
		if (rowEntries.isEmpty())
		{
			return new DropTarget(null, 0);
		}
		RowEntry last = rowEntries.get(rowEntries.size() - 1);
		return new DropTarget(RuleOrder.elementAfter(rules, last.rule), last.row.getY() + last.row.getHeight() + 1);
	}

	private static Component gap()
	{
		return Box.createRigidArea(new Dimension(2, 0));
	}

	private class RuleListPanel extends JPanel
	{
		@Override
		protected void paintChildren(Graphics g)
		{
			super.paintChildren(g);
			if (dragging != null && dropLineY >= 0)
			{
				g.setColor(DROP_LINE);
				g.fillRect(0, dropLineY, getWidth(), 2);
			}
		}
	}

	private static class RowEntry
	{
		final JPanel row;
		final ItemFilterRule rule;

		RowEntry(JPanel row, ItemFilterRule rule)
		{
			this.row = row;
			this.rule = rule;
		}
	}

	private static class DropTarget
	{
		final ItemFilterRule before;
		final int lineY;

		DropTarget(ItemFilterRule before, int lineY)
		{
			this.before = before;
			this.lineY = lineY;
		}
	}

	/**
	 * Lets only digits into a text field (pasted commas are dropped).
	 */
	private static class DigitsOnlyFilter extends javax.swing.text.DocumentFilter
	{
		@Override
		public void insertString(FilterBypass fb, int offset, String text, javax.swing.text.AttributeSet attr)
			throws javax.swing.text.BadLocationException
		{
			super.insertString(fb, offset, digits(text), attr);
		}

		@Override
		public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
			throws javax.swing.text.BadLocationException
		{
			super.replace(fb, offset, length, digits(text), attrs);
		}

		private static String digits(String text)
		{
			return text == null ? null : text.replaceAll("[^0-9]", "");
		}
	}
}
