# Next steps

**Status:** v1.0.0 is live on the Plugin Hub (merged 2026-12-01). v1.1.0 adds the permanent Default rule
and style, gradient borders, background opacity, persistent recent colors, despawn timer, padding
settings, takeable-only filter and per-rule loot beams. Its update PR to the Plugin Hub is open.
Since 1.1.0 (not shipped yet): double tap Alt hides all labels, separate piles group into one label,
import and export filters through the clipboard, roomier rule rows (quantity moved into ▾, combat level removed),
animated label effects (marching ants, tracer, glow, pulse).

## Up next
- [ ] Try double tap Alt, grouped piles, import/export and effects in a dev client, then ship them in the next release
- [ ] Watch the v1.1.0 update PR on runelite/plugin-hub: CI and reviewer comments
- [ ] Fixes for the review: push here, then bump `commit=` on the same PR (fork checkout: `~/Repositories/plugin-hub`)
- [ ] Future releases: bump `version` in `build.gradle` and `runelite-plugin.properties`, then a new plugin-hub PR that only bumps `commit=`
- [ ] Maybe: show the gradient in right-click menu entries too (menus only get the flat text color today)

See [README.md](README.md) for how rules, styles and options work.
