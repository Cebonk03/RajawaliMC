/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.map;

import it.unimi.dsi.fastutil.longs.Long2BooleanFunction;
import it.unimi.dsi.fastutil.longs.Long2BooleanLinkedOpenHashMap;

public final class SynchronisedLong2BooleanMap {
    private final Long2BooleanLinkedOpenHashMap map = new Long2BooleanLinkedOpenHashMap();
    private final int limit;
    private static transient /* synthetic */ String NDwnzcYvFy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SynchronisedLong2BooleanMap(int limit) {
        this.limit = limit;
    }

    private void purgeEntries() {
        while (this.map.size() > this.limit) {
            this.map.removeLastBoolean();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean remove(long key) {
        Long2BooleanLinkedOpenHashMap long2BooleanLinkedOpenHashMap = this.map;
        synchronized (long2BooleanLinkedOpenHashMap) {
            return this.map.remove(key);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean getOrCompute(long key, Long2BooleanFunction ifAbsent) {
        Long2BooleanLinkedOpenHashMap long2BooleanLinkedOpenHashMap = this.map;
        synchronized (long2BooleanLinkedOpenHashMap) {
            if (this.map.containsKey(key)) {
                return this.map.getAndMoveToFirst(key);
            }
        }
        boolean put = ifAbsent.get(key);
        Long2BooleanLinkedOpenHashMap long2BooleanLinkedOpenHashMap2 = this.map;
        synchronized (long2BooleanLinkedOpenHashMap2) {
            if (this.map.containsKey(key)) {
                return this.map.getAndMoveToFirst(key);
            }
            this.map.putAndMoveToFirst(key, put);
            this.purgeEntries();
            return put;
        }
    }
}

