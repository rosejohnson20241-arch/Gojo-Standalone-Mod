package com.rose.gojo.client;

import com.rose.gojo.GojoMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, value = Dist.CLIENT)
public final class GojoHud {
    private GojoHud() {}

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;
        GuiGraphics gui = event.getGuiGraphics();
        int x = 12;
        int y = event.getWindow().getGuiScaledHeight() - 42;
        int width = 112;
        double energy = GojoClientState.energy();
        gui.fill(x - 3, y - 3, x + width + 3, y + 29, 0xB8101420);
        gui.fill(x, y, x + width, y + 8, 0xFF242B3B);
        gui.fill(x, y, x + (int)(width * energy / 100.0), y + 8, 0xFF48BFFF);
        gui.drawString(minecraft.font, "CURSED ENERGY", x, y - 10, 0xFFE7F5FF, false);
        gui.drawString(minecraft.font, "INFINITY  " + (GojoClientState.infinity() ? "ON" : "OFF"),
                x, y + 13, GojoClientState.infinity() ? 0xFF6EDBFF : 0xFF9AA4B5, false);
    }
}
