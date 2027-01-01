package com.rose.gojo;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(GojoMod.MOD_ID)
public final class GojoMod {
    public static final String MOD_ID = "gojo_limitless";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GojoMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GojoConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(GojoEvents.class);
        LOGGER.info("Gojo Limitless standalone initialized");
    }
}
