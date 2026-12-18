// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

public interface LevelTickAccess<T> extends TickAccess<T>
{
    boolean willTickThisTick(final BlockPos p0, final T p1);
}
