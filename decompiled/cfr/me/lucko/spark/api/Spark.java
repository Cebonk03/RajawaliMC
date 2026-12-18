/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api;

import java.util.Map;
import me.lucko.spark.api.gc.GarbageCollector;
import me.lucko.spark.api.placeholder.PlaceholderResolver;
import me.lucko.spark.api.statistic.StatisticWindow;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.api.statistic.types.DoubleStatistic;
import me.lucko.spark.api.statistic.types.GenericStatistic;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface Spark {
    public @NonNull DoubleStatistic<StatisticWindow.CpuUsage> cpuProcess();

    public @NonNull DoubleStatistic<StatisticWindow.CpuUsage> cpuSystem();

    public @Nullable DoubleStatistic<StatisticWindow.TicksPerSecond> tps();

    public @Nullable GenericStatistic<DoubleAverageInfo, StatisticWindow.MillisPerTick> mspt();

    public @NonNull @Unmodifiable Map<String, GarbageCollector> gc();

    public @NonNull PlaceholderResolver placeholders();
}

