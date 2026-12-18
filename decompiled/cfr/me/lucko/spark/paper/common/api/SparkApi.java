/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.api;

import com.google.common.collect.ImmutableMap;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import me.lucko.spark.api.Spark;
import me.lucko.spark.api.SparkProvider;
import me.lucko.spark.api.gc.GarbageCollector;
import me.lucko.spark.api.placeholder.PlaceholderResolver;
import me.lucko.spark.api.statistic.StatisticWindow;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.api.statistic.types.DoubleStatistic;
import me.lucko.spark.api.statistic.types.GenericStatistic;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.api.AbstractStatistic;
import me.lucko.spark.paper.common.api.GarbageCollectorInfo;
import me.lucko.spark.paper.common.monitor.cpu.CpuMonitor;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import me.lucko.spark.paper.common.util.SparkPlaceholder;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class SparkApi
implements Spark {
    private static final Method SINGLETON_SET_METHOD;
    private final SparkPlatform platform;
    private static transient /* synthetic */ String uFYtrzPAxo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SparkApi(SparkPlatform platform) {
        this.platform = platform;
    }

    @Override
    public @NonNull DoubleStatistic<StatisticWindow.CpuUsage> cpuProcess() {
        return new AbstractStatistic.Double<StatisticWindow.CpuUsage>("CPU Process Usage", StatisticWindow.CpuUsage.class){

            @Override
            public double poll( @NonNull StatisticWindow.CpuUsage window) {
                switch (window) {
                    case SECONDS_10: {
                        return CpuMonitor.processLoad10SecAvg();
                    }
                    case MINUTES_1: {
                        return CpuMonitor.processLoad1MinAvg();
                    }
                    case MINUTES_15: {
                        return CpuMonitor.processLoad15MinAvg();
                    }
                }
                throw new AssertionError(window);
            }
        };
    }

    @Override
    public @NonNull DoubleStatistic<StatisticWindow.CpuUsage> cpuSystem() {
        return new AbstractStatistic.Double<StatisticWindow.CpuUsage>("CPU System Usage", StatisticWindow.CpuUsage.class){

            @Override
            public double poll( @NonNull StatisticWindow.CpuUsage window) {
                switch (window) {
                    case SECONDS_10: {
                        return CpuMonitor.systemLoad10SecAvg();
                    }
                    case MINUTES_1: {
                        return CpuMonitor.systemLoad1MinAvg();
                    }
                    case MINUTES_15: {
                        return CpuMonitor.systemLoad15MinAvg();
                    }
                }
                throw new AssertionError(window);
            }
        };
    }

    @Override
    public @Nullable DoubleStatistic<StatisticWindow.TicksPerSecond> tps() {
        final TickStatistics stats = this.platform.getTickStatistics();
        if (stats == null) {
            return null;
        }
        return new AbstractStatistic.Double<StatisticWindow.TicksPerSecond>("Ticks Per Second", StatisticWindow.TicksPerSecond.class){

            @Override
            public double poll( @NonNull StatisticWindow.TicksPerSecond window) {
                switch (window) {
                    case SECONDS_5: {
                        return stats.tps5Sec();
                    }
                    case SECONDS_10: {
                        return stats.tps10Sec();
                    }
                    case MINUTES_1: {
                        return stats.tps1Min();
                    }
                    case MINUTES_5: {
                        return stats.tps5Min();
                    }
                    case MINUTES_15: {
                        return stats.tps15Min();
                    }
                }
                throw new AssertionError(window);
            }
        };
    }

    @Override
    public @Nullable GenericStatistic<DoubleAverageInfo, StatisticWindow.MillisPerTick> mspt() {
        final TickStatistics stats = this.platform.getTickStatistics();
        if (stats == null || !stats.isDurationSupported()) {
            return null;
        }
        return new AbstractStatistic.Generic<DoubleAverageInfo, StatisticWindow.MillisPerTick>("Milliseconds Per Tick", DoubleAverageInfo.class, StatisticWindow.MillisPerTick.class){

            @Override
            public DoubleAverageInfo poll( @NonNull StatisticWindow.MillisPerTick window) {
                switch (window) {
                    case SECONDS_10: {
                        return stats.duration10Sec();
                    }
                    case MINUTES_1: {
                        return stats.duration1Min();
                    }
                    case MINUTES_5: {
                        return stats.duration5Min();
                    }
                }
                throw new AssertionError(window);
            }
        };
    }

    @Override
    public @NonNull Map<String, GarbageCollector> gc() {
        long serverUptime = System.currentTimeMillis() - this.platform.getServerNormalOperationStartTime();
        Map<String, GarbageCollectorStatistics> stats = GarbageCollectorStatistics.pollStatsSubtractInitial(this.platform.getStartupGcStatistics());
        HashMap<String, GarbageCollectorInfo> map = new HashMap<String, GarbageCollectorInfo>(stats.size());
        for (Map.Entry<String, GarbageCollectorStatistics> entry : stats.entrySet()) {
            map.put(entry.getKey(), new GarbageCollectorInfo(entry.getKey(), entry.getValue(), serverUptime));
        }
        return ImmutableMap.copyOf(map);
    }

    @Override
    public @NonNull PlaceholderResolver placeholders() {
        return new PlaceholderResolver(){

            @Override
            public @Nullable String resolveLegacyFormatting(@NonNull String placeholder) {
                return SparkPlaceholder.resolveFormattingCode(SparkApi.this.platform, placeholder);
            }

            @Override
            public @Nullable String resolveComponentJson(@NonNull String placeholder) {
                return SparkPlaceholder.resolveComponentJson(SparkApi.this.platform, placeholder);
            }
        };
    }

    public static void register(Spark spark) {
        try {
            SINGLETON_SET_METHOD.invoke(null, spark);
        }
        catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }

    public static void unregister() {
        try {
            SINGLETON_SET_METHOD.invoke(null, new Object[]{null});
        }
        catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }

    static {
        try {
            SINGLETON_SET_METHOD = SparkProvider.class.getDeclaredMethod("set", Spark.class);
            SINGLETON_SET_METHOD.setAccessible(true);
        }
        catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}

