package com.rose.gojo;

import com.rose.gojo.client.GojoVfx;
import com.rose.gojo.client.GojoScreenFx;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record GojoVfxPacket(String effect, double x, double y, double z,
                            double dx, double dy, double dz) {
    public static void encode(GojoVfxPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.effect, 16);
        buffer.writeDouble(packet.x); buffer.writeDouble(packet.y); buffer.writeDouble(packet.z);
        buffer.writeDouble(packet.dx); buffer.writeDouble(packet.dy); buffer.writeDouble(packet.dz);
    }

    public static GojoVfxPacket decode(FriendlyByteBuf buffer) {
        return new GojoVfxPacket(buffer.readUtf(16), buffer.readDouble(), buffer.readDouble(),
                buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static void handle(GojoVfxPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            GojoVfx.add(packet.effect, new Vec3(packet.x, packet.y, packet.z),
                    new Vec3(packet.dx, packet.dy, packet.dz));
            GojoScreenFx.trigger(packet.effect);
        }));
        context.setPacketHandled(true);
    }
}
