// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import java.time.temporal.Temporal;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;
import java.time.Duration;
import jdk.jfr.consumer.RecordedEvent;
import java.time.Instant;

record GcHeapStat(Instant timestamp, long heapUsed, Timing timing) {
    public static GcHeapStat from(final RecordedEvent event) {
        return new GcHeapStat(event.getStartTime(), event.getLong("heapUsed"), event.getString("when").equalsIgnoreCase("before gc") ? Timing.BEFORE_GC : Timing.AFTER_GC);
    }
    
    public static Summary summary(final Duration duration, final List<GcHeapStat> stats, final Duration gcTotalDuration, final int totalGCs) {
        return new Summary(duration, gcTotalDuration, totalGCs, calculateAllocationRatePerSecond(stats));
    }
    
    private static double calculateAllocationRatePerSecond(final List<GcHeapStat> stats) {
        long l = 0L;
        GcHeapStat gcHeapStat2 = null;
        final Map<Timing, List<GcHeapStat>> map = stats.stream().collect((Collector<? super Object, ?, Map<Timing, List<GcHeapStat>>>)Collectors.groupingBy(gcHeapStat2 -> gcHeapStat2.timing));
        final List<GcHeapStat> list = map.get(Timing.BEFORE_GC);
        final List<GcHeapStat> list2 = map.get(Timing.AFTER_GC);
        for (int i = 1; i < list.size(); ++i) {
            final GcHeapStat gcHeapStat = list.get(i);
            gcHeapStat2 = list2.get(i - 1);
            l += gcHeapStat.heapUsed - gcHeapStat2.heapUsed;
        }
        final Duration duration = Duration.between(stats.get(1).timestamp, stats.get(stats.size() - 1).timestamp);
        return l / (double)duration.getSeconds();
    }
    
    record Summary(Duration duration, Duration gcTotalDuration, int totalGCs, double allocationRateBytesPerSecond) {
        public float gcOverHead() {
            return this.gcTotalDuration.toMillis() / (float)this.duration.toMillis();
        }
    }
    
    enum Timing
    {
        BEFORE_GC, 
        AFTER_GC;
    }
}
