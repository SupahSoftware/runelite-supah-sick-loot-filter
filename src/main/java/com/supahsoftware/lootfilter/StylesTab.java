package com.supahsoftware.lootfilter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.util.Filepath;

/**
 * Predefined label styles that rules can share.
 */
class StylesTab extends JPanel
{
	/** The menu look option for styles that leave it to each rule. */
	private static final String SET_PER_RULE = "Set per rule";

	private final FilterRuleService service;
	private final ColorPickerManager pickers;
	private final SoundLibrary sounds;
	private final Supplier<LabelPadding> padding;
	/** Rule rows list the styles and hide what their style sets, so they rebuild when styles change. */
	private final Runnable onStylesChanged;
	private final JPanel listPanel = new JPanel();

	StylesTab(FilterRuleService service, ColorPickerManager pickers, SoundLibrary sounds,
		Supplier<LabelPadding> padding, Runnable onStylesChanged)
	{
		this.service = service;
		this.pickers = pickers;
		this.sounds = sounds;
		this.padding = padding;
		this.onStylesChanged = onStylesChanged;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.add(PanelUi.header("Label Styles", "Add a style", button -> addStyle()));
		header.add(PanelUi.vgap(3));
		header.add(PanelUi.hint("Pick a style in a rule's ▾ options."));
		header.add(PanelUi.vgap(2));
		add(header, BorderLayout.NORTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(listPanel, BorderLayout.CENTER);

		rebuild();
	}

	void rebuild()
	{
		listPanel.removeAll();
		for (LabelStylePreset style : service.getStyles())
		{
			listPanel.add(PanelUi.vgap(3));
			listPanel.add(buildStyleCard(style));
		}
		if (service.getStyles().size() == 1)
		{
			listPanel.add(PanelUi.vgap(6));
			listPanel.add(PanelUi.hint("Press + to add your own style,"));
			listPanel.add(PanelUi.hint("e.g. \"Ultra rare\"."));
		}
		listPanel.add(Box.createVerticalGlue());
		revalidate();
		repaint();
	}

	private void addStyle()
	{
		service.getStyles().add(new LabelStylePreset());
		stylesChanged();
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
		stylesChanged();
	}

	private void stylesChanged()
	{
		service.save();
		rebuild();
		onStylesChanged.run();
	}

	private JPanel buildStyleCard(LabelStylePreset style)
	{
		JPanel card = new PanelUi.FillWidthPanel(null);
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(new EmptyBorder(4, 6, 6, 6));

		StylePreview preview = new StylePreview(style, padding);

		JTextField nameField = PanelUi.fillWidth(PanelUi.textField("Style name", style.getName(), null, text ->
		{
			style.setName(text);
			preview.repaint();
			service.save();
		}));
		// Refresh rule style pickers once the name is settled, not on every keystroke
		nameField.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				onStylesChanged.run();
			}
		});
		if (style.getName().isEmpty())
		{
			PanelUi.focusLater(nameField);
		}

		JPanel nameRow = new JPanel();
		nameRow.setLayout(new BoxLayout(nameRow, BoxLayout.X_AXIS));
		nameRow.setOpaque(false);
		nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		nameRow.add(nameField);

		if (style.isDefaultStyle())
		{
			// Permanent: colors can change, but it keeps its name and can't be deleted
			nameField.setEditable(false);
			nameField.setToolTipText("The built-in style. Change its colors, but it can't be renamed or deleted.");
		}
		else
		{
			JButton deleteButton = PanelUi.flatButton("X", new Color(200, 80, 80), "Delete this style");
			PanelUi.fixSize(deleteButton, 14, 18);
			deleteButton.addActionListener(e -> deleteStyle(style));
			nameRow.add(Box.createRigidArea(new Dimension(4, 0)));
			nameRow.add(deleteButton);
		}

		card.add(nameRow);
		card.add(PanelUi.vgap(4));
		card.add(preview);
		card.add(PanelUi.styleEditor(style, true, pickers, () ->
		{
			preview.repaint();
			service.save();
		}));
		card.add(buildLootBeamRow(style));
		card.add(buildMenuLookRow(style));
		card.add(buildDropSoundRow(style));
		return card;
	}

	/**
	 * The file button gets its own line so longer names fit.
	 */
	private JPanel buildDropSoundRow(LabelStylePreset style)
	{
		JButton play = PanelUi.flatButton("▶", Color.LIGHT_GRAY, "Play this sound");
		PanelUi.fixSize(play, 18, 18);
		JButton clear = PanelUi.flatButton("X", new Color(200, 80, 80), "Remove this sound");
		PanelUi.fixSize(clear, 14, 18);
		JButton file = PanelUi.toggleButton("", 11f);
		file.setAlignmentX(Component.LEFT_ALIGNMENT);
		file.setPreferredSize(new Dimension(110, 22));
		file.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

		Runnable refresh = () ->
		{
			String sound = style.getDropSound();
			boolean missing = sound != null && !sounds.has(sound);
			file.setText(sound == null ? "Choose WAV file..." : missing ? "Missing: " + sound : sound);
			file.setForeground(missing ? new Color(230, 120, 120) : Color.WHITE);
			file.setToolTipText(missing
				? "This sound isn't on this computer. Click to pick a WAV file."
				: "Plays when an item using this style drops. Click to pick a WAV file (it gets copied into RuneLite's folder).");
			play.setVisible(sound != null && !missing);
			clear.setVisible(sound != null);
		};
		refresh.run();

		play.addActionListener(e -> sounds.play(style.getDropSound()));
		clear.addActionListener(e ->
		{
			style.setDropSound(null);
			service.save();
			refresh.run();
		});
		file.addActionListener(e ->
		{
			List<Filepath> picked = new Filepath.Chooser()
				.setIsOpen()
				.setAcceptsFiles()
				.setDialogTitle("Pick a drop sound")
				.addExtensionFilter("WAV files", "wav")
				.showDialog(this);
			if (picked == null || picked.isEmpty())
			{
				return;
			}
			sounds.add(picked.get(0), name ->
			{
				style.setDropSound(name);
				service.save();
				refresh.run();
			}, error -> JOptionPane.showMessageDialog(this, error, "Can't use that sound", JOptionPane.WARNING_MESSAGE));
		});

		JPanel header = PanelUi.optionRow("Drop sound");
		header.add(play);
		header.add(clear);
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.add(header);
		panel.add(file);
		return panel;
	}

	private JPanel buildLootBeamRow(LabelStylePreset style)
	{
		JPanel row = PanelUi.optionRow("Loot beam");
		JCheckBox lootBeam = PanelUi.checkBox(style.isLootBeam(),
			"Draw a loot beam in the text color for every rule using this style. Off lets each rule decide.");
		lootBeam.addActionListener(e ->
		{
			style.setLootBeam(lootBeam.isSelected());
			service.save();
			onStylesChanged.run();
		});
		row.add(lootBeam);
		return row;
	}

	private JPanel buildMenuLookRow(LabelStylePreset style)
	{
		JComboBox<Object> picker = new JComboBox<>();
		picker.addItem(SET_PER_RULE);
		MenuEntryLook.optionsFor(ItemFilterRule.Action.SHOW).forEach(picker::addItem);
		picker.setSelectedItem(style.setsMenuLook() ? style.getMenuLook() : SET_PER_RULE);
		picker.addActionListener(e ->
		{
			Object selected = picker.getSelectedItem();
			style.setMenuLook(selected instanceof MenuEntryLook ? (MenuEntryLook) selected : null);
			service.save();
			onStylesChanged.run();
		});
		return PanelUi.menuLookRow(picker, "How items look in the right-click menu for every rule using this style. "
			+ "Default leaves them as the game draws them.");
	}

	/**
	 * Draws the style's name the way it would look on the ground.
	 */
	private static class StylePreview extends JComponent
	{
		private static final Color GROUND = new Color(64, 58, 44);
		/** Ground showing above and below the label box. */
		private static final int MARGIN = 4;
		/** About 30 frames a second while the style has an animated effect. */
		private static final int FRAME_MS = 33;
		private final LabelStylePreset style;
		private final Supplier<LabelPadding> padding;
		private final Timer animation = new Timer(FRAME_MS, e -> repaintIfAnimated());

		StylePreview(LabelStylePreset style, Supplier<LabelPadding> padding)
		{
			this.style = style;
			this.padding = padding;
			setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		private void repaintIfAnimated()
		{
			if (LabelEffect.orNone(style.getEffect()) != LabelEffect.NONE && isShowing())
			{
				repaint();
			}
		}

		@Override
		public void addNotify()
		{
			super.addNotify();
			animation.start();
		}

		@Override
		public void removeNotify()
		{
			animation.stop();
			super.removeNotify();
		}

		/** Grows with the label padding settings so the whole box always fits. */
		private int previewHeight()
		{
			int fontHeight = getFontMetrics(FontManager.getRunescapeSmallFont()).getHeight();
			return LabelLayout.lineHeight(fontHeight, padding.get()) + MARGIN * 2;
		}

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(100, previewHeight());
		}

		@Override
		public Dimension getMaximumSize()
		{
			return new Dimension(Integer.MAX_VALUE, previewHeight());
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
			LabelPadding pad = padding.get();
			int x = Math.max(pad.getHorizontal() + MARGIN, (getWidth() - textWidth) / 2);
			int y = (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 1;
			LabelRenderer.drawLabel(g2, x, y, text, LabelStyle.of(style), pad);
			g2.dispose();
		}
	}
}
