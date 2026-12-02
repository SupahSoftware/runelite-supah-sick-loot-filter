package com.supahsoftware.lootfilter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Value;

/**
 * Turns a whole filter (rules and styles) into shareable JSON and back.
 */
final class FilterTransfer
{
	static final String FILTER_NAME = "Supah Sick Loot Filter";
	static final int VERSION = 1;

	private static final String FILTER_KEY = "filter";
	private static final String VERSION_KEY = "version";
	private static final String RULES_KEY = "rules";
	private static final String STYLES_KEY = "styles";

	private static final Type RULES_TYPE = new TypeToken<List<ItemFilterRule>>(){}.getType();
	private static final Type STYLES_TYPE = new TypeToken<List<LabelStylePreset>>(){}.getType();

	private FilterTransfer()
	{
	}

	@Value
	static class Filter
	{
		List<ItemFilterRule> rules;
		List<LabelStylePreset> styles;
	}

	/** Why a paste couldn't be imported, worded for the player. */
	static class ImportException extends Exception
	{
		ImportException(String message)
		{
			super(message);
		}
	}

	static String toJson(Gson gson, List<ItemFilterRule> rules, List<LabelStylePreset> styles)
	{
		JsonObject root = new JsonObject();
		root.addProperty(FILTER_KEY, FILTER_NAME);
		root.addProperty(VERSION_KEY, VERSION);
		root.add(RULES_KEY, gson.toJsonTree(rules, RULES_TYPE));
		root.add(STYLES_KEY, gson.toJsonTree(styles, STYLES_TYPE));
		return gson.toJson(root);
	}

	/**
	 * Reads an export back. The result still needs {@link DefaultEntries#ensure} before use.
	 */
	static Filter fromJson(Gson gson, String json) throws ImportException
	{
		JsonObject root;
		try
		{
			JsonElement parsed = json == null ? null : gson.fromJson(json.trim(), JsonElement.class);
			if (parsed == null || !parsed.isJsonObject())
			{
				throw notAnExport();
			}
			root = parsed.getAsJsonObject();
		}
		catch (JsonParseException | IllegalStateException e)
		{
			throw notAnExport();
		}

		JsonElement name = root.get(FILTER_KEY);
		if (name == null || !name.isJsonPrimitive() || !FILTER_NAME.equals(name.getAsString()))
		{
			throw notAnExport();
		}
		JsonElement version = root.get(VERSION_KEY);
		if (version != null && version.isJsonPrimitive() && version.getAsJsonPrimitive().isNumber()
			&& version.getAsInt() > VERSION)
		{
			throw new ImportException("This filter was made with a newer version of the plugin. Update it and try again.");
		}

		try
		{
			List<ItemFilterRule> rules = list(gson.fromJson(root.get(RULES_KEY), RULES_TYPE));
			List<LabelStylePreset> styles = list(gson.fromJson(root.get(STYLES_KEY), STYLES_TYPE));
			return new Filter(rules, styles);
		}
		catch (JsonParseException | IllegalStateException | UnsupportedOperationException e)
		{
			throw new ImportException("This filter export is damaged and can't be imported.");
		}
	}

	private static <T> List<T> list(List<T> loaded)
	{
		List<T> out = new ArrayList<>();
		if (loaded != null)
		{
			loaded.stream().filter(Objects::nonNull).forEach(out::add);
		}
		return out;
	}

	private static ImportException notAnExport()
	{
		return new ImportException("Your clipboard doesn't hold a " + FILTER_NAME + " export. "
			+ "Copy one with Export, then try again.");
	}
}
