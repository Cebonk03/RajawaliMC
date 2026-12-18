// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.Message;
import java.util.Iterator;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Deque;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.TagValueInput;
import java.util.Collection;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.ProblemReporter;
import com.google.common.collect.Lists;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.BlockPos;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import java.util.function.Predicate;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import org.slf4j.Logger;

public class CloneCommands
{
    private static final Logger LOGGER;
    private static final SimpleCommandExceptionType ERROR_OVERLAP;
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE;
    private static final SimpleCommandExceptionType ERROR_FAILED;
    public static final Predicate<BlockInWorld> FILTER_AIR;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("clone").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(beginEndDestinationAndModeSuffix(context, input -> input.getSource().getLevel())).then(Commands.literal("from").then(Commands.argument("sourceDimension", (ArgumentType<Object>)DimensionArgument.dimension()).then(beginEndDestinationAndModeSuffix(context, context1 -> DimensionArgument.getDimension(context1, "sourceDimension"))))));
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> beginEndDestinationAndModeSuffix(final CommandBuildContext buildContext, final InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> levelGetter) {
        return Commands.argument("begin", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("end", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(destinationAndStrictSuffix(buildContext, levelGetter, input -> input.getSource().getLevel())).then(Commands.literal("to").then(Commands.argument("targetDimension", (ArgumentType<Object>)DimensionArgument.dimension()).then(destinationAndStrictSuffix(buildContext, levelGetter, context -> DimensionArgument.getDimension(context, "targetDimension"))))));
    }
    
    private static DimensionAndPosition getLoadedDimensionAndPosition(final CommandContext<CommandSourceStack> context, final ServerLevel level, final String name) throws CommandSyntaxException {
        final BlockPos loadedBlockPos = BlockPosArgument.getLoadedBlockPos(context, level, name);
        return new DimensionAndPosition(level, loadedBlockPos);
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> destinationAndStrictSuffix(final CommandBuildContext buildContext, final InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> sourceLevelGetter, final InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> destinationLevelGetter) {
        final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> inCommandFunction = (InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition>)(input -> getLoadedDimensionAndPosition(input, sourceLevelGetter.apply(input), "begin"));
        final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> inCommandFunction2 = (InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition>)(context -> getLoadedDimensionAndPosition(context, sourceLevelGetter.apply(context), "end"));
        final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> inCommandFunction3 = (InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition>)(context -> getLoadedDimensionAndPosition(context, destinationLevelGetter.apply(context), "destination"));
        return (ArgumentBuilder<CommandSourceStack, ?>)modeSuffix(buildContext, inCommandFunction, inCommandFunction2, inCommandFunction3, false, Commands.argument("destination", (ArgumentType<Object>)BlockPosArgument.blockPos())).then(modeSuffix(buildContext, inCommandFunction, inCommandFunction2, inCommandFunction3, true, (ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("strict")));
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> modeSuffix(final CommandBuildContext buildContext, final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> begin, final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> end, final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> destination, final boolean strict, final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder) {
        return ((ArgumentBuilder<CommandSourceStack, ArgumentBuilder<CommandSourceStack, ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>>>)argumentBuilder.executes(commandContext -> clone(commandContext.getSource(), begin.apply(commandContext), end.apply(commandContext), destination.apply(commandContext), blockInWorld -> 1, Mode.NORMAL, strict))).then(wrapWithCloneMode(begin, end, destination, input -> blockInWorld -> 1, strict, (ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("replace"))).then(wrapWithCloneMode(begin, end, destination, context -> CloneCommands.FILTER_AIR, strict, (ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("masked"))).then(Commands.literal("filtered").then(wrapWithCloneMode(begin, end, destination, context -> BlockPredicateArgument.getBlockPredicate(context, "filter"), strict, (ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("filter", (ArgumentType<Object>)BlockPredicateArgument.blockPredicate(buildContext)))));
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> wrapWithCloneMode(final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> begin, final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> end, final InCommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> destination, final InCommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> filter, final boolean strict, final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder) {
        return ((ArgumentBuilder<CommandSourceStack, ArgumentBuilder<Object, ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>>>)argumentBuilder.executes(commandContext -> clone(commandContext.getSource(), begin.apply(commandContext), end.apply(commandContext), destination.apply(commandContext), filter.apply(commandContext), Mode.NORMAL, strict))).then(Commands.literal("force").executes(context -> clone(context.getSource(), begin.apply(context), end.apply(context), destination.apply(context), filter.apply(context), Mode.FORCE, strict))).then(Commands.literal("move").executes(context -> clone(context.getSource(), begin.apply(context), end.apply(context), destination.apply(context), filter.apply(context), Mode.MOVE, strict))).then(Commands.literal("normal").executes(context -> clone(context.getSource(), begin.apply(context), end.apply(context), destination.apply(context), filter.apply(context), Mode.NORMAL, strict)));
    }
    
    private static int clone(final CommandSourceStack source, final DimensionAndPosition begin, final DimensionAndPosition end, final DimensionAndPosition destination, final Predicate<BlockInWorld> filter, final Mode mode, final boolean strict) throws CommandSyntaxException {
        final BlockPos blockPos = begin.position();
        final BlockPos blockPos2 = end.position();
        final BoundingBox boundingBox = BoundingBox.fromCorners(blockPos, blockPos2);
        final BlockPos blockPos3 = destination.position();
        final BlockPos blockPos4 = blockPos3.offset(boundingBox.getLength());
        final BoundingBox boundingBox2 = BoundingBox.fromCorners(blockPos3, blockPos4);
        final ServerLevel serverLevel = begin.dimension();
        final ServerLevel serverLevel2 = destination.dimension();
        if (!mode.canOverlap() && serverLevel == serverLevel2 && boundingBox2.intersects(boundingBox)) {
            throw CloneCommands.ERROR_OVERLAP.create();
        }
        final int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
        final int i2 = source.getLevel().getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS);
        if (i > i2) {
            throw CloneCommands.ERROR_AREA_TOO_LARGE.create(i2, i);
        }
        if (!serverLevel.hasChunksAt(blockPos, blockPos2) || !serverLevel2.hasChunksAt(blockPos3, blockPos4)) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
        if (serverLevel2.isDebug()) {
            throw CloneCommands.ERROR_FAILED.create();
        }
        final List<CloneBlockInfo> list = (List<CloneBlockInfo>)Lists.newArrayList();
        final List<CloneBlockInfo> list2 = (List<CloneBlockInfo>)Lists.newArrayList();
        final List<CloneBlockInfo> list3 = (List<CloneBlockInfo>)Lists.newArrayList();
        final Deque<BlockPos> list4 = (Deque<BlockPos>)Lists.newLinkedList();
        int i3 = 0;
        final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(CloneCommands.LOGGER);
        try {
            final BlockPos blockPos5 = new BlockPos(boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ());
            for (int z = boundingBox.minZ(); z <= boundingBox.maxZ(); ++z) {
                for (int y = boundingBox.minY(); y <= boundingBox.maxY(); ++y) {
                    for (int x = boundingBox.minX(); x <= boundingBox.maxX(); ++x) {
                        final BlockPos blockPos6 = new BlockPos(x, y, z);
                        final BlockPos blockPos7 = blockPos6.offset(blockPos5);
                        final BlockInWorld blockInWorld = new BlockInWorld(serverLevel, blockPos6, false);
                        final BlockState state = blockInWorld.getState();
                        if (filter.test(blockInWorld)) {
                            final BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos6);
                            if (blockEntity != null) {
                                final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector.forChild(blockEntity.problemPath()), source.registryAccess());
                                blockEntity.saveCustomOnly(tagValueOutput);
                                final CloneBlockEntityInfo cloneBlockEntityInfo = new CloneBlockEntityInfo(tagValueOutput.buildResult(), blockEntity.components());
                                list2.add(new CloneBlockInfo(blockPos7, state, cloneBlockEntityInfo, serverLevel2.getBlockState(blockPos7)));
                                list4.addLast(blockPos6);
                            }
                            else if (!state.isSolidRender() && !state.isCollisionShapeFullBlock(serverLevel, blockPos6)) {
                                list3.add(new CloneBlockInfo(blockPos7, state, null, serverLevel2.getBlockState(blockPos7)));
                                list4.addFirst(blockPos6);
                            }
                            else {
                                list.add(new CloneBlockInfo(blockPos7, state, null, serverLevel2.getBlockState(blockPos7)));
                                list4.addLast(blockPos6);
                            }
                        }
                    }
                }
            }
            int z = 0x2 | (strict ? 816 : 0);
            if (mode == Mode.MOVE) {
                for (final BlockPos blockPos8 : list4) {
                    serverLevel.setBlock(blockPos8, Blocks.BARRIER.defaultBlockState(), z | 0x330);
                }
                final int y = strict ? z : 3;
                for (final BlockPos blockPos6 : list4) {
                    serverLevel.setBlock(blockPos6, Blocks.AIR.defaultBlockState(), y);
                }
            }
            final List<CloneBlockInfo> list5 = (List<CloneBlockInfo>)Lists.newArrayList();
            list5.addAll(list);
            list5.addAll(list2);
            list5.addAll(list3);
            final List<CloneBlockInfo> list6 = Lists.reverse(list5);
            for (final CloneBlockInfo cloneBlockInfo : list6) {
                serverLevel2.setBlock(cloneBlockInfo.pos, Blocks.BARRIER.defaultBlockState(), z | 0x330);
            }
            for (final CloneBlockInfo cloneBlockInfo : list5) {
                if (serverLevel2.setBlock(cloneBlockInfo.pos, cloneBlockInfo.state, z)) {
                    ++i3;
                }
            }
            for (final CloneBlockInfo cloneBlockInfox : list2) {
                final BlockEntity blockEntity2 = serverLevel2.getBlockEntity(cloneBlockInfox.pos);
                if (cloneBlockInfox.blockEntityInfo != null && blockEntity2 != null) {
                    blockEntity2.loadCustomOnly(TagValueInput.create(scopedCollector.forChild(blockEntity2.problemPath()), serverLevel2.registryAccess(), cloneBlockInfox.blockEntityInfo.tag));
                    blockEntity2.setComponents(cloneBlockInfox.blockEntityInfo.components);
                    blockEntity2.setChanged();
                }
                serverLevel2.setBlock(cloneBlockInfox.pos, cloneBlockInfox.state, z);
            }
            if (!strict) {
                for (final CloneBlockInfo cloneBlockInfox : list6) {
                    serverLevel2.updateNeighboursOnBlockSet(cloneBlockInfox.pos, cloneBlockInfox.previousStateAtDestination);
                }
            }
            serverLevel2.getBlockTicks().copyAreaFrom(serverLevel.getBlockTicks(), boundingBox, blockPos5);
        }
        catch (final Throwable var35) {
            try {
                scopedCollector.close();
            }
            catch (final Throwable var36) {
                var35.addSuppressed(var36);
            }
            throw var35;
        }
        scopedCollector.close();
        if (i3 == 0) {
            throw CloneCommands.ERROR_FAILED.create();
        }
        final int i4 = i3;
        source.sendSuccess(() -> Component.translatable("commands.clone.success", i3), true);
        return i3;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_OVERLAP = new SimpleCommandExceptionType(Component.translatable("commands.clone.overlap"));
        ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((maxBlocks, specifiedBlocks) -> Component.translatableEscape("commands.clone.toobig", maxBlocks, specifiedBlocks));
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.clone.failed"));
        FILTER_AIR = (blockInWorld -> !blockInWorld.getState().isAir());
    }
    
    record CloneBlockEntityInfo(CompoundTag tag, DataComponentMap components) {}
    
    record CloneBlockInfo(BlockPos pos, BlockState state, CloneBlockEntityInfo blockEntityInfo, BlockState previousStateAtDestination) {}
    
    record DimensionAndPosition(ServerLevel dimension, BlockPos position) {}
    
    enum Mode
    {
        FORCE(true), 
        MOVE(true), 
        NORMAL(false);
        
        private final boolean canOverlap;
        
        private Mode(final boolean canOverlap) {
            this.canOverlap = canOverlap;
        }
        
        public boolean canOverlap() {
            return this.canOverlap;
        }
    }
}
