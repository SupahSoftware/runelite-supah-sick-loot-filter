package com.example;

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
			Collections.singletonList(rule("", ItemFilterRule.Comparator.GREATER_THAN, 1)), "Coins", 5));
	}

	@Test
	public void quantityComparators()
	{
		ItemFilterRule atLeast = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 100);
		assertTrue(RuleMatcher.matches(atLeast, "Coins", 100));
		assertFalse(RuleMatcher.matches(atLeast, "Coins", 99));

		ItemFilterRule atMost = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 100);
		assertTrue(RuleMatcher.matches(atMost, "Coins", 100));
		assertFalse(RuleMatcher.matches(atMost, "Coins", 101));
	}

	@Test
	public void firstMatchingRuleWins()
	{
		ItemFilterRule small = rule("coins", ItemFilterRule.Comparator.LESS_THAN, 10);
		ItemFilterRule any = rule("coins", ItemFilterRule.Comparator.GREATER_THAN, 1);
		assertSame(small, RuleMatcher.findMatchingRule(Arrays.asList(small, any), "Coins", 5));
		assertSame(any, RuleMatcher.findMatchingRule(Arrays.asList(small, any), "Coins", 50));
	}
}
