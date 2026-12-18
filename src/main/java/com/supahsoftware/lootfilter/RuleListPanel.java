package com.supahsoftware.lootfilter;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ColorScheme;

/**
 * Vertical list of rule rows with drag and drop reordering. Shows a line where a dragged
 * rule would land and reports drops as (moving rule, rule to insert before or null for end).
 */
class RuleListPanel extends JPanel
{
	private static final Color DROP_LINE = new Color(255, 200, 0);

	private final List<ItemFilterRule> allRules;
	private final BiConsumer<ItemFilterRule, ItemFilterRule> onDrop;
	/** Rows currently shown, in display order. Can be a filtered subset of allRules. */
	private final List<RuleRow> rows = new ArrayList<>();

	private ItemFilterRule dragging;
	private int dropLineY = -1;

	RuleListPanel(List<ItemFilterRule> allRules, BiConsumer<ItemFilterRule, ItemFilterRule> onDrop)
	{
		this.allRules = allRules;
		this.onDrop = onDrop;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
	}

	void clearRows()
	{
		removeAll();
		rows.clear();
	}

	void addRow(RuleRow row)
	{
		add(PanelUi.vgap(3));
		add(row);
		rows.add(row);
		if (!row.getRule().isDefaultRule())
		{
			makeDragHandle(row.getDragHandle(), row.getRule());
		}
	}

	void finishRows()
	{
		add(Box.createVerticalGlue());
	}

	/**
	 * Scrolls a rule's row (including its expanded options) into view. Call after layout.
	 */
	void scrollTo(ItemFilterRule rule)
	{
		for (RuleRow row : rows)
		{
			if (row.getRule() == rule)
			{
				row.scrollRectToVisible(new Rectangle(0, 0, row.getWidth(), row.getHeight()));
				return;
			}
		}
	}

	private void makeDragHandle(JComponent handle, ItemFilterRule rule)
	{
		handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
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
				if (dragging != null)
				{
					dropLineY = dropTarget(dragging, yInList(handle, e)).lineY;
					repaint();
				}
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				if (dragging != null)
				{
					ItemFilterRule moving = dragging;
					dragging = null;
					dropLineY = -1;
					repaint();
					onDrop.accept(moving, dropTarget(moving, yInList(handle, e)).before);
				}
			}
		};
		handle.addMouseListener(drag);
		handle.addMouseMotionListener(drag);
	}

	private int yInList(JComponent handle, MouseEvent e)
	{
		return SwingUtilities.convertPoint(handle, e.getPoint(), this).y;
	}

	/**
	 * Where dropping a rule at y would land. Rules stay among their own type, since GE value rules
	 * always go below item name rules. Dropping below the last of those shown goes right after it
	 * in the full list, which matters when a search is hiding some rules.
	 */
	private DropTarget dropTarget(ItemFilterRule moving, int y)
	{
		RuleRow last = null;
		for (RuleRow row : rows)
		{
			if (row.getRule().getType() != moving.getType())
			{
				continue;
			}
			last = row;
			if (y < row.getY() + row.getHeight() / 2)
			{
				return new DropTarget(row.getRule(), row.getY() - 2);
			}
		}
		if (last == null)
		{
			return new DropTarget(null, 0);
		}
		return new DropTarget(RuleOrder.elementAfter(allRules, last.getRule()), last.getY() + last.getHeight() + 1);
	}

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
}
