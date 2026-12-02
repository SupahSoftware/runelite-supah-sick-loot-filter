# Supah Sick Loot Filter

![Supah Sick Loot Filter in action](docs/images/demo.gif)

<img width="49%" alt="A rule with the default look" src="docs/images/plain-label.png" /> <img width="49%" alt="The same rule with a gradient, border and background" src="docs/images/styled-label.png" />

A RuneLite plugin that filters and restyles ground item labels with your own rules.

**Turn off RuneLite's built-in Ground Items plugin** when you use this one, or every label is drawn twice.
The sidebar shows a warning while both are on.

## Rules

Open the sidebar panel (gold bag icon). The **Rules** tab lists your rules in priority order: for each
item, the first rule that matches decides how it looks. Drag a rule's **≡** handle to move it up or down.

Press **+** and pick a rule type. New rules go on top.

The **Default** rule always sits at the bottom and decides the look of every item no other rule matched.
Out of the box it uses the Default style (white text in a white border). You can change its style or set
it to `HIDE` to hide everything you haven't made a rule for, but it can't be moved or deleted. It never
recolors right-click menu entries.

### Item name rules

| Control | What it does |
| --- | --- |
| Item name | Which items the rule applies to (see matching below) |

### GE value rules

| Control | What it does |
| --- | --- |
| `>=` / `<=` + number | Whole stack GE value (price x quantity), e.g. `>= 1000000` for anything worth 1m+ |

### Common to both

| Control | What it does |
| --- | --- |
| `SHOW` / `HIDE` | Draw the label in the rule's look, or hide just the label (the item stays in the right-click menu and can still be taken) |
| Color swatch | Text color, used for the label and the menu entry (custom look only) |
| ▾ | Opens more options for the rule |

### Name matching

- Plain text matches anywhere in the name, ignoring case: `rune` matches *Rune platebody* and *Adamant rune*.
- With wildcards the pattern must match the **whole** name: `*` is any run of characters, `?` is exactly one.
  `rune *` matches *Rune platebody* but not *Adamant rune*. `ring of wealth (?)` matches charged rings only.

### More options (▾)

- **Quantity** (item name rules): `>=` or `<=` a stack size, e.g. `Coins <= 1000` to hide small coin drops.
  Defaults to `>= 1`, which matches any amount.
- **Loot beam:** puts a beam on the tile of matching items, in the label's text color. Off by default. When
  several items on a tile have beams, the rule highest in the list picks the color.
- **Style:** `Custom` gives the rule its own look (below). Pick a predefined style instead and the rule uses
  that, hiding its own color and look options.
- **Gradient:** blend the label from the text color into a second color, left to right. A border
  follows the same gradient.
- **Border:** draw a border around the label.
- **Background:** fill a box behind the label, with an opacity slider.
- **Effect:** animate the label box. *Marching ants* crawl around a dashed border, a *Tracer* comet
  runs around the edge, *Glow* adds a soft halo and *Pulse* makes the border and background breathe.
  Effects use the border color (or the gradient), or the text color when the border is off.

Color pickers remember your recently used colors, even after a client restart.
- **Delete rule.**

Style options only show on `SHOW` rules.

## Styles

The **Styles** tab holds predefined looks (say, "Ultra rare") with a text color, gradient, border and
background, plus a live preview. Any rule can use one, so changing the style restyles every rule that
uses it. Deleting a style sends its rules back to their own custom look. The built-in **Default** style
can be recolored but not renamed or deleted.

## Sharing a filter

**Export** (at the top of the panel) copies all your rules and styles to the clipboard as JSON, ready
to paste to a friend. To use one you got, copy it and press **Import**. Importing **replaces all your
rules and styles**, so it asks first.

## Hold Alt

While you hold **Alt**, every ground item gets a label, including hidden ones (shown dimmed), and each
label gets an **edit** box. Clicking it opens the panel on the rule that decided that item's look, with
only that rule expanded. If only the Default rule matched, it adds a new item name rule for that exact
item at the top.

**Double tap Alt** to hide every label at once. Press Alt again (tap or hold) to bring them back.
Loot beams and right-click menu colors stay as they are.

## Grouped piles

Separate piles of the same item on one tile share a single label. Five Trout show as `Trout x5`, and
three piles of coins show as one stack, `Coins (300)`. Rules judge the whole group, so quantity and GE
value conditions see the total. The despawn timer shows the pile that disappears first.

## Settings

In the plugin's config:

- **Enable Filter:** turns the filter on and off.
- **Stack spacing:** extra pixels between labels when several items share a tile.
- **Horizontal padding / Vertical padding:** space between a label's text and the edge of its box, left
  and right (default 8 px) and above and below (default 4 px). Both go from 0 to 20.
- **Show despawn timer:** shows the seconds left before each item disappears next to its label, e.g.
  `Shrimps 35s`. Items that never despawn (world spawns) get no timer.
- **Only takeable items:** for ironmen and group ironmen, hides labels and loot beams of items you can't
  pick up (other players' drops), like Ground Items' "Takeable" filter. Hold Alt to still see them dimmed.
  Does nothing on regular accounts.

## Development

Needs a JDK (11+). Build and run the unit tests:

```
./gradlew compileJava test
```

`./gradlew run` launches a dev RuneLite client with the plugin loaded.
