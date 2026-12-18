// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.function.IntConsumer;

public class ZeroBitStorage implements BitStorage
{
    public static final long[] RAW;
    private final int size;
    
    public ZeroBitStorage(final int size) {
        this.size = size;
    }
    
    @Override
    public final int getAndSet(final int index, final int value) {
        return 0;
    }
    
    @Override
    public final void set(final int index, final int value) {
    }
    
    @Override
    public final int get(final int index) {
        return 0;
    }
    
    @Override
    public long[] getRaw() {
        return ZeroBitStorage.RAW;
    }
    
    @Override
    public int getSize() {
        return this.size;
    }
    
    @Override
    public int getBits() {
        return 0;
    }
    
    @Override
    public void getAll(final IntConsumer consumer) {
        for (int i = 0; i < this.size; ++i) {
            consumer.accept(0);
        }
    }
    
    @Override
    public void unpack(final int[] array) {
        Arrays.fill(array, 0, this.size, 0);
    }
    
    @Override
    public BitStorage copy() {
        return this;
    }
    
    @Override
    public final Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
        final int size = this.size;
        final short[] raw = new short[size];
        for (int i = 0; i < size; ++i) {
            raw[i] = (short)i;
        }
        final ShortArrayList coordinates = ShortArrayList.wrap(raw, size);
        final Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<ShortArrayList>(1);
        ret.put(0, coordinates);
        return ret;
    }
    
    static {
        RAW = new long[0];
    }
}
