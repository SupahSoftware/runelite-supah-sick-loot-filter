# Next steps

**Status:** All planned features are in: wildcards, combat level conditions, stack spacing, and per-rule
gradient, border and background styling. Compiles and unit tests pass, but nothing has been tried in the client yet.

## Up next
- [ ] Try the new features in a dev client (`./gradlew run`) and tune the defaults (spacing, box padding)
- [ ] Quantity field: typing letters calls `setText` inside its document listener, which Swing rejects; parse without rewriting the field
- [ ] Rule priority: matching uses the order rules were added, but the panel sorts alphabetically. Add a way to see and reorder priority
- [ ] Maybe: show the gradient in right-click menu entries too (menus only get the flat tint today)
- [ ] Package name is still `com.example` from the template; rename before publishing to the Plugin Hub

See [README.md](README.md) for how rules and options work.
