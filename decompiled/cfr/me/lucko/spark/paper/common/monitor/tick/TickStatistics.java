/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor.tick;

import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;

public interface TickStatistics {
    public double tps5Sec();

    public double tps10Sec();

    public double tps1Min();

    public double tps5Min();

    public double tps15Min();

    public boolean isDurationSupported();

    public DoubleAverageInfo duration10Sec();

    public DoubleAverageInfo duration1Min();

    public DoubleAverageInfo duration5Min();
}

