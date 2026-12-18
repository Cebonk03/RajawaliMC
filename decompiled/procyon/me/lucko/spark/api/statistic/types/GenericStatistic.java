// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.api.statistic.types;

import me.lucko.spark.api.statistic.Statistic;
import me.lucko.spark.api.statistic.StatisticWindow;

public interface GenericStatistic<T, W extends Enum<W> & StatisticWindow> extends Statistic<W>
{
    T poll(final W p0);
    
    T[] poll();
}
