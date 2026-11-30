package com.example;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

/**
 * Predefined label styles that rules can share.
 */
class StylesTab extends JPanel
{
	private final FilterRuleService service;
	private final Runnable onStylesChanged;
	private final JPanel listPanel = new JPanel();
	private JComponent focusAfterRebuild;

	StylesTab(FilterRuleService service, Runnable onStylesChanged)
	{
		this.service = service;
		this.onStylesChanged = onStylesChanged;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel title = new JLabel("Label Styles");
		title.setForeground(Color.WHITE);
		titleRow.add(title, BorderLayout.WEST);
		JButton addButton = new JButton("+");
		addButton.setToolTipText("Add a style");
		addButton.addActionListener(e -> addStyle());
		titleRow.add(addButton, BorderLayout.EAST);
		header.add(titleRow);
		header.add(Box.createRigidArea(new Dimension(0, 3)));
		header.add(PanelUi.hint("Pick a style in a rule's ▾ options."));
		header.add(Box.createRigidArea(new Dimension(0, 2)));
		add(header, BorderLayout.NORTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(listPanel, BorderLayout.CENTER);

		rebuild();
	}

	private void addStyle()
	{
		LabelStylePreset style = new LabelStylePreset();
		service.getStyles().add(style);
		service.save();
		rebuild();
		onStylesChanged.run();
	}

	private void deleteStyle(LabelStylePreset style)
	{
		long users = service.getRules().stream().filter(r -> style.getId().equals(r.getStyleId())).count();
		if (users > 0)
		{
			int answer = JOptionPane.showConfirmDialog(this,
				users + (users == 1 ? " rule uses" : " rules use") + " \"" + style + "\".\n"
					+ "They'll go back to their own custom look. Delete it?",
				"Delete style", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
			if (answer != JOptionPane.OK_OPTION)
			{
				return;
			}
		}
		service.deleteStyle(style);
		service.save();
		rebuild();
		onStylesChanged.run();
	}

	void rebuild()
	{
		listPanel.removeAll();

		for (LabelStylePreset style : service.getStyles())
		{
			listPanel.add(Box.createRigidArea(new Dimension(0, 3)));
			listPanel.add(buildStyleCard(style));
		}

		if (service.getStyles().isEmpty())
		{
			listPanel.add(Box.createRigidArea(new Dimension(0, 6)));
			listPanel.add(PanelUi.hint("No styles yet. Press + to add one,"));
			listPanel.add(PanelUi.hint("e.g. \"Ultra rare\"."));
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
	}

	private JPanel buildStyleCard(LabelStylePreset style)
	{
		JPanel card = new JPanel()
		{
			@Override
			public Dimension getMaximumSize()
			{
				return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
			}
		};
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(new EmptyBorder(4, 6, 6, 6));

		StylePreview preview = new StylePreview(style);

		JPanel nameRow = new JPanel();
		nameRow.setLayout(new BoxLayout(nameRow, BoxLayout.X_AXIS));
		nameRow.setOpaque(false);
		nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JTextField nameField = new PanelUi.HintTextField("Style name");
		nameField.setText(style.getName());
		PanelUi.styleInput(nameField);
		nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		nameField.getDocument().addDocumentListener(PanelUi.onChange(() ->
		{
			style.setName(nameField.getText());
			preview.repaint();
			service.save();
		}));
		// Refresh rule style pickers once the name is settled, not on every keystroke
		nameField.addFocusListener(new java.awt.event.FocusAdapter()
		{
			@Override
			public void focusLost(java.awt.event.FocusEvent e)
			{
				onStylesChanged.run();
			}
		});
		if (style.getName().isEmpty())
		{
			focusAfterRebuild = nameField;
		}
		nameRow.add(nameField);
		nameRow.add(Box.createRigidArea(new Dimension(4, 0)));
		JButton deleteButton = PanelUi.flatButton("X", new Color(200, 80, 80), "Delete this style");
		PanelUi.fixSize(deleteButton, 14, 18);
		deleteButton.addActionListener(e -> deleteStyle(style));
		nameRow.add(deleteButton);
		card.add(nameRow);
		card.add(Box.createRigidArea(new Dimension(0, 4)));

		card.add(preview);
		card.add(PanelUi.styleEditor(style, true, () ->
		{
			preview.repaint();
			service.save();
		}));
		return card;
	}

	/**
	 * Draws the style's name the way it would look on the ground.
	 */
	private static class StylePreview extends JComponent
	{
		private static final Color GROUND = new Color(64, 58, 44);
		private final LabelStylePreset style;

		StylePreview(LabelStylePreset style)
		{
			this.style = style;
			setAlignmentX(Component.LEFT_ALIGNMENT);
			setPreferredSize(new Dimension(100, 26));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setColor(GROUND);
			g2.fillRect(0, 0, getWidth(), getHeight());
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
			g2.setFont(FontManager.getRunescapeSmallFont());

			String text = style.getName().isEmpty() ? "Preview" : style.getName();
			int textWidth = g2.getFontMetrics().stringWidth(text);
			int x = Math.max(LabelLayout.BOX_PADDING + 1, (getWidth() - textWidth) / 2);
			int y = (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 1;
			LabelRenderer.drawLabel(g2, x, y, text, LabelStyle.of(style));
			g2.dispose();
		}
	}
}
