# Next steps

**Status:** v1.3.0 is live on the Plugin Hub (merged 2026-12-17). On `master`, not released yet: styles can
set the loot beam, right click menu entry and a WAV drop sound for every rule using them, and GE value rules
always sit below item name rules (existing filters get reordered on load).

## Up next
- [ ] Check the new style options in the sidebar and drop sounds in game (fresh drops, walking away and back), then release them as 1.4.0
- [ ] Releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=` (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Maybe: tune effect speeds and sizes after more play (all in `EffectMath.java`)
- [ ] Check the new "Right click menu entry" looks in game (row alignment, hover, glow)
- [ ] Maybe: draw the fancy menu looks in scrolling menus too (they fall back to the flat text color)

See [README.md](README.md) for how rules, styles and options work.
