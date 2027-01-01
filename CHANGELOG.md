# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.2.8] - 2027-01-01

- Speed upgrades now accelerate both crucible types and their factories.
- Lava crucible factories work without a heat source and melt faster with one.
- Barrels have separate base and additive inputs. A bucket in input 2 replaces the fluid above the barrel.
- Placing a mined machine restores its inventory, including the sieve mesh.

## [0.2.7] - 2027-01-01
### Changed

- Active machines no longer broadcast a block entity update every tick.

### Fixed

- Machine drops retain inventory, energy, fluids, upgrades and Mekanism configuration.
- Barrels accept fluid from pipes while items are queued and process the second input when the first is blocked.
- Crucibles no longer consume items when the output fluid has incompatible NBT.

## [0.2.5] - 2026-12-02

### Changed

- Java formatting is enforced by Spotless with palantir-java-format; `gradle build` now runs
  `spotlessCheck` and `gradle spotlessApply` fixes the sources.
- Internal cleanup without behaviour changes: removed unused accessors (`getTank`, `getTier`,
  `isFactory`, `getMeltProgress`, the barrel tank getters, `isLavaCrucible`), merged the
  duplicated mod-presence probes and block-registration switches into `util/Mods` and a single
  registration switch, and moved the optional Mekanism Extras STACK-upgrade reflection out of
  the core tile into `compat/StackUpgrade`.

### Fixed

- The sieve no longer drains energy while its output is full and no operation can complete,
  and it no longer pays energy on ticks where Ex Deorum's sieve interval makes `sift` a no-op.

## [0.2.4] - 2026-11-27

### Fixed

- Machines now drop themselves when mined: all 90 machine blocks are in
  `minecraft:mineable/pickaxe`, so a pickaxe counts as the correct harvest tool (the 65
  addon-tier entries are optional and the tag still loads when an addon is absent).
- Addon-tier factory recipes now use Forge's `forge:` tags instead of `c:` common tags,
  which nothing defines on Forge 1.20.1; the recipes previously resolved every tagged
  ingredient to an empty tag and could not be crafted.

## [0.2.3] - 2026-11-08

### Added

- Added a GitHub Actions workflow that builds the mod on every push and pull request,
  and attaches the built jar to the GitHub release when a version tag is pushed.
- Verified and documented the Mek Energistics ME upgrade path: every machine accepts the
  ME Pattern Provider, ME Passive Crafting and ME Output Interface upgrades and becomes an
  ME-network-connected pattern automation host once one is installed.
- Split the README by language: `README.md` is now the English version and the Japanese
  version moved to `README.ja.md`, with language links at the top of both.
- Slimmed `docs/CURSEFORGE.md` down to a simple listing (what the mod is, requirements,
  installation) and pointed readers to the GitHub README for the detailed specs,
  tier tables and recipes.

### Fixed

- Hammer: a lane whose output was blocked kept consuming FE and re-rolling its result
  every tick. The rolled result is now kept with the lane (and saved) and the lane simply
  waits until the output accepts it.
- Sieve: reducing the input stack's count mid-operation could let lanes complete for
  items that were no longer there, producing drops from nothing. Lanes beyond the
  current input count are now cancelled.
- Crucibles: melt progress was always lost on reload because the item being melted was
  not saved; `melting_item` is now persisted together with `melt_progress`.
- Compressed hammer: results above 9 lost the `count % 9` remainder (17 rolled results
  produced a single compressed item). The remainder is now returned as ordinary items
  alongside the compressed ones.
- Crucible factories: the internal FE buffer scaled with the factory process count
  while consumption scales with the melt multiplier, so the buffer lasted only about
  half as long as on the base machine. Crucible buffers now scale with the melt
  multiplier (the README tier table shows the corrected capacities).
- Declared `emextras` (Evolved Mekanism Extras) as an optional dependency in
  `neoforge.mods.toml`; it was the only supported addon not listed there.

### Changed

- Simplified the development setup: `flake.nix` only provides JDK 21, Gradle and the client
  native libraries, and `build.gradle` resolves every mod from CurseForge Maven. The pinned
  jar machinery (`mods.nix`, `-PuseMavenDeps` and `-PnoAddons`) is gone;
  all optional mods load in development by default.
