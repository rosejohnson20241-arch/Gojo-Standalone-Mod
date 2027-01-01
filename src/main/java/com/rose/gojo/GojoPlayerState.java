package com.rose.gojo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class GojoPlayerState {
    private static final String ROOT = "GojoLimitless";
    private static final String ENERGY = "CursedEnergy";
    private static final String INFINITY = "InfinityActive";
    private static final String AIR_HANG_UNTIL = "AirHangUntil";

    private GojoPlayerState() {}

    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    public static double energy(Player player) {
        return data(player).contains(ENERGY) ? data(player).getDouble(ENERGY) : GojoConfig.MAX_CURSED_ENERGY.get();
    }

    public static void setEnergy(Player player, double value) {
        data(player).putDouble(ENERGY, Math.max(0.0, Math.min(GojoConfig.MAX_CURSED_ENERGY.get(), value)));
    }

    public static boolean infinityActive(Player player) { return data(player).getBoolean(INFINITY); }
    public static void setInfinity(Player player, boolean active) { data(player).putBoolean(INFINITY, active); }

    public static boolean spend(Player player, double amount) {
        double current = energy(player);
        if (current < amount) return false;
        setEnergy(player, current - amount);
        return true;
    }

    public static boolean ready(Player player, String ability) {
        return player.level().getGameTime() >= data(player).getLong("Cooldown_" + ability);
    }

    public static void cooldown(Player player, String ability, int ticks) {
        data(player).putLong("Cooldown_" + ability, player.level().getGameTime() + ticks);
    }

    public static void startAirHang(Player player, int ticks) {
        data(player).putLong(AIR_HANG_UNTIL, player.level().getGameTime() + ticks);
    }

    public static boolean airHangActive(Player player) {
        return player.level().getGameTime() < data(player).getLong(AIR_HANG_UNTIL);
    }

    public static void copy(Player original, Player replacement) {
        CompoundTag oldData = original.getPersistentData();
        CompoundTag newData = replacement.getPersistentData();
        if (oldData.contains(ROOT)) newData.put(ROOT, oldData.getCompound(ROOT).copy());
        // Appearance flags live alongside technique state and should survive death/respawn.
        if (oldData.contains("GojoAwakened")) {
            newData.putBoolean("GojoAwakened", oldData.getBoolean("GojoAwakened"));
        }
        if (oldData.contains("GojoBlindfold")) {
            newData.putBoolean("GojoBlindfold", oldData.getBoolean("GojoBlindfold"));
        }
    }
}
