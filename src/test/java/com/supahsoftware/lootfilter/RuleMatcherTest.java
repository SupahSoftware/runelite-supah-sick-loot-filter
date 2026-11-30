package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class RuleMatcherTest
{
	private static ItemFilterRule rule(String name, ItemFilterRule.Comparator comparator, int quantity)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setItemName(name);
		rule.setComparator(comparator);
		rule.setQuantity(quantity);
		return rule;
	}

	private static GroundItem item(String name, int quantity, int combatLevel)
	{
		return new GroundItem(name, quantity, 0, combatLevel);
	}

	private static ItemFilterRule geRule(ItemFilterRule.Comparator comparator, long value)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setType(ItemFilterRule.RuleType.GE_VALUE);
		rule.setGeComparator(comparator);
		rule.setGeValue(value);
		return rule;
	}

	@Test
	public void plainPatternMatchesSubstringIgnoringCase()
	{
		assertTrue(RuleMatcher.nameMatches("Rune platebody", "rune"));
		assertTrue(RuleMatcher.nameMatches("Adamant rune", "RUNE"));
		assertFalse(RuleMatcher.nameMatches("Mithril bar", "rune"));
	}

	@Test
	public void starMatchesWholeName()
	{
		assertTrue(RuleMatcher.nameMatches("Rune platebody", "rune *"));
		assertFalse(RuleMatcher.nameMatches("Adamant rune", "rune *"));
		assertTrue(RuleMatcher.nameMatches("Adamant rune", "*rune"));
		assertTrue(RuleMatcher.nameMatches("Rune platebody", "*plate*"));
		assertTrue(RuleMatcher.nameMatches("Anything", "*"));
	}

	@Test
	public void starCanMatchNothing()
	{
		assertTrue(RuleMatcher.nameMatches("Bones", "bones*"));
		assertTrue(RuleMatcher.nameMatches("Bones", "*bones"));
		assertTrue(RuleMatcher.nameMatches("Bones", "b*ones"));
	}

	@Test
	public void questionMarkMatchesExactlyOneChar()
	{
		assertTrue(RuleMatcher.nameMatches("Ring of wealth (5)", "ring of wealth (?)"));
		assertFalse(RuleMatcher.nameMatches("Ring of wealth", "ring of wealth (?)"));
		assertFalse(RuleMatcher.nameMatches("Ring of wealth (10)", "ring of wealth (?)"));
	}

	@Test
	public void globBacktracksAcrossRepeatedText()
	{
		assertTrue(RuleMatcher.nameMatches("Dragon dagger(p++)", "*dag*(p++)"));
		assertTrue(RuleMatcher.nameMatches("aaab", "*a*ab"));
		assertFalse(RuleMatcher.nameMatches("aaac", "*a*ab"));
	}

	@Test
	public void emptyNameRuleNeverMatches()
	{
		assertNull(RuleMatcher.findMatchingRule(
			Collections.singletonList(rule("", ItemFilterRule.Comparator.GREATER_THAN, 1)), item("Coins", 5, 100)));
	}

	@Test
	public void quantityComparators()
	{
		ItemFilterRule atLeast = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 100);
		assertTrue(RuleMatcher.matches(atLeast, item("Coins", 100, 100)));
		assertFalse(RuleMatcher.matches(atLeast, item("Coins", 99, 100)));

		ItemFilterRule atMost = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 100);
		assertTrue(RuleMatcher.matches(atMost, item("Coins", 100, 100)));
		assertFalse(RuleMatcher.matches(atMost, item("Coins", 101, 100)));
	}

	@Test
	public void firstMatchingRuleWins()
	{
		ItemFilterRule small = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 10);
		ItemFilterRule any = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 1);
		assertSame(small, RuleMatcher.findMatchingRule(Arrays.asList(small, any), item("Coins", 5, 100)));
		assertSame(any, RuleMatcher.findMatchingRule(Arrays.asList(small, any), item("Coins", 50, 100)));
	}

	@Test
	public void noCombatLevelMeansAnyLevel()
	{
		ItemFilterRule r = rule("mithril", ItemFilterRule.Comparator.GREATER_THAN, 1);
		assertTrue(RuleMatcher.matches(r, item("Mithril bar", 1, 3)));
		assertTrue(RuleMatcher.matches(r, item("Mithril bar", 1, 126)));
	}

	@Test
	public void combatLevelAtMostOnlyMatchesAlts()
	{
		ItemFilterRule r = rule("mithril", ItemFilterRule.Comparator.GREATER_THAN, 1);
		r.setLevelComparator(ItemFilterRule.Comparator.LESS_THAN);
		r.setCombatLevel(40);
		assertTrue(RuleMatcher.matches(r, item("Mithril bar", 1, 40)));
		assertTrue(RuleMatcher.matches(r, item("Mithril bar", 1, 12)));
		assertFalse(RuleMatcher.matches(r, item("Mithril bar", 1, 41)));
	}

	@Test
	public void combatLevelAtLeast()
	{
		ItemFilterRule r = rule("mithril", ItemFilterRule.Comparator.GREATER_THAN, 1);
		r.setLevelComparator(ItemFilterRule.Comparator.GREATER_THAN);
		r.setCombatLevel(100);
		assertTrue(RuleMatcher.matches(r, item("Mithril bar", 1, 100)));
		assertFalse(RuleMatcher.matches(r, item("Mithril bar", 1, 99)));
	}

	@Test
	public void levelMismatchFallsThroughToNextRule()
	{
		ItemFilterRule altOnly = rule("mithril", ItemFilterRule.Comparator.GREATER_THAN, 1);
		altOnly.setAction(ItemFilterRule.Action.SHOW);
		altOnly.setLevelComparator(ItemFilterRule.Comparator.LESS_THAN);
		altOnly.setCombatLevel(40);
		ItemFilterRule hideAll = rule("mithril", ItemFilterRule.Comparator.GREATER_THAN, 1);
		hideAll.setAction(ItemFilterRule.Action.HIDE);

		assertSame(altOnly, RuleMatcher.findMatchingRule(Arrays.asList(altOnly, hideAll), item("Mithril bar", 1, 30)));
		assertSame(hideAll, RuleMatcher.findMatchingRule(Arrays.asList(altOnly, hideAll), item("Mithril bar", 1, 110)));
	}

	@Test
	public void geValueComparesWholeStack()
	{
		ItemFilterRule atLeast = geRule(ItemFilterRule.Comparator.GREATER_THAN, 10_000);
		// 3 x 4,000 = 12,000
		assertTrue(RuleMatcher.matches(atLeast, new GroundItem("Rune bar", 3, 4_000, 100)));
		// 2 x 4,000 = 8,000
		assertFalse(RuleMatcher.matches(atLeast, new GroundItem("Rune bar", 2, 4_000, 100)));
	}

	@Test
	public void geValueAtMost()
	{
		ItemFilterRule cheap = geRule(ItemFilterRule.Comparator.LESS_THAN, 500);
		assertTrue(RuleMatcher.matches(cheap, new GroundItem("Bones", 1, 100, 100)));
		assertTrue(RuleMatcher.matches(cheap, new GroundItem("Untradeable thing", 1, 0, 100)));
		assertFalse(RuleMatcher.matches(cheap, new GroundItem("Bones", 10, 100, 100)));
	}

	@Test
	public void geValueHandlesHugeStacksWithoutOverflow()
	{
		ItemFilterRule rich = geRule(ItemFilterRule.Comparator.GREATER_THAN, 3_000_000_000L);
		assertTrue(RuleMatcher.matches(rich, new GroundItem("Platinum token", Integer.MAX_VALUE, 1_000, 100)));
	}

	@Test
	public void geRuleIgnoresNameAndQuantityFields()
	{
		ItemFilterRule r = geRule(ItemFilterRule.Comparator.GREATER_THAN, 1);
		r.setItemName("");
		r.setQuantity(999);
		assertTrue(RuleMatcher.matches(r, new GroundItem("Anything", 1, 5, 100)));
	}

	@Test
	public void geRuleRespectsCombatLevel()
	{
		ItemFilterRule r = geRule(ItemFilterRule.Comparator.GREATER_THAN, 1);
		r.setLevelComparator(ItemFilterRule.Comparator.LESS_THAN);
		r.setCombatLevel(50);
		assertTrue(RuleMatcher.matches(r, new GroundItem("Coins", 10, 1, 30)));
		assertFalse(RuleMatcher.matches(r, new GroundItem("Coins", 10, 1, 90)));
	}

	@Test
	public void togglesFlipBothWays()
	{
		assertSame(ItemFilterRule.Comparator.LESS_THAN, ItemFilterRule.Comparator.GREATER_THAN.flipped());
		assertSame(ItemFilterRule.Comparator.GREATER_THAN, ItemFilterRule.Comparator.LESS_THAN.flipped());
		assertSame(ItemFilterRule.Action.HIDE, ItemFilterRule.Action.SHOW.flipped());
		assertSame(ItemFilterRule.Action.SHOW, ItemFilterRule.Action.HIDE.flipped());
	}

	@Test
	public void labelTextShowsQuantityOnlyForStacks()
	{
		assertEquals("Bones", new GroundItem("Bones", 1, 0, 0).getLabelText());
		assertEquals("Coins (500)", new GroundItem("Coins", 500, 1, 0).getLabelText());
	}

	@Test
	public void mixedRuleTypesUseListOrder()
	{
		ItemFilterRule hideBones = rule("bones", ItemFilterRule.Comparator.GREATER_THAN, 1);
		hideBones.setAction(ItemFilterRule.Action.HIDE);
		ItemFilterRule cheapShow = geRule(ItemFilterRule.Comparator.LESS_THAN, 1_000);

		GroundItem bones = new GroundItem("Bones", 1, 100, 100);
		assertSame(hideBones, RuleMatcher.findMatchingRule(Arrays.asList(hideBones, cheapShow), bones));
		assertSame(cheapShow, RuleMatcher.findMatchingRule(Arrays.asList(cheapShow, hideBones), bones));
	}
}
