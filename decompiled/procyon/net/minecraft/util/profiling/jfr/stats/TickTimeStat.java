// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import jdk.jfr.consumer.RecordedEvent;
import java.time.Duration;
import java.time.Instant;

record TickTimeStat(Instant timestamp, Duration currentAverage) {
    public static TickTimeStat from(final RecordedEvent event) {
        return new TickTimeStat(event.getStartTime(), event.getDuration("averageTickDuration"));
    }
}
