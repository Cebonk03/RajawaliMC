/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.util;

import net.minecraft.util.SortedArraySet;

public interface ChunkSystemSortedArraySet<T> {
    public SortedArraySet<T> moonrise$copy();

    public Object[] moonrise$copyBackingArray();

    public T moonrise$replace(T var1);

    public T moonrise$removeAndGet(T var1);
}

