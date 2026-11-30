package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class RuleEditingTest
{
	@Test
	public void newRulesGoOnTop()
	{
		ItemFilterRule existing = new ItemFilterRule();
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(existing));

		ItemFilterRule added = RuleEditing.addNewRule(rules, ItemFilterRule.RuleType.GE_VALUE);
		assertSame(added, rules.get(0));
		assertSame(existing, rules.get(1));
		assertEquals(ItemFilterRule.RuleType.GE_VALUE, added.getType());
	}

	@Test
	public void editOpensTheMatchedRule()
	{
		ItemFilterRule matched = new ItemFilterRule();
		matched.setItemName("rune");
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(new ItemFilterRule(), matched));

		assertSame(matched, RuleEditing.findOrCreateForEdit(rules, matched, "Rune platebody"));
		assertEquals(2, rules.size());
	}

	@Test
	public void editWithNoMatchCreatesRuleForThatItemOnTop()
	{
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(new ItemFilterRule()));

		ItemFilterRule created = RuleEditing.findOrCreateForEdit(rules, null, "Dragon bones");
		assertSame(created, rules.get(0));
		assertEquals(2, rules.size());
		assertEquals("Dragon bones", created.getItemName());
		assertEquals(ItemFilterRule.RuleType.ITEM_NAME, created.getType());
		assertEquals(ItemFilterRule.Action.SHOW, created.getAction());
	}

	@Test
	public void editOfARuleDeletedMeanwhileCreatesANewOne()
	{
		ItemFilterRule stale = new ItemFilterRule();
		List<ItemFilterRule> rules = new ArrayList<>();
		ItemFilterRule created = RuleEditing.findOrCreateForEdit(rules, stale, "Coins");
		assertNotSame(stale, created);
		assertEquals("Coins", created.getItemName());
	}
}
