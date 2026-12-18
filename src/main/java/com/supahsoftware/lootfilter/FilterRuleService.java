package com.supahsoftware.lootfilter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;

/**
 * The single in-memory copy of the filter rules and label styles, shared by the panel (which
 * edits them), the overlay and the menu tinting (which read them). Lists are copy-on-write so
 * the client thread can iterate while the Swing thread edits.
 */
@Singleton
public class FilterRuleService
{
	private static final Type RULES_TYPE = new TypeToken<List<ItemFilterRule>>(){}.getType();
	private static final Type STYLES_TYPE = new TypeToken<List<LabelStylePreset>>(){}.getType();

	private final ConfigManager configManager;
	private final Gson gson;

	private final List<ItemFilterRule> rules = new CopyOnWriteArrayList<>();
	private final List<LabelStylePreset> styles = new CopyOnWriteArrayList<>();

	@Inject
	public FilterRuleService(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
	}

	/**
	 * (Re)loads everything from config, replacing what's in memory.
	 */
	public void load()
	{
		List<ItemFilterRule> loadedRules = parse(SupahSickLootFilterConfig.RULES_KEY, RULES_TYPE);
		List<LabelStylePreset> loadedStyles = parse(SupahSickLootFilterConfig.STYLES_KEY, STYLES_TYPE);
		rules.clear();
		rules.addAll(loadedRules);
		styles.clear();
		styles.addAll(loadedStyles);
		ensureDefaults();
	}

	/**
	 * Puts the Default style back in place and the rules in section order (Default always last).
	 */
	public void ensureDefaults()
	{
		DefaultEntries.ensure(rules, styles);
	}

	/**
	 * Everything (rules and styles) as shareable JSON.
	 */
	public String exportJson()
	{
		return FilterTransfer.toJson(gson, rules, styles);
	}

	/**
	 * Reads an export without changing anything, so the caller can confirm first.
	 */
	FilterTransfer.Filter readImport(String json) throws FilterTransfer.ImportException
	{
		return FilterTransfer.fromJson(gson, json);
	}

	/**
	 * Replaces every rule and style with an imported filter and saves.
	 */
	void replaceWith(FilterTransfer.Filter filter)
	{
		List<ItemFilterRule> newRules = new ArrayList<>(filter.getRules());
		List<LabelStylePreset> newStyles = new ArrayList<>(filter.getStyles());
		DefaultEntries.ensure(newRules, newStyles);
		rules.clear();
		rules.addAll(newRules);
		styles.clear();
		styles.addAll(newStyles);
		save();
	}

	public void save()
	{
		configManager.setConfiguration(SupahSickLootFilterConfig.CONFIG_GROUP,
			SupahSickLootFilterConfig.RULES_KEY, gson.toJson(rules, RULES_TYPE));
		configManager.setConfiguration(SupahSickLootFilterConfig.CONFIG_GROUP,
			SupahSickLootFilterConfig.STYLES_KEY, gson.toJson(styles, STYLES_TYPE));
	}

	/**
	 * The live, priority ordered rule list. Index 0 is checked first.
	 */
	public List<ItemFilterRule> getRules()
	{
		return rules;
	}

	public List<LabelStylePreset> getStyles()
	{
		return styles;
	}

	/**
	 * Deletes a style and points every rule that used it back at its own custom look.
	 */
	public void deleteStyle(LabelStylePreset style)
	{
		if (style.isDefaultStyle())
		{
			return;
		}
		styles.remove(style);
		for (ItemFilterRule rule : rules)
		{
			if (style.getId().equals(rule.getStyleId()))
			{
				rule.setStyleId(null);
			}
		}
	}

	public ItemFilterRule findMatchingRule(GroundItem item)
	{
		return RuleMatcher.findMatchingRule(rules, item);
	}

	public LabelStyle styleFor(ItemFilterRule rule)
	{
		return LabelStyle.forRule(rule, styles);
	}

	/**
	 * The look of a matched item's right-click menu entry, or null to leave it alone.
	 */
	public LabelStyle menuStyleFor(ItemFilterRule rule)
	{
		return MenuEntryLook.styleFor(rule, styles);
	}

	/**
	 * The preset a rule points at, or null if it uses its own custom look.
	 */
	public LabelStylePreset findStyle(String id)
	{
		return LabelStyle.findPreset(styles, id);
	}

	private <T> List<T> parse(String key, Type type)
	{
		String json = configManager.getConfiguration(SupahSickLootFilterConfig.CONFIG_GROUP, key);
		if (json == null || json.isEmpty())
		{
			return Collections.emptyList();
		}
		List<T> loaded = gson.fromJson(json, type);
		return loaded != null ? loaded : Collections.emptyList();
	}
}
