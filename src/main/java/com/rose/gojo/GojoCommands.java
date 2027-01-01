package com.rose.gojo;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID)
public final class GojoCommands {
    private GojoCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("gojo")
                .then(Commands.literal("awaken").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    player.getPersistentData().putBoolean("GojoAwakened", true);
                    player.getPersistentData().putBoolean("GojoBlindfold", true);
                    GojoNetwork.sync(player);
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Six Eyes awakened. Gojo's hair and blindfold are now visible."), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("restore").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    player.getPersistentData().putBoolean("GojoAwakened", false);
                    GojoNetwork.sync(player);
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Gojo appearance disabled."), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("blindfold").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    boolean next = !player.getPersistentData().getBoolean("GojoBlindfold");
                    player.getPersistentData().putBoolean("GojoBlindfold", next);
                    GojoNetwork.sync(player);
                    context.getSource().sendSuccess(() -> Component.literal(
                            next ? "Blindfold on." : "Blindfold off; Six Eyes shades active."), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("shades").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    player.getPersistentData().putBoolean("GojoBlindfold", false);
                    GojoNetwork.sync(player);
                    context.getSource().sendSuccess(() -> Component.literal("Six Eyes sunglasses equipped."), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("dummy").requires(source -> source.hasPermission(2)).executes(context -> {
                    var source = context.getSource();
                    ArmorStand dummy = EntityType.ARMOR_STAND.create(source.getLevel());
                    if (dummy == null) return 0;
                    dummy.moveTo(source.getPosition().x, source.getPosition().y,
                            source.getPosition().z, source.getRotation().y, 0.0F);
                    dummy.setCustomName(Component.literal("Gojo Training Dummy"));
                    dummy.setCustomNameVisible(true);
                    dummy.setShowArms(true);
                    dummy.setNoBasePlate(true);
                    source.getLevel().addFreshEntity(dummy);
                    source.sendSuccess(() -> Component.literal("Training dummy spawned."), false);
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
