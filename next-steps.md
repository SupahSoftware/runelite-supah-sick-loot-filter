# Next steps

**Status:** v1.2.0 is live on the Plugin Hub (merged 2026-12-02). v1.3.0 adds a "Right click menu entry"
look to each rule (recolor, background, full effect, gray). Its update PR is open:
https://github.com/runelite/plugin-hub/pull/22590

## Up next
- [ ] Watch the v1.3.0 update PR on runelite/plugin-hub: CI and reviewer comments
- [ ] Fixes for the review: push here, then bump `commit=` on the same PR (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Future releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=`
- [ ] Maybe: tune effect speeds and sizes after more play (all in `EffectMath.java`)
- [ ] Check the new "Right click menu entry" looks in game (row alignment, hover, glow), ideally before the PR merges
- [ ] Maybe: draw the fancy menu looks in scrolling menus too (they fall back to the flat text color)

See [README.md](README.md) for how rules, styles and options work.
