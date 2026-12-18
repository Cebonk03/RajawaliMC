// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import java.time.temporal.Temporal;
import java.time.Duration;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.TreeMap;
import java.util.List;
import jdk.jfr.consumer.RecordedThread;
import com.google.common.base.MoreObjects;
import jdk.jfr.consumer.RecordedEvent;
import java.time.Instant;

record ThreadAllocationStat(Instant timestamp, String threadName, long totalBytes) {
    private static final String UNKNOWN_THREAD = "unknown";
    
    public static ThreadAllocationStat from(final RecordedEvent event) {
        final RecordedThread thread = event.getThread("thread");
        final String string = (thread == null) ? "unknown" : MoreObjects.firstNonNull(thread.getJavaName(), "unknown");
        return new ThreadAllocationStat(event.getStartTime(), string, event.getLong("allocated"));
    }
    
    public static Summary summary(final List<ThreadAllocationStat> stats) {
        final Map<String, Double> map = new TreeMap<String, Double>();
        final Map<String, List<ThreadAllocationStat>> map2 = stats.stream().collect((Collector<? super Object, ?, Map<String, List<ThreadAllocationStat>>>)Collectors.groupingBy(threadAllocationStat -> threadAllocationStat.threadName));
        map2.forEach((string, list) -> {
            if (list.size() >= 2) {
                final ThreadAllocationStat threadAllocationStat2 = list.get(0);
                final ThreadAllocationStat threadAllocationStat3 = list.get(list.size() - 1);
                final long seconds = Duration.between(threadAllocationStat2.timestamp, threadAllocationStat3.timestamp).getSeconds();
                final long l = threadAllocationStat3.totalBytes - threadAllocationStat2.totalBytes;
                map.put(string, l / (double)seconds);
            }
            return;
        });
        return new Summary(map);
    }
    
    record Summary(Map<String, Double> allocationsPerSecondByThread) {}
}
