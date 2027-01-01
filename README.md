# Gojo: Limitless — Standalone Minecraft Mod (0.3.0)

A standalone Satoru Gojo-inspired techniques mod for **Minecraft 1.20.1 / Forge 47.2.0 / Java 17**. This is a separate project; it does not depend on the older Gojo mod repository.

## Included

- Cursed-energy meter with passive regeneration, Infinity upkeep, and a live HUD.
- Infinity toggle, incoming-hit protection, and nearby projectile deflection.
- Blue attraction field and Red repulsion blast.
- Hollow Purple with a 36-tick charge-up, beam damage, knockback, and block destruction.
- Unlimited Void area control with slowness, blindness, and weakness.
- High-speed dash, Blue-Step teleport, and short air-hang.
- Custom-rendered geometric energy effects for Blue, Red, Purple, Domain, Infinity, dash, and air-hang. Major techniques now emit animated, deterministic prism-like energy/debris shards and layered domain rings using custom geometry rather than vanilla particle spam.
- Optional Gojo player appearance overlay: spiky white hair silhouette, blindfold or Six Eyes sunglasses, and cyan eye highlights. Appearance state is synchronized to nearby clients so other players can see it in multiplayer.
- Short screen-space impact flashes for Blue, Red, Hollow Purple, and Unlimited Void, layered over the world-space energy geometry.
- A compact Cursed Energy HUD rendered once per frame, with synchronized state after respawn.
- Infinity projectile deflection selects the nearest eligible defender, avoids reflecting the defender's own projectile, and only deflects a projectile once.
- Configurable energy maximum, regeneration, Infinity drain, technique costs, damage, cooldowns, and Hollow Purple block destruction.
- Training target command for testing.

## Commands

| Command | Result |
| --- | --- |
| `/gojo awaken` | Enable Gojo hair, blindfold, and appearance |
| `/gojo blindfold` | Toggle blindfold / sunglasses |
| `/gojo shades` | Equip Six Eyes sunglasses |
| `/gojo restore` | Disable Gojo appearance |
| `/gojo dummy` | Spawn a training dummy (permission level 2) |

## Technique keybinds

| Key | Technique |
| --- | --- |
| G | Toggle Infinity |
| H | Blue — attraction |
| J | Red — repulsion |
| K | Hollow Purple |
| L | Unlimited Void |
| V | High-speed dash |
| B | Blue-Step teleport |
| N | Air hang |

Keybinds are configurable in Minecraft Controls under **Gojo Techniques**.

## Configuration

After the first launch, edit `config/gojo_limitless-common.toml`. It contains the cursed-energy maximum, passive regeneration, Infinity drain, technique costs (including dash, Blue-Step, air-hang, and Infinity hit protection), damage values, and cooldowns (in ticks), including the air-hang cooldown.

## Build

Requires Java 17 and Gradle 8.8.

```sh
gradle build
```

The mod jar is written to `build/libs/`. GitHub Actions builds on every push and uploads the jar as the `gojo-limitless-mod` workflow artifact.

## Release notes

The core gameplay systems, networking, HUD, custom geometry effects, animated energy shards, technique impact flashes, multiplayer appearance synchronization, and optional appearance overlay are implemented. Version 0.3.0 also fixes client impact-flash triggering, duplicate HUD rendering, projectile-deflection edge cases, and immediate state synchronization after respawn. Appearance flags and technique state persist through player respawn. Blue now pulls toward its focal point, Red pushes away from its focal point, and Blue-Step does not consume energy if no safe landing position exists. The player appearance is a lightweight custom-rendered overlay rather than a replacement player rig/skin pack; the cinematic effects are custom line geometry, not a full post-processing shader suite. Validate the build artifact and test in a real Forge client/server before treating this as a production release.
