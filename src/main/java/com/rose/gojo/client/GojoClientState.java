package com.rose.gojo.client;

public final class GojoClientState {
    private static volatile double energy = 100.0;
    private static volatile boolean infinity;

    private GojoClientState() {}

    public static double energy() { return energy; }
    public static boolean infinity() { return infinity; }
    public static void update(double value, boolean active) {
        energy = Math.max(0.0, Math.min(100.0, value));
        infinity = active;
    }
}
