// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.window;

import me.lucko.spark.paper.common.platform.world.WorldInfoProvider;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import me.lucko.spark.paper.common.platform.world.AsyncWorldInfoProvider;
import me.lucko.spark.paper.common.monitor.cpu.CpuMonitor;
import java.util.logging.Level;
import java.util.Set;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.IntPredicate;
import java.util.function.Function;
import me.lucko.spark.paper.common.tick.TickHook;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.Map;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.proto.SparkProtos;

public class WindowStatisticsCollector
{
    private static final SparkProtos.WindowStatistics ZERO;
    private final SparkPlatform platform;
    private final Map<Integer, Long> windowStartTimes;
    private final Map<Integer, SparkProtos.WindowStatistics> stats;
    private TickCounter tickCounter;
    
    public WindowStatisticsCollector(final SparkPlatform platform) {
        this.windowStartTimes = new HashMap<Integer, Long>();
        this.platform = platform;
        this.stats = new ConcurrentHashMap<Integer, SparkProtos.WindowStatistics>();
    }
    
    public void startCountingTicks(final TickHook hook) {
        this.tickCounter = new NormalTickCounter(this.platform, hook);
    }
    
    public WindowStatisticsCollector.ExplicitTickCounter startCountingTicksExplicit(final TickHook hook) {
        final WindowStatisticsCollector.ExplicitTickCounter counter = new WindowStatisticsCollector.ExplicitTickCounter(this.platform, hook);
        return (WindowStatisticsCollector.ExplicitTickCounter)(this.tickCounter = (TickCounter)counter);
    }
    
    public void stop() {
        if (this.tickCounter != null) {
            this.tickCounter.stop();
        }
    }
    
    public int getTotalTicks() {
        return (this.tickCounter == null) ? -1 : this.tickCounter.getTotalTicks();
    }
    
    public void recordWindowStartTime(final int window) {
        this.windowStartTimes.put(window, System.currentTimeMillis());
    }
    
    public void measureNow(final int window) {
        this.stats.computeIfAbsent(window, this::measure);
    }
    
    public void ensureHasStatisticsForAllWindows(final int[] windows) {
        for (final int window : windows) {
            this.stats.computeIfAbsent(window, w -> WindowStatisticsCollector.ZERO);
        }
    }
    
    public void pruneStatistics(final IntPredicate predicate) {
        final Set<Integer> keySet = this.stats.keySet();
        Objects.requireNonNull(predicate);
        keySet.removeIf(predicate::test);
    }
    
    public Map<Integer, SparkProtos.WindowStatistics> export() {
        return this.stats;
    }
    
    private SparkProtos.WindowStatistics measure(final int window) {
        final SparkProtos.WindowStatistics.Builder builder = SparkProtos.WindowStatistics.newBuilder();
        final long endTime = System.currentTimeMillis();
        Long startTime = this.windowStartTimes.get(window);
        if (startTime == null) {
            this.platform.getPlugin().log(Level.WARNING, "Unknown start time for window " + window);
            startTime = endTime - 60000L;
        }
        builder.setStartTime((long)startTime);
        builder.setEndTime(endTime);
        builder.setDuration((int)(endTime - startTime));
        final TickStatistics tickStatistics = this.platform.getTickStatistics();
        if (tickStatistics != null) {
            builder.setTps(tickStatistics.tps1Min());
            final DoubleAverageInfo mspt = tickStatistics.duration1Min();
            if (mspt != null) {
                builder.setMsptMedian(mspt.median());
                builder.setMsptMax(mspt.max());
            }
        }
        if (this.tickCounter != null) {
            final int ticks = this.tickCounter.getCountedTicksThisWindowAndReset();
            builder.setTicks(ticks);
        }
        builder.setCpuProcess(CpuMonitor.processLoad1MinAvg());
        builder.setCpuSystem(CpuMonitor.systemLoad1MinAvg());
        try {
            final AsyncWorldInfoProvider worldInfoProvider = new AsyncWorldInfoProvider(this.platform, this.platform.getPlugin().createWorldInfoProvider());
            final WorldInfoProvider.CountsResult counts = worldInfoProvider.getCounts();
            if (counts != null) {
                builder.setPlayers(counts.players());
                builder.setEntities(counts.entities());
                builder.setTileEntities(counts.tileEntities());
                builder.setChunks(counts.chunks());
            }
        }
        catch (final Exception e) {
            this.platform.getPlugin().log(Level.WARNING, "Exception occurred while getting world info", e);
        }
        return (SparkProtos.WindowStatistics)builder.build();
    }
    
    static {
        ZERO = (SparkProtos.WindowStatistics)SparkProtos.WindowStatistics.newBuilder().setDuration(60000).build();
    }
    
    private abstract static class BaseTickCounter implements TickCounter
    {
        protected final SparkPlatform platform;
        protected final TickHook tickHook;
        private final int startTick;
        private int stopTick;
        
        BaseTickCounter(final SparkPlatform platform, final TickHook tickHook) {
            this.stopTick = -1;
            this.platform = platform;
            this.tickHook = tickHook;
            this.startTick = this.tickHook.getCurrentTick();
        }
        
        @Override
        public void stop() {
            this.stopTick = this.tickHook.getCurrentTick();
        }
        
        @Override
        public int getTotalTicks() {
            if (this.startTick == -1) {
                throw new IllegalStateException("start tick not recorded");
            }
            int stopTick = this.stopTick;
            if (stopTick == -1) {
                stopTick = this.tickHook.getCurrentTick();
            }
            return stopTick - this.startTick;
        }
    }
    
    public static final class NormalTickCounter extends BaseTickCounter
    {
        private int last;
        
        NormalTickCounter(final SparkPlatform platform, final TickHook tickHook) {
            super(platform, tickHook);
            this.last = this.tickHook.getCurrentTick();
        }
        
        @Override
        public int getCountedTicksThisWindowAndReset() {
            synchronized (this) {
                final int now = this.tickHook.getCurrentTick();
                final int ticks = now - this.last;
                this.last = now;
                return ticks;
            }
        }
    }
    
    public interface TickCounter
    {
        void stop();
        
        int getTotalTicks();
        
        int getCountedTicksThisWindowAndReset();
    }
}
