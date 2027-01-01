package com.rose.gojo;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class GojoNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(GojoMod.MOD_ID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private static boolean registered;

    private GojoNetwork() {}

    public static void register() {
        if (registered) return;
        CHANNEL.messageBuilder(GojoActionPacket.class, 0)
                .encoder(GojoActionPacket::encode)
                .decoder(GojoActionPacket::decode)
                .consumerMainThread(GojoActionPacket::handle)
                .add();
        registered = true;
    }

    public static void sendAction(String action) {
        CHANNEL.sendToServer(new GojoActionPacket(action));
    }
}
