// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.iterable;

import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.Random;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;

public class IterateOutwardsCache
{
    public static final BlockPos POS_ZERO;
    private final ConcurrentHashMap<Long, LongArrayList> table;
    private final int capacity;
    private final Random random;
    
    public IterateOutwardsCache(final int capacity) {
        this.capacity = capacity;
        this.table = new ConcurrentHashMap<Long, LongArrayList>(31);
        this.random = new Random();
    }
    
    private void fillPositionsWithIterateOutwards(final LongList entry, final int xRange, final int yRange, final int zRange) {
        for (final BlockPos pos : BlockPos.withinManhattan(IterateOutwardsCache.POS_ZERO, xRange, yRange, zRange)) {
            entry.add(pos.asLong());
        }
    }
    
    public LongList getOrCompute(final int xRange, final int yRange, final int zRange) {
        final long key = BlockPos.asLong(xRange, yRange, zRange);
        LongArrayList entry = this.table.get(key);
        if (entry != null) {
            return entry;
        }
        entry = new LongArrayList(128);
        this.fillPositionsWithIterateOutwards(entry, xRange, yRange, zRange);
        entry.trim();
        final Object previousEntry = this.table.put(key, entry);
        if (previousEntry == null && this.table.size() > this.capacity) {
            final Iterator<Long> iterator = this.table.keySet().iterator();
            for (int i = -this.capacity; iterator.hasNext() && i < 5; ++i) {
                final Long key2 = iterator.next();
                if (this.random.nextInt(8) == 0 && key2 != key) {
                    iterator.remove();
                }
            }
        }
        return entry;
    }
    
    static {
        POS_ZERO = new BlockPos(0, 0, 0);
    }
}
