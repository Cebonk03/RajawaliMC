// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import java.util.Iterator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;

public abstract class RedstoneWireEvaluator
{
    protected final RedStoneWireBlock wireBlock;
    
    protected RedstoneWireEvaluator(final RedStoneWireBlock wireBlock) {
        this.wireBlock = wireBlock;
    }
    
    public abstract void updatePowerStrength(final Level p0, final BlockPos p1, final BlockState p2, final Orientation p3, final boolean p4);
    
    protected int getBlockSignal(final Level level, final BlockPos pos) {
        return this.wireBlock.getBlockSignal(level, pos);
    }
    
    protected int getWireSignal(final BlockPos pos, final BlockState state) {
        return state.is(this.wireBlock) ? state.getValue((Property<Integer>)RedStoneWireBlock.POWER) : 0;
    }
    
    protected int getIncomingWireSignal(final Level level, final BlockPos pos) {
        int i = 0;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = pos.relative(direction);
            final BlockState blockState = level.getBlockState(blockPos);
            i = Math.max(i, this.getWireSignal(blockPos, blockState));
            final BlockPos blockPos2 = pos.above();
            if (blockState.isRedstoneConductor(level, blockPos) && !level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                final BlockPos blockPos3 = blockPos.above();
                i = Math.max(i, this.getWireSignal(blockPos3, level.getBlockState(blockPos3)));
            }
            else {
                if (blockState.isRedstoneConductor(level, blockPos)) {
                    continue;
                }
                final BlockPos blockPos3 = blockPos.below();
                i = Math.max(i, this.getWireSignal(blockPos3, level.getBlockState(blockPos3)));
            }
        }
        return Math.max(0, i - 1);
    }
}
