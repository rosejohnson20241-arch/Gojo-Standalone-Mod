# Gojo: Limitless — Standalone Minecraft Mod

A new, standalone Satoru Gojo techniques mod for **Minecraft 1.20.1 Forge 47.2.0**. It is developed independently in this repository and does not depend on the older Gojo project.

## Current gameplay

- Cursed-energy resource with passive regeneration and Infinity upkeep.
- Infinity toggle, melee damage interception, and nearby projectile deflection.
- Blue attraction, Red repulsion, Hollow Purple's damaging/destructive path, and Unlimited Void area control.
- High-speed dash, Blue-step teleport, and short air-hang.
- Configurable energy and technique cooldown values in the Forge common config.
- In-world training target: use `/gojo dummy` (requires permission level 2).
- Cursed-energy / Infinity HUD and keybinds.

## Controls

| Key | Technique |
| --- | --- |
| G | Toggle Infinity |
| H | Blue — attraction |
| J | Red — repulsion |
| K | Hollow Purple |
| L | Unlimited Void |
| V | High-speed dash |
| B | Blue-step teleport |
| N | Air hang |

Controls can be changed in Minecraft's Controls menu under **Gojo Techniques**.

## Build

Requires Java 17 and Gradle 8.8 (or compatible Gradle 8.x).

```sh
gradle build
```

The jar is produced in `build/libs/`. GitHub Actions builds the project on pushes and uploads the jar as a workflow artifact when the build succeeds.

## Development status

This is an active standalone implementation. The gameplay/networking foundation and HUD are present, but the custom Gojo player model, hair/uniform textures, Six Eyes shader, cinematic camera sequences, custom geometry VFX, sound assets, and in-game balance/compatibility testing are not yet complete. The project should not be treated as a finished release until those milestones and a successful build are verified.
