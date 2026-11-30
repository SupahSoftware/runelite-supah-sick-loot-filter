package com.example;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class SupahSickLootFilterPanel extends PluginPanel
{
	private static final Type RULES_TYPE = new TypeToken<List<ItemFilterRule>>(){}.getType();
	private static final Color INPUT_BG = new Color(60, 60, 60);

	private final ConfigManager configManager;
	private final Gson gson;
	private final List<ItemFilterRule> rules = new ArrayList<>();
	private final JPanel ruleListPanel;
	private String searchQuery = "";
	private ItemFilterRule newlyAdded = null;
	private JTextField focusAfterRebuild = null;
	// Identity set: ItemFilterRule's equals() is value based, and two rules can look identical.
	private final Set<ItemFilterRule> expandedRules = Collections.newSetFromMap(new IdentityHashMap<>());
	private static final String STYLE_OPTIONS_KEY = "styleOptions";

	public SupahSickLootFilterPanel(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;

		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(10, 5, 10, 5));

		// Header with title, search, and add button
		JPanel headerPanel = new JPanel();
		headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
		headerPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JLabel titleLabel = new JLabel("Loot Filter Rules");
		titleLabel.setForeground(Color.WHITE);
		titleRow.add(titleLabel, BorderLayout.WEST);

		JButton addButton = new JButton("+");
		addButton.setToolTipText("Add new filter rule");
		addButton.addActionListener(e -> addRule());
		titleRow.add(addButton, BorderLayout.EAST);

		headerPanel.add(titleRow);
		headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));

		// Search bar
		HintTextField searchField = new HintTextField("Search rules...");
		styleInput(searchField);
		searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		searchField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				onSearchChanged(searchField.getText());
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				onSearchChanged(searchField.getText());
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				onSearchChanged(searchField.getText());
			}
		});
		headerPanel.add(searchField);
		headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));

		add(headerPanel, BorderLayout.NORTH);

		// Rule list
		ruleListPanel = new JPanel();
		ruleListPanel.setLayout(new BoxLayout(ruleListPanel, BoxLayout.Y_AXIS));
		ruleListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		add(ruleListPanel, BorderLayout.CENTER);

		loadRules();
		rebuildPanel();
	}

	private void onSearchChanged(String query)
	{
		searchQuery = query.toLowerCase();
		rebuildPanel();
	}

	private void addRule()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rules.add(rule);
		newlyAdded = rule;
		saveRules();
		rebuildPanel();
	}

	private void removeRule(int index)
	{
		if (index >= 0 && index < rules.size())
		{
			expandedRules.remove(rules.remove(index));
			saveRules();
			rebuildPanel();
		}
	}

	private void rebuildPanel()
	{
		ruleListPanel.removeAll();

		// Build sorted index list
		List<Integer> indices = new ArrayList<>();
		for (int i = 0; i < rules.size(); i++)
		{
			ItemFilterRule rule = rules.get(i);
			if (!searchQuery.isEmpty() && !rule.getItemName().toLowerCase().contains(searchQuery))
			{
				continue;
			}
			indices.add(i);
		}

		// Sort alphabetically, but pin newly added rule to the top
		indices.sort((a, b) ->
		{
			ItemFilterRule ra = rules.get(a);
			ItemFilterRule rb = rules.get(b);
			if (ra == newlyAdded)
			{
				return -1;
			}
			if (rb == newlyAdded)
			{
				return 1;
			}
			return ra.getItemName().compareToIgnoreCase(rb.getItemName());
		});

		for (int i : indices)
		{
			ruleListPanel.add(Box.createRigidArea(new Dimension(0, 3)));
			ruleListPanel.add(buildRuleRow(i));
		}

		ruleListPanel.add(Box.createVerticalGlue());
		revalidate();
		repaint();

		if (focusAfterRebuild != null)
		{
			focusAfterRebuild.requestFocusInWindow();
			focusAfterRebuild = null;
		}
	}

	private JPanel buildRuleRow(int index)
	{
		ItemFilterRule rule = rules.get(index);

		JPanel wrapper = new JPanel(new BorderLayout())
		{
			@Override
			public Dimension getMaximumSize()
			{
				return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
			}
		};
		wrapper.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel rowPanel = new JPanel();
		rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
		rowPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		rowPanel.setBorder(new EmptyBorder(3, 4, 3, 4));

		// Item name
		JTextField nameField = new HintTextField("Item name");
		nameField.setText(rule.getItemName());
		styleInput(nameField);
		nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		if (rule == newlyAdded)
		{
			focusAfterRebuild = nameField;
		}
		nameField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				rule.setItemName(nameField.getText());
				saveRules();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				rule.setItemName(nameField.getText());
				saveRules();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				rule.setItemName(nameField.getText());
				saveRules();
			}
		});
		nameField.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				if (rule == newlyAdded)
				{
					newlyAdded = null;
				}
				rebuildPanel();
			}
		});
		rowPanel.add(nameField);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		// Comparator toggle button
		JButton comparatorBtn = createToggleButton(rule.getComparator().toString());
		comparatorBtn.setPreferredSize(new Dimension(24, 22));
		comparatorBtn.setMaximumSize(new Dimension(24, 22));
		comparatorBtn.setMinimumSize(new Dimension(24, 22));
		comparatorBtn.addActionListener(e ->
		{
			if (rule.getComparator() == ItemFilterRule.Comparator.GREATER_THAN)
			{
				rule.setComparator(ItemFilterRule.Comparator.LESS_THAN);
			}
			else
			{
				rule.setComparator(ItemFilterRule.Comparator.GREATER_THAN);
			}
			comparatorBtn.setText(rule.getComparator().toString());
			saveRules();
		});
		rowPanel.add(comparatorBtn);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		// Quantity text field
		JTextField qtyField = new HintTextField("1");
		qtyField.setText(rule.getQuantity() > 0 ? String.valueOf(rule.getQuantity()) : "");
		styleInput(qtyField);
		qtyField.setPreferredSize(new Dimension(32, 22));
		qtyField.setMaximumSize(new Dimension(32, 22));
		qtyField.setMinimumSize(new Dimension(32, 22));
		qtyField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				parseQuantity(rule, qtyField);
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				parseQuantity(rule, qtyField);
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				parseQuantity(rule, qtyField);
			}
		});
		rowPanel.add(qtyField);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		// Action toggle button
		JButton actionBtn = createToggleButton(rule.getAction().name());
		actionBtn.setPreferredSize(new Dimension(38, 22));
		actionBtn.setMaximumSize(new Dimension(38, 22));
		actionBtn.setMinimumSize(new Dimension(38, 22));

		// Color swatch
		JButton colorButton = new JButton();
		colorButton.setBackground(rule.getColor());
		colorButton.setPreferredSize(new Dimension(18, 18));
		colorButton.setMaximumSize(new Dimension(18, 18));
		colorButton.setMinimumSize(new Dimension(18, 18));
		colorButton.setBorder(BorderFactory.createEmptyBorder());
		colorButton.setFocusPainted(false);
		colorButton.setVisible(rule.getAction() == ItemFilterRule.Action.TINT);
		colorButton.addActionListener(e ->
		{
			Color chosen = JColorChooser.showDialog(rowPanel, "Tint Color", rule.getColor());
			if (chosen != null)
			{
				rule.setColor(chosen);
				colorButton.setBackground(chosen);
				saveRules();
			}
		});

		// Expandable options under the row
		boolean expanded = expandedRules.contains(rule);
		JPanel optionsPanel = buildOptionsPanel(rule);
		optionsPanel.setVisible(expanded);
		JPanel styleOptions = (JPanel) optionsPanel.getClientProperty(STYLE_OPTIONS_KEY);

		actionBtn.addActionListener(e ->
		{
			if (rule.getAction() == ItemFilterRule.Action.HIDE)
			{
				rule.setAction(ItemFilterRule.Action.TINT);
			}
			else
			{
				rule.setAction(ItemFilterRule.Action.HIDE);
			}
			actionBtn.setText(rule.getAction().name());
			colorButton.setVisible(rule.getAction() == ItemFilterRule.Action.TINT);
			styleOptions.setVisible(rule.getAction() == ItemFilterRule.Action.TINT);
			wrapper.revalidate();
			saveRules();
		});
		rowPanel.add(actionBtn);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		rowPanel.add(colorButton);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		// Options toggle
		JButton optionsButton = new JButton(expanded ? "▴" : "▾");
		optionsButton.setToolTipText("More options");
		optionsButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
		optionsButton.setForeground(Color.LIGHT_GRAY);
		optionsButton.setContentAreaFilled(false);
		optionsButton.setBorder(BorderFactory.createEmptyBorder());
		optionsButton.setFocusPainted(false);
		optionsButton.setPreferredSize(new Dimension(12, 18));
		optionsButton.setMaximumSize(new Dimension(12, 18));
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
			ruleListPanel.revalidate();
			ruleListPanel.repaint();
		});
		rowPanel.add(optionsButton);
		rowPanel.add(Box.createRigidArea(new Dimension(2, 0)));

		// Delete button
		JButton deleteButton = new JButton("X");
		deleteButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
		deleteButton.setForeground(new Color(200, 80, 80));
		deleteButton.setContentAreaFilled(false);
		deleteButton.setBorder(BorderFactory.createEmptyBorder());
		deleteButton.setFocusPainted(false);
		deleteButton.setPreferredSize(new Dimension(14, 18));
		deleteButton.setMaximumSize(new Dimension(14, 18));
		deleteButton.addActionListener(e -> removeRule(index));
		rowPanel.add(deleteButton);

		wrapper.add(rowPanel, BorderLayout.CENTER);
		wrapper.add(optionsPanel, BorderLayout.SOUTH);
		return wrapper;
	}

	private JPanel buildOptionsPanel(ItemFilterRule rule)
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(new EmptyBorder(0, 8, 4, 4));

		// Combat level condition
		JPanel levelRow = optionRow("Combat level");
		JButton levelComparatorBtn = createToggleButton(rule.getLevelComparator().toString());
		levelComparatorBtn.setPreferredSize(new Dimension(24, 20));
		levelComparatorBtn.setMaximumSize(new Dimension(24, 20));
		levelComparatorBtn.addActionListener(e ->
		{
			rule.setLevelComparator(rule.getLevelComparator() == ItemFilterRule.Comparator.GREATER_THAN
				? ItemFilterRule.Comparator.LESS_THAN
				: ItemFilterRule.Comparator.GREATER_THAN);
			levelComparatorBtn.setText(rule.getLevelComparator().toString());
			saveRules();
		});
		levelRow.add(levelComparatorBtn);
		levelRow.add(Box.createRigidArea(new Dimension(2, 0)));

		JTextField levelField = new HintTextField("any");
		levelField.setText(rule.getCombatLevel() > 0 ? String.valueOf(rule.getCombatLevel()) : "");
		levelField.setToolTipText("Only apply this rule when your combat level matches. Blank means any level.");
		styleInput(levelField);
		levelField.setPreferredSize(new Dimension(36, 20));
		levelField.setMaximumSize(new Dimension(36, 20));
		levelField.getDocument().addDocumentListener(onChange(() ->
		{
			rule.setCombatLevel(RuleInputs.parseCombatLevel(levelField.getText()));
			saveRules();
		}));
		levelRow.add(levelField);
		panel.add(levelRow);

		// Style options, only meaningful for TINT rules
		JPanel styleOptions = new JPanel();
		styleOptions.setLayout(new BoxLayout(styleOptions, BoxLayout.Y_AXIS));
		styleOptions.setOpaque(false);
		styleOptions.setVisible(rule.getAction() == ItemFilterRule.Action.TINT);

		styleOptions.add(toggleWithColor("Gradient", rule.isGradient(), rule::setGradient,
			rule.getGradientEndColor(), c -> rule.setGradientRgb(c.getRGB() & 0xFFFFFF), false,
			"Blend the label from the tint color into this color"));
		styleOptions.add(toggleWithColor("Border", rule.isBorder(), rule::setBorder,
			rule.getBorderColor(), c -> rule.setBorderRgb(c.getRGB() & 0xFFFFFF), false,
			"Draw a border around the label"));
		styleOptions.add(toggleWithColor("Background", rule.isBackground(), rule::setBackground,
			rule.getBackgroundColor(), c -> rule.setBackgroundArgb(c.getRGB()), true,
			"Fill a box behind the label (supports transparency)"));

		panel.add(styleOptions);
		panel.putClientProperty(STYLE_OPTIONS_KEY, styleOptions);
		return panel;
	}

	private JPanel toggleWithColor(String label, boolean enabled, Consumer<Boolean> setEnabled,
		Color color, Consumer<Color> setColor, boolean allowAlpha, String tooltip)
	{
		JPanel row = optionRow(label);
		row.setToolTipText(tooltip);

		JCheckBox checkBox = new JCheckBox();
		checkBox.setSelected(enabled);
		checkBox.setOpaque(false);
		checkBox.setToolTipText(tooltip);

		JButton swatch = new JButton();
		swatch.setBackground(color);
		swatch.setPreferredSize(new Dimension(18, 18));
		swatch.setMaximumSize(new Dimension(18, 18));
		swatch.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		swatch.setFocusPainted(false);
		swatch.setEnabled(enabled);
		swatch.addActionListener(e ->
		{
			Color chosen = JColorChooser.showDialog(row, label + " Color", swatch.getBackground(), allowAlpha);
			if (chosen != null)
			{
				setColor.accept(chosen);
				swatch.setBackground(chosen);
				saveRules();
			}
		});

		checkBox.addActionListener(e ->
		{
			setEnabled.accept(checkBox.isSelected());
			swatch.setEnabled(checkBox.isSelected());
			saveRules();
		});

		row.add(checkBox);
		row.add(Box.createRigidArea(new Dimension(2, 0)));
		row.add(swatch);
		return row;
	}

	private JPanel optionRow(String label)
	{
		JPanel row = new JPanel();
		row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
		row.setOpaque(false);
		row.setBorder(new EmptyBorder(3, 0, 0, 0));
		row.setAlignmentX(LEFT_ALIGNMENT);

		JLabel jLabel = new JLabel(label);
		jLabel.setForeground(Color.LIGHT_GRAY);
		row.add(jLabel);
		row.add(Box.createHorizontalGlue());
		return row;
	}

	private static DocumentListener onChange(Runnable action)
	{
		return new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				action.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				action.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				action.run();
			}
		};
	}

	private void parseQuantity(ItemFilterRule rule, JTextField field)
	{
		try
		{
			rule.setQuantity(Integer.parseInt(field.getText()));
		}
		catch (NumberFormatException ex)
		{
			rule.setQuantity(1);
			field.setText("1");
		}
		saveRules();
	}

	private JButton createToggleButton(String text)
	{
		JButton btn = new JButton(text);
		btn.setBackground(INPUT_BG);
		btn.setForeground(Color.WHITE);
		btn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
		btn.setFocusPainted(false);
		btn.setFont(btn.getFont().deriveFont(16f));
		return btn;
	}

	private void styleInput(JTextField field)
	{
		field.setBackground(INPUT_BG);
		field.setForeground(Color.WHITE);
		field.setCaretColor(Color.WHITE);
		field.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
	}

	private void loadRules()
	{
		String json = configManager.getConfiguration(SupahSickLootFilterConfig.CONFIG_GROUP, SupahSickLootFilterConfig.RULES_KEY);
		if (json != null && !json.isEmpty())
		{
			json = json.replace("\"HIGHLIGHT\"", "\"TINT\"");
			List<ItemFilterRule> loaded = gson.fromJson(json, RULES_TYPE);
			if (loaded != null)
			{
				rules.addAll(loaded);
			}
		}
	}

	private void saveRules()
	{
		String json = gson.toJson(rules, RULES_TYPE);
		configManager.setConfiguration(SupahSickLootFilterConfig.CONFIG_GROUP, SupahSickLootFilterConfig.RULES_KEY, json);
	}

	private static class HintTextField extends JTextField
	{
		private final String hint;

		HintTextField(String hint)
		{
			this.hint = hint;
		}

		@Override
		public void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			if (getText().isEmpty() && !hasFocus())
			{
				g.setColor(new Color(130, 130, 130));
				g.drawString(hint, getInsets().left + 2, g.getFontMetrics().getAscent() + getInsets().top);
			}
		}
	}
}
