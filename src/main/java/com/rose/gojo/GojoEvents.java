package com.rose.gojo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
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
        if (player.tickCount % 5 == 0) GojoNetwork.sync(player);
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!GojoPlayerState.infinityActive(player)) return;
        if (GojoPlayerState.spend(player, 2.0)) {
            event.setCanceled(true);
            GojoNetwork.sync(player);
        } else {
            GojoPlayerState.setInfinity(player, false);
            GojoNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        GojoPlayerState.copy(event.getOriginal(), event.getEntity());
    }
}
