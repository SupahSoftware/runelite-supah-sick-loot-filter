package com.example;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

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

	static JButton colorSwatch(Color color, String title, boolean allowAlpha, Consumer<Color> onChosen)
	{
		JButton swatch = new JButton();
		swatch.setBackground(color);
		fixSize(swatch, 18, 18);
		swatch.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		swatch.setFocusPainted(false);
		swatch.addActionListener(e ->
		{
			Color chosen = JColorChooser.showDialog(swatch, title, swatch.getBackground(), allowAlpha);
			if (chosen != null)
			{
				swatch.setBackground(chosen);
				onChosen.accept(chosen);
			}
		});
		return swatch;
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
	 * Editor for gradient, border and background (and optionally the text color) of any style source.
	 */
	static JPanel styleEditor(StyleSource source, boolean includeTextColor, Runnable onChange)
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		if (includeTextColor)
		{
			JPanel row = optionRow("Text color");
			row.add(colorSwatch(source.getColor(), "Text Color", false, c ->
			{
				source.setColor(c);
				onChange.run();
			}));
			panel.add(row);
		}

		panel.add(toggleWithColor("Gradient", source.isGradient(), source::setGradient,
			source.getGradientEndColor(), c -> source.setGradientRgb(c.getRGB() & 0xFFFFFF), false,
			"Blend the label from the text color into this color", onChange));
		panel.add(toggleWithColor("Border", source.isBorder(), source::setBorder,
			source.getBorderColor(), c -> source.setBorderRgb(c.getRGB() & 0xFFFFFF), false,
			"Draw a border around the label", onChange));
		panel.add(toggleWithColor("Background", source.isBackground(), source::setBackground,
			source.getBackgroundColor(), c -> source.setBackgroundArgb(c.getRGB()), true,
			"Fill a box behind the label (supports transparency)", onChange));
		return panel;
	}

	private static JPanel toggleWithColor(String label, boolean enabled, Consumer<Boolean> setEnabled,
		Color color, Consumer<Color> setColor, boolean allowAlpha, String tooltip, Runnable onChange)
	{
		JPanel row = optionRow(label);
		row.setToolTipText(tooltip);

		JCheckBox checkBox = new JCheckBox();
		checkBox.setSelected(enabled);
		checkBox.setOpaque(false);
		checkBox.setToolTipText(tooltip);

		JButton swatch = colorSwatch(color, label + " Color", allowAlpha, c ->
		{
			setColor.accept(c);
			onChange.run();
		});
		swatch.setEnabled(enabled);

		checkBox.addActionListener(e ->
		{
			setEnabled.accept(checkBox.isSelected());
			swatch.setEnabled(checkBox.isSelected());
			onChange.run();
		});

		row.add(checkBox);
		row.add(Box.createRigidArea(new Dimension(2, 0)));
		row.add(swatch);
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
