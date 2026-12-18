// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.api;

import me.lucko.spark.api.placeholder.PlaceholderResolver;
import me.lucko.spark.api.gc.GarbageCollector;
import java.util.Map;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.api.statistic.types.GenericStatistic;
import me.lucko.spark.api.statistic.StatisticWindow;
import me.lucko.spark.api.statistic.types.DoubleStatistic;

public interface Spark
{
    DoubleStatistic<StatisticWindow.CpuUsage> cpuProcess();
    
    DoubleStatistic<StatisticWindow.CpuUsage> cpuSystem();
    
    DoubleStatistic<StatisticWindow.TicksPerSecond> tps();
    
    GenericStatistic<DoubleAverageInfo, StatisticWindow.MillisPerTick> mspt();
    
    Map<String, GarbageCollector> gc();
    
    PlaceholderResolver placeholders();
}
