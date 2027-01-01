package com.rose.gojo;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record GojoActionPacket(String action) {
    public static void encode(GojoActionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.action, 24);
    }

    public static GojoActionPacket decode(FriendlyByteBuf buffer) {
        return new GojoActionPacket(buffer.readUtf(24));
    }

    public static void handle(GojoActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player == null) return;
        context.enqueueWork(() -> execute(player, packet.action));
        context.setPacketHandled(true);
    }

    private static void execute(ServerPlayer player, String action) {
        switch (action) {
            case "infinity" -> {
                boolean next = !GojoPlayerState.infinityActive(player);
                if (next && GojoPlayerState.energy(player) <= 0) return;
                GojoPlayerState.setInfinity(player, next);
            }
            case "blue" -> {
                if (!GojoPlayerState.spend(player, 18)) return;
                Vec3 center = player.position().add(player.getLookAngle().scale(5.0));
                AABB area = new AABB(center, center).inflate(6.0);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    Vec3 pull = player.position().subtract(target.position()).normalize().scale(1.15);
                    target.push(pull.x, pull.y + 0.15, pull.z);
                }
            }
            case "red" -> {
                if (!GojoPlayerState.spend(player, 22)) return;
                Vec3 center = player.position().add(player.getLookAngle().scale(4.0));
                AABB area = new AABB(center, center).inflate(4.5);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    Vec3 away = target.position().subtract(player.position()).normalize().scale(2.6);
                    target.push(away.x, 0.9, away.z);
                    target.hurt(player.damageSources().playerAttack(player), 8.0F);
                }
            }
            case "purple" -> {
                if (!GojoPlayerState.spend(player, 55)) return;
                Vec3 start = player.getEyePosition();
                Vec3 direction = player.getLookAngle().normalize();
                for (int step = 1; step <= 18; step++) {
                    Vec3 point = start.add(direction.scale(step * 1.5));
                    AABB area = new AABB(point, point).inflate(1.7);
                    for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                            entity -> entity != player && entity.isAlive())) {
                        target.hurt(player.damageSources().playerAttack(player), 24.0F);
                        target.push(direction.x * 1.8, direction.y * 1.8 + 0.25, direction.z * 1.8);
                    }
                    BlockPos block = BlockPos.containing(point);
                    if (!player.level().getBlockState(block).isAir() && player.level().getBlockState(block).getDestroySpeed(player.level(), block) >= 0) {
                        player.level().destroyBlock(block, false, player);
                    }
                }
            }
            case "domain" -> {
                if (!GojoPlayerState.spend(player, 75)) return;
                AABB area = player.getBoundingBox().inflate(12.0);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.BLINDNESS, 60, 0));
                }
            }
            case "dash" -> {
                if (!GojoPlayerState.spend(player, 8)) return;
                Vec3 motion = player.getLookAngle().normalize().scale(2.2);
                player.setDeltaMovement(motion.x, Math.max(0.15, motion.y), motion.z);
                player.hurtMarked = true;
            }
            default -> GojoMod.LOGGER.warn("Rejected unknown Gojo action: {}", action);
        }
    }
}
