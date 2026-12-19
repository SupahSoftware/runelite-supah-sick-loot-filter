# Next steps

**Status:** v1.4.0 is live on the Plugin Hub (merged 2026-12-18). On `master`, not released yet: item name rules
match the exact name unless they use `*` or `?` (plain text used to match anywhere in the name).

## Up next
- [ ] Release the exact name matching, and say in the PR that old plain text rules may need a `*`
- [ ] Check drop sounds on real drops: a fresh drop, onto an existing coin pile, walking away and back
- [ ] Releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=` (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Maybe: tune effect speeds and sizes after more play (all in `EffectMath.java`)
- [ ] Check the new "Right click menu entry" looks in game (row alignment, hover, glow)
- [ ] Maybe: draw the fancy menu looks in scrolling menus too (they fall back to the flat text color)

See [README.md](README.md) for how rules, styles and options work.
