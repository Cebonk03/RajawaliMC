// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public interface SignalGetter extends BlockGetter
{
    public static final Direction[] DIRECTIONS = Direction.VALUES;
    
    default int getDirectSignal(final BlockPos pos, final Direction direction) {
        return this.getBlockState(pos).getDirectSignal(this, pos, direction);
    }
    
    default int getDirectSignalTo(final BlockPos pos) {
        int i = 0;
        i = Math.max(i, this.getDirectSignal(pos.below(), Direction.DOWN));
        if (i >= 15) {
            return i;
        }
        i = Math.max(i, this.getDirectSignal(pos.above(), Direction.UP));
        if (i >= 15) {
            return i;
        }
        i = Math.max(i, this.getDirectSignal(pos.north(), Direction.NORTH));
        if (i >= 15) {
            return i;
        }
        i = Math.max(i, this.getDirectSignal(pos.south(), Direction.SOUTH));
        if (i >= 15) {
            return i;
        }
        i = Math.max(i, this.getDirectSignal(pos.west(), Direction.WEST));
        if (i >= 15) {
            return i;
        }
        i = Math.max(i, this.getDirectSignal(pos.east(), Direction.EAST));
        return (i >= 15) ? i : i;
    }
    
    default int getControlInputSignal(final BlockPos pos, final Direction direction, final boolean diodesOnly) {
        final BlockState blockState = this.getBlockState(pos);
        if (diodesOnly) {
            return DiodeBlock.isDiode(blockState) ? this.getDirectSignal(pos, direction) : 0;
        }
        if (blockState.is(Blocks.REDSTONE_BLOCK)) {
            return 15;
        }
        if (blockState.is(Blocks.REDSTONE_WIRE)) {
            return blockState.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        }
        return blockState.isSignalSource() ? this.getDirectSignal(pos, direction) : 0;
    }
    
    default boolean hasSignal(final BlockPos pos, final Direction direction) {
        return this.getSignal(pos, direction) > 0;
    }
    
    default int getSignal(final BlockPos pos, final Direction direction) {
        final BlockState blockState = this.getBlockState(pos);
        final int signal = blockState.getSignal(this, pos, direction);
        return blockState.isRedstoneConductor(this, pos) ? Math.max(signal, this.getDirectSignalTo(pos)) : signal;
    }
    
    default boolean hasNeighborSignal(final BlockPos pos) {
        return this.getSignal(pos.below(), Direction.DOWN) > 0 || this.getSignal(pos.above(), Direction.UP) > 0 || this.getSignal(pos.north(), Direction.NORTH) > 0 || this.getSignal(pos.south(), Direction.SOUTH) > 0 || this.getSignal(pos.west(), Direction.WEST) > 0 || this.getSignal(pos.east(), Direction.EAST) > 0;
    }
    
    default int getBestNeighborSignal(final BlockPos pos) {
        int i = 0;
        for (final Direction direction : SignalGetter.DIRECTIONS) {
            final int signal = this.getSignal(pos.relative(direction), direction);
            if (signal >= 15) {
                return 15;
            }
            if (signal > i) {
                i = signal;
            }
        }
        return i;
    }
}
