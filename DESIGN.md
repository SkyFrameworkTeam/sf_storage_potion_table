# Design — Sophisticated Storage: Potion Table

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

TODO(Javi): explain what was missing on your server and why you wanted it.

## Key design decisions

- Inventory stored in the vanilla `minecraft:container` component of the upgrade item.
- The Sophisticated Storage version is generated from the Backpacks one with `_tools/sync_potion_table.py`.

## Permissions

No commands. TODO(Javi): describe any other permission rules (owner checks, claims, config).

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: every real build (`build`/`jar`/`remapJar`) bumps the patch number of `mod_version` in `gradle.properties` before compiling, so every jar has a unique version.
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [NOTAS.md](NOTAS.md) (working notes, in Spanish)
- [README.md](README.md)
