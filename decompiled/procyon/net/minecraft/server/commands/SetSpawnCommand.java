// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import com.destroystokyo.paper.event.player.PlayerSetSpawnEvent;
import net.minecraft.world.level.storage.LevelData;
import java.util.ArrayList;
import net.minecraft.util.Mth;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SetSpawnCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("spawnpoint").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(context -> setSpawn(context.getSource(), Collections.singleton(context.getSource().getPlayerOrException()), BlockPos.containing(context.getSource().getPosition()), WorldCoordinates.ZERO_ROTATION)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(context -> setSpawn(context.getSource(), EntityArgument.getPlayers(context, "targets"), BlockPos.containing(context.getSource().getPosition()), WorldCoordinates.ZERO_ROTATION)).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> setSpawn(context.getSource(), EntityArgument.getPlayers(context, "targets"), BlockPosArgument.getSpawnablePos(context, "pos"), WorldCoordinates.ZERO_ROTATION)).then(Commands.argument("rotation", (ArgumentType<Object>)RotationArgument.rotation()).executes(context -> setSpawn(context.getSource(), EntityArgument.getPlayers(context, "targets"), BlockPosArgument.getSpawnablePos(context, "pos"), RotationArgument.getRotation(context, "rotation")))))));
    }
    
    private static int setSpawn(final CommandSourceStack source, final Collection<ServerPlayer> targets, final BlockPos pos, final Coordinates rotationSupplier) {
        final ResourceKey<Level> resourceKey = source.getLevel().dimension();
        final Vec2 rotation = rotationSupplier.getRotation(source);
        final float f = Mth.wrapDegrees(rotation.y);
        final float f2 = Mth.clamp(rotation.x, -90.0f, 90.0f);
        final Collection<ServerPlayer> actualTargets = new ArrayList<ServerPlayer>();
        for (final ServerPlayer serverPlayer : targets) {
            if (serverPlayer.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(resourceKey, pos, f, f2), true), false, PlayerSetSpawnEvent.Cause.COMMAND)) {
                actualTargets.add(serverPlayer);
            }
        }
        if (actualTargets.isEmpty()) {
            return 0;
        }
        final String string = resourceKey.identifier().toString();
        if (actualTargets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.spawnpoint.success.single", pos.getX(), pos.getY(), pos.getZ(), f, f1, string, actualTargets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.spawnpoint.success.multiple", pos.getX(), pos.getY(), pos.getZ(), f, f1, string, actualTargets.size()), true);
        }
        return actualTargets.size();
    }
}
