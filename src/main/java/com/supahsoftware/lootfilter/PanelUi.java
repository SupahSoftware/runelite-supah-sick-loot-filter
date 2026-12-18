package com.supahsoftware.lootfilter;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;

/**
 * Small shared Swing building blocks for the sidebar panel.
 */
final class PanelUi
{
	static final Color INPUT_BG = new Color(60, 60, 60);
	static final Color HINT_COLOR = new Color(130, 130, 130);

	private PanelUi()
	{
	}

	static void fixSize(JComponent c, int width, int height)
	{
		Dimension d = new Dimension(width, height);
		c.setPreferredSize(d);
		c.setMaximumSize(d);
		c.setMinimumSize(d);
	}

	static Component hgap()
	{
		return Box.createRigidArea(new Dimension(2, 0));
	}

	static Component vgap(int height)
	{
		return Box.createRigidArea(new Dimension(0, height));
	}

	static void focusLater(JComponent component)
	{
		SwingUtilities.invokeLater(component::requestFocusInWindow);
	}

	/**
	 * A tab's title row with a + button on the right. The button is handed to onAdd so it
	 * can anchor a popup.
	 */
	static JPanel header(String title, String addTooltip, Consumer<JButton> onAdd)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARK_GRAY_COLOR);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel label = new JLabel(title);
		label.setForeground(Color.WHITE);
		row.add(label, BorderLayout.WEST);

		JButton add = new JButton("+");
		add.setToolTipText(addTooltip);
		add.addActionListener(e -> onAdd.accept(add));
		row.add(add, BorderLayout.EAST);
		return row;
	}

	/**
	 * A styled text field with grey hint text that reports every edit.
	 */
	static JTextField textField(String hint, String text, String tooltip, Consumer<String> onChange)
	{
		JTextField field = new HintTextField(hint);
		field.setText(text);
		field.setToolTipText(tooltip);
		styleInput(field);
		field.getDocument().addDocumentListener(onChange(() -> onChange.accept(field.getText())));
		return field;
	}

	static JTextField fillWidth(JTextField field)
	{
		field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		field.setAlignmentX(Component.LEFT_ALIGNMENT);
		return field;
	}

	/**
	 * Only lets digits into the field (pasted commas and letters are dropped).
	 */
	static JTextField digitsOnly(JTextField field)
	{
		((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter()
		{
			@Override
			public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException
			{
				super.insertString(fb, offset, digits(text), attr);
			}

			@Override
			public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException
			{
				super.replace(fb, offset, length, digits(text), attrs);
			}

			private String digits(String text)
			{
				return text == null ? null : text.replaceAll("[^0-9]", "");
			}
		});
		return field;
	}

	/**
	 * A button that flips between >= and <=.
	 */
	static JButton comparatorToggle(ItemFilterRule.Comparator initial, Consumer<ItemFilterRule.Comparator> onChange, String tooltip)
	{
		ItemFilterRule.Comparator[] current = {initial};
		JButton button = toggleButton(initial.toString(), 16f);
		fixSize(button, 24, 22);
		button.setToolTipText(tooltip);
		button.addActionListener(e ->
		{
			current[0] = current[0].flipped();
			button.setText(current[0].toString());
			onChange.accept(current[0]);
		});
		return button;
	}

	static void styleInput(JTextField field)
	{
		field.setBackground(INPUT_BG);
		field.setForeground(Color.WHITE);
		field.setCaretColor(Color.WHITE);
		field.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
	}

	static JButton toggleButton(String text, float fontSize)
	{
		JButton btn = new JButton(text);
		btn.setBackground(INPUT_BG);
		btn.setForeground(Color.WHITE);
		btn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
		btn.setFocusPainted(false);
		btn.setFont(btn.getFont().deriveFont(fontSize));
		return btn;
	}

	static JButton flatButton(String text, Color color, String tooltip)
	{
		JButton btn = new JButton(text);
		btn.setMargin(new Insets(0, 0, 0, 0));
		btn.setForeground(color);
		btn.setContentAreaFilled(false);
		btn.setBorder(BorderFactory.createEmptyBorder());
		btn.setFocusPainted(false);
		btn.setToolTipText(tooltip);
		return btn;
	}

	/**
	 * A color button that opens RuneLite's own color picker, which remembers recently used
	 * colors across pickers and client restarts. Colors are opaque; transparency is a slider.
	 */
	static JButton colorSwatch(Color color, String title, ColorPickerManager pickers, Consumer<Color> onChosen)
	{
		JButton swatch = new JButton();
		swatch.setBackground(opaque(color));
		fixSize(swatch, 18, 18);
		swatch.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		swatch.setFocusPainted(false);
		swatch.addActionListener(e ->
		{
			RuneliteColorPicker picker = pickers.create(swatch, swatch.getBackground(), title, true);
			picker.setOnColorChange(chosen ->
			{
				swatch.setBackground(chosen);
				onChosen.accept(chosen);
			});
			picker.setLocationRelativeTo(swatch);
			picker.setVisible(true);
		});
		return swatch;
	}

	private static Color opaque(Color color)
	{
		return new Color(color.getRGB() & 0xFFFFFF);
	}

	/**
	 * A checkbox with a clearly outlined box, since the default look nearly vanishes on the dark sidebar.
	 */
	static JCheckBox checkBox(boolean selected, String tooltip)
	{
		JCheckBox checkBox = new JCheckBox();
		checkBox.setSelected(selected);
		checkBox.setOpaque(false);
		checkBox.setToolTipText(tooltip);
		checkBox.setIcon(new CheckIcon(false));
		checkBox.setSelectedIcon(new CheckIcon(true));
		checkBox.setRolloverEnabled(false);
		return checkBox;
	}

	static JLabel hint(String text)
	{
		JLabel label = new JLabel(text);
		label.setForeground(HINT_COLOR);
		label.setFont(label.getFont().deriveFont(11f));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	/**
	 * A row with a label on the left; callers add controls on the right.
	 */
	static JPanel optionRow(String label)
	{
		JPanel row = new JPanel();
		row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
		row.setOpaque(false);
		row.setBorder(new EmptyBorder(3, 0, 0, 0));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel jLabel = new JLabel(label);
		jLabel.setForeground(Color.LIGHT_GRAY);
		row.add(jLabel);
		row.add(Box.createHorizontalGlue());
		return row;
	}

	/**
	 * The right-click menu look dropdown under its label, which gets its own line: next to the
	 * dropdown it wouldn't fit the sidebar.
	 */
	static JPanel menuLookRow(JComboBox<?> picker, String tooltip)
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.add(optionRow("Right click menu entry"));
		picker.setToolTipText(tooltip);
		picker.setAlignmentX(Component.LEFT_ALIGNMENT);
		picker.setPreferredSize(new Dimension(110, 22));
		picker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		panel.add(picker);
		return panel;
	}

	/**
	 * Editor for gradient, border and background (and optionally the text color) of any style source.
	 */
	static JPanel styleEditor(StyleSource source, boolean includeTextColor, ColorPickerManager pickers, Runnable onChange)
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		if (includeTextColor)
		{
			JPanel row = optionRow("Text color");
			row.add(colorSwatch(source.getColor(), "Text Color", pickers, c ->
			{
				source.setColor(c);
				onChange.run();
			}));
			panel.add(row);
		}

		panel.add(toggleWithColor("Gradient", source.isGradient(), source::setGradient,
			source.getGradientEndColor(), c -> source.setGradientRgb(c.getRGB() & 0xFFFFFF), pickers,
			"Blend the label (and its border) from the text color into this color", onChange, null));
		panel.add(toggleWithColor("Border", source.isBorder(), source::setBorder,
			source.getBorderColor(), c -> source.setBorderRgb(c.getRGB() & 0xFFFFFF), pickers,
			"Draw a border around the label. With a gradient on, the border follows the gradient.", onChange, null));

		JPanel opacityRow = opacityRow(source, onChange);
		panel.add(toggleWithColor("Background", source.isBackground(), source::setBackground,
			source.getBackgroundColor(),
			c -> source.setBackgroundArgb(Opacity.keepAlpha(source.getBackgroundColor().getRGB(), c.getRGB())), pickers,
			"Fill a box behind the label", onChange, opacityRow));
		panel.add(opacityRow);

		JPanel effectRow = optionRow("Effect");
		JComboBox<LabelEffect> effect = new JComboBox<>(LabelEffect.values());
		effect.setSelectedItem(LabelEffect.orNone(source.getEffect()));
		effect.setToolTipText("Animate the label's box. Uses the border color (or the gradient), "
			+ "or the text color without a border.");
		fixSize(effect, 110, 22);
		effect.addActionListener(e ->
		{
			source.setEffect((LabelEffect) effect.getSelectedItem());
			onChange.run();
		});
		effectRow.add(effect);
		panel.add(effectRow);
		return panel;
	}

	/**
	 * A checkbox and color swatch. {@code dependent}, if given, is only shown while the box is ticked.
	 */
	private static JPanel toggleWithColor(String label, boolean enabled, Consumer<Boolean> setEnabled,
		Color color, Consumer<Color> setColor, ColorPickerManager pickers, String tooltip, Runnable onChange,
		JComponent dependent)
	{
		JPanel row = optionRow(label);
		row.setToolTipText(tooltip);

		JCheckBox checkBox = checkBox(enabled, tooltip);

		JButton swatch = colorSwatch(color, label + " Color", pickers, c ->
		{
			setColor.accept(c);
			onChange.run();
		});
		swatch.setEnabled(enabled);
		if (dependent != null)
		{
			dependent.setVisible(enabled);
		}

		checkBox.addActionListener(e ->
		{
			boolean on = checkBox.isSelected();
			setEnabled.accept(on);
			swatch.setEnabled(on);
			if (dependent != null)
			{
				dependent.setVisible(on);
				dependent.revalidate();
			}
			onChange.run();
		});

		row.add(checkBox);
		row.add(Box.createRigidArea(new Dimension(2, 0)));
		row.add(swatch);
		return row;
	}

	private static JPanel opacityRow(StyleSource source, Runnable onChange)
	{
		JPanel row = optionRow("Opacity");
		int initial = Opacity.percent(source.getBackgroundColor().getRGB());

		JLabel value = new JLabel(initial + "%");
		value.setForeground(Color.LIGHT_GRAY);
		value.setFont(value.getFont().deriveFont(11f));
		fixSize(value, 32, 18);
		value.setHorizontalAlignment(JLabel.RIGHT);

		JSlider slider = new JSlider(0, 100, initial);
		slider.setOpaque(false);
		slider.setToolTipText("How see-through the background is");
		fixSize(slider, 90, 18);
		slider.addChangeListener(e ->
		{
			value.setText(slider.getValue() + "%");
			source.setBackgroundArgb(Opacity.withPercent(source.getBackgroundColor().getRGB(), slider.getValue()));
			onChange.run();
		});

		row.add(slider);
		row.add(value);
		return row;
	}

	static DocumentListener onChange(Runnable action)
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

	/**
	 * A panel that stretches to the full width of a vertical BoxLayout but never grows taller
	 * than it needs to be.
	 */
	static class FillWidthPanel extends JPanel
	{
		FillWidthPanel(LayoutManager layout)
		{
			super(layout);
		}

		@Override
		public Dimension getMaximumSize()
		{
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}
	}

	/**
	 * A 13px box with a light outline; ticked, it fills orange with a white check.
	 */
	private static class CheckIcon implements Icon
	{
		private static final int SIZE = 13;
		private static final Color OUTLINE = new Color(170, 170, 170);
		private final boolean checked;

		CheckIcon(boolean checked)
		{
			this.checked = checked;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(checked ? ColorScheme.BRAND_ORANGE : INPUT_BG);
			g2.fillRect(x, y, SIZE - 1, SIZE - 1);
			g2.setColor(checked ? ColorScheme.BRAND_ORANGE : OUTLINE);
			g2.drawRect(x, y, SIZE - 1, SIZE - 1);
			if (checked)
			{
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(2f));
				g2.drawPolyline(new int[]{x + 3, x + 5, x + 9}, new int[]{y + 6, y + 9, y + 3}, 3);
			}
			g2.dispose();
		}

		@Override
		public int getIconWidth()
		{
			return SIZE;
		}

		@Override
		public int getIconHeight()
		{
			return SIZE;
		}
	}

	/**
	 * A text field that shows grey hint text while empty and unfocused.
	 */
	static class HintTextField extends JTextField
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
				g.setColor(HINT_COLOR);
				g.drawString(hint, getInsets().left + 2, g.getFontMetrics().getAscent() + getInsets().top);
			}
		}
	}
}
