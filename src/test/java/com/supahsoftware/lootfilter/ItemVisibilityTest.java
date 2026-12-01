package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ItemVisibilityTest
{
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
		assertTrue(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, true), true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, false), true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.HIDE, true), true));
		assertFalse(ItemVisibility.hasLootBeam(rule(ItemFilterRule.Action.SHOW, true), false));
		assertFalse(ItemVisibility.hasLootBeam(null, true));
	}

	@Test
	public void rulesStartWithoutABeam()
	{
		assertFalse(new ItemFilterRule().isLootBeam());
	}
}
