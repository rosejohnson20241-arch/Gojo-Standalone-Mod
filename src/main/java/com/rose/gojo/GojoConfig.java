package com.rose.gojo;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GojoConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.DoubleValue MAX_CURSED_ENERGY;
    public static final ForgeConfigSpec.DoubleValue PASSIVE_REGEN;
    public static final ForgeConfigSpec.DoubleValue INFINITY_DRAIN;
    public static final ForgeConfigSpec.IntValue BLUE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue RED_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue PURPLE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue DOMAIN_COOLDOWN_TICKS;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("cursed_energy");
        MAX_CURSED_ENERGY = BUILDER.defineInRange("maximum", 100.0, 1.0, 10000.0);
        PASSIVE_REGEN = BUILDER.defineInRange("passive_regen_per_second", 2.0, 0.0, 1000.0);
        INFINITY_DRAIN = BUILDER.defineInRange("infinity_drain_per_second", 4.0, 0.0, 1000.0);
        BUILDER.pop();
        BUILDER.push("cooldowns");
        BLUE_COOLDOWN_TICKS = BUILDER.defineInRange("blue_ticks", 100, 0, 72000);
        RED_COOLDOWN_TICKS = BUILDER.defineInRange("red_ticks", 120, 0, 72000);
        PURPLE_COOLDOWN_TICKS = BUILDER.defineInRange("purple_ticks", 400, 0, 72000);
        DOMAIN_COOLDOWN_TICKS = BUILDER.defineInRange("domain_ticks", 1200, 0, 72000);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private GojoConfig() {}
}
