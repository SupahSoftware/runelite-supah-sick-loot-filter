package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import java.awt.Color;
import org.junit.Test;

public class LabelStyleTest
{
	@Test
	public void noRuleGivesDefaultWhite()
	{
		assertSame(LabelStyle.DEFAULT, LabelStyle.forRule(null));
		assertEquals(Color.WHITE, LabelStyle.DEFAULT.getTextColor());
	}

	@Test
	public void hideRuleGivesDefault()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setAction(ItemFilterRule.Action.HIDE);
		rule.setBorder(true);
		assertSame(LabelStyle.DEFAULT, LabelStyle.forRule(rule));
	}

	@Test
	public void plainShowRuleIsFlatWithNoBox()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setColor(Color.RED);
		LabelStyle style = LabelStyle.forRule(rule);
		assertEquals(Color.RED, style.getTextColor());
		assertFalse(style.hasGradient());
		assertNull(style.getBorder());
		assertNull(style.getBackground());
	}

	@Test
	public void enabledOptionsCarryTheirColors()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setGradient(true);
		rule.setGradientRgb(0x00FF00);
		rule.setBorder(true);
		rule.setBorderRgb(0x0000FF);
		rule.setBackground(true);
		rule.setBackgroundArgb(0x80112233);

		LabelStyle style = LabelStyle.forRule(rule);
		assertTrue(style.hasGradient());
		assertEquals(new Color(0x00FF00), style.getGradientEnd());
		assertEquals(new Color(0x0000FF), style.getBorder());
		assertEquals(0x80, style.getBackground().getAlpha());
		assertEquals(new Color(0x11, 0x22, 0x33, 0x80), style.getBackground());
	}

	@Test
	public void legacyActionNamesLoadAsShowAndSaveAsShow()
	{
		Gson gson = new Gson();
		assertEquals(ItemFilterRule.Action.SHOW, gson.fromJson("{\"action\":\"HIGHLIGHT\"}", ItemFilterRule.class).getAction());
		assertEquals(ItemFilterRule.Action.HIDE, gson.fromJson("{\"action\":\"HIDE\"}", ItemFilterRule.class).getAction());
		assertTrue(gson.toJson(new ItemFilterRule()).contains("\"action\":\"SHOW\""));
	}

	@Test
	public void oldSavedRulesLoadWithNewFieldsOff()
	{
		String oldJson = "{\"itemName\":\"Coins\",\"comparator\":\"GREATER_THAN\",\"quantity\":5,"
			+ "\"action\":\"TINT\",\"colorR\":255,\"colorG\":0,\"colorB\":0}";
		ItemFilterRule rule = new Gson().fromJson(oldJson, ItemFilterRule.class);

		assertEquals("Coins", rule.getItemName());
		assertEquals(ItemFilterRule.Action.SHOW, rule.getAction());
		assertEquals(0, rule.getCombatLevel());
		assertEquals(ItemFilterRule.Comparator.GREATER_THAN, rule.getLevelComparator());
		assertFalse(rule.isGradient());
		assertFalse(rule.isBorder());
		assertFalse(rule.isBackground());
	}
}
