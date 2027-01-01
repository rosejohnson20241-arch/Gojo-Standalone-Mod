package com.rose.gojo.client;

public final class GojoClientState {
    private static volatile double energy = 100.0;
    private static volatile boolean infinity;
    private static volatile boolean awakened;

    private GojoClientState() {}

    public static double energy() { return energy; }
    public static boolean infinity() { return infinity; }
    public static boolean awakened() { return awakened; }

    public static void update(double value, boolean active, boolean isAwakened) {
        energy = Math.max(0.0, Math.min(100.0, value));
        infinity = active;
        awakened = isAwakened;
    }
}
