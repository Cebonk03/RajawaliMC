// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class BaseCoralWallFanBlock extends BaseCoralFanBlock
{
    public static final MapCodec<BaseCoralWallFanBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    @Override
    public MapCodec<? extends BaseCoralWallFanBlock> codec() {
        return BaseCoralWallFanBlock.CODEC;
    }
    
    protected BaseCoralWallFanBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(BaseCoralWallFanBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)BaseCoralPlantTypeBlock.WATERLOGGED, true));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BaseCoralWallFanBlock.SHAPES.get(state.getValue(BaseCoralWallFanBlock.FACING));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(BaseCoralWallFanBlock.FACING, rotation.rotate(state.getValue(BaseCoralWallFanBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(BaseCoralWallFanBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BaseCoralWallFanBlock.FACING, BaseCoralPlantTypeBlock.WATERLOGGED);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)BaseCoralPlantTypeBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return (direction.getOpposite() == state.getValue(BaseCoralWallFanBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : state;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction direction = state.getValue(BaseCoralWallFanBlock.FACING);
        final BlockPos blockPos = pos.relative(direction.getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.isFaceSturdy(level, blockPos, direction);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = super.getStateForPlacement(context);
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction[] nearestLookingDirections2;
        final Direction[] nearestLookingDirections = nearestLookingDirections2 = context.getNearestLookingDirections();
        for (final Direction direction : nearestLookingDirections2) {
            if (direction.getAxis().isHorizontal()) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(BaseCoralWallFanBlock.FACING, direction.getOpposite());
                if (blockState.canSurvive(level, clickedPos)) {
                    return blockState;
                }
            }
        }
        return null;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BaseCoralWallFanBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 8.0, 5.0, 16.0));
    }
}
