// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.timers;

import com.mojang.serialization.MapCodec;

public interface TimerCallback<T>
{
    void handle(final T p0, final TimerQueue<T> p1, final long p2);
    
    MapCodec<? extends TimerCallback<T>> codec();
}
