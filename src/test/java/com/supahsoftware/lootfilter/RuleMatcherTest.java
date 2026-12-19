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

	private static GroundItem item(String name, int quantity)
	{
		return new GroundItem(name, quantity, 0);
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
	public void plainPatternMatchesOnlyTheExactNameIgnoringCase()
	{
		assertTrue(RuleMatcher.nameMatches("Ashes", "Ashes"));
		assertTrue(RuleMatcher.nameMatches("Ashes", "aSHES"));
		assertTrue(RuleMatcher.nameMatches("Ashes", " ashes "));
		assertFalse(RuleMatcher.nameMatches("Malicious ashes", "Ashes"));
		assertFalse(RuleMatcher.nameMatches("Ashes", "Ash"));
		assertTrue(RuleMatcher.nameMatches("Malicious ashes", "*ashes"));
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
			Collections.singletonList(rule("  ", ItemFilterRule.Comparator.GREATER_THAN, 1)), item("Coins", 5)));
		assertNull(RuleMatcher.findMatchingRule(
			Collections.singletonList(rule("", ItemFilterRule.Comparator.GREATER_THAN, 1)), item("Coins", 5)));
	}

	@Test
	public void quantityComparators()
	{
		ItemFilterRule atLeast = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 100);
		assertTrue(RuleMatcher.matches(atLeast, item("Coins", 100)));
		assertFalse(RuleMatcher.matches(atLeast, item("Coins", 99)));

		ItemFilterRule atMost = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 100);
		assertTrue(RuleMatcher.matches(atMost, item("Coins", 100)));
		assertFalse(RuleMatcher.matches(atMost, item("Coins", 101)));
	}

	@Test
	public void firstMatchingRuleWins()
	{
		ItemFilterRule small = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 10);
		ItemFilterRule any = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 1);
		assertSame(small, RuleMatcher.findMatchingRule(Arrays.asList(small, any), item("Coins", 5)));
		assertSame(any, RuleMatcher.findMatchingRule(Arrays.asList(small, any), item("Coins", 50)));
	}

	@Test
	public void geValueComparesWholeStack()
	{
		ItemFilterRule atLeast = geRule(ItemFilterRule.Comparator.GREATER_THAN, 10_000);
		// 3 x 4,000 = 12,000
		assertTrue(RuleMatcher.matches(atLeast, new GroundItem("Rune bar", 3, 4_000)));
		// 2 x 4,000 = 8,000
		assertFalse(RuleMatcher.matches(atLeast, new GroundItem("Rune bar", 2, 4_000)));
	}

	@Test
	public void geValueAtMost()
	{
		ItemFilterRule cheap = geRule(ItemFilterRule.Comparator.LESS_THAN, 500);
		assertTrue(RuleMatcher.matches(cheap, new GroundItem("Bones", 1, 100)));
		assertTrue(RuleMatcher.matches(cheap, new GroundItem("Untradeable thing", 1, 0)));
		assertFalse(RuleMatcher.matches(cheap, new GroundItem("Bones", 10, 100)));
	}

	@Test
	public void geValueHandlesHugeStacksWithoutOverflow()
	{
		ItemFilterRule rich = geRule(ItemFilterRule.Comparator.GREATER_THAN, 3_000_000_000L);
		assertTrue(RuleMatcher.matches(rich, new GroundItem("Platinum token", Integer.MAX_VALUE, 1_000)));
	}

	@Test
	public void geRuleIgnoresNameAndQuantityFields()
	{
		ItemFilterRule r = geRule(ItemFilterRule.Comparator.GREATER_THAN, 1);
		r.setItemName("");
		r.setQuantity(999);
		assertTrue(RuleMatcher.matches(r, new GroundItem("Anything", 1, 5)));
	}

	@Test
	public void oldCombatLevelSettingsAreIgnored()
	{
		ItemFilterRule old = new com.google.gson.Gson().fromJson(
			"{\"itemName\":\"mithril bar\",\"levelComparator\":\"LESS_THAN\",\"combatLevel\":40}", ItemFilterRule.class);
		assertTrue(RuleMatcher.matches(old, item("Mithril bar", 1)));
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
	public void mixedRuleTypesUseListOrder()
	{
		ItemFilterRule hideBones = rule("bones", ItemFilterRule.Comparator.GREATER_THAN, 1);
		hideBones.setAction(ItemFilterRule.Action.HIDE);
		ItemFilterRule cheapShow = geRule(ItemFilterRule.Comparator.LESS_THAN, 1_000);

		GroundItem bones = new GroundItem("Bones", 1, 100);
		assertSame(hideBones, RuleMatcher.findMatchingRule(Arrays.asList(hideBones, cheapShow), bones));
		assertSame(cheapShow, RuleMatcher.findMatchingRule(Arrays.asList(cheapShow, hideBones), bones));
	}
}
