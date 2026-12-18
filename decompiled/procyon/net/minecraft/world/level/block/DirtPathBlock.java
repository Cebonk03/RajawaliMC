// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class DirtPathBlock extends Block
{
    public static final MapCodec<DirtPathBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<DirtPathBlock> codec() {
        return DirtPathBlock.CODEC;
    }
    
    protected DirtPathBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.defaultBlockState().canSurvive(context.getLevel(), context.getClickedPos()) ? super.getStateForPlacement(context) : Block.pushEntitiesUp(this.defaultBlockState(), Blocks.DIRT.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.canSurvive(level, pos)) {
            return;
        }
        FarmBlock.turnToDirt(null, state, level, pos);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.above());
        return !blockState.isSolid() || blockState.getBlock() instanceof FenceGateBlock;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return DirtPathBlock.SHAPE;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DirtPathBlock::new);
        SHAPE = Block.column(16.0, 0.0, 15.0);
    }
}
