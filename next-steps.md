# Next steps

**Status:** v1.1.0 is live on the Plugin Hub (merged 2026-12-02). v1.2.0 adds double tap Alt to hide
all labels, grouped piles (`Trout x5`), clipboard import and export, roomier rule rows (quantity moved
into ▾, combat level removed) and animated label effects (marching ants, tracer, glow, pulse). Its
update PR to the Plugin Hub is open.

## Up next
- [ ] Watch the v1.2.0 update PR on runelite/plugin-hub: CI and reviewer comments
- [ ] Fixes for the review: push here, then bump `commit=` on the same PR (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Future releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=`
- [ ] Maybe: tune effect speeds and sizes after more play (all in `EffectMath.java`)
- [ ] Check the new "Right click menu entry" looks in game (row alignment, hover, glow), then release them in the next version
- [ ] Maybe: draw the fancy menu looks in scrolling menus too (they fall back to the flat text color)

See [README.md](README.md) for how rules, styles and options work.
