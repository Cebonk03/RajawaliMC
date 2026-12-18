// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class InstantNeighborUpdater implements NeighborUpdater
{
    private final Level level;
    
    public InstantNeighborUpdater(final Level level) {
        this.level = level;
    }
    
    @Override
    public void shapeUpdate(final Direction direction, final BlockState state, final BlockPos pos, final BlockPos neighborPos, @Block.UpdateFlags final int flags, final int recursionLeft) {
        NeighborUpdater.executeShapeUpdate(this.level, direction, pos, neighborPos, state, flags, recursionLeft - 1);
    }
    
    @Override
    public void neighborChanged(final BlockPos pos, final Block neighborBlock, final Orientation orientation) {
        final BlockState blockState = this.level.getBlockState(pos);
        this.neighborChanged(blockState, pos, neighborBlock, orientation, false);
    }
    
    @Override
    public void neighborChanged(final BlockState state, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        NeighborUpdater.executeUpdate(this.level, state, pos, neighborBlock, orientation, movedByPiston);
    }
}
