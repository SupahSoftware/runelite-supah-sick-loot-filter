package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class RuleOrderTest
{
	private static List<String> list(String... items)
	{
		return new ArrayList<>(Arrays.asList(items));
	}

	@Test
	public void moveUp()
	{
		List<String> l = list("a", "b", "c", "d");
		assertTrue(RuleOrder.moveBefore(l, l.get(3), l.get(1)));
		assertEquals(Arrays.asList("a", "d", "b", "c"), l);
	}

	@Test
	public void moveDown()
	{
		List<String> l = list("a", "b", "c", "d");
		assertTrue(RuleOrder.moveBefore(l, l.get(0), l.get(3)));
		assertEquals(Arrays.asList("b", "c", "a", "d"), l);
	}

	@Test
	public void nullTargetMovesToEnd()
	{
		List<String> l = list("a", "b", "c");
		assertTrue(RuleOrder.moveBefore(l, l.get(0), null));
		assertEquals(Arrays.asList("b", "c", "a"), l);
	}

	@Test
	public void droppingOnSelfOrJustBelowIsNoOp()
	{
		List<String> l = list("a", "b", "c");
		assertFalse(RuleOrder.moveBefore(l, l.get(1), l.get(1)));
		assertFalse(RuleOrder.moveBefore(l, l.get(1), l.get(2)));
		assertEquals(Arrays.asList("a", "b", "c"), l);
	}

	@Test
	public void usesIdentityNotEquals()
	{
		ItemFilterRule first = new ItemFilterRule();
		ItemFilterRule twin = new ItemFilterRule();
		ItemFilterRule other = new ItemFilterRule();
		other.setItemName("other");
		List<ItemFilterRule> l = new ArrayList<>(Arrays.asList(first, other, twin));

		RuleOrder.moveBefore(l, twin, first);
		assertSame(twin, l.get(0));
		assertSame(first, l.get(1));
		assertSame(other, l.get(2));
	}

	@Test
	public void elementAfter()
	{
		List<String> l = list("a", "b", "c");
		assertSame(l.get(2), RuleOrder.elementAfter(l, l.get(1)));
		assertNull(RuleOrder.elementAfter(l, l.get(2)));
	}

	@Test
	public void higherPriorityPicksTheEarlierRule()
	{
		ItemFilterRule first = new ItemFilterRule();
		ItemFilterRule second = new ItemFilterRule();
		ItemFilterRule stray = new ItemFilterRule();
		List<ItemFilterRule> rules = new ArrayList<>(Arrays.asList(first, second));

		assertSame(first, RuleOrder.higherPriority(rules, first, second));
		assertSame(first, RuleOrder.higherPriority(rules, second, first));
		assertSame(second, RuleOrder.higherPriority(rules, null, second));
		assertSame(second, RuleOrder.higherPriority(rules, second, null));
		assertSame(second, RuleOrder.higherPriority(rules, stray, second));
		assertNull(RuleOrder.higherPriority(rules, null, null));
	}
}
