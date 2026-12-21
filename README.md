# AllInOnePvPOptimizer

Experimental client-side Fabric mod for Minecraft Java Edition 1.21.11. This repository contains the readable source for release 1.3.0 and the Gradle project used to build it.

The mod adds client-side combat-input, visual, and performance options with a vanilla-style settings screen. It does not replace a server, change server rules, or guarantee how a server or anti-cheat responds. The server remains authoritative over multiplayer gameplay.

## Features

### Combat and item-use options

The settings include Crystal Optimizer (`crystalOptimizer`), Anchor Optimizer (`anchorOptimizer`), Crossbow Optimizer (`crossbowOptimizer`), Mace Optimizer (`maceOptimizer`), Spear Optimizer (`spearOptimizer`), Swing Delay Optimizer (`swingDelayOptimizer`), Shield Optimizer (`shieldOptimizer`), Ender Pearl Optimizer (`pearlOptimizer`), Consumable Optimizer (`consumableOptimizer`), Pot Optimizer (`potOptimizer`), Fast Place: Blocks (`blockFastPlace`), Fast Use: XP Bottles (`xpBottleFastUse`), Fast XP (`fastXp`), Wind Charge Optimizer (`windChargeOptimizer`), Firework Rocket Optimizer (`fireworkOptimizer`), TNT Minecart Optimizer (`cartOptimizer`), and Inventory Optimizer (`inventoryOptimizer`). The firework option also has a separate Prevent Ground Block Placement While Gliding toggle.

Use-related optimizers are client-side and remain tied to normal player input. The Crossbow Optimizer only responds to manual use of a loaded main-hand crossbow. It does not create charged-projectile state or automate firing. Server validation and item state remain authoritative.

### Visual and performance options

Visual settings include Totem Optimizer (`totemOptimizer`), No Hurt Cam (`noHurtCam`), Hide Weather (`hideWeather`), five fog options (`noAtmosphericFog`, `noWaterFog`, `noLavaFog`, `noBlindnessFog`, and `noDarknessFog`), and combat particle filters (`suppressCritParticles`, `suppressEnchantedHitParticles`, and `suppressExplosionSmoke`). Enchantment glint strength can be set from 0% to 300%.

Performance options include Entity Culling (`entityCulling`), XP Clumps (`xpClumps`), Hide Falling Blocks (`hideFallingBlocks`), and Resource Pack Optimizer (`resourcePackOptimizer`). Pearl cooldown calculation (`pearlCooldownCalculation`) and potion name/calculation display (`potionNameCalculation`) can each be turned on or off.

### Hotkeys and bundled packs

- **Right Shift:** open or close the settings screen.
- **G:** Elytra swap (`elytraSwap`).
- **V:** Obsidian quick select (`obsidianQuickSelect`).
- **B:** Sprint Mode toggle (`sprintModeHotkey`).

Four resource packs are bundled: LowFire, Small Totem Pack, No Explosion Particles, and No Explosion Sounds. The settings screen describes their activation status; built-in pack activation is managed through Minecraft's resource-pack settings where applicable.

## Settings and commands

Settings are stored in `config/allinonepvpoptimizer.json`. The settings screen is available through Right Shift, Mod Menu when installed, or `/pvpopt gui`.

The client command supports `/pvpopt toggle <option>`, `/pvpopt set <option> <true|false>`, and `/pvpopt glint <0-300>`. The new crossbow toggle accepts both `crossbow` and `crossbowOptimizer`.

## Network and privacy

The mod's runtime source contains no outbound HTTP client, socket, telemetry, analytics, or webhook implementation. The Minecraft client still connects to the game server selected by the player. Gradle contacts configured build repositories to download Minecraft and build dependencies when compiling.

## Audit and build

Source files are under `src/main/` and `src/client/`. Fabric metadata and mixin registration are in `src/main/resources/fabric.mod.json` and `src/client/resources/allinonepvpoptimizer.client.mixins.json`. The four pack trees and the mod icon are under `src/main/resources/`.

To build, install a Java 21 JDK and run:

```sh
./gradlew build
```

The JAR is written to `build/libs/AllInOnePvPOptimizer-1.3.0.jar`. The source repository intentionally excludes compiled release JARs, Gradle build output, and local Gradle caches. Mod Menu is a compile-only optional integration; it is not a required runtime dependency.

Review the Java sources, mixin configuration, resource-pack JSON, and Gradle dependencies directly. The MIT license in `LICENSE` applies to this repository, subject to the terms and attributions of the bundled third-party pack assets.
