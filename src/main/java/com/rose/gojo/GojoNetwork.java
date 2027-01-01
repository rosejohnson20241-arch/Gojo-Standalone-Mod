package com.rose.gojo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
        CHANNEL.messageBuilder(GojoVfxPacket.class, 2)
                .encoder(GojoVfxPacket::encode)
                .decoder(GojoVfxPacket::decode)
                .consumerMainThread(GojoVfxPacket::handle)
                .add();
        CHANNEL.messageBuilder(GojoSyncPacket.class, 1)
                .encoder(GojoSyncPacket::encode)
                .decoder(GojoSyncPacket::decode)
                .consumerMainThread(GojoSyncPacket::handle)
                .add();
        registered = true;
    }

    public static void sendAction(String action) {
        CHANNEL.sendToServer(new GojoActionPacket(action));
    }

    public static void vfx(ServerPlayer player, String effect) {
        var pos = player.position();
        var look = player.getLookAngle();
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                pos.x, pos.y, pos.z, 64.0, player.level().dimension())),
                new GojoVfxPacket(effect, pos.x, pos.y, pos.z, look.x, look.y, look.z));
    }

    public static void sync(ServerPlayer player) {
        double normalized = GojoPlayerState.energy(player) / GojoConfig.MAX_CURSED_ENERGY.get() * 100.0;
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new GojoSyncPacket(player.getUUID(), normalized, GojoPlayerState.infinityActive(player),
                        player.getPersistentData().getBoolean("GojoAwakened"),
                        player.getPersistentData().getBoolean("GojoBlindfold")));
    }
}
