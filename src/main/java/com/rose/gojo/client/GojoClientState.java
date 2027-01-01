package com.rose.gojo.client;

public final class GojoClientState {
    private static volatile double energy = 100.0;
    private static volatile boolean infinity;
    private static volatile boolean awakened;
    private static volatile boolean blindfold = true;

    private GojoClientState() {}

    public static double energy() { return energy; }
    public static boolean infinity() { return infinity; }
    public static boolean awakened() { return awakened; }
    public static boolean blindfold() { return blindfold; }

    public static void update(double value, boolean active, boolean isAwakened, boolean wearsBlindfold) {
        energy = Math.max(0.0, Math.min(100.0, value));
        infinity = active;
        awakened = isAwakened;
        blindfold = wearsBlindfold;
    }
}
