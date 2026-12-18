// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class TrappedChestBlockEntity extends ChestBlockEntity
{
    public TrappedChestBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.TRAPPED_CHEST, pos, blockState);
    }
    
    @Override
    protected void signalOpenCount(final Level level, final BlockPos pos, final BlockState state, final int eventId, final int eventParam) {
        super.signalOpenCount(level, pos, state, eventId, eventParam);
        if (eventId != eventParam) {
            final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, state.getValue(ChestBlock.FACING).getOpposite(), Direction.UP);
            final Block block = state.getBlock();
            level.updateNeighborsAt(pos, block, orientation);
            level.updateNeighborsAt(pos.below(), block, orientation);
        }
    }
}
