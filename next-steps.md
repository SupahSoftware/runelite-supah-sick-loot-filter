# Next steps

**Status:** v1.0.0 submitted to the Plugin Hub. Since then: permanent Default rule and style, gradient
borders, roomier labels, background opacity slider, persistent recent colors, clearer checkboxes,
despawn timer, readable selected tab, horizontal and vertical padding, takeable-only filter, hover
highlight, per-rule loot beams.
Compiles and unit tests pass; not yet tried in the client.

## Up next
- [ ] Try the latest build in a dev client (`./gradlew run`): beams, hover, takeable filter (on an ironman), padding
- [ ] Bump `commit=` on the Plugin Hub PR to ship these with the first release
- [ ] Plugin Hub PR [runelite/plugin-hub#21622](https://github.com/runelite/plugin-hub/pull/21622) is open: watch CI and reviewer comments
- [ ] Fixes for the review: push here, then bump `commit=` on the same PR (fork checkout: `~/Repositories/plugin-hub`, branch `supahsoftware/supah-sick-loot-filter`)
- [ ] Releasing updates after merge: new plugin-hub PR that only bumps `commit=`
- [ ] Maybe: show the gradient in right-click menu entries too (menus only get the flat text color today)

See [README.md](README.md) for how rules, styles and options work.
