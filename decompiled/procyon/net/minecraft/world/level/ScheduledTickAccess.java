// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.core.BlockPos;

public interface ScheduledTickAccess
{
     <T> ScheduledTick<T> createTick(final BlockPos p0, final T p1, final int p2, final TickPriority p3);
    
     <T> ScheduledTick<T> createTick(final BlockPos p0, final T p1, final int p2);
    
    LevelTickAccess<Block> getBlockTicks();
    
    default void scheduleTick(final BlockPos pos, final Block block, final int delay, final TickPriority priority) {
        this.getBlockTicks().schedule(this.createTick(pos, block, delay, priority));
    }
    
    default void scheduleTick(final BlockPos pos, final Block block, final int delay) {
        this.getBlockTicks().schedule(this.createTick(pos, block, delay));
    }
    
    LevelTickAccess<Fluid> getFluidTicks();
    
    default void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay, final TickPriority priority) {
        this.getFluidTicks().schedule(this.createTick(pos, fluid, delay, priority));
    }
    
    default void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay) {
        this.getFluidTicks().schedule(this.createTick(pos, fluid, delay));
    }
}
