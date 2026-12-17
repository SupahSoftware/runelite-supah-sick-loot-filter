package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class MenuEntryLookTest
{
	private final Gson gson = new Gson();

	private static ItemFilterRule fancyRule()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setColor(Color.RED);
		rule.setGradient(true);
		rule.setBorder(true);
		rule.setBackground(true);
		rule.setEffect(LabelEffect.GLOW);
		return rule;
	}

	private static LabelStyle styleFor(ItemFilterRule rule)
	{
		return MenuEntryLook.styleFor(rule, Collections.emptyList());
	}

	@Test
	public void optionsDependOnTheActionWithDefaultLast()
	{
		assertEquals(Arrays.asList(MenuEntryLook.RECOLOR, MenuEntryLook.RECOLOR_WITH_BACKGROUND, MenuEntryLook.FULL,
			MenuEntryLook.DEFAULT), MenuEntryLook.optionsFor(ItemFilterRule.Action.SHOW));
		assertEquals(Arrays.asList(MenuEntryLook.GRAY, MenuEntryLook.DEFAULT),
			MenuEntryLook.optionsFor(ItemFilterRule.Action.HIDE));
	}

	@Test
	public void firstOptionIsPreselectedIncludingOnOldSaves()
	{
		assertEquals(MenuEntryLook.RECOLOR, gson.fromJson("{\"action\":\"SHOW\"}", ItemFilterRule.class).menuLook());
		assertEquals(MenuEntryLook.GRAY, gson.fromJson("{\"action\":\"HIDE\"}", ItemFilterRule.class).menuLook());
	}

	@Test
	public void defaultRuleLeavesMenusAloneUntilChanged()
	{
		ItemFilterRule rule = gson.fromJson("{\"type\":\"DEFAULT\",\"action\":\"SHOW\"}", ItemFilterRule.class);
		assertNull(styleFor(rule));
		rule.setAction(ItemFilterRule.Action.HIDE);
		assertNull(styleFor(rule));
		rule.pickMenuLook(MenuEntryLook.GRAY);
		assertEquals(MenuEntryLook.GRAY_COLOR, styleFor(rule).getTextColor());
	}

	@Test
	public void showAndHideRememberTheirOwnPickAcrossSaves()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.pickMenuLook(MenuEntryLook.FULL);
		rule.setAction(ItemFilterRule.Action.HIDE);
		assertEquals(MenuEntryLook.GRAY, rule.menuLook());
		rule.pickMenuLook(MenuEntryLook.DEFAULT);

		ItemFilterRule loaded = gson.fromJson(gson.toJson(rule), ItemFilterRule.class);
		assertEquals(MenuEntryLook.DEFAULT, loaded.menuLook());
		loaded.setAction(ItemFilterRule.Action.SHOW);
		assertEquals(MenuEntryLook.FULL, loaded.menuLook());
	}

	@Test
	public void unknownOrMismatchedPicksFallBack()
	{
		assertEquals(MenuEntryLook.RECOLOR,
			gson.fromJson("{\"showMenuLook\":\"SPARKLES\"}", ItemFilterRule.class).menuLook());
		assertEquals(MenuEntryLook.RECOLOR,
			gson.fromJson("{\"showMenuLook\":\"GRAY\"}", ItemFilterRule.class).menuLook());
	}

	@Test
	public void eachLookKeepsItsPartOfTheLabel()
	{
		ItemFilterRule rule = fancyRule();
		assertEquals(new LabelStyle(Color.RED, null, null, null), styleFor(rule));
		assertTrue(styleFor(rule).isPlainText());

		rule.pickMenuLook(MenuEntryLook.RECOLOR_WITH_BACKGROUND);
		assertEquals(new LabelStyle(Color.RED, null, null, rule.getBackgroundColor()), styleFor(rule));
		assertFalse(styleFor(rule).isPlainText());

		rule.pickMenuLook(MenuEntryLook.FULL);
		assertEquals(LabelStyle.of(rule), styleFor(rule));

		rule.pickMenuLook(MenuEntryLook.DEFAULT);
		assertNull(styleFor(rule));
	}

	@Test
	public void looksUseTheRulesPreset()
	{
		LabelStylePreset preset = new LabelStylePreset();
		preset.setColor(Color.GREEN);
		ItemFilterRule rule = fancyRule();
		rule.setStyleId(preset.getId());
		assertEquals(Color.GREEN, MenuEntryLook.styleFor(rule, Arrays.asList(preset)).getTextColor());
	}

	@Test
	public void noRuleLeavesTheEntryAlone()
	{
		assertNull(styleFor(null));
	}
}
