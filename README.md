# Supah Sick Loot Filter

![Supah Sick Loot Filter in action](docs/images/demo.gif)

<img width="49%" alt="A rule with the default look" src="docs/images/plain-label.png" /> <img width="49%" alt="The same rule with a gradient, border and background" src="docs/images/styled-label.png" />

A RuneLite plugin that filters and restyles ground item labels with your own rules.

**Turn off RuneLite's Ground Items plugin** while using this one, or every label is drawn twice.

## Rules

Open the sidebar panel (gold bag icon) and press **+** to add a rule. Rules are checked top to bottom,
and the first match decides an item's look. Drag **≡** to reorder.

- **Item name** rules match the exact name, ignoring case (`ashes` matches *Ashes* but not *Malicious
  ashes*). Use `*` for any text and `?` for any one character: `*ashes` matches both, and `rune *` matches
  *Rune platebody*.
- **GE value** rules match the whole stack's value, e.g. `>= 1000000`. They always sit below the item
  name rules, so they only catch items no name rule matched.
- `SHOW` / `HIDE` draws or hides the label. Hidden items stay in the right-click menu.
- The **Default** rule at the bottom catches everything else. Set it to `HIDE` to hide anything without
  a rule.

Open a rule's **▾** for more:

- **Quantity:** e.g. `Coins <= 1000` to hide small coin drops.
- **Loot beam:** a beam in the label's color.
- **Style:** a shared style, or `Custom` for the rule's own look.
- **Gradient, Border, Background:** with a background opacity slider.
- **Effect:** marching ants, tracer, glow or pulse.
- **Right click menu entry:** how the item looks in the right-click menu. `SHOW` rules can recolor the
  label, recolor it with its background, or use the full effect. `HIDE` rules gray it out. `Default`
  leaves it alone.

## Styles

The **Styles** tab holds shared looks (say, "Ultra rare"). Change a style and every rule using it updates.

A style can also set the **loot beam** and **right click menu entry**. Rules using it then follow the
style and no longer show that option. Leave the beam off, or the menu entry on `Set per rule`, to let
each rule choose.

### Drop sounds

A style can play a sound when an item using it drops. Click **Choose WAV file...** on the style and pick
one from anywhere on your computer. RuneLite can't play MP3s, so convert those to WAV (16-bit PCM) first.

- The file is copied to `.runelite/plugin-data/supah-sick-loot-filter`, so you can move or delete the original.
- When several items drop at once, only the sound of the highest rule plays.
- Set the volume in the plugin's settings. 0 turns drop sounds off.
- Exports hold the sound's file name, not the sound itself.

## Sharing

**Export** copies your rules and styles to the clipboard as JSON. **Import** reads one from the
clipboard and replaces everything you have, after asking.

## Alt

- **Hold Alt** to label every item, hidden ones included, each with an **edit** button that jumps to its
  rule (or makes one).
- **Double tap Alt** to hide all labels. Press Alt again to bring them back.

## Grouped piles

Piles of the same item on a tile share one label: `Trout x5`, or `Coins (300)` for stackables. Rules see
the total, and the despawn timer shows the soonest.

## Settings

- **Stack spacing** and **padding** for label layout.
- **Show despawn timer**, e.g. `Shrimps 35s`.
- **Only takeable items:** for ironmen, hides other players' drops.

## Development

Needs JDK 11+. `./gradlew test` runs the tests, and `./gradlew run` starts a dev client with the plugin.
