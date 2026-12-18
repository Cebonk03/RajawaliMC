// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.phys.Vec2;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SetWorldSpawnCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("setworldspawn").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(context -> setSpawn(context.getSource(), BlockPos.containing(context.getSource().getPosition()), WorldCoordinates.ZERO_ROTATION)).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> setSpawn(context.getSource(), BlockPosArgument.getSpawnablePos(context, "pos"), WorldCoordinates.ZERO_ROTATION)).then(Commands.argument("rotation", (ArgumentType<Object>)RotationArgument.rotation()).executes(context -> setSpawn(context.getSource(), BlockPosArgument.getSpawnablePos(context, "pos"), RotationArgument.getRotation(context, "rotation"))))));
    }
    
    private static int setSpawn(final CommandSourceStack source, final BlockPos pos, final Coordinates rotationSupplier) {
        final ServerLevel level = source.getLevel();
        final Vec2 rotation = rotationSupplier.getRotation(source);
        final float f = rotation.y;
        final float f2 = rotation.x;
        final LevelData.RespawnData respawnData = LevelData.RespawnData.of(level.dimension(), pos, f, f2);
        level.setRespawnData(respawnData);
        source.sendSuccess(() -> Component.translatable("commands.setworldspawn.success", pos.getX(), pos.getY(), pos.getZ(), respawnData.yaw(), respawnData.pitch(), level.dimension().identifier().toString()), true);
        return 1;
    }
}
