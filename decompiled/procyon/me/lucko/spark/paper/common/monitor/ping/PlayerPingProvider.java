// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.ping;

import java.util.Map;

@FunctionalInterface
public interface PlayerPingProvider
{
    Map<String, Integer> poll();
}
