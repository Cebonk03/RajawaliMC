// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.IntStream;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import java.util.List;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class CocoaBlock extends HorizontalDirectionalBlock implements BonemealableBlock
{
    public static final MapCodec<CocoaBlock> CODEC;
    public static final int MAX_AGE = 2;
    public static final IntegerProperty AGE;
    private static final List<Map<Direction, VoxelShape>> SHAPES;
    
    public MapCodec<CocoaBlock> codec() {
        return CocoaBlock.CODEC;
    }
    
    public CocoaBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)CocoaBlock.AGE, 0));
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)CocoaBlock.AGE) < 2;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.random.nextFloat() < level.spigotConfig.cocoaModifier / 500.0f) {
            final int ageValue = state.getValue((Property<Integer>)CocoaBlock.AGE);
            if (ageValue < 2) {
                CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CocoaBlock.AGE, ageValue + 1), 2);
            }
        }
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.relative(state.getValue(HorizontalDirectionalBlock.FACING)));
        return blockState.is(BlockTags.JUNGLE_LOGS);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return (VoxelShape)CocoaBlock.SHAPES.get(state.getValue((Property<Integer>)CocoaBlock.AGE)).get(state.getValue(HorizontalDirectionalBlock.FACING));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = this.defaultBlockState();
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(HorizontalDirectionalBlock.FACING, direction);
                if (blockState.canSurvive(level, clickedPos)) {
                    return blockState;
                }
            }
        }
        return null;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == state.getValue(HorizontalDirectionalBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.getValue((Property<Integer>)CocoaBlock.AGE) < 2;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CocoaBlock.AGE, state.getValue((Property<Integer>)CocoaBlock.AGE) + 1), 2);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, CocoaBlock.AGE);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CocoaBlock::new);
        AGE = BlockStateProperties.AGE_2;
        SHAPES = IntStream.rangeClosed(0, 2).mapToObj(i -> Shapes.rotateHorizontal(Block.column(4 + i * 2, 7 - i * 2, 12.0).move(0.0, 0.0, (i - 5) / 16.0).optimize())).toList();
    }
}
