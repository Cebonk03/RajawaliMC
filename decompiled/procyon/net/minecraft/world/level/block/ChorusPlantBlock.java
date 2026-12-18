// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class ChorusPlantBlock extends PipeBlock
{
    public static final MapCodec<ChorusPlantBlock> CODEC;
    
    public MapCodec<ChorusPlantBlock> codec() {
        return ChorusPlantBlock.CODEC;
    }
    
    protected ChorusPlantBlock(final Properties properties) {
        super(10.0f, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)PipeBlock.NORTH, false)).setValue((Property<Comparable>)PipeBlock.EAST, false)).setValue((Property<Comparable>)PipeBlock.SOUTH, false)).setValue((Property<Comparable>)PipeBlock.WEST, false)).setValue((Property<Comparable>)PipeBlock.UP, false)).setValue((Property<Comparable>)PipeBlock.DOWN, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        if (GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) {
            return this.defaultBlockState();
        }
        return getStateWithConnections(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
    }
    
    public static BlockState getStateWithConnections(final BlockGetter level, final BlockPos pos, final BlockState state) {
        final BlockState blockState = level.getBlockState(pos.below());
        final BlockState blockState2 = level.getBlockState(pos.above());
        final BlockState blockState3 = level.getBlockState(pos.north());
        final BlockState blockState4 = level.getBlockState(pos.east());
        final BlockState blockState5 = level.getBlockState(pos.south());
        final BlockState blockState6 = level.getBlockState(pos.west());
        final Block block = state.getBlock();
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).trySetValue((Property<Comparable>)PipeBlock.DOWN, blockState.is(block) || blockState.is(Blocks.CHORUS_FLOWER) || blockState.is(Blocks.END_STONE))).trySetValue((Property<Comparable>)PipeBlock.UP, blockState2.is(block) || blockState2.is(Blocks.CHORUS_FLOWER))).trySetValue((Property<Comparable>)PipeBlock.NORTH, blockState3.is(block) || blockState3.is(Blocks.CHORUS_FLOWER))).trySetValue((Property<Comparable>)PipeBlock.EAST, blockState4.is(block) || blockState4.is(Blocks.CHORUS_FLOWER))).trySetValue((Property<Comparable>)PipeBlock.SOUTH, blockState5.is(block) || blockState5.is(Blocks.CHORUS_FLOWER))).trySetValue((Property<Comparable>)PipeBlock.WEST, blockState6.is(block) || blockState6.is(Blocks.CHORUS_FLOWER));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) {
            return state;
        }
        if (!state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        final boolean flag = neighborState.is(this) || neighborState.is(Blocks.CHORUS_FLOWER) || (direction == Direction.DOWN && neighborState.is(Blocks.END_STONE));
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PipeBlock.PROPERTY_BY_DIRECTION.get(direction), flag);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) {
            return;
        }
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        if (GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) {
            return true;
        }
        final BlockState blockState = level.getBlockState(pos.below());
        final boolean flag = !level.getBlockState(pos.above()).isAir() && !blockState.isAir();
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = pos.relative(direction);
            final BlockState blockState2 = level.getBlockState(blockPos);
            if (blockState2.is(this)) {
                if (flag) {
                    return false;
                }
                final BlockState blockState3 = level.getBlockState(blockPos.below());
                if (blockState3.is(this) || blockState3.is(Blocks.END_STONE)) {
                    return true;
                }
                continue;
            }
        }
        return blockState.is(this) || blockState.is(Blocks.END_STONE);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST, PipeBlock.UP, PipeBlock.DOWN);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ChorusPlantBlock::new);
    }
}
