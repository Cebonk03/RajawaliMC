// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.piston;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import org.bukkit.event.block.BlockPistonEvent;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.tags.BlockTags;
import org.bukkit.event.block.BlockPistonExtendEvent;
import java.util.List;
import java.util.AbstractList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.world.level.material.PushReaction;
import org.bukkit.event.block.BlockPistonRetractEvent;
import java.util.Collections;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.Iterator;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.DirectionalBlock;

public class PistonBaseBlock extends DirectionalBlock
{
    public static final MapCodec<PistonBaseBlock> CODEC;
    public static final BooleanProperty EXTENDED;
    public static final int TRIGGER_EXTEND = 0;
    public static final int TRIGGER_CONTRACT = 1;
    public static final int TRIGGER_DROP = 2;
    public static final int PLATFORM_THICKNESS = 4;
    private static final Map<Direction, VoxelShape> SHAPES;
    private final boolean isSticky;
    
    public MapCodec<PistonBaseBlock> codec() {
        return PistonBaseBlock.CODEC;
    }
    
    public PistonBaseBlock(final boolean isSticky, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)PistonBaseBlock.EXTENDED, false));
        this.isSticky = isSticky;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED) ? PistonBaseBlock.SHAPES.get(state.getValue(DirectionalBlock.FACING)) : Shapes.block();
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (!level.isClientSide()) {
            this.checkIfExtend(level, pos, state);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            this.checkIfExtend(level, pos, state);
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock()) && !level.isClientSide() && level.getBlockEntity(pos) == null) {
            this.checkIfExtend(level, pos, state);
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, context.getNearestLookingDirection().getOpposite())).setValue((Property<Comparable>)PistonBaseBlock.EXTENDED, false);
    }
    
    private void checkIfExtend(final Level level, final BlockPos pos, final BlockState state) {
        final Direction direction = state.getValue(DirectionalBlock.FACING);
        final boolean neighborSignal = this.getNeighborSignal(level, pos, direction);
        if (neighborSignal && !state.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED)) {
            if (new PistonStructureResolver(level, pos, direction, true).resolve()) {
                level.blockEvent(pos, this, 0, direction.get3DDataValue());
            }
        }
        else if (!neighborSignal && state.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED)) {
            final BlockPos blockPos = pos.relative(direction, 2);
            final BlockState blockState = level.getBlockState(blockPos);
            int i = 1;
            if (blockState.is(Blocks.MOVING_PISTON) && blockState.getValue(DirectionalBlock.FACING) == direction) {
                final BlockEntity blockEntity = level.getBlockEntity(blockPos);
                if (blockEntity instanceof final PistonMovingBlockEntity pistonMovingBlockEntity) {
                    if (pistonMovingBlockEntity.isExtending() && (pistonMovingBlockEntity.getProgress(0.0f) < 0.5f || level.getGameTime() == pistonMovingBlockEntity.getLastTicked() || ((ServerLevel)level).isHandlingTick())) {
                        i = 2;
                    }
                }
            }
            level.blockEvent(pos, this, i, direction.get3DDataValue());
        }
    }
    
    private boolean getNeighborSignal(final SignalGetter level, final BlockPos pos, final Direction direction) {
        for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction && level.hasSignal(pos.relative(direction2), direction2)) {
                return true;
            }
        }
        if ((Direction.UP != direction && level.hasSignal(pos.relative(Direction.UP), Direction.UP)) || (Direction.DOWN != direction && level.hasSignal(pos.relative(Direction.DOWN), Direction.DOWN)) || level.hasSignal(pos, Direction.DOWN)) {
            return true;
        }
        final BlockPos blockPos = pos.above();
        for (final Direction direction3 : Direction.Plane.HORIZONTAL) {
            if (direction3 != Direction.DOWN && level.hasSignal(blockPos.relative(direction3), direction3)) {
                return true;
            }
        }
        return level.hasSignal(blockPos.relative(Direction.UP), Direction.UP);
    }
    
    @Override
    protected boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int id, final int param) {
        final Direction direction = state.getValue(DirectionalBlock.FACING);
        final Direction directionQueuedAs = Direction.from3DDataValue(param & 0x7);
        if (!GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && direction != directionQueuedAs) {
            return false;
        }
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PistonBaseBlock.EXTENDED, true);
        if (!level.isClientSide()) {
            final boolean neighborSignal = this.getNeighborSignal(level, pos, direction);
            if (neighborSignal && (id == 1 || id == 2)) {
                level.setBlock(pos, blockState, 2);
                return false;
            }
            if (!neighborSignal && id == 0) {
                return false;
            }
        }
        if (id == 0) {
            if (!this.moveBlocks(level, pos, direction, true)) {
                return false;
            }
            level.setBlock(pos, blockState, 67);
            if (!UniverseConfig.disablePistonSounds) {
                level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5f, level.random.nextFloat() * 0.25f + 0.6f);
            }
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(blockState));
        }
        else if (id == 1 || id == 2) {
            final BlockEntity blockEntity = level.getBlockEntity(pos.relative(direction));
            if (blockEntity instanceof final PistonMovingBlockEntity pistonMovingBlockEntity2) {
                pistonMovingBlockEntity2.finalTick();
            }
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.MOVING_PISTON.defaultBlockState()).setValue(MovingPistonBlock.FACING, direction)).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
            if (!this.isSticky && !new BlockPistonRetractEvent(CraftBlock.at(level, pos), Collections.emptyList(), CraftBlock.notchToBlockFace(direction)).callEvent()) {
                return false;
            }
            level.setBlock(pos, blockState2, 276);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(pos, blockState2, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, Direction.from3DDataValue(param & 0x7)), direction, false, true));
            level.updateNeighborsAt(pos, blockState2.getBlock());
            blockState2.updateNeighbourShapes(level, pos, 2);
            if (this.isSticky) {
                final BlockPos blockPos = pos.offset(direction.getStepX() * 2, direction.getStepY() * 2, direction.getStepZ() * 2);
                final BlockState blockState3 = level.getBlockState(blockPos);
                boolean flag = false;
                if (blockState3.is(Blocks.MOVING_PISTON)) {
                    final BlockEntity blockEntity2 = level.getBlockEntity(blockPos);
                    if (blockEntity2 instanceof final PistonMovingBlockEntity pistonMovingBlockEntity) {
                        if (pistonMovingBlockEntity.getDirection() == direction && pistonMovingBlockEntity.isExtending()) {
                            pistonMovingBlockEntity.finalTick();
                            flag = true;
                        }
                    }
                }
                if (!flag) {
                    if (id != 1 || blockState3.isAir() || !isPushable(blockState3, level, blockPos, direction.getOpposite(), false, direction) || (blockState3.getPistonPushReaction() != PushReaction.NORMAL && !blockState3.is(Blocks.PISTON) && !blockState3.is(Blocks.STICKY_PISTON))) {
                        if (id == 1 && blockState2.isAir() && !new BlockPistonRetractEvent(CraftBlock.at(level, pos), Collections.emptyList(), CraftBlock.notchToBlockFace(direction)).callEvent()) {
                            return false;
                        }
                        level.removeBlock(pos.relative(direction), false);
                    }
                    else {
                        this.moveBlocks(level, pos, direction, false);
                    }
                }
            }
            else {
                final BlockPos headPos = pos.relative(direction);
                if (GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || level.getBlockState(headPos) == ((StateHolder<O, BlockState>)Blocks.PISTON_HEAD.defaultBlockState()).setValue(DirectionalBlock.FACING, direction)) {
                    level.removeBlock(headPos, false);
                }
                else {
                    ((ServerLevel)level).getChunkSource().blockChanged(headPos);
                }
            }
            if (!UniverseConfig.disablePistonSounds) {
                level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.5f, level.random.nextFloat() * 0.15f + 0.6f);
            }
            level.gameEvent(GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(blockState2));
        }
        return true;
    }
    
    public static boolean isPushable(final BlockState state, final Level level, final BlockPos pos, final Direction movementDirection, final boolean allowDestroy, final Direction pistonFacing) {
        if (pos.getY() < level.getMinY() || pos.getY() > level.getMaxY() || !level.getWorldBorder().isWithinBounds(pos) || !level.getWorldBorder().isWithinBounds(pos.relative(movementDirection))) {
            return false;
        }
        if (state.isAir()) {
            return true;
        }
        if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN) || state.is(Blocks.RESPAWN_ANCHOR) || state.is(Blocks.REINFORCED_DEEPSLATE)) {
            return false;
        }
        if (movementDirection == Direction.DOWN && pos.getY() == level.getMinY()) {
            return false;
        }
        if (movementDirection == Direction.UP && pos.getY() == level.getMaxY()) {
            return false;
        }
        if (!state.is(Blocks.PISTON) && !state.is(Blocks.STICKY_PISTON)) {
            if (state.getDestroySpeed(level, pos) == -1.0f) {
                return false;
            }
            switch (state.getPistonPushReaction()) {
                case BLOCK: {
                    return false;
                }
                case DESTROY: {
                    return allowDestroy;
                }
                case PUSH_ONLY: {
                    return movementDirection == pistonFacing;
                }
            }
        }
        else if (state.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED)) {
            return false;
        }
        return !state.hasBlockEntity();
    }
    
    private boolean moveBlocks(final Level level, final BlockPos pos, final Direction facing, final boolean extending) {
        final BlockPos blockPos = pos.relative(facing);
        if (!extending && level.getBlockState(blockPos).is(Blocks.PISTON_HEAD)) {
            level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 276);
        }
        final PistonStructureResolver pistonStructureResolver = new PistonStructureResolver(level, pos, facing, extending);
        if (!pistonStructureResolver.resolve()) {
            return false;
        }
        final Map<BlockPos, BlockState> map = (Map<BlockPos, BlockState>)Maps.newHashMap();
        final List<BlockPos> toPush = pistonStructureResolver.getToPush();
        final List<BlockState> list = (List<BlockState>)Lists.newArrayList();
        for (final BlockPos blockPos2 : toPush) {
            final BlockState blockState = level.getBlockState(blockPos2);
            list.add(blockState);
            map.put(blockPos2, blockState);
        }
        final List<BlockPos> toDestroy = pistonStructureResolver.getToDestroy();
        final BlockState[] blockStates = new BlockState[toPush.size() + toDestroy.size()];
        final Direction direction = extending ? facing : facing.getOpposite();
        int i = 0;
        final org.bukkit.block.Block bukkitBlock = CraftBlock.at(level, pos);
        final List<BlockPos> moved = pistonStructureResolver.getToPush();
        final List<BlockPos> broken = pistonStructureResolver.getToDestroy();
        final List<org.bukkit.block.Block> blocks = new AbstractList<org.bukkit.block.Block>(this) {
            @Override
            public int size() {
                return moved.size() + broken.size();
            }
            
            @Override
            public org.bukkit.block.Block get(final int index) {
                if (index >= this.size() || index < 0) {
                    throw new ArrayIndexOutOfBoundsException(index);
                }
                final BlockPos pos = (index < moved.size()) ? moved.get(index) : broken.get(index - moved.size());
                return CraftBlock.at(level, pos);
            }
        };
        BlockPistonEvent event;
        if (extending) {
            event = new BlockPistonExtendEvent(bukkitBlock, blocks, CraftBlock.notchToBlockFace(direction));
        }
        else {
            event = new BlockPistonRetractEvent(bukkitBlock, blocks, CraftBlock.notchToBlockFace(direction));
        }
        if (!event.callEvent()) {
            for (final BlockPos brokenPos : broken) {
                level.sendBlockUpdated(brokenPos, Blocks.AIR.defaultBlockState(), level.getBlockState(brokenPos), 3);
            }
            for (BlockPos movedPos : moved) {
                level.sendBlockUpdated(movedPos, Blocks.AIR.defaultBlockState(), level.getBlockState(movedPos), 3);
                movedPos = movedPos.relative(direction);
                level.sendBlockUpdated(movedPos, Blocks.AIR.defaultBlockState(), level.getBlockState(movedPos), 3);
            }
            return false;
        }
        for (int i2 = toDestroy.size() - 1; i2 >= 0; --i2) {
            final BlockPos blockPos3 = toDestroy.get(i2);
            final BlockState blockState2 = level.getBlockState(blockPos3);
            final BlockEntity blockEntity = blockState2.hasBlockEntity() ? level.getBlockEntity(blockPos3) : null;
            Block.dropResources(blockState2, level, blockPos3, blockEntity, pos);
            if (!blockState2.is(BlockTags.FIRE) && level.isClientSide()) {
                level.levelEvent(2001, blockPos3, Block.getId(blockState2));
            }
            level.setBlock(blockPos3, Blocks.AIR.defaultBlockState(), 18);
            level.gameEvent(GameEvent.BLOCK_DESTROY, blockPos3, GameEvent.Context.of(blockState2));
            blockStates[i++] = blockState2;
        }
        for (int i2 = toPush.size() - 1; i2 >= 0; --i2) {
            final boolean allowDesync = GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication;
            final BlockPos oldPos;
            BlockPos blockPos4 = oldPos = toPush.get(i2);
            BlockState blockState3 = allowDesync ? level.getBlockState(oldPos) : null;
            blockPos4 = blockPos4.relative(direction);
            map.remove(blockPos4);
            final BlockState blockState4 = ((StateHolder<O, BlockState>)Blocks.MOVING_PISTON.defaultBlockState()).setValue(DirectionalBlock.FACING, facing);
            level.setBlock(blockPos4, blockState4, 324);
            if (!allowDesync) {
                blockState3 = level.getBlockState(oldPos);
                map.replace(oldPos, blockState3);
            }
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos4, blockState4, allowDesync ? list.get(i2) : blockState3, facing, extending, false));
            if (!allowDesync) {
                level.setBlock(oldPos, Blocks.AIR.defaultBlockState(), 594);
            }
            blockStates[i++] = blockState3;
        }
        if (extending) {
            final PistonType pistonType = this.isSticky ? PistonType.STICKY : PistonType.DEFAULT;
            final BlockState blockState5 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.PISTON_HEAD.defaultBlockState()).setValue(DirectionalBlock.FACING, facing)).setValue(PistonHeadBlock.TYPE, pistonType);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.MOVING_PISTON.defaultBlockState()).setValue(MovingPistonBlock.FACING, facing)).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
            map.remove(blockPos);
            level.setBlock(blockPos, blockState2, 324);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos, blockState2, blockState5, facing, true, true));
        }
        final BlockState blockState6 = Blocks.AIR.defaultBlockState();
        for (final BlockPos blockPos5 : map.keySet()) {
            level.setBlock(blockPos5, blockState6, 82);
        }
        for (final Map.Entry<BlockPos, BlockState> entry : map.entrySet()) {
            final BlockPos blockPos6 = entry.getKey();
            final BlockState blockState7 = entry.getValue();
            blockState7.updateIndirectNeighbourShapes(level, blockPos6, 2);
            blockState6.updateNeighbourShapes(level, blockPos6, 2);
            blockState6.updateIndirectNeighbourShapes(level, blockPos6, 2);
        }
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, pistonStructureResolver.getPushDirection(), null);
        i = 0;
        for (int i3 = toDestroy.size() - 1; i3 >= 0; --i3) {
            final BlockState blockState8 = blockStates[i++];
            final BlockPos blockPos7 = toDestroy.get(i3);
            if (level instanceof final ServerLevel serverLevel) {
                blockState8.affectNeighborsAfterRemoval(serverLevel, blockPos7, false);
            }
            blockState8.updateIndirectNeighbourShapes(level, blockPos7, 2);
            level.updateNeighborsAt(blockPos7, blockState8.getBlock(), orientation);
        }
        for (int i3 = toPush.size() - 1; i3 >= 0; --i3) {
            level.updateNeighborsAt(toPush.get(i3), blockStates[i++].getBlock(), orientation);
        }
        if (extending) {
            level.updateNeighborsAt(blockPos, Blocks.PISTON_HEAD, orientation);
        }
        return true;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(DirectionalBlock.FACING, rotation.rotate(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalBlock.FACING, PistonBaseBlock.EXTENDED);
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return state.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("sticky").forGetter(pistonBaseBlock -> pistonBaseBlock.isSticky), BlockBehaviour.propertiesCodec()).apply(instance, PistonBaseBlock::new));
        EXTENDED = BlockStateProperties.EXTENDED;
        SHAPES = Shapes.rotateAll(Block.boxZ(16.0, 4.0, 16.0));
    }
}
