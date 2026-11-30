package com.example;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RuleInputsTest
{
	@Test
	public void blankMeansAnyLevel()
	{
		assertEquals(0, RuleInputs.parseCombatLevel(""));
		assertEquals(0, RuleInputs.parseCombatLevel("   "));
		assertEquals(0, RuleInputs.parseCombatLevel(null));
	}

	@Test
	public void parsesAndTrims()
	{
		assertEquals(70, RuleInputs.parseCombatLevel(" 70 "));
	}

	@Test
	public void garbageMeansAnyLevel()
	{
		assertEquals(0, RuleInputs.parseCombatLevel("abc"));
	}

	@Test
	public void clampsToValidRange()
	{
		assertEquals(126, RuleInputs.parseCombatLevel("500"));
		assertEquals(0, RuleInputs.parseCombatLevel("-3"));
	}
}
