// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.api.statistic;

public interface Statistic<W extends Enum<W> & StatisticWindow>
{
    String name();
    
    W[] getWindows();
}
