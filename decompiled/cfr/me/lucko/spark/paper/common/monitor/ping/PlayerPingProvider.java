/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor.ping;

import java.util.Map;

@FunctionalInterface
public interface PlayerPingProvider {
    public Map<String, Integer> poll();
}

