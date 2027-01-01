package com.rose.gojo.client;

import com.rose.gojo.GojoMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Lightweight anime-style impact flashes. The effect is screen-space only,
 * uses no texture assets, and is intentionally short to avoid obscuring play.
 */
@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, value = Dist.CLIENT)
public final class GojoScreenFx {
    private static int ticks;
    private static int duration;
    private static int rgb = 0x65BFFF;

    private GojoScreenFx() {}

    public static void trigger(String technique) {
        switch (technique) {
            case "purple" -> set(0xB58AFF, 13);
            case "purple_charge" -> set(0x7340D8, 5);
            case "red" -> set(0xFF563F, 5);
            case "domain" -> set(0x8C4DFF, 12);
            case "blue" -> set(0x258CFF, 5);
            default -> { }
        }
    }

    private static void set(int color, int length) {
        rgb = color;
        ticks = Math.max(ticks, length);
        duration = Math.max(duration, length);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticks > 0) ticks--;
        if (ticks == 0) duration = 0;
    }

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type() || ticks <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        float progress = (float) ticks / Math.max(1, duration);
        int alpha = Math.min(82, Math.max(0, (int) (progress * progress * 82.0f)));
        GuiGraphics gui = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        int color = (alpha << 24) | (rgb & 0xFFFFFF);
        gui.fill(0, 0, width, height, color);

        // Four restrained edge streaks frame the impact without hiding the crosshair.
        int edgeAlpha = alpha / 2;
        int edge = (edgeAlpha << 24) | (rgb & 0xFFFFFF);
        gui.fill(0, 0, width, 2, edge);
        gui.fill(0, height - 2, width, height, edge);
        gui.fill(0, 0, 2, height, edge);
        gui.fill(width - 2, 0, width, height, edge);
    }
}
