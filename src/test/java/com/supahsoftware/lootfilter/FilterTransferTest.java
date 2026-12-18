package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class FilterTransferTest
{
	private final Gson gson = new Gson();

	private static ItemFilterRule rule(String name)
	{
		ItemFilterRule rule = new ItemFilterRule();
		rule.setItemName(name);
		rule.setColor(Color.ORANGE);
		rule.setLootBeam(true);
		return rule;
	}

	private String importError(String json)
	{
		try
		{
			FilterTransfer.fromJson(gson, json);
		}
		catch (FilterTransfer.ImportException e)
		{
			return e.getMessage();
		}
		fail("expected the import to fail");
		return null;
	}

	@Test
	public void roundTripKeepsRulesAndStyles()
	{
		LabelStylePreset rare = new LabelStylePreset();
		rare.setName("Ultra rare");
		rare.setGradient(true);
		rare.setLootBeam(true);
		rare.setMenuLook(MenuEntryLook.FULL);
		rare.setDropSound("drop.wav");
		ItemFilterRule whip = rule("Abyssal whip");
		whip.setStyleId(rare.getId());
		List<ItemFilterRule> rules = Arrays.asList(whip, rule("Coins"), DefaultEntries.createDefaultRule());
		List<LabelStylePreset> styles = Arrays.asList(LabelStylePreset.createDefault(), rare);

		String json = FilterTransfer.toJson(gson, rules, styles);
		FilterTransfer.Filter loaded = assertImports(json);

		assertEquals(rules, loaded.getRules());
		assertEquals(styles, loaded.getStyles());
	}

	@Test
	public void exportIsLabelled()
	{
		String json = FilterTransfer.toJson(gson, new ArrayList<>(), new ArrayList<>());
		assertTrue(json.contains("\"filter\":\"Supah Sick Loot Filter\""));
		assertTrue(json.contains("\"version\":1"));
	}

	@Test
	public void surroundingWhitespaceIsFine()
	{
		String json = FilterTransfer.toJson(gson, Arrays.asList(rule("Coins")), new ArrayList<>());
		assertEquals(1, assertImports("\n  " + json + "  \n").getRules().size());
	}

	@Test
	public void missingListsAndNullEntriesAreDropped()
	{
		FilterTransfer.Filter filter = assertImports("{\"filter\":\"Supah Sick Loot Filter\",\"rules\":[null,{\"itemName\":\"Coins\"}]}");
		assertEquals(1, filter.getRules().size());
		assertEquals("Coins", filter.getRules().get(0).getItemName());
		assertTrue(filter.getStyles().isEmpty());
	}

	@Test
	public void rejectsThingsThatAreNotAnExport()
	{
		String notOurs = importError("{\"rules\":[]}");
		assertTrue(notOurs.contains("doesn't hold"));
		assertEquals(notOurs, importError("hello there"));
		assertEquals(notOurs, importError("[1, 2, 3]"));
		assertEquals(notOurs, importError(""));
		assertEquals(notOurs, importError(null));
		assertEquals(notOurs, importError("{\"filter\":\"Something else\",\"rules\":[]}"));
	}

	@Test
	public void rejectsNewerVersions()
	{
		assertTrue(importError("{\"filter\":\"Supah Sick Loot Filter\",\"version\":2,\"rules\":[]}").contains("newer version"));
	}

	@Test
	public void rejectsDamagedLists()
	{
		assertTrue(importError("{\"filter\":\"Supah Sick Loot Filter\",\"rules\":\"oops\"}").contains("damaged"));
		assertTrue(importError("{\"filter\":\"Supah Sick Loot Filter\",\"rules\":[{\"quantity\":\"lots\"}]}").contains("damaged"));
	}

	private FilterTransfer.Filter assertImports(String json)
	{
		try
		{
			return FilterTransfer.fromJson(gson, json);
		}
		catch (FilterTransfer.ImportException e)
		{
			throw new AssertionError("import failed: " + e.getMessage());
		}
	}
}
