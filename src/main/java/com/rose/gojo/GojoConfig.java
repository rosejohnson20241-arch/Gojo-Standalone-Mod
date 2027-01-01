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
    public static final ForgeConfigSpec.IntValue DASH_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue STEP_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue AIRHANG_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue BLUE_COST;
    public static final ForgeConfigSpec.DoubleValue RED_COST;
    public static final ForgeConfigSpec.DoubleValue PURPLE_COST;
    public static final ForgeConfigSpec.DoubleValue DOMAIN_COST;
    public static final ForgeConfigSpec.DoubleValue RED_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue PURPLE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DASH_COST;
    public static final ForgeConfigSpec.DoubleValue STEP_COST;
    public static final ForgeConfigSpec.DoubleValue AIRHANG_COST;
    public static final ForgeConfigSpec.DoubleValue INFINITY_HIT_COST;
    public static final ForgeConfigSpec.BooleanValue PURPLE_BLOCK_DESTRUCTION;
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
        DASH_COOLDOWN_TICKS = BUILDER.defineInRange("dash_ticks", 18, 0, 72000);
        STEP_COOLDOWN_TICKS = BUILDER.defineInRange("blue_step_ticks", 35, 0, 72000);
        AIRHANG_COOLDOWN_TICKS = BUILDER.defineInRange("air_hang_ticks", 160, 0, 72000);
        BUILDER.pop();
        BUILDER.push("techniques");
        BLUE_COST = BUILDER.defineInRange("blue_energy_cost", 18.0, 0.0, 10000.0);
        RED_COST = BUILDER.defineInRange("red_energy_cost", 22.0, 0.0, 10000.0);
        PURPLE_COST = BUILDER.defineInRange("purple_energy_cost", 55.0, 0.0, 10000.0);
        DOMAIN_COST = BUILDER.defineInRange("domain_energy_cost", 75.0, 0.0, 10000.0);
        RED_DAMAGE = BUILDER.defineInRange("red_damage", 8.0, 0.0, 10000.0);
        PURPLE_DAMAGE = BUILDER.defineInRange("purple_damage", 24.0, 0.0, 10000.0);
        DASH_COST = BUILDER.defineInRange("dash_energy_cost", 8.0, 0.0, 10000.0);
        STEP_COST = BUILDER.defineInRange("blue_step_energy_cost", 14.0, 0.0, 10000.0);
        AIRHANG_COST = BUILDER.defineInRange("air_hang_energy_cost", 10.0, 0.0, 10000.0);
        INFINITY_HIT_COST = BUILDER.defineInRange("infinity_hit_energy_cost", 2.0, 0.0, 10000.0);
        PURPLE_BLOCK_DESTRUCTION = BUILDER.define("hollow_purple_block_destruction", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private GojoConfig() {}
}
