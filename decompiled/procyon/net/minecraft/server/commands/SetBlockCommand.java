// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelReader;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class SetBlockCommand
{
    private static final SimpleCommandExceptionType ERROR_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        final Predicate<BlockInWorld> predicate = block -> block.getLevel().isEmptyBlock(block.getPos());
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("setblock").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("block", (ArgumentType<Object>)BlockStateArgument.block(buildContext)).executes(context -> setBlock(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), BlockStateArgument.getBlock(context, "block"), Mode.REPLACE, null, false)).then(Commands.literal("destroy").executes(context -> setBlock(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), BlockStateArgument.getBlock(context, "block"), Mode.DESTROY, null, false))).then(Commands.literal("keep").executes(commandContext -> setBlock(commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), BlockStateArgument.getBlock(commandContext, "block"), Mode.REPLACE, predicate, false))).then(Commands.literal("replace").executes(context -> setBlock(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), BlockStateArgument.getBlock(context, "block"), Mode.REPLACE, null, false))).then(Commands.literal("strict").executes(context -> setBlock(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), BlockStateArgument.getBlock(context, "block"), Mode.REPLACE, null, true))))));
    }
    
    private static int setBlock(final CommandSourceStack source, final BlockPos pos, final BlockInput block, final Mode mode, final Predicate<BlockInWorld> filter, final boolean strict) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        if (level.isDebug()) {
            throw SetBlockCommand.ERROR_FAILED.create();
        }
        if (filter != null && !filter.test(new BlockInWorld(level, pos, true))) {
            throw SetBlockCommand.ERROR_FAILED.create();
        }
        boolean flag;
        if (mode == Mode.DESTROY) {
            level.destroyBlock(pos, true);
            flag = (!block.getState().isAir() || !level.getBlockState(pos).isAir());
        }
        else {
            flag = true;
        }
        final BlockState blockState = level.getBlockState(pos);
        if (flag && !block.place(level, pos, 0x2 | (strict ? 816 : 256))) {
            throw SetBlockCommand.ERROR_FAILED.create();
        }
        if (!strict) {
            level.updateNeighboursOnBlockSet(pos, blockState);
        }
        source.sendSuccess(() -> Component.translatable("commands.setblock.success", pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }
    
    static {
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.setblock.failed"));
    }
    
    public enum Mode
    {
        REPLACE, 
        DESTROY;
    }
}
