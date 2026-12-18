// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.profiling;

import java.util.HashSet;
import net.minecraft.util.profiling.ProfilerFiller;
import com.google.common.collect.Lists;
import java.time.Instant;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ActiveProfiler;
import java.util.concurrent.TimeUnit;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Set;
import net.minecraft.util.profiling.ProfileCollector;
import java.util.function.LongSupplier;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import java.util.concurrent.Executor;
import net.minecraft.util.profiling.ContinuousProfiler;
import net.minecraft.util.profiling.metrics.storage.RecordedDeviation;
import java.util.List;
import net.minecraft.util.profiling.metrics.MetricSampler;
import java.util.Map;
import java.nio.file.Path;
import java.util.function.Consumer;

public class ActiveMetricsRecorder implements MetricsRecorder
{
    public static final int PROFILING_MAX_DURATION_SECONDS = 10;
    private static Consumer<Path> globalOnReportFinished;
    private final Map<MetricSampler, List<RecordedDeviation>> deviationsBySampler;
    private final ContinuousProfiler taskProfiler;
    private final Executor ioExecutor;
    private final MetricsPersister metricsPersister;
    private final Consumer<ProfileResults> onProfilingEnd;
    private final Consumer<Path> onReportFinished;
    private final MetricsSamplerProvider metricsSamplerProvider;
    private final LongSupplier wallTimeSource;
    private final long deadlineNano;
    private int currentTick;
    private ProfileCollector singleTickProfiler;
    private volatile boolean killSwitch;
    private Set<MetricSampler> thisTickSamplers;
    
    private ActiveMetricsRecorder(final MetricsSamplerProvider metricsSamplerProvider, final LongSupplier wallTimeSource, final Executor ioExecutor, final MetricsPersister metricPersister, final Consumer<ProfileResults> onProfilerEnd, final Consumer<Path> onReportFinished) {
        this.deviationsBySampler = new Object2ObjectOpenHashMap<MetricSampler, List<RecordedDeviation>>();
        this.thisTickSamplers = (Set<MetricSampler>)ImmutableSet.of();
        this.metricsSamplerProvider = metricsSamplerProvider;
        this.wallTimeSource = wallTimeSource;
        this.taskProfiler = new ContinuousProfiler(wallTimeSource, () -> this.currentTick, () -> false);
        this.ioExecutor = ioExecutor;
        this.metricsPersister = metricPersister;
        this.onProfilingEnd = onProfilerEnd;
        this.onReportFinished = ((ActiveMetricsRecorder.globalOnReportFinished == null) ? onReportFinished : onReportFinished.andThen(ActiveMetricsRecorder.globalOnReportFinished));
        this.deadlineNano = wallTimeSource.getAsLong() + TimeUnit.NANOSECONDS.convert(10L, TimeUnit.SECONDS);
        this.singleTickProfiler = new ActiveProfiler(this.wallTimeSource, () -> this.currentTick, () -> true);
        this.taskProfiler.enable();
    }
    
    public static ActiveMetricsRecorder createStarted(final MetricsSamplerProvider metricsSamplerProvider, final LongSupplier wallTimeSource, final Executor ioExecutor, final MetricsPersister metricsPersister, final Consumer<ProfileResults> onProfilerEnd, final Consumer<Path> onReportFinished) {
        return new ActiveMetricsRecorder(metricsSamplerProvider, wallTimeSource, ioExecutor, metricsPersister, onProfilerEnd, onReportFinished);
    }
    
    @Override
    public synchronized void end() {
        if (this.isRecording()) {
            this.killSwitch = true;
        }
    }
    
    @Override
    public synchronized void cancel() {
        if (this.isRecording()) {
            this.singleTickProfiler = InactiveProfiler.INSTANCE;
            this.onProfilingEnd.accept(EmptyProfileResults.EMPTY);
            this.cleanup(this.thisTickSamplers);
        }
    }
    
    @Override
    public void startTick() {
        this.verifyStarted();
        this.thisTickSamplers = this.metricsSamplerProvider.samplers(() -> this.singleTickProfiler);
        for (final MetricSampler metricSampler : this.thisTickSamplers) {
            metricSampler.onStartTick();
        }
        ++this.currentTick;
    }
    
    @Override
    public void endTick() {
        this.verifyStarted();
        if (this.currentTick != 0) {
            for (final MetricSampler metricSampler : this.thisTickSamplers) {
                metricSampler.onEndTick(this.currentTick);
                if (metricSampler.triggersThreshold()) {
                    final RecordedDeviation recordedDeviation = new RecordedDeviation(Instant.now(), this.currentTick, this.singleTickProfiler.getResults());
                    this.deviationsBySampler.computeIfAbsent(metricSampler, metricSampler1 -> Lists.newArrayList()).add(recordedDeviation);
                }
            }
            if (!this.killSwitch && this.wallTimeSource.getAsLong() <= this.deadlineNano) {
                this.singleTickProfiler = new ActiveProfiler(this.wallTimeSource, () -> this.currentTick, () -> true);
            }
            else {
                this.killSwitch = false;
                final ProfileResults results = this.taskProfiler.getResults();
                this.singleTickProfiler = InactiveProfiler.INSTANCE;
                this.onProfilingEnd.accept(results);
                this.scheduleSaveResults(results);
            }
        }
    }
    
    @Override
    public boolean isRecording() {
        return this.taskProfiler.isEnabled();
    }
    
    @Override
    public ProfilerFiller getProfiler() {
        return ProfilerFiller.combine(this.taskProfiler.getFiller(), this.singleTickProfiler);
    }
    
    private void verifyStarted() {
        if (!this.isRecording()) {
            throw new IllegalStateException("Not started!");
        }
    }
    
    private void scheduleSaveResults(final ProfileResults results) {
        final HashSet<MetricSampler> set = new HashSet<MetricSampler>(this.thisTickSamplers);
        this.ioExecutor.execute(() -> {
            final Path path = this.metricsPersister.saveReports(set, this.deviationsBySampler, results);
            this.cleanup(set);
            this.onReportFinished.accept(path);
        });
    }
    
    private void cleanup(final Collection<MetricSampler> samplers) {
        for (final MetricSampler metricSampler : samplers) {
            metricSampler.onFinished();
        }
        this.deviationsBySampler.clear();
        this.taskProfiler.disable();
    }
    
    public static void registerGlobalCompletionCallback(final Consumer<Path> globalOnReportFinished) {
        ActiveMetricsRecorder.globalOnReportFinished = globalOnReportFinished;
    }
    
    static {
        ActiveMetricsRecorder.globalOnReportFinished = null;
    }
}
