package com.rose.gojo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID)
public final class GojoEvents {
    private GojoEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        int purpleCharge = player.getPersistentData().getInt("GojoPurpleCharge");
        if (purpleCharge > 0) {
            purpleCharge--;
            player.getPersistentData().putInt("GojoPurpleCharge", purpleCharge);
            if (purpleCharge == 0) GojoActionPacket.releasePurple(player);
        }

        double energy = GojoPlayerState.energy(player);
        if (GojoPlayerState.infinityActive(player)) {
            energy -= GojoConfig.INFINITY_DRAIN.get() / 20.0;
            if (energy <= 0.0) {
                GojoPlayerState.setEnergy(player, 0.0);
                GojoPlayerState.setInfinity(player, false);
            } else {
                GojoPlayerState.setEnergy(player, energy);
            }
        } else {
            GojoPlayerState.setEnergy(player, energy + GojoConfig.PASSIVE_REGEN.get() / 20.0);
        }

        if (GojoPlayerState.airHangActive(player)) {
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.fallDistance = 0.0F;
            player.hurtMarked = true;
        }
        if (player.tickCount % 5 == 0) GojoNetwork.sync(player);
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!GojoPlayerState.infinityActive(player)) return;
        if (GojoPlayerState.spend(player, GojoConfig.INFINITY_HIT_COST.get())) {
            event.setCanceled(true);
            GojoNetwork.sync(player);
        } else {
            GojoPlayerState.setInfinity(player, false);
            GojoNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        var nearby = projectile.level().getEntitiesOfClass(ServerPlayer.class,
                projectile.getBoundingBox().inflate(2.0),
                player -> GojoPlayerState.infinityActive(player));
        if (nearby.isEmpty()) return;
        ServerPlayer defender = nearby.get(0);
        if (!GojoPlayerState.spend(defender, 1.0)) {
            GojoPlayerState.setInfinity(defender, false);
            GojoNetwork.sync(defender);
            return;
        }
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-1.25));
        projectile.setOwner(defender);
        projectile.hurtMarked = true;
        event.setCanceled(true);
        GojoNetwork.sync(defender);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        GojoPlayerState.copy(event.getOriginal(), event.getEntity());
    }
}
