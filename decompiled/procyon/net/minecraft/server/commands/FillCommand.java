// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.nbt.CompoundTag;
import java.util.Collections;
import net.minecraft.world.level.block.Blocks;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelReader;
import com.google.common.collect.Lists;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.arguments.blocks.BlockInput;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;

public class FillCommand
{
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE;
    static final BlockInput HOLLOW_CORE;
    private static final SimpleCommandExceptionType ERROR_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("fill").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("from", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("to", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(((ArgumentBuilder<CommandSourceStack, ArgumentBuilder<CommandSourceStack, ?>>)wrapWithMode(buildContext, (ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("block", (ArgumentType<Object>)BlockStateArgument.block(buildContext)), input -> BlockPosArgument.getLoadedBlockPos(input, "from"), context -> BlockPosArgument.getLoadedBlockPos(context, "to"), input -> BlockStateArgument.getBlock(input, "block"), context -> null).then(Commands.literal("replace").executes(commandContext -> fillBlocks(commandContext.getSource(), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(commandContext, "from"), BlockPosArgument.getLoadedBlockPos(commandContext, "to")), BlockStateArgument.getBlock(commandContext, "block"), Mode.REPLACE, null, false)).then(wrapWithMode(buildContext, (ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("filter", (ArgumentType<Object>)BlockPredicateArgument.blockPredicate(buildContext)), input -> BlockPosArgument.getLoadedBlockPos(input, "from"), context -> BlockPosArgument.getLoadedBlockPos(context, "to"), input -> BlockStateArgument.getBlock(input, "block"), context -> BlockPredicateArgument.getBlockPredicate(context, "filter"))))).then(Commands.literal("keep").executes(commandContext -> fillBlocks(commandContext.getSource(), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(commandContext, "from"), BlockPosArgument.getLoadedBlockPos(commandContext, "to")), BlockStateArgument.getBlock(commandContext, "block"), Mode.REPLACE, blockInWorld -> blockInWorld.getLevel().isEmptyBlock(blockInWorld.getPos()), false)))))));
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> wrapWithMode(final CommandBuildContext buildContext, final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, final InCommandFunction<CommandContext<CommandSourceStack>, BlockPos> from, final InCommandFunction<CommandContext<CommandSourceStack>, BlockPos> to, final InCommandFunction<CommandContext<CommandSourceStack>, BlockInput> block, final NullableCommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> filter) {
        return ((ArgumentBuilder<CommandSourceStack, ArgumentBuilder<Object, ArgumentBuilder<Object, ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>>>>)argumentBuilder.executes(commandContext -> fillBlocks(commandContext.getSource(), BoundingBox.fromCorners(from.apply(commandContext), to.apply(commandContext)), block.apply(commandContext), Mode.REPLACE, filter.apply(commandContext), false))).then(Commands.literal("outline").executes(context -> fillBlocks(context.getSource(), BoundingBox.fromCorners(from.apply(context), to.apply(context)), block.apply(context), Mode.OUTLINE, filter.apply(context), false))).then(Commands.literal("hollow").executes(context -> fillBlocks(context.getSource(), BoundingBox.fromCorners(from.apply(context), to.apply(context)), block.apply(context), Mode.HOLLOW, filter.apply(context), false))).then(Commands.literal("destroy").executes(context -> fillBlocks(context.getSource(), BoundingBox.fromCorners(from.apply(context), to.apply(context)), block.apply(context), Mode.DESTROY, filter.apply(context), false))).then(Commands.literal("strict").executes(context -> fillBlocks(context.getSource(), BoundingBox.fromCorners(from.apply(context), to.apply(context)), block.apply(context), Mode.REPLACE, filter.apply(context), true)));
    }
    
    private static int fillBlocks(final CommandSourceStack source, final BoundingBox box, final BlockInput block, final Mode mode, final Predicate<BlockInWorld> filter, final boolean strict) throws CommandSyntaxException {
        final int i = box.getXSpan() * box.getYSpan() * box.getZSpan();
        final int i2 = source.getLevel().getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS);
        if (i > i2) {
            throw FillCommand.ERROR_AREA_TOO_LARGE.create(i2, i);
        }
        record UpdatedPosition(BlockPos pos, BlockState oldState) {}
        final List<UpdatedPosition> list = (List<UpdatedPosition>)Lists.newArrayList();
        final ServerLevel level = source.getLevel();
        if (level.isDebug()) {
            throw FillCommand.ERROR_FAILED.create();
        }
        int i3 = 0;
        for (final BlockPos blockPos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (filter == null || filter.test(new BlockInWorld(level, blockPos, true))) {
                final BlockState blockState = level.getBlockState(blockPos);
                boolean flag = false;
                if (mode.affector.affect(level, blockPos)) {
                    flag = true;
                }
                final BlockInput blockInput = mode.filter.filter(box, blockPos, block, level);
                if (blockInput == null) {
                    if (!flag) {
                        continue;
                    }
                    ++i3;
                }
                else if (!blockInput.place(level, blockPos, 0x2 | (strict ? 816 : 256))) {
                    if (!flag) {
                        continue;
                    }
                    ++i3;
                }
                else {
                    if (!strict) {
                        list.add(new UpdatedPosition(blockPos.immutable(), blockState));
                    }
                    ++i3;
                }
            }
        }
        for (final UpdatedPosition updatedPosition : list) {
            level.updateNeighboursOnBlockSet(updatedPosition.pos, updatedPosition.oldState);
        }
        if (i3 == 0) {
            throw FillCommand.ERROR_FAILED.create();
        }
        final int i4 = i3;
        source.sendSuccess(() -> Component.translatable("commands.fill.success", i3), true);
        return i3;
    }
    
    static {
        ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((maxBlocks, specifiedBlocks) -> Component.translatableEscape("commands.fill.toobig", maxBlocks, specifiedBlocks));
        HOLLOW_CORE = new BlockInput(Blocks.AIR.defaultBlockState(), Collections.emptySet(), null);
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.fill.failed"));
    }
    
    @FunctionalInterface
    public interface Affector
    {
        public static final Affector NOOP = (level, pos) -> false;
        
        boolean affect(final ServerLevel p0, final BlockPos p1);
    }
    
    @FunctionalInterface
    public interface Filter
    {
        public static final Filter NOOP = (box, pos, block, level) -> block;
        
        BlockInput filter(final BoundingBox p0, final BlockPos p1, final BlockInput p2, final ServerLevel p3);
    }
    
    enum Mode
    {
        REPLACE(Affector.NOOP, Filter.NOOP), 
        OUTLINE(Affector.NOOP, (area, pos, newBlock, level) -> (pos.getX() != area.minX() && pos.getX() != area.maxX() && pos.getY() != area.minY() && pos.getY() != area.maxY() && pos.getZ() != area.minZ() && pos.getZ() != area.maxZ()) ? null : newBlock), 
        HOLLOW(Affector.NOOP, (area, pos, newBlock, level) -> (pos.getX() != area.minX() && pos.getX() != area.maxX() && pos.getY() != area.minY() && pos.getY() != area.maxY() && pos.getZ() != area.minZ() && pos.getZ() != area.maxZ()) ? FillCommand.HOLLOW_CORE : newBlock), 
        DESTROY((level, pos) -> level.destroyBlock(pos, true), Filter.NOOP);
        
        public final Filter filter;
        public final Affector affector;
        
        private Mode(final Affector affector, final Filter filter) {
            this.affector = affector;
            this.filter = filter;
        }
    }
    
    @FunctionalInterface
    interface NullableCommandFunction<T, R>
    {
        R apply(final T p0) throws CommandSyntaxException;
    }
}
