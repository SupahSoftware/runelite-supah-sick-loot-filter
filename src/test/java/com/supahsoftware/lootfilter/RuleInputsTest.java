package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RuleInputsTest
{
	@Test
	public void quantityDefaultsToOne()
	{
		assertEquals(1, RuleInputs.parseQuantity(""));
		assertEquals(1, RuleInputs.parseQuantity("x"));
		assertEquals(25, RuleInputs.parseQuantity(" 25"));
		assertEquals(0, RuleInputs.parseQuantity("-5"));
	}

	@Test
	public void geValueParsesBigNumbersAndCommas()
	{
		assertEquals(0, RuleInputs.parseGeValue(""));
		assertEquals(0, RuleInputs.parseGeValue("lots"));
		assertEquals(0, RuleInputs.parseGeValue("-10"));
		assertEquals(1_000_000, RuleInputs.parseGeValue("1,000,000"));
		assertEquals(5_000_000_000L, RuleInputs.parseGeValue("5000000000"));
	}
}
