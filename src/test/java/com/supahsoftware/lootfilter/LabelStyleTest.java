package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class LabelStyleTest
{
	private static final List<LabelStylePreset> NO_PRESETS = Collections.emptyList();

	@Test
	public void ruleWithPresetUsesPresetLook()
	{
		LabelStylePreset ultraRare = new LabelStylePreset();
		ultraRare.setName("Ultra rare");
		ultraRare.setColor(Color.MAGENTA);
		ultraRare.setBorder(true);
		ultraRare.setBorderRgb(0xFFD700);

		ItemFilterRule rule = new ItemFilterRule();
		rule.setColor(Color.RED);
		rule.setStyleId(ultraRare.getId());

		LabelStyle style = LabelStyle.forRule(rule, Arrays.asList(new LabelStylePreset(), ultraRare));
		assertEquals(Color.MAGENTA, style.getTextColor());
		assertEquals(new Color(0xFFD700), style.getBorder());
	}

	@Test
	public void missingPresetFallsBackToCustomLook()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setColor(Color.RED);
		rule.setStyleId("deleted-style-id");
		assertEquals(Color.RED, LabelStyle.forRule(rule, NO_PRESETS).getTextColor());
	}

	@Test
	public void hideRuleIgnoresPreset()
	{
		LabelStylePreset preset = new LabelStylePreset();
		ItemFilterRule rule = new ItemFilterRule();
		rule.setAction(ItemFilterRule.Action.HIDE);
		rule.setStyleId(preset.getId());
		assertSame(LabelStyle.DEFAULT, LabelStyle.forRule(rule, Collections.singletonList(preset)));
	}

	@Test
	public void presetsRoundTripThroughJson()
	{
		LabelStylePreset preset = new LabelStylePreset();
		preset.setName("Ultra rare");
		preset.setGradient(true);
		Gson gson = new Gson();
		LabelStylePreset loaded = gson.fromJson(gson.toJson(preset), LabelStylePreset.class);
		assertEquals(preset, loaded);
	}

	@Test
	public void effectsCarryOverAndOldStylesHaveNone()
	{
		LabelStylePreset preset = new LabelStylePreset();
		preset.setEffect(LabelEffect.TRACER);
		assertEquals(LabelEffect.TRACER, LabelStyle.of(preset).getEffect());
		assertTrue(LabelStyle.of(preset).isAnimated());

		LabelStylePreset old = new Gson().fromJson("{\"name\":\"Old\"}", LabelStylePreset.class);
		assertEquals(LabelEffect.NONE, LabelStyle.of(old).getEffect());
		LabelStylePreset future = new Gson().fromJson("{\"effect\":\"SPARKLES\"}", LabelStylePreset.class);
		assertEquals(LabelEffect.NONE, LabelStyle.of(future).getEffect());
		assertFalse(LabelStyle.DEFAULT.isAnimated());
	}

	@Test
	public void effectColorFollowsTheBorderElseTheText()
	{
		assertEquals(Color.GREEN, new LabelStyle(Color.RED, null, Color.GREEN, null).getEffectColor());
		assertEquals(Color.RED, new LabelStyle(Color.RED, null, null, null).getEffectColor());
	}

	@Test
	public void newPresetsGetUniqueIds()
	{
		assertFalse(new LabelStylePreset().getId().equals(new LabelStylePreset().getId()));
	}
	@Test
	public void noRuleGivesDefaultWhite()
	{
		assertSame(LabelStyle.DEFAULT, LabelStyle.forRule(null, NO_PRESETS));
		assertEquals(Color.WHITE, LabelStyle.DEFAULT.getTextColor());
	}

	@Test
	public void hideRuleGivesDefault()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setAction(ItemFilterRule.Action.HIDE);
		rule.setBorder(true);
		assertSame(LabelStyle.DEFAULT, LabelStyle.forRule(rule, NO_PRESETS));
	}

	@Test
	public void plainShowRuleIsFlatWithNoBox()
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setColor(Color.RED);
		LabelStyle style = LabelStyle.forRule(rule, NO_PRESETS);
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

		LabelStyle style = LabelStyle.forRule(rule, NO_PRESETS);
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
		assertFalse(rule.isGradient());
		assertFalse(rule.isBorder());
		assertFalse(rule.isBackground());
	}
}
