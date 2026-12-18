/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling.jfr.stats;

import java.time.Duration;
import java.time.Instant;
import jdk.jfr.consumer.RecordedEvent;

public record TickTimeStat(Instant timestamp, Duration currentAverage) {
    private static transient /* synthetic */ String QMEKkgCCJM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static TickTimeStat from(RecordedEvent event) {
        return new TickTimeStat(event.getStartTime(), event.getDuration("averageTickDuration"));
    }
}

