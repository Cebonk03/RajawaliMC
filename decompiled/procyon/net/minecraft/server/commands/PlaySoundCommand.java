// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import java.util.ArrayList;
import net.minecraft.util.Mth;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.sounds.SoundSource;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.synchronization.SuggestionProviders;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class PlaySoundCommand
{
    private static final SimpleCommandExceptionType ERROR_TOO_FAR;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final RequiredArgumentBuilder<CommandSourceStack, Identifier> requiredArgumentBuilder = Commands.argument("sound", (ArgumentType<Object>)IdentifierArgument.id()).suggests(SuggestionProviders.cast(SuggestionProviders.AVAILABLE_SOUNDS)).executes(context -> playSound(context.getSource(), getCallingPlayerAsCollection(context.getSource().getPlayer()), IdentifierArgument.getId(context, "sound"), SoundSource.MASTER, context.getSource().getPosition(), 1.0f, 1.0f, 0.0f));
        for (final SoundSource soundSource : SoundSource.values()) {
            requiredArgumentBuilder.then((ArgumentBuilder<CommandSourceStack, ?>)source(soundSource));
        }
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("playsound").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(requiredArgumentBuilder));
    }
    
    private static LiteralArgumentBuilder<CommandSourceStack> source(final SoundSource source) {
        return (LiteralArgumentBuilder)Commands.literal(source.getName()).executes(context -> playSound(context.getSource(), getCallingPlayerAsCollection(context.getSource().getPlayer()), IdentifierArgument.getId(context, "sound"), source, context.getSource().getPosition(), 1.0f, 1.0f, 0.0f)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(context -> playSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, context.getSource().getPosition(), 1.0f, 1.0f, 0.0f)).then(Commands.argument("pos", (ArgumentType<Object>)Vec3Argument.vec3()).executes(context -> playSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), 1.0f, 1.0f, 0.0f)).then(Commands.argument("volume", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f)).executes(context -> playSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class), 1.0f, 0.0f)).then(Commands.argument("pitch", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f, 2.0f)).executes(context -> playSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class), context.getArgument("pitch", Float.class), 0.0f)).then(Commands.argument("minVolume", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f, 1.0f)).executes(context -> playSound(context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class), context.getArgument("pitch", Float.class), context.getArgument("minVolume", Float.class))))))));
    }
    
    private static Collection<ServerPlayer> getCallingPlayerAsCollection(final ServerPlayer player) {
        return (player != null) ? List.of(player) : List.of();
    }
    
    private static int playSound(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Identifier sound, final SoundSource soundSource, final Vec3 pos, final float volume, final float pitch, final float minVolume) throws CommandSyntaxException {
        final Holder<SoundEvent> holder = Holder.direct(SoundEvent.createVariableRangeEvent(sound));
        final double d = Mth.square(holder.value().getRange(volume));
        final ServerLevel level = source.getLevel();
        final long randomLong = level.getRandom().nextLong();
        final List<ServerPlayer> list = new ArrayList<ServerPlayer>();
        for (final ServerPlayer serverPlayer : targets) {
            if (serverPlayer.level() == level) {
                final double d2 = pos.x - serverPlayer.getX();
                final double d3 = pos.y - serverPlayer.getY();
                final double d4 = pos.z - serverPlayer.getZ();
                final double d5 = d2 * d2 + d3 * d3 + d4 * d4;
                Vec3 vec3 = pos;
                float f = volume;
                if (d5 > d) {
                    if (minVolume <= 0.0f) {
                        continue;
                    }
                    final double squareRoot = Math.sqrt(d5);
                    vec3 = new Vec3(serverPlayer.getX() + d2 / squareRoot * 2.0, serverPlayer.getY() + d3 / squareRoot * 2.0, serverPlayer.getZ() + d4 / squareRoot * 2.0);
                    f = minVolume;
                }
                serverPlayer.connection.send(new ClientboundSoundPacket(holder, soundSource, vec3.x(), vec3.y(), vec3.z(), f, pitch, randomLong));
                list.add(serverPlayer);
            }
        }
        final int size = list.size();
        if (size == 0) {
            throw PlaySoundCommand.ERROR_TOO_FAR.create();
        }
        if (size == 1) {
            source.sendSuccess(() -> Component.translatable("commands.playsound.success.single", Component.translationArg(sound), list.getFirst().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.playsound.success.multiple", Component.translationArg(sound), size), true);
        }
        return size;
    }
    
    static {
        ERROR_TOO_FAR = new SimpleCommandExceptionType(Component.translatable("commands.playsound.failed"));
    }
}
