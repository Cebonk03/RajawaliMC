/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling.jfr.stats;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jdk.jfr.consumer.RecordedEvent;

public record GcHeapStat(Instant timestamp, long heapUsed, Timing timing) {
    private static transient /* synthetic */ String kPHMLxNiVw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static GcHeapStat from(RecordedEvent event) {
        return new GcHeapStat(event.getStartTime(), event.getLong("heapUsed"), event.getString("when").equalsIgnoreCase("before gc") ? Timing.BEFORE_GC : Timing.AFTER_GC);
    }

    public static Summary summary(Duration duration, List<GcHeapStat> stats, Duration gcTotalDuration, int totalGCs) {
        return new Summary(duration, gcTotalDuration, totalGCs, GcHeapStat.calculateAllocationRatePerSecond(stats));
    }

    private static double calculateAllocationRatePerSecond(List<GcHeapStat> stats) {
        long l = 0L;
        Map<Timing, List<GcHeapStat>> map = stats.stream().collect(Collectors.groupingBy(gcHeapStat2 -> gcHeapStat2.timing));
        List<GcHeapStat> list = map.get((Object)Timing.BEFORE_GC);
        List<GcHeapStat> list1 = map.get((Object)Timing.AFTER_GC);
        for (int i = 1; i < list.size(); ++i) {
            GcHeapStat gcHeapStat = list.get(i);
            GcHeapStat gcHeapStat1 = list1.get(i - 1);
            l += gcHeapStat.heapUsed - gcHeapStat1.heapUsed;
        }
        Duration duration = Duration.between(stats.get((int)1).timestamp, stats.get((int)(stats.size() - 1)).timestamp);
        return (double)l / (double)duration.getSeconds();
    }

    static enum Timing {
        BEFORE_GC,
        AFTER_GC;

    }

    public record Summary(Duration duration, Duration gcTotalDuration, int totalGCs, double allocationRateBytesPerSecond) {
        private static transient /* synthetic */ String zHpuzaPYYN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public float gcOverHead() {
            return (float)this.gcTotalDuration.toMillis() / (float)this.duration.toMillis();
        }
    }
}

