// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.ping;

import java.util.Iterator;
import java.util.Map;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.monitor.MonitoringExecutor;
import java.util.concurrent.ScheduledFuture;
import me.lucko.spark.paper.common.util.RollingAverage;

public final class PingStatistics implements Runnable, AutoCloseable
{
    private static final int QUERY_RATE_SECONDS = 10;
    private static final int WINDOW_SIZE_SECONDS;
    private static final int WINDOW_SIZE;
    private final PlayerPingProvider provider;
    private final RollingAverage rollingAverage;
    private ScheduledFuture<?> future;
    
    public PingStatistics(final PlayerPingProvider provider) {
        this.rollingAverage = new RollingAverage(PingStatistics.WINDOW_SIZE);
        this.provider = provider;
    }
    
    public void start() {
        if (this.future != null) {
            throw new IllegalStateException();
        }
        this.future = MonitoringExecutor.INSTANCE.scheduleAtFixedRate(this, 10L, 10L, TimeUnit.SECONDS);
    }
    
    @Override
    public void close() {
        if (this.future != null) {
            this.future.cancel(false);
            this.future = null;
        }
    }
    
    @Override
    public void run() {
        final PingSummary summary = this.currentSummary();
        if (summary.total() == 0) {
            return;
        }
        this.rollingAverage.add(BigDecimal.valueOf(summary.median()));
    }
    
    public RollingAverage getPingAverage() {
        return this.rollingAverage;
    }
    
    public PingSummary currentSummary() {
        final Map<String, Integer> results = this.provider.poll();
        final int[] values = results.values().stream().filter(ping -> ping > 0).mapToInt(i -> i).toArray();
        return (values.length == 0) ? new PingSummary(new int[] { 0 }) : new PingSummary(values);
    }
    
    public PingStatistics.PlayerPing query(final String playerName) {
        final Map<String, Integer> results = this.provider.poll();
        final Integer result = results.get(playerName);
        if (result != null) {
            return new PingStatistics.PlayerPing(playerName, (int)result);
        }
        for (final Map.Entry<String, Integer> entry : results.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(playerName)) {
                return new PingStatistics.PlayerPing((String)entry.getKey(), (int)entry.getValue());
            }
        }
        return null;
    }
    
    static {
        WINDOW_SIZE_SECONDS = (int)TimeUnit.MINUTES.toSeconds(15L);
        WINDOW_SIZE = PingStatistics.WINDOW_SIZE_SECONDS / 10;
    }
}
