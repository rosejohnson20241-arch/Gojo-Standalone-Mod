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
    public static void encode(GojoActionPacket packet, FriendlyByteBuf buffer) { buffer.writeUtf(packet.action, 24); }
    public static GojoActionPacket decode(FriendlyByteBuf buffer) { return new GojoActionPacket(buffer.readUtf(24)); }

    public static void handle(GojoActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) context.enqueueWork(() -> execute(player, packet.action));
        context.setPacketHandled(true);
    }

    private static void execute(ServerPlayer player, String action) {
        switch (action) {
            case "infinity" -> {
                boolean next = !GojoPlayerState.infinityActive(player);
                if (next && GojoPlayerState.energy(player) <= 0) return;
                GojoPlayerState.setInfinity(player, next);
                if (next) GojoNetwork.vfx(player, "infinity");
                GojoNetwork.sync(player);
            }
            case "blue" -> {
                if (!GojoPlayerState.ready(player, action) || !GojoPlayerState.spend(player, GojoConfig.BLUE_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.BLUE_COOLDOWN_TICKS.get());
                GojoNetwork.vfx(player, "blue");
                Vec3 center = player.position().add(player.getLookAngle().scale(5.0));
                AABB area = new AABB(center, center).inflate(6.0);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    Vec3 pull = center.subtract(target.position()).normalize().scale(1.35);
                    target.push(pull.x, pull.y + 0.15, pull.z);
                    target.hurtMarked = true;
                }
            }
            case "red" -> {
                if (!GojoPlayerState.ready(player, action) || !GojoPlayerState.spend(player, GojoConfig.RED_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.RED_COOLDOWN_TICKS.get());
                GojoNetwork.vfx(player, "red");
                Vec3 center = player.position().add(player.getLookAngle().scale(4.0));
                AABB area = new AABB(center, center).inflate(4.5);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    Vec3 away = target.position().subtract(center).normalize().scale(2.6);
                    target.push(away.x, 0.9, away.z);
                    target.hurt(player.damageSources().playerAttack(player), GojoConfig.RED_DAMAGE.get().floatValue());
                    target.hurtMarked = true;
                }
            }
            case "purple" -> {
                if (!GojoPlayerState.ready(player, action) || !GojoPlayerState.spend(player, GojoConfig.PURPLE_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.PURPLE_COOLDOWN_TICKS.get());
                player.getPersistentData().putInt("GojoPurpleCharge", 36);
                GojoNetwork.vfx(player, "purple_charge");
            }
            case "domain" -> {
                if (!GojoPlayerState.ready(player, action) || !GojoPlayerState.spend(player, GojoConfig.DOMAIN_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.DOMAIN_COOLDOWN_TICKS.get());
                GojoNetwork.vfx(player, "domain");
                AABB area = player.getBoundingBox().inflate(12.0);
                for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity != player && entity.isAlive())) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.BLINDNESS, 80, 0));
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.WEAKNESS, 100, 1));
                }
            }
            case "dash" -> {
                if (!GojoPlayerState.ready(player, action) || !GojoPlayerState.spend(player, GojoConfig.DASH_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.DASH_COOLDOWN_TICKS.get());
                GojoNetwork.vfx(player, "dash");
                Vec3 motion = player.getLookAngle().normalize().scale(2.2);
                player.setDeltaMovement(motion.x, Math.max(0.15, motion.y), motion.z);
                player.hurtMarked = true;
            }
            case "step" -> {
                if (!GojoPlayerState.ready(player, action)) return;
                Vec3 look = player.getLookAngle().normalize();
                Vec3 destination = null;
                for (int distance = 7; distance >= 2; distance--) {
                    Vec3 candidate = player.position().add(look.scale(distance));
                    AABB moved = player.getBoundingBox().move(candidate.subtract(player.position()));
                    if (player.level().noCollision(player, moved)) {
                        destination = candidate;
                        break;
                    }
                }
                if (destination == null || !GojoPlayerState.spend(player, GojoConfig.STEP_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.STEP_COOLDOWN_TICKS.get());
                GojoNetwork.vfx(player, "step");
                player.teleportTo(destination.x, destination.y, destination.z);
                player.fallDistance = 0;
            }
            case "airhang" -> {
                if (!GojoPlayerState.ready(player, action)
                        || !GojoPlayerState.spend(player, GojoConfig.AIRHANG_COST.get())) return;
                GojoPlayerState.cooldown(player, action, GojoConfig.AIRHANG_COOLDOWN_TICKS.get());
                GojoPlayerState.startAirHang(player, 45);
                GojoNetwork.vfx(player, "airhang");
                player.setDeltaMovement(0, 0, 0);
                player.hurtMarked = true;
            }
            default -> GojoMod.LOGGER.warn("Rejected unknown Gojo action: {}", action);
        }
        GojoNetwork.sync(player);
    }

    public static void releasePurple(ServerPlayer player) {
        GojoNetwork.vfx(player, "purple");
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        // A target can overlap several adjacent beam samples. Track UUIDs so the
        // beam deals one hit per target instead of multiplying damage by overlap.
        java.util.Set<java.util.UUID> hitTargets = new java.util.HashSet<>();
        for (int step = 1; step <= 28; step++) {
            Vec3 point = start.add(direction.scale(step * 1.25));
            AABB area = new AABB(point, point).inflate(2.1);
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != player && entity.isAlive() && !hitTargets.contains(entity.getUUID()))) {
                hitTargets.add(target.getUUID());
                target.hurt(player.damageSources().playerAttack(player), GojoConfig.PURPLE_DAMAGE.get().floatValue());
                target.push(direction.x * 2.1, direction.y * 2.1 + 0.3, direction.z * 2.1);
                target.hurtMarked = true;
            }
            if (GojoConfig.PURPLE_BLOCK_DESTRUCTION.get()) {
                Vec3 side = direction.cross(new Vec3(0, 1, 0));
                if (side.lengthSqr() < 0.001) side = direction.cross(new Vec3(1, 0, 0));
                side = side.normalize();
                Vec3 up = direction.cross(side).normalize();
                for (int lateral = -1; lateral <= 1; lateral++) {
                    for (int vertical = -1; vertical <= 1; vertical++) {
                        BlockPos block = BlockPos.containing(point.add(side.scale(lateral)).add(up.scale(vertical)));
                        var state = player.level().getBlockState(block);
                        if (!state.isAir() && state.getDestroySpeed(player.level(), block) >= 0
                                && !state.is(net.minecraft.world.level.block.Blocks.BEDROCK)
                                && !state.is(net.minecraft.world.level.block.Blocks.END_PORTAL)
                                && !state.is(net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME)
                                && !state.hasBlockEntity()) {
                            player.level().destroyBlock(block, false, player);
                        }
                    }
                }
            }
        }
        GojoNetwork.sync(player);
    }
}
