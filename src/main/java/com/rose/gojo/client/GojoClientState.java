package com.rose.gojo.client;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public final class GojoClientState {
    private static volatile double energy = 100.0;
    private static volatile boolean infinity;
    private static volatile boolean awakened;
    private static volatile boolean blindfold = true;
    private record Appearance(boolean awakened, boolean blindfold) {}
    private static final Map<UUID, Appearance> PLAYERS = new ConcurrentHashMap<>();

    private GojoClientState() {}

    public static double energy() { return energy; }
    public static boolean infinity() { return infinity; }
    public static boolean awakened() { return awakened; }
    public static boolean blindfold() { return blindfold; }
    public static boolean awakened(UUID id) {
        Appearance appearance = PLAYERS.get(id);
        return appearance != null && appearance.awakened();
    }
    public static boolean blindfold(UUID id) {
        Appearance appearance = PLAYERS.get(id);
        return appearance == null || appearance.blindfold();
    }

    public static void update(UUID id, double value, boolean active, boolean isAwakened, boolean wearsBlindfold) {
        if (id != null) PLAYERS.put(id, new Appearance(isAwakened, wearsBlindfold));
        if (net.minecraft.client.Minecraft.getInstance().player != null
                && net.minecraft.client.Minecraft.getInstance().player.getUUID().equals(id)) {
            energy = Math.max(0.0, Math.min(100.0, value));
            infinity = active;
            awakened = isAwakened;
            blindfold = wearsBlindfold;
        }
    }
}
