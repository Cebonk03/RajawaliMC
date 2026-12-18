/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class PlaySoundCommand {
    private static final SimpleCommandExceptionType ERROR_TOO_FAR = new SimpleCommandExceptionType(Component.translatable("commands.playsound.failed"));
    private static transient /* synthetic */ String ebZLbZNMVx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        RequiredArgumentBuilder requiredArgumentBuilder = (RequiredArgumentBuilder)Commands.argument("sound", IdentifierArgument.id()).suggests(SuggestionProviders.cast(SuggestionProviders.AVAILABLE_SOUNDS)).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), PlaySoundCommand.getCallingPlayerAsCollection(((CommandSourceStack)context.getSource()).getPlayer()), IdentifierArgument.getId(context, "sound"), SoundSource.MASTER, ((CommandSourceStack)context.getSource()).getPosition(), 1.0f, 1.0f, 0.0f));
        for (SoundSource soundSource : SoundSource.values()) {
            requiredArgumentBuilder.then(PlaySoundCommand.source(soundSource));
        }
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("playsound").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(requiredArgumentBuilder));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> source(SoundSource source) {
        return (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(source.getName()).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), PlaySoundCommand.getCallingPlayerAsCollection(((CommandSourceStack)context.getSource()).getPlayer()), IdentifierArgument.getId(context, "sound"), source, ((CommandSourceStack)context.getSource()).getPosition(), 1.0f, 1.0f, 0.0f))).then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, ((CommandSourceStack)context.getSource()).getPosition(), 1.0f, 1.0f, 0.0f))).then(((RequiredArgumentBuilder)Commands.argument("pos", Vec3Argument.vec3()).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), 1.0f, 1.0f, 0.0f))).then(((RequiredArgumentBuilder)Commands.argument("volume", FloatArgumentType.floatArg(0.0f)).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class).floatValue(), 1.0f, 0.0f))).then(((RequiredArgumentBuilder)Commands.argument("pitch", FloatArgumentType.floatArg(0.0f, 2.0f)).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class).floatValue(), context.getArgument("pitch", Float.class).floatValue(), 0.0f))).then(Commands.argument("minVolume", FloatArgumentType.floatArg(0.0f, 1.0f)).executes(context -> PlaySoundCommand.playSound((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), IdentifierArgument.getId(context, "sound"), source, Vec3Argument.getVec3(context, "pos"), context.getArgument("volume", Float.class).floatValue(), context.getArgument("pitch", Float.class).floatValue(), context.getArgument("minVolume", Float.class).floatValue())))))));
    }

    private static Collection<ServerPlayer> getCallingPlayerAsCollection(@Nullable ServerPlayer player) {
        return player != null ? List.of(player) : List.of();
    }

    private static int playSound(CommandSourceStack source, Collection<ServerPlayer> targets, Identifier sound, SoundSource soundSource, Vec3 pos, float volume, float pitch, float minVolume) throws CommandSyntaxException {
        Holder<SoundEvent> holder = Holder.direct(SoundEvent.createVariableRangeEvent(sound));
        double d = Mth.square(holder.value().getRange(volume));
        ServerLevel level = source.getLevel();
        long randomLong = level.getRandom().nextLong();
        ArrayList<ServerPlayer> list = new ArrayList<ServerPlayer>();
        for (ServerPlayer serverPlayer : targets) {
            if (serverPlayer.level() != level) continue;
            double d1 = pos.x - serverPlayer.getX();
            double d2 = pos.y - serverPlayer.getY();
            double d3 = pos.z - serverPlayer.getZ();
            double d4 = d1 * d1 + d2 * d2 + d3 * d3;
            Vec3 vec3 = pos;
            float f = volume;
            if (d4 > d) {
                if (minVolume <= 0.0f) continue;
                double squareRoot = Math.sqrt(d4);
                vec3 = new Vec3(serverPlayer.getX() + d1 / squareRoot * 2.0, serverPlayer.getY() + d2 / squareRoot * 2.0, serverPlayer.getZ() + d3 / squareRoot * 2.0);
                f = minVolume;
            }
            serverPlayer.connection.send(new ClientboundSoundPacket(holder, soundSource, vec3.x(), vec3.y(), vec3.z(), f, pitch, randomLong));
            list.add(serverPlayer);
        }
        int size = list.size();
        if (size == 0) {
            throw ERROR_TOO_FAR.create();
        }
        if (size == 1) {
            source.sendSuccess(() -> Component.translatable("commands.playsound.success.single", Component.translationArg(sound), ((ServerPlayer)list.getFirst()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.playsound.success.multiple", Component.translationArg(sound), size), true);
        }
        return size;
    }
}

