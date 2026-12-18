// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.api;

import me.lucko.spark.api.SparkProvider;
import me.lucko.spark.api.placeholder.PlaceholderResolver;
import java.util.Iterator;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import me.lucko.spark.api.gc.GarbageCollector;
import java.util.Map;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.api.statistic.types.GenericStatistic;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import me.lucko.spark.api.statistic.StatisticWindow;
import me.lucko.spark.api.statistic.types.DoubleStatistic;
import me.lucko.spark.paper.common.SparkPlatform;
import java.lang.reflect.Method;
import me.lucko.spark.api.Spark;

public class SparkApi implements Spark
{
    private static final Method SINGLETON_SET_METHOD;
    private final SparkPlatform platform;
    
    public SparkApi(final SparkPlatform platform) {
        this.platform = platform;
    }
    
    @Override
    public DoubleStatistic<StatisticWindow.CpuUsage> cpuProcess() {
        return (DoubleStatistic<StatisticWindow.CpuUsage>)new SparkApi.SparkApi$1(this, "CPU Process Usage", (Class)StatisticWindow.CpuUsage.class);
    }
    
    @Override
    public DoubleStatistic<StatisticWindow.CpuUsage> cpuSystem() {
        return (DoubleStatistic<StatisticWindow.CpuUsage>)new SparkApi.SparkApi$2(this, "CPU System Usage", (Class)StatisticWindow.CpuUsage.class);
    }
    
    @Override
    public DoubleStatistic<StatisticWindow.TicksPerSecond> tps() {
        final TickStatistics stats = this.platform.getTickStatistics();
        if (stats == null) {
            return null;
        }
        return (DoubleStatistic<StatisticWindow.TicksPerSecond>)new SparkApi.SparkApi$3(this, "Ticks Per Second", (Class)StatisticWindow.TicksPerSecond.class, stats);
    }
    
    @Override
    public GenericStatistic<DoubleAverageInfo, StatisticWindow.MillisPerTick> mspt() {
        final TickStatistics stats = this.platform.getTickStatistics();
        if (stats == null || !stats.isDurationSupported()) {
            return null;
        }
        return (GenericStatistic<DoubleAverageInfo, StatisticWindow.MillisPerTick>)new SparkApi.SparkApi$4(this, "Milliseconds Per Tick", (Class)DoubleAverageInfo.class, (Class)StatisticWindow.MillisPerTick.class, stats);
    }
    
    @Override
    public Map<String, GarbageCollector> gc() {
        final long serverUptime = System.currentTimeMillis() - this.platform.getServerNormalOperationStartTime();
        final Map<String, GarbageCollectorStatistics> stats = GarbageCollectorStatistics.pollStatsSubtractInitial(this.platform.getStartupGcStatistics());
        final Map<String, GarbageCollector> map = new HashMap<String, GarbageCollector>(stats.size());
        for (final Map.Entry<String, GarbageCollectorStatistics> entry : stats.entrySet()) {
            map.put(entry.getKey(), (GarbageCollector)new GarbageCollectorInfo((String)entry.getKey(), (GarbageCollectorStatistics)entry.getValue(), serverUptime));
        }
        return (Map<String, GarbageCollector>)ImmutableMap.copyOf((Map<?, ?>)map);
    }
    
    @Override
    public PlaceholderResolver placeholders() {
        return (PlaceholderResolver)new SparkApi.SparkApi$5(this);
    }
    
    public static void register(final Spark spark) {
        try {
            SparkApi.SINGLETON_SET_METHOD.invoke(null, spark);
        }
        catch (final ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }
    
    public static void unregister() {
        try {
            SparkApi.SINGLETON_SET_METHOD.invoke(null, null);
        }
        catch (final ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }
    
    static {
        try {
            (SINGLETON_SET_METHOD = SparkProvider.class.getDeclaredMethod("set", Spark.class)).setAccessible(true);
        }
        catch (final ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