- Reorganised the documentation for readability: the README and the CurseForge page now
  share one tier table (parallel lanes, crucible multiplier, FE capacity), and stale
  addon-tier numbers were corrected to the current values (Evolved 20–36,
  Extras 20–32, Evolved Mekanism Extras 40–64 lanes; crucible multipliers up to 120x).
  `docs/CUSTOMIZE.md` now also states correctly that addon-tier blocks are only
  registered when the corresponding addon is installed.

## [0.2.1] - 2026-11-03

### Added

- **Mekanism Extras upgrades**: all machines now accept `STACK` (doubles processing
  speed per level, energy cost scales with it) and `CREATIVE` (zero energy usage).

### Fixed

- Extras upgrade items could not be inserted into the machines' upgrade slots because
  the custom block types did not declare them as supported.
- **Mek Energistics integration**: machines were registered with the pattern-automation SPI
  using block instances before they were bound, which crashed mod construction. Registration now
  uses plain block ids, and the compatibility mixin is actually applied (its config is declared
  in `neoforge.mods.toml`, and the plugin probes a non-mixin class so Mek Energistics' own
  interface mixin is not forced to load too early).

## [0.2.0] - 2026-11-02

### Added

- **Mekanism: Empowered integration**: all machines now accept `empowered_speed`,
  `empowered_energy`, `io_capacity`, `fast_item_insert`, `fast_item_eject` and
  `auto_inserter`.
- **Mekanism Extras / Evolved Mekanism Extras integration**: additional tiers
  (Absolute–Infinite, Absolute Overclocked–Infinite Multiversal) and their tier installers.
- **Tier installers**: factories can be upgraded Basic → Advanced → Elite → Ultimate → the
  add-on tiers. Inventory and progress are preserved across the upgrade.
- **Add-on-equivalent recipes**: additional-tier factories use the original
  `mekanism:mek_data` recipes from each add-on (alloys, circuits, ingots/pellets).
- **Compressed sieving**: when the input matches a `compressed_sieve` recipe, the sieve
  automatically uses compressed recipes with just a mesh.
- **Compressed hammer output**: results are emitted as `compressed_*` items
  (nine items consolidated into one; falls back to normal items when no counterpart exists).
- **Texture animation**: the front LED breathes while idle and pulses with a moving scan
  line while active.
- **ME pattern automation**: all machines are registered with the Mek Energistics SPI
  (item/fluid I/O, persistent hammer/mesh inputs, factory parallelism).
- **JEI**: compressed-sieve catalysts and recipe lookup by clicking the progress bar.
- **Larger input capacity**: input slots hold up to 64 × parallel lanes.
- **Larger energy buffer**: internal buffer scales as 40,000 FE × parallel lanes.

### Changed

- **Increased parallelism**: Basic 4 / Advanced 8 / Elite 12 / Ultimate 16.
  Add-on tiers: Evolved 20–36, Extras 20–32, EM Extras 40–64 (sum of the two tiers).
- Top texture rotated 180° to match Mekanism's `orientable_with_bottom` orientation.
- Base machine and factory recipes unified to `ACA / IPI / ACA` (crucibles use a bucket
  as the side ingredient).
- Development runs include all add-on mods on the classpath by default (`-PnoAddons` opts out).
- Dependencies resolve from CurseForge Maven by default (env vars, `-PuseMavenDeps` or
  `libs/` can override).

### Fixed

- Input items were consumed the moment they were inserted; they are now consumed when an
  operation completes.
- External energy and cables did not connect because side configs defaulted to `NONE`
  (fixed with the `SIDE_CONFIG` component and an `onLoad` migration for existing worlds).
- The progress bar appeared diluted by the lane count when processing a single item;
  it now averages over active lanes only.
- High-speed upgrades could stop machines when the per-tick cost exceeded the buffer;
  the cost is now clamped to the buffer capacity.
- Combined vanilla and Empowered speed upgrades now compute and register correctly.
- Barrels could not compost while their tank contained fluid.
- Water crucible fluid conversion and tank output.

## [0.1.0] - 2026-11-02

Initial release.

- 5 base machines and Basic / Advanced / Elite / Ultimate factories for all five families.
- Automatic use of Ex Deorum hammer, sieve, barrel, lava crucible and water crucible recipes.
- FE, upgrades, side configuration, security and JEI catalysts from Mekanism.
- Placeholder textures, GUI and mod icon.
