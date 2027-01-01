# Gojo: Limitless — Standalone Minecraft Mod

A brand-new, standalone Satoru Gojo character/technique mod for **Minecraft 1.20.1 Forge**. This repository is an independent implementation; it does not depend on or copy source code from the earlier Gojo project.

## Design direction
- Cinematic anime presentation: dramatic framing, charged technique windups, intense blue/red/purple energy, dark atmospheric scenes, and large-scale environmental destruction.
- Custom-rendered geometry and shader-driven effects. The visual-effects system is designed to avoid vanilla particle spam.
- Modular technique state, cooldowns, cursed-energy resource management, and server-authoritative gameplay.

## Planned playable kit
- Gojo player presentation: white hair, Jujutsu Tech uniform, optional blindfold/sunglasses, and Six Eyes visuals.
- Infinity: toggleable defense with projectile deflection, melee protection, and cursed-energy upkeep.
- Blue: pull and control.
- Red: repulsion blast.
- Hollow Purple: charged, telegraphed high-impact attack with destructive terrain interaction.
- Unlimited Void: domain-style area control with counterplay.
- High-speed movement, Blue-step teleport, and brief air-hang.
- Configurable values, test dummies, and separate VFX/SFX hooks.

## Build
Requires Java 17 and Gradle 8.x.

```sh
gradle build
```

The built mod jar is produced in `build/libs/`.

## Project status
This is the clean standalone foundation. Core networking, player state, input, techniques, rendering, assets, balancing, and automated build validation are being added in separate milestones. Features are not considered complete until implemented and tested in-game.
