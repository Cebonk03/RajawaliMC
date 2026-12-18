// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.time.Duration;
import java.util.function.Supplier;
import net.minecraft.util.Util;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import com.google.common.collect.Lists;
import net.minecraft.util.profiling.metrics.MetricCategory;
import org.apache.commons.lang3.tuple.Pair;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.IntSupplier;
import java.util.Map;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.List;
import org.slf4j.Logger;

public class ActiveProfiler implements ProfileCollector
{
    private static final long WARNING_TIME_NANOS;
    private static final Logger LOGGER;
    private final List<String> paths;
    private final LongList startTimes;
    private final Map<String, PathEntry> entries;
    private final IntSupplier getTickTime;
    private final LongSupplier getRealTime;
    private final long startTimeNano;
    private final int startTimeTicks;
    private String path;
    private boolean started;
    private PathEntry currentEntry;
    private final BooleanSupplier suppressWarnings;
    private final Set<Pair<String, MetricCategory>> chartedPaths;
    
    public ActiveProfiler(final LongSupplier getRealTime, final IntSupplier getTickTime, final BooleanSupplier suppressWarnings) {
        this.paths = (List<String>)Lists.newArrayList();
        this.startTimes = new LongArrayList();
        this.entries = (Map<String, PathEntry>)Maps.newHashMap();
        this.path = "";
        this.chartedPaths = new ObjectArraySet<Pair<String, MetricCategory>>();
        this.startTimeNano = getRealTime.getAsLong();
        this.getRealTime = getRealTime;
        this.startTimeTicks = getTickTime.getAsInt();
        this.getTickTime = getTickTime;
        this.suppressWarnings = suppressWarnings;
    }
    
    @Override
    public void startTick() {
        if (this.started) {
            ActiveProfiler.LOGGER.error("Profiler tick already started - missing endTick()?");
        }
        else {
            this.started = true;
            this.path = "";
            this.paths.clear();
            this.push("root");
        }
    }
    
    @Override
    public void endTick() {
        if (!this.started) {
            ActiveProfiler.LOGGER.error("Profiler tick already ended - missing startTick()?");
        }
        else {
            this.pop();
            this.started = false;
            if (!this.path.isEmpty()) {
                ActiveProfiler.LOGGER.error("Profiler tick ended before path was fully popped (remainder: '{}'). Mismatched push/pop?", LogUtils.defer(() -> ProfileResults.demanglePath(this.path)));
            }
        }
    }
    
    @Override
    public void push(final String name) {
        if (!this.started) {
            ActiveProfiler.LOGGER.error("Cannot push '{}' to profiler if profiler tick hasn't started - missing startTick()?", name);
        }
        else {
            if (!this.path.isEmpty()) {
                this.path = this.path;
            }
            this.path += name;
            this.paths.add(this.path);
            this.startTimes.add(Util.getNanos());
            this.currentEntry = null;
        }
    }
    
    @Override
    public void push(final Supplier<String> nameSupplier) {
        this.push(nameSupplier.get());
    }
    
    @Override
    public void markForCharting(final MetricCategory category) {
        this.chartedPaths.add(Pair.of(this.path, category));
    }
    
    @Override
    public void pop() {
        if (!this.started) {
            ActiveProfiler.LOGGER.error("Cannot pop from profiler if profiler tick hasn't started - missing startTick()?");
        }
        else if (this.startTimes.isEmpty()) {
            ActiveProfiler.LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
        }
        else {
            final long nanos = Util.getNanos();
            final long l = this.startTimes.removeLong(this.startTimes.size() - 1);
            this.paths.removeLast();
            final long l2 = nanos - l;
            final PathEntry currentEntry2;
            final PathEntry currentEntry = currentEntry2 = this.getCurrentEntry();
            currentEntry2.accumulatedDuration += l2;
            final PathEntry pathEntry = currentEntry;
            ++pathEntry.count;
            currentEntry.maxDuration = Math.max(currentEntry.maxDuration, l2);
            currentEntry.minDuration = Math.min(currentEntry.minDuration, l2);
            if (l2 > ActiveProfiler.WARNING_TIME_NANOS && !this.suppressWarnings.getAsBoolean()) {
                ActiveProfiler.LOGGER.warn("Something's taking too long! '{}' took aprox {} ms", LogUtils.defer(() -> ProfileResults.demanglePath(this.path)), LogUtils.defer(() -> l1 / 1000000.0));
            }
            this.path = (this.paths.isEmpty() ? "" : this.paths.getLast());
            this.currentEntry = null;
        }
    }
    
    @Override
    public void popPush(final String name) {
        this.pop();
        this.push(name);
    }
    
    @Override
    public void popPush(final Supplier<String> nameSupplier) {
        this.pop();
        this.push(nameSupplier);
    }
    
    private PathEntry getCurrentEntry() {
        if (this.currentEntry == null) {
            this.currentEntry = this.entries.computeIfAbsent(this.path, string -> new PathEntry());
        }
        return this.currentEntry;
    }
    
    @Override
    public void incrementCounter(final String counterName, final int increment) {
        this.getCurrentEntry().counters.addTo((Object)counterName, (long)increment);
    }
    
    @Override
    public void incrementCounter(final Supplier<String> counterNameSupplier, final int increment) {
        this.getCurrentEntry().counters.addTo((Object)counterNameSupplier.get(), (long)increment);
    }
    
    @Override
    public ProfileResults getResults() {
        return new FilledProfileResults(this.entries, this.startTimeNano, this.startTimeTicks, this.getRealTime.getAsLong(), this.getTickTime.getAsInt());
    }
    
    @Override
    public PathEntry getEntry(final String entryId) {
        return this.entries.get(entryId);
    }
    
    @Override
    public Set<Pair<String, MetricCategory>> getChartedPaths() {
        return this.chartedPaths;
    }
    
    static {
        WARNING_TIME_NANOS = Duration.ofMillis(100L).toNanos();
        LOGGER = LogUtils.getLogger();
    }
    
    public static class PathEntry implements ProfilerPathEntry
    {
        long maxDuration;
        long minDuration;
        long accumulatedDuration;
        long count;
        final Object2LongOpenHashMap<String> counters;
        
        public PathEntry() {
            this.maxDuration = Long.MIN_VALUE;
            this.minDuration = Long.MAX_VALUE;
            this.counters = (Object2LongOpenHashMap<String>)new Object2LongOpenHashMap();
        }
        
        @Override
        public long getDuration() {
            return this.accumulatedDuration;
        }
        
        @Override
        public long getMaxDuration() {
            return this.maxDuration;
        }
        
        @Override
        public long getCount() {
            return this.count;
        }
        
        @Override
        public Object2LongMap<String> getCounters() {
            return Object2LongMaps.unmodifiable((Object2LongMap)this.counters);
        }
    }
}
