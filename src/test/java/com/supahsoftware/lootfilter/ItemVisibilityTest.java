package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ItemVisibilityTest
{
	private static final List<LabelStylePreset> NO_PRESETS = Collections.emptyList();

	private static ItemFilterRule rule(ItemFilterRule.Action action, boolean beam)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setAction(action);
		rule.setLootBeam(beam);
		return rule;
	}

	@Test
	public void hideRulesAndUntakeableItemsAreHidden()
	{
		assertTrue(ItemVisibility.isHidden(rule(ItemFilterRule.Action.HIDE, false), true));
		assertTrue(ItemVisibility.isHidden(rule(ItemFilterRule.Action.SHOW, false), false));
		assertTrue(ItemVisibility.isHidden(null, false));
		assertFalse(ItemVisibility.isHidden(rule(ItemFilterRule.Action.SHOW, false), true));
		assertFalse(ItemVisibility.isHidden(null, true));
	}

	@Test
	public void beamsOnlyForVisibleItemsWhoseRuleAsksForOne()
	{
		assertTrue(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, true), NO_PRESETS, true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, false), NO_PRESETS, true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.HIDE, true), NO_PRESETS, true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, true), NO_PRESETS, false));
		assertFalse(ItemVisibility.hasLootBeam(null, NO_PRESETS, true));
	}

	@Test
	public void aStylesBeamAppliesToVisibleItemsOfRulesUsingIt()
	{
		LabelStylePreset preset = new LabelStylePreset();
		preset.setLootBeam(true);
		List<LabelStylePreset> presets = Collections.singletonList(preset);

		ItemFilterRule show = rule(ItemFilterRule.Action.SHOW, false);
		assertFalse(ItemVisibility.hasLootBeam(show, presets, true));
		show.setStyleId(preset.getId());
		assertTrue(ItemVisibility.hasLootBeam(show, presets, true));
		assertFalse(ItemVisibility.hasLootBeam(show, presets, false));

		ItemFilterRule hide = rule(ItemFilterRule.Action.HIDE, false);
		hide.setStyleId(preset.getId());
		assertFalse(ItemVisibility.hasLootBeam(hide, presets, true));
	}

	@Test
	public void aStyleWithoutABeamLeavesItToTheRule()
	{
		LabelStylePreset preset = new LabelStylePreset();
		ItemFilterRule rule = rule(ItemFilterRule.Action.SHOW, true);
		rule.setStyleId(preset.getId());
		assertTrue(ItemVisibility.hasLootBeam(rule, Collections.singletonList(preset), true));
	}

	@Test
	public void onlyVisibleItemsPlayTheirStylesSound()
	{
		LabelStylePreset preset = new LabelStylePreset();
		List<LabelStylePreset> presets = Collections.singletonList(preset);
		ItemFilterRule rule = rule(ItemFilterRule.Action.SHOW, false);
		rule.setStyleId(preset.getId());
		assertNull(ItemVisibility.dropSound(rule, presets, true));

		preset.setDropSound("drop.wav");
		assertEquals("drop.wav", ItemVisibility.dropSound(rule, presets, true));
		assertNull(ItemVisibility.dropSound(rule, presets, false));
		assertNull(ItemVisibility.dropSound(rule, NO_PRESETS, true));
		assertNull(ItemVisibility.dropSound(null, presets, true));
		rule.setAction(ItemFilterRule.Action.HIDE);
		assertNull(ItemVisibility.dropSound(rule, presets, true));
	}

	@Test
	public void rulesAndStylesStartWithoutABeam()
	{
		assertFalse(new ItemFilterRule().isLootBeam());
		assertFalse(new LabelStylePreset().isLootBeam());
	}
}
