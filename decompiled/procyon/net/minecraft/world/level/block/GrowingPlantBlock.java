// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;

public abstract class GrowingPlantBlock extends Block
{
    protected final Direction growthDirection;
    protected final boolean scheduleFluidTicks;
    protected final VoxelShape shape;
    
    protected GrowingPlantBlock(final Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks) {
        super(properties);
        this.growthDirection = growthDirection;
        this.shape = shape;
        this.scheduleFluidTicks = scheduleFluidTicks;
    }
    
    @Override
    protected abstract MapCodec<? extends GrowingPlantBlock> codec();
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(this.growthDirection));
        return (!blockState.is(this.getHeadBlock()) && !blockState.is(this.getBodyBlock())) ? this.getStateForPlacement(context.getLevel().random) : this.getBodyBlock().defaultBlockState();
    }
    
    public BlockState getStateForPlacement(final RandomSource random) {
        return this.defaultBlockState();
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.relative(this.growthDirection.getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        return this.canAttachTo(blockState) && (blockState.is(this.getHeadBlock()) || blockState.is(this.getBodyBlock()) || blockState.isFaceSturdy(level, blockPos, this.growthDirection));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    protected boolean canAttachTo(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shape;
    }
    
    protected abstract GrowingPlantHeadBlock getHeadBlock();
    
    protected abstract Block getBodyBlock();
}
