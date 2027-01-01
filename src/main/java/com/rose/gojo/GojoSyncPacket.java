package com.rose.gojo;

import com.rose.gojo.client.GojoClientState;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record GojoSyncPacket(UUID playerId, double energy, boolean infinity, boolean awakened, boolean blindfold) {
    public static void encode(GojoSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUUID(packet.playerId);
        buffer.writeDouble(packet.energy);
        buffer.writeBoolean(packet.infinity);
        buffer.writeBoolean(packet.awakened);
        buffer.writeBoolean(packet.blindfold);
    }

    public static GojoSyncPacket decode(FriendlyByteBuf buffer) {
        return new GojoSyncPacket(buffer.readUUID(), buffer.readDouble(), buffer.readBoolean(),
                buffer.readBoolean(), buffer.readBoolean());
    }

    public static void handle(GojoSyncPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> GojoClientState.update(packet.playerId, packet.energy, packet.infinity,
                        packet.awakened, packet.blindfold)));
        context.setPacketHandled(true);
    }
}
