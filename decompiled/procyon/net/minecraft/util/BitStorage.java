// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntConsumer;
import ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage;

public interface BitStorage extends BlockCountingBitStorage
{
    int getAndSet(final int p0, final int p1);
    
    void set(final int p0, final int p1);
    
    int get(final int p0);
    
    long[] getRaw();
    
    int getSize();
    
    int getBits();
    
    void getAll(final IntConsumer p0);
    
    void unpack(final int[] p0);
    
    BitStorage copy();
    
    default Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
        final Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<ShortArrayList>();
        for (int size = this.getSize(), index = 0; index < size; ++index) {
            final int paletteIdx = this.get(index);
            ret.computeIfAbsent(paletteIdx, key -> new ShortArrayList()).add((short)index);
        }
        return ret;
    }
}
