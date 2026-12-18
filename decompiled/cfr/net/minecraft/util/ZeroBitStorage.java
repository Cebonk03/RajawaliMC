/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import java.util.Arrays;
import java.util.function.IntConsumer;
import net.minecraft.util.BitStorage;

public class ZeroBitStorage
implements BitStorage {
    public static final long[] RAW = new long[0];
    private final int size;
    private static transient /* synthetic */ String WIywhSEENd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ZeroBitStorage(int size) {
        this.size = size;
    }

    @Override
    public final int getAndSet(int index, int value) {
        return 0;
    }

    @Override
    public final void set(int index, int value) {
    }

    @Override
    public final int get(int index) {
        return 0;
    }

    @Override
    public long[] getRaw() {
        return RAW;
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
    public void getAll(IntConsumer consumer) {
        for (int i = 0; i < this.size; ++i) {
            consumer.accept(0);
        }
    }

    @Override
    public void unpack(int[] array) {
        Arrays.fill(array, 0, this.size, 0);
    }

    @Override
    public BitStorage copy() {
        return this;
    }

    @Override
    public final Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
        int size = this.size;
        short[] raw = new short[size];
        for (int i = 0; i < size; ++i) {
            raw[i] = (short)i;
        }
        ShortArrayList coordinates = ShortArrayList.wrap(raw, size);
        Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<ShortArrayList>(1);
        ret.put(0, coordinates);
        return ret;
    }
}

