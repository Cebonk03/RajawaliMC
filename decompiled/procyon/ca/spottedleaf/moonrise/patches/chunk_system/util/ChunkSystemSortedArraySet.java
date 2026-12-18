// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.util;

import net.minecraft.util.SortedArraySet;

public interface ChunkSystemSortedArraySet<T>
{
    SortedArraySet<T> moonrise$copy();
    
    Object[] moonrise$copyBackingArray();
    
    T moonrise$replace(final T p0);
    
    T moonrise$removeAndGet(final T p0);
}
