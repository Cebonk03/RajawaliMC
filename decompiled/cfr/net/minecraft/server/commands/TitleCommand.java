/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class TitleCommand {
    private static transient /* synthetic */ String jpOukapIad = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("title").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("clear").executes(commandContext -> TitleCommand.clearTitle((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"))))).then(Commands.literal("reset").executes(context1 -> TitleCommand.resetTitle((CommandSourceStack)context1.getSource(), EntityArgument.getPlayers(context1, "targets"))))).then(Commands.literal("title").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("title", ComponentArgument.textComponent(context)).executes(context1 -> TitleCommand.showTitle((CommandSourceStack)context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "title", ClientboundSetTitleTextPacket::new))))).then(Commands.literal("subtitle").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("title", ComponentArgument.textComponent(context)).executes(context1 -> TitleCommand.showTitle((CommandSourceStack)context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "subtitle", ClientboundSetSubtitleTextPacket::new))))).then(Commands.literal("actionbar").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("title", ComponentArgument.textComponent(context)).executes(context1 -> TitleCommand.showTitle((CommandSourceStack)context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "actionbar", ClientboundSetActionBarTextPacket::new))))).then(Commands.literal("times").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("fadeIn", TimeArgument.time()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("stay", TimeArgument.time()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("fadeOut", TimeArgument.time()).executes(context1 -> TitleCommand.setTimes((CommandSourceStack)context1.getSource(), EntityArgument.getPlayers(context1, "targets"), IntegerArgumentType.getInteger(context1, "fadeIn"), IntegerArgumentType.getInteger(context1, "stay"), IntegerArgumentType.getInteger(context1, "fadeOut")))))))));
    }

    private static int clearTitle(CommandSourceStack source, Collection<ServerPlayer> targets) {
        ClientboundClearTitlesPacket clientboundClearTitlesPacket = new ClientboundClearTitlesPacket(false);
        for (ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(clientboundClearTitlesPacket);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.cleared.single", ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.title.cleared.multiple", targets.size()), true);
        }
        return targets.size();
    }

    private static int resetTitle(CommandSourceStack source, Collection<ServerPlayer> targets) {
        ClientboundClearTitlesPacket clientboundClearTitlesPacket = new ClientboundClearTitlesPacket(true);
        for (ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(clientboundClearTitlesPacket);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.reset.single", ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.title.reset.multiple", targets.size()), true);
        }
        return targets.size();
    }

    private static int showTitle(CommandSourceStack source, Collection<ServerPlayer> targets, Component title, String titleType, Function<Component, Packet<?>> packetGetter) throws CommandSyntaxException {
        for (ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(packetGetter.apply(ComponentUtils.updateForEntity(source, title, (Entity)serverPlayer, 0)));
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.show." + titleType + ".single", ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.title.show." + titleType + ".multiple", targets.size()), true);
        }
        return targets.size();
    }

    private static int setTimes(CommandSourceStack source, Collection<ServerPlayer> target, int fade, int stay, int fadeOut) {
        ClientboundSetTitlesAnimationPacket clientboundSetTitlesAnimationPacket = new ClientboundSetTitlesAnimationPacket(fade, stay, fadeOut);
        for (ServerPlayer serverPlayer : target) {
            serverPlayer.connection.send(clientboundSetTitlesAnimationPacket);
        }
        if (target.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.times.single", ((ServerPlayer)target.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.title.times.multiple", target.size()), true);
        }
        return target.size();
    }
}

