/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import java.util.function.IntConsumer;

public interface BitStorage
extends BlockCountingBitStorage {
    public int getAndSet(int var1, int var2);

    public void set(int var1, int var2);

    public int get(int var1);

    public long[] getRaw();

    public int getSize();

    public int getBits();

    public void getAll(IntConsumer var1);

    public void unpack(int[] var1);

    public BitStorage copy();

    @Override
    default public Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
        Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<ShortArrayList>();
        int size = this.getSize();
        for (int index = 0; index < size; ++index) {
            int paletteIdx = this.get(index);
            ret.computeIfAbsent(paletteIdx, key -> new ShortArrayList()).add((short)index);
        }
        return ret;
    }
}

