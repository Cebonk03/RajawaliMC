// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.ComponentUtils;
import java.util.Iterator;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.chat.Component;
import java.util.function.Function;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.commands.arguments.ComponentArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class TitleCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("title").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.literal("clear").executes(commandContext -> clearTitle(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets")))).then(Commands.literal("reset").executes(context1 -> resetTitle(context1.getSource(), EntityArgument.getPlayers(context1, "targets")))).then(Commands.literal("title").then(Commands.argument("title", (ArgumentType<Object>)ComponentArgument.textComponent(context)).executes(context1 -> showTitle(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "title", (Function<Component, Packet<?>>)ClientboundSetTitleTextPacket::new)))).then(Commands.literal("subtitle").then(Commands.argument("title", (ArgumentType<Object>)ComponentArgument.textComponent(context)).executes(context1 -> showTitle(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "subtitle", (Function<Component, Packet<?>>)ClientboundSetSubtitleTextPacket::new)))).then(Commands.literal("actionbar").then(Commands.argument("title", (ArgumentType<Object>)ComponentArgument.textComponent(context)).executes(context1 -> showTitle(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ComponentArgument.getRawComponent(context1, "title"), "actionbar", (Function<Component, Packet<?>>)ClientboundSetActionBarTextPacket::new)))).then(Commands.literal("times").then(Commands.argument("fadeIn", (ArgumentType<Object>)TimeArgument.time()).then(Commands.argument("stay", (ArgumentType<Object>)TimeArgument.time()).then(Commands.argument("fadeOut", (ArgumentType<Object>)TimeArgument.time()).executes(context1 -> setTimes(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), IntegerArgumentType.getInteger(context1, "fadeIn"), IntegerArgumentType.getInteger(context1, "stay"), IntegerArgumentType.getInteger(context1, "fadeOut")))))))));
    }
    
    private static int clearTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets) {
        final ClientboundClearTitlesPacket clientboundClearTitlesPacket = new ClientboundClearTitlesPacket(false);
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(clientboundClearTitlesPacket);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.cleared.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.title.cleared.multiple", targets.size()), true);
        }
        return targets.size();
    }
    
    private static int resetTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets) {
        final ClientboundClearTitlesPacket clientboundClearTitlesPacket = new ClientboundClearTitlesPacket(true);
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(clientboundClearTitlesPacket);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.reset.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.title.reset.multiple", targets.size()), true);
        }
        return targets.size();
    }
    
    private static int showTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Component title, final String titleType, final Function<Component, Packet<?>> packetGetter) throws CommandSyntaxException {
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(packetGetter.apply(ComponentUtils.updateForEntity(source, title, serverPlayer, 0)));
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.show." + titleType + ".single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.title.show." + titleType + ".multiple", targets.size()), true);
        }
        return targets.size();
    }
    
    private static int setTimes(final CommandSourceStack source, final Collection<ServerPlayer> target, final int fade, final int stay, final int fadeOut) {
        final ClientboundSetTitlesAnimationPacket clientboundSetTitlesAnimationPacket = new ClientboundSetTitlesAnimationPacket(fade, stay, fadeOut);
        for (final ServerPlayer serverPlayer : target) {
            serverPlayer.connection.send(clientboundSetTitlesAnimationPacket);
        }
        if (target.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.title.times.single", target.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.title.times.multiple", target.size()), true);
        }
        return target.size();
    }
}
