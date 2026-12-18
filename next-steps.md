# Next steps

**Status:** v1.3.0 is live on the Plugin Hub (merged 2026-12-17). v1.4.0 adds WAV drop sounds, style-wide loot
beam and menu looks, and keeps GE value rules below item name rules. Its update PR is open:
https://github.com/runelite/plugin-hub/pull/22649

## Up next
- [ ] Watch the v1.4.0 update PR on runelite/plugin-hub: CI and reviewer comments. Fixes: push here, then bump `commit=` on the same PR
- [ ] Check drop sounds on real drops: a fresh drop, onto an existing coin pile, walking away and back
- [ ] Releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=` (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Maybe: tune effect speeds and sizes after more play (all in `EffectMath.java`)
- [ ] Check the new "Right click menu entry" looks in game (row alignment, hover, glow)
- [ ] Maybe: draw the fancy menu looks in scrolling menus too (they fall back to the flat text color)

See [README.md](README.md) for how rules, styles and options work.
