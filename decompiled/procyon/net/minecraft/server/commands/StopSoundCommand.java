// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.commands.arguments.selector.EntitySelector;
import java.util.function.Predicate;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class StopSoundCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final RequiredArgumentBuilder<CommandSourceStack, EntitySelector> requiredArgumentBuilder = (RequiredArgumentBuilder<CommandSourceStack, EntitySelector>)Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(context -> stopSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), null, null)).then(Commands.literal("*").then(Commands.argument("sound", (ArgumentType<Object>)IdentifierArgument.id()).suggests(SuggestionProviders.cast(SuggestionProviders.AVAILABLE_SOUNDS)).executes(context -> stopSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), null, IdentifierArgument.getId(context, "sound")))));
        for (final SoundSource soundSource : SoundSource.values()) {
            requiredArgumentBuilder.then(Commands.literal(soundSource.getName()).executes(context -> stopSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), soundSource, null)).then(Commands.argument("sound", (ArgumentType<Object>)IdentifierArgument.id()).suggests(SuggestionProviders.cast(SuggestionProviders.AVAILABLE_SOUNDS)).executes(context -> stopSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), soundSource, IdentifierArgument.getId(context, "sound")))));
        }
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("stopsound").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(requiredArgumentBuilder));
    }
    
    private static int stopSound(final CommandSourceStack source, final Collection<ServerPlayer> targets, final SoundSource soundSource, final Identifier sound) {
        final ClientboundStopSoundPacket clientboundStopSoundPacket = new ClientboundStopSoundPacket(sound, soundSource);
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(clientboundStopSoundPacket);
        }
        if (soundSource != null) {
            if (sound != null) {
                source.sendSuccess(() -> Component.translatable("commands.stopsound.success.source.sound", Component.translationArg(sound), soundSource.getName()), true);
            }
            else {
                source.sendSuccess(() -> Component.translatable("commands.stopsound.success.source.any", soundSource.getName()), true);
            }
        }
        else if (sound != null) {
            source.sendSuccess(() -> Component.translatable("commands.stopsound.success.sourceless.sound", Component.translationArg(sound)), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.stopsound.success.sourceless.any"), true);
        }
        return targets.size();
    }
}
