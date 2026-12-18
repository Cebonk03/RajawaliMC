// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.memory;

import java.util.Iterator;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import com.google.common.collect.ImmutableMap;
import java.util.Map;

public class GarbageCollectorStatistics
{
    public static final GarbageCollectorStatistics ZERO;
    private final long collectionCount;
    private final long collectionTime;
    
    public static Map<String, GarbageCollectorStatistics> pollStats() {
        final ImmutableMap.Builder<String, GarbageCollectorStatistics> stats = ImmutableMap.builder();
        for (final GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            stats.put(bean.getName(), new GarbageCollectorStatistics(bean));
        }
        return stats.build();
    }
    
    public static Map<String, GarbageCollectorStatistics> pollStatsSubtractInitial(final Map<String, GarbageCollectorStatistics> initial) {
        final ImmutableMap.Builder<String, GarbageCollectorStatistics> stats = ImmutableMap.builder();
        for (final GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            stats.put(bean.getName(), new GarbageCollectorStatistics(bean).subtract(initial.getOrDefault(bean.getName(), GarbageCollectorStatistics.ZERO)));
        }
        return stats.build();
    }
    
    public GarbageCollectorStatistics(final long collectionCount, final long collectionTime) {
        this.collectionCount = collectionCount;
        this.collectionTime = collectionTime;
    }
    
    public GarbageCollectorStatistics(final GarbageCollectorMXBean bean) {
        this(bean.getCollectionCount(), bean.getCollectionTime());
    }
    
    public long getCollectionCount() {
        return this.collectionCount;
    }
    
    public long getCollectionTime() {
        return this.collectionTime;
    }
    
    public double getAverageCollectionTime() {
        return (this.collectionCount == 0L) ? 0.0 : (this.collectionTime / (double)this.collectionCount);
    }
    
    public long getAverageCollectionFrequency(final long serverUptime) {
        return (this.collectionCount == 0L) ? 0L : ((long)((serverUptime - (double)this.collectionTime) / this.collectionCount));
    }
    
    public GarbageCollectorStatistics subtract(final GarbageCollectorStatistics other) {
        if (other == GarbageCollectorStatistics.ZERO || (other.collectionCount == 0L && other.collectionTime == 0L)) {
            return this;
        }
        return new GarbageCollectorStatistics(this.collectionCount - other.collectionCount, this.collectionTime - other.collectionTime);
    }
    
    static {
        ZERO = new GarbageCollectorStatistics(0L, 0L);
    }
}
