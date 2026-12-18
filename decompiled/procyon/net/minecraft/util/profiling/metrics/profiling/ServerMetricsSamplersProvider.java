// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.profiling;

import oshi.hardware.CentralProcessor;
import oshi.SystemInfo;
import com.mojang.logging.LogUtils;
import java.util.function.ToDoubleFunction;
import java.util.concurrent.TimeUnit;
import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import net.minecraft.util.profiling.ProfileCollector;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.util.profiling.metrics.MetricsRegistry;
import net.minecraft.SystemReport;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.util.profiling.metrics.MetricCategory;
import java.util.stream.IntStream;
import com.google.common.collect.ImmutableSet;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.function.LongSupplier;
import net.minecraft.util.profiling.metrics.MetricSampler;
import java.util.Set;
import org.slf4j.Logger;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;

public class ServerMetricsSamplersProvider implements MetricsSamplerProvider
{
    private static final Logger LOGGER;
    private final Set<MetricSampler> samplers;
    private final ProfilerSamplerAdapter samplerFactory;
    
    public ServerMetricsSamplersProvider(final LongSupplier timeSource, final boolean dedicatedServer) {
        this.samplers = new ObjectOpenHashSet<MetricSampler>();
        this.samplerFactory = new ProfilerSamplerAdapter();
        this.samplers.add(tickTimeSampler(timeSource));
        if (dedicatedServer) {
            this.samplers.addAll(runtimeIndependentSamplers());
        }
    }
    
    public static Set<MetricSampler> runtimeIndependentSamplers() {
        final ImmutableSet.Builder<MetricSampler> builder = ImmutableSet.builder();
        try {
            final CpuStats cpuStats = new CpuStats();
            final Stream<Object> mapToObj = IntStream.range(0, cpuStats.nrOfCpus).mapToObj(i -> MetricSampler.create("cpu#" + i, MetricCategory.CPU, () -> cpuStats.loadForCpu(i)));
            final ImmutableSet.Builder<MetricSampler> obj = builder;
            Objects.requireNonNull(obj);
            mapToObj.forEach(obj::add);
        }
        catch (final Throwable var2) {
            ServerMetricsSamplersProvider.LOGGER.warn("Failed to query cpu, no cpu stats will be recorded", var2);
        }
        builder.add(MetricSampler.create("heap MiB", MetricCategory.JVM, () -> SystemReport.sizeInMiB(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory())));
        builder.addAll(MetricsRegistry.INSTANCE.getRegisteredSamplers());
        return builder.build();
    }
    
    @Override
    public Set<MetricSampler> samplers(final Supplier<ProfileCollector> profiles) {
        this.samplers.addAll(this.samplerFactory.newSamplersFoundInProfiler(profiles));
        return this.samplers;
    }
    
    public static MetricSampler tickTimeSampler(final LongSupplier timeSource) {
        final Stopwatch stopwatch = Stopwatch.createUnstarted(new Ticker() {
            @Override
            public long read() {
                return timeSource.getAsLong();
            }
        });
        final ToDoubleFunction<Stopwatch> toDoubleFunction = stopwatch1 -> {
            if (stopwatch1.isRunning()) {
                stopwatch1.stop();
            }
            final long l = stopwatch1.elapsed(TimeUnit.NANOSECONDS);
            stopwatch1.reset();
            return (double)l;
        };
        final MetricSampler.ValueIncreasedByPercentage valueIncreasedByPercentage = new MetricSampler.ValueIncreasedByPercentage(2.0f);
        return MetricSampler.builder("ticktime", MetricCategory.TICK_LOOP, toDoubleFunction, stopwatch).withBeforeTick(Stopwatch::start).withThresholdAlert(valueIncreasedByPercentage).build();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static class CpuStats
    {
        private final SystemInfo systemInfo;
        private final CentralProcessor processor;
        public final int nrOfCpus;
        private long[][] previousCpuLoadTick;
        private double[] currentLoad;
        private long lastPollMs;
        
        CpuStats() {
            this.systemInfo = new SystemInfo();
            this.processor = this.systemInfo.getHardware().getProcessor();
            this.nrOfCpus = this.processor.getLogicalProcessorCount();
            this.previousCpuLoadTick = this.processor.getProcessorCpuLoadTicks();
            this.currentLoad = this.processor.getProcessorCpuLoadBetweenTicks(this.previousCpuLoadTick);
        }
        
        public double loadForCpu(final int index) {
            final long l = System.currentTimeMillis();
            if (this.lastPollMs == 0L || this.lastPollMs + 501L < l) {
                this.currentLoad = this.processor.getProcessorCpuLoadBetweenTicks(this.previousCpuLoadTick);
                this.previousCpuLoadTick = this.processor.getProcessorCpuLoadTicks();
                this.lastPollMs = l;
            }
            return this.currentLoad[index] * 100.0;
        }
    }
}
