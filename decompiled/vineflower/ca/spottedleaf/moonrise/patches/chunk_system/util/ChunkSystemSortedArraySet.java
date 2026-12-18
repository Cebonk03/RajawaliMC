package ca.spottedleaf.moonrise.patches.chunk_system.util;

import net.minecraft.util.SortedArraySet;

public interface ChunkSystemSortedArraySet<T> {
   SortedArraySet<T> moonrise$copy();

   Object[] moonrise$copyBackingArray();

   T moonrise$replace(T var1);

   T moonrise$removeAndGet(T var1);
}
