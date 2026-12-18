// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

public interface TickAccess<T>
{
    void schedule(final ScheduledTick<T> p0);
    
    boolean hasScheduledTick(final BlockPos p0, final T p1);
    
    int count();
}
