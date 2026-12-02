package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;

/**
 * Import and Export buttons: the whole filter goes to and from the clipboard as JSON, for
 * sharing with friends. Importing replaces everything, after a confirm.
 */
class TransferBar extends JPanel
{
	private static final String IMPORT = "Import";
	private static final String EXPORT = "Export";
	private static final int COPIED_FLASH_MS = 1500;

	private final FilterRuleService service;
	private final Runnable onImported;
	private final JButton exportButton = button(EXPORT, "Copy all your rules and styles to the clipboard, to share");
	private final Timer resetExportText = new Timer(COPIED_FLASH_MS, e -> exportButton.setText(EXPORT));

	TransferBar(FilterRuleService service, Runnable onImported)
	{
		super(new GridLayout(1, 2, 4, 0));
		this.service = service;
		this.onImported = onImported;
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(new EmptyBorder(0, 0, 8, 0));

		JButton importButton = button(IMPORT, "Replace all your rules and styles with a filter copied to the clipboard");
		importButton.addActionListener(e -> importFromClipboard());
		exportButton.addActionListener(e -> exportToClipboard());
		resetExportText.setRepeats(false);
		add(importButton);
		add(exportButton);
	}

	private void exportToClipboard()
	{
		String json = service.exportJson();
		clipboard().setContents(new StringSelection(json), null);
		exportButton.setText("Copied!");
		resetExportText.restart();
	}

	private void importFromClipboard()
	{
		FilterTransfer.Filter filter;
		try
		{
			filter = service.readImport(clipboardText());
		}
		catch (FilterTransfer.ImportException e)
		{
			JOptionPane.showMessageDialog(this, e.getMessage(), "Can't import", JOptionPane.WARNING_MESSAGE);
			return;
		}

		long rules = filter.getRules().stream().filter(r -> !r.isDefaultRule()).count();
		long styles = filter.getStyles().stream().filter(s -> !s.isDefaultStyle()).count();
		String message = "Replace all your rules and styles with this filter ("
			+ count(rules, "rule") + ", " + count(styles, "style") + ")?\nThis can't be undone.";
		int choice = JOptionPane.showConfirmDialog(this, message, "Import filter",
			JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
		if (choice == JOptionPane.OK_OPTION)
		{
			service.replaceWith(filter);
			onImported.run();
		}
	}

	private static String count(long n, String noun)
	{
		return n + " " + noun + (n == 1 ? "" : "s");
	}

	private static String clipboardText()
	{
		try
		{
			return (String) clipboard().getData(DataFlavor.stringFlavor);
		}
		catch (UnsupportedFlavorException | IOException | IllegalStateException e)
		{
			return null;
		}
	}

	private static Clipboard clipboard()
	{
		return Toolkit.getDefaultToolkit().getSystemClipboard();
	}

	private static JButton button(String text, String tooltip)
	{
		JButton button = new JButton(text);
		button.setToolTipText(tooltip);
		button.setFocusPainted(false);
		button.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		button.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		button.setForeground(Color.LIGHT_GRAY);
		return button;
	}
}
