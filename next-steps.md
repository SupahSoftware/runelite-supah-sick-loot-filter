# Next steps

**Status:** v1.0.0 is ready for the Plugin Hub: package renamed, LICENSE and icon.png added, and Ground Items
is no longer toggled (the sidebar warns instead). Compiles and unit tests pass; latest build not yet tried in the client.

## Up next
- [ ] Try the latest build in a dev client (`./gradlew run`), including the Ground Items warning
- [ ] Plugin Hub PR [runelite/plugin-hub#21622](https://github.com/runelite/plugin-hub/pull/21622) is open: watch CI and reviewer comments
- [ ] Fixes for the review: push here, then bump `commit=` on the same PR (fork checkout: `~/Repositories/plugin-hub`, branch `supahsoftware/supah-sick-loot-filter`)
- [ ] Releasing updates after merge: new plugin-hub PR that only bumps `commit=`
- [ ] Maybe: show the gradient in right-click menu entries too (menus only get the flat text color today)

See [README.md](README.md) for how rules, styles and options work.
