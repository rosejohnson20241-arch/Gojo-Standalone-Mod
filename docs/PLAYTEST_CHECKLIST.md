# Gojo Limitless 0.3.0 playtest checklist

This checklist is for the first real Forge client/server validation pass. The CI build proves the sources compile; it does not replace a Minecraft runtime test.

## Install
1. Install Minecraft Java Edition 1.20.1.
2. Install Forge 47.2.0 with Java 17.
3. Put the built `gojo_limitless-0.2.0.jar` in the instance `mods` folder.
4. Launch a client and a Forge dedicated server with the same mod build.

## Technique checks
- [ ] Join a world and confirm the Cursed Energy HUD appears and regenerates.
- [ ] Press G to enable Infinity; receive ordinary melee damage and verify the shield drains energy.
- [ ] Fire a projectile at Infinity and verify it is deflected once toward the nearest active defender; verify the shield drops when energy is exhausted.
- [ ] Fire your own projectile while Infinity is active and verify it is not reflected.
- [ ] Press H near mobs and verify Blue pulls targets toward its focal point.
- [ ] Press J near mobs and verify Red damages and repels targets.
- [ ] Press K and wait through the charge-up; verify Hollow Purple travels forward, damages targets, and removes breakable blocks.
- [ ] Press L near mobs and verify the Domain applies its control effects.
- [ ] Press V and verify dash movement and its cooldown.
- [ ] Press B toward open space and verify Blue-Step only teleports to a collision-free destination.
- [ ] Press N and verify the short air-hang, energy cost, and cooldown.
- [ ] Verify the HUD appears once, not duplicated, and that technique impact flashes trigger for Blue, Red, Purple, and Domain.
- [ ] Verify energy, Infinity, and appearance state synchronize immediately after respawn.
- [ ] Verify technique state and appearance remain synchronized for nearby players in multiplayer.

## Appearance checks
- [ ] Run `/gojo awaken` and verify the white hair silhouette and blindfold render on the local player.
- [ ] Run `/gojo shades` and verify the Six Eyes glasses style.
- [ ] Run `/gojo blindfold` to switch styles.
- [ ] Run `/gojo restore` to remove the overlay.
- [ ] Die and respawn; verify the selected appearance persists.

## Performance and compatibility
- [ ] Test each effect with low and high render distances.
- [ ] Test on a dedicated server, not only an integrated single-player world.
- [ ] Test with other player-rendering and combat mods.
- [ ] Check server logs for packet, entity, or rendering exceptions.
- [ ] Confirm the configured costs and cooldowns in `config/gojo_limitless-common.toml`.

Report any failed item with the Minecraft log and the exact technique used.
