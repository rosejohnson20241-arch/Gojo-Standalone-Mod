package com.rose.gojo.client;

import com.rose.gojo.GojoMod;
import com.rose.gojo.GojoNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GojoKeys {
    private static KeyMapping infinity;
    private static KeyMapping blue;
    private static KeyMapping red;
    private static KeyMapping purple;
    private static KeyMapping domain;
    private static KeyMapping dash;
    private static KeyMapping step;
    private static KeyMapping airhang;

    private GojoKeys() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        infinity = key("key.gojo.infinity", GLFW.GLFW_KEY_G);
        blue = key("key.gojo.blue", GLFW.GLFW_KEY_H);
        red = key("key.gojo.red", GLFW.GLFW_KEY_J);
        purple = key("key.gojo.purple", GLFW.GLFW_KEY_K);
        domain = key("key.gojo.domain", GLFW.GLFW_KEY_L);
        dash = key("key.gojo.dash", GLFW.GLFW_KEY_V);
        step = key("key.gojo.step", GLFW.GLFW_KEY_B);
        airhang = key("key.gojo.airhang", GLFW.GLFW_KEY_N);
        event.register(infinity);
        event.register(blue);
        event.register(red);
        event.register(purple);
        event.register(domain);
        event.register(dash);
        event.register(step);
        event.register(airhang);
    }

    private static KeyMapping key(String name, int key) {
        return new KeyMapping(name, key, "key.categories.gojo");
    }

    @Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, value = Dist.CLIENT)
    public static final class Input {
        private Input() {}

        @SubscribeEvent
        public static void clientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            if (infinity != null && infinity.consumeClick()) GojoNetwork.sendAction("infinity");
            if (blue != null && blue.consumeClick()) GojoNetwork.sendAction("blue");
            if (red != null && red.consumeClick()) GojoNetwork.sendAction("red");
            if (purple != null && purple.consumeClick()) GojoNetwork.sendAction("purple");
            if (domain != null && domain.consumeClick()) GojoNetwork.sendAction("domain");
            if (dash != null && dash.consumeClick()) GojoNetwork.sendAction("dash");
            if (step != null && step.consumeClick()) GojoNetwork.sendAction("step");
            if (airhang != null && airhang.consumeClick()) GojoNetwork.sendAction("airhang");
        }
    }
}
