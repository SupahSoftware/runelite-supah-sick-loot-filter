package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class DefaultEntriesTest
{
	@Test
	public void emptyListsGetDefaultStyleAndRule()
	{
		List<ItemFilterRule> rules = new ArrayList<>();
		List<LabelStylePreset> styles = new ArrayList<>();

		DefaultEntries.ensure(rules, styles);

		assertEquals(1, styles.size());
		LabelStylePreset style = styles.get(0);
		assertTrue(style.isDefaultStyle());
		assertEquals("Default", style.getName());
		assertEquals(Color.WHITE, style.getColor());
		assertTrue(style.isBorder());
		assertEquals(Color.WHITE, style.getBorderColor());

		assertEquals(1, rules.size());
		ItemFilterRule rule = rules.get(0);
		assertTrue(rule.isDefaultRule());
		assertEquals(LabelStylePreset.DEFAULT_ID, rule.getStyleId());
		assertEquals(ItemFilterRule.Action.SHOW, rule.getAction());
	}

	@Test
	public void defaultStyleGoesFirstAndKeepsItsEditedColors()
	{
		LabelStylePreset custom = new LabelStylePreset();
		List<LabelStylePreset> styles = new ArrayList<>(Arrays.asList(custom));
		DefaultEntries.ensure(new ArrayList<>(), styles);
		assertTrue(styles.get(0).isDefaultStyle());
		assertSame(custom, styles.get(1));

		LabelStylePreset edited = styles.get(0);
		edited.setColorRgb(0x00FF00);
		edited.setName("Renamed");
		DefaultEntries.ensure(new ArrayList<>(), styles);
		assertEquals(2, styles.size());
		assertSame(edited, styles.get(0));
		assertEquals(new Color(0x00FF00), edited.getColor());
		assertEquals("Default", edited.getName());
	}

	@Test
	public void defaultRuleIsMovedToTheEnd()
	{
		ItemFilterRule defaultRule = DefaultEntries.createDefaultRule();
		defaultRule.setAction(ItemFilterRule.Action.HIDE);
		ItemFilterRule a = new ItemFilterRule();
		ItemFilterRule b = new ItemFilterRule();
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(a, defaultRule, b));

		DefaultEntries.ensure(rules, new ArrayList<>());

		assertEquals(3, rules.size());
		assertSame(a, rules.get(0));
		assertSame(b, rules.get(1));
		assertSame(defaultRule, rules.get(2));
		assertEquals(ItemFilterRule.Action.HIDE, defaultRule.getAction());
	}

	@Test
	public void duplicateDefaultRulesCollapseToTheFirst()
	{
		ItemFilterRule first = DefaultEntries.createDefaultRule();
		ItemFilterRule second = DefaultEntries.createDefaultRule();
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(first, new ItemFilterRule(), second));

		DefaultEntries.ensure(rules, new ArrayList<>());

		assertEquals(2, rules.size());
		assertSame(first, rules.get(1));
	}

	@Test
	public void defaultRuleMatchesEverythingAndResolvesToDefaultStyle()
	{
		List<ItemFilterRule> rules = new ArrayList<>();
		List<LabelStylePreset> styles = new ArrayList<>();
		DefaultEntries.ensure(rules, styles);
		ItemFilterRule rune = new ItemFilterRule();
		rune.setItemName("rune");
		rules.add(0, rune);

		GroundItem bones = new GroundItem("Bones", 1, 0, 3);
		assertSame(rules.get(1), RuleMatcher.findMatchingRule(rules, bones));
		assertSame(rune, RuleMatcher.findMatchingRule(rules, new GroundItem("Rune bar", 1, 0, 3)));

		LabelStyle style = LabelStyle.forRule(rules.get(1), styles);
		assertEquals(Color.WHITE, style.getTextColor());
		assertEquals(Color.WHITE, style.getBorder());
		assertNull(style.getBackground());
	}

	@Test
	public void editOnAnItemThatOnlyHitDefaultCreatesANewRule()
	{
		List<ItemFilterRule> rules = new ArrayList<>();
		DefaultEntries.ensure(rules, new ArrayList<>());
		ItemFilterRule defaultRule = rules.get(0);

		ItemFilterRule opened = RuleEditing.findOrCreateForEdit(rules, defaultRule, "Bones");

		assertEquals("Bones", opened.getItemName());
		assertSame(opened, rules.get(0));
		assertSame(defaultRule, rules.get(1));
	}
}
