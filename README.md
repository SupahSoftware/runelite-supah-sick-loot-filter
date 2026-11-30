# Supah Sick Loot Filter

A RuneLite plugin that filters and restyles ground item labels with your own rules. While it's on, it
switches off the built-in Ground Items plugin, then switches it back on when you disable the filter.

## Rules

Open the sidebar panel (gold bag icon) and press **+** to add a rule. Each row has:

| Control | What it does |
| --- | --- |
| Item name | Which items the rule applies to (see matching below) |
| `>=` / `<=` + number | Stack quantity condition, e.g. `coins >= 10000` |
| `TINT` / `HIDE` | Recolor the label, or hide it (and its right-click menu entries) |
| Color swatch | Tint color, used for the label and the menu entry |
| ▾ | Opens more options for the rule |
| X | Deletes the rule |

When several rules match an item, the one added first wins. (The panel lists rules alphabetically, so that
isn't always the top one shown.)

### Name matching

- Plain text matches anywhere in the name, ignoring case: `rune` matches *Rune platebody* and *Adamant rune*.
- With wildcards the pattern must match the **whole** name: `*` is any run of characters, `?` is exactly one.
  `rune *` matches *Rune platebody* but not *Adamant rune*. `ring of wealth (?)` matches charged rings only.

### More options (▾)

- **Combat level:** only apply the rule when your combat level is `>=` or `<=` a value. Leave it blank for any
  level. That way one filter can work across characters, e.g. highlight mithril on your alt but hide it on your main.
- **Gradient:** blend the label from the tint color into a second color, left to right.
- **Border:** draw a border around the label.
- **Background:** fill a box behind the label. The color picker supports transparency.

The style options only show on `TINT` rules.

## Settings

In the plugin's config:

- **Enable Filter:** turns the filter on and off.
- **Stack spacing:** extra pixels between labels when several items share a tile.

## Development

Needs a JDK (11+). Build and run the unit tests:

```
./gradlew compileJava test
```

`./gradlew run` launches a dev RuneLite client with the plugin loaded.
