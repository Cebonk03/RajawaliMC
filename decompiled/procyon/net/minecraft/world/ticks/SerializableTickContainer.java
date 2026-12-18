// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import java.util.List;

public interface SerializableTickContainer<T>
{
    List<SavedTick<T>> pack(final long p0);
}
