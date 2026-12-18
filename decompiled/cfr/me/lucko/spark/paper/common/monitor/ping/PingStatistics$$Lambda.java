/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor.ping;

import java.util.function.ToIntFunction;
import me.lucko.spark.paper.common.monitor.ping.PingStatistics;

final class PingStatistics$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String WYcZYrFICP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PingStatistics$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return PingStatistics.lambda$currentSummary$1((Integer)object);
    }
}

