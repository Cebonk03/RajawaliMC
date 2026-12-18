// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import me.lucko.spark.paper.common.sampler.java.JavaSampler;
import me.lucko.spark.paper.common.sampler.async.AsyncSampler;
import me.lucko.spark.paper.common.sampler.async.SampleCollector;
import java.util.logging.Level;
import me.lucko.spark.paper.common.sampler.async.AsyncProfilerAccess;
import me.lucko.spark.paper.common.SparkPlatform;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.tick.TickHook;
import java.util.function.Supplier;

public class SamplerBuilder
{
    private SamplerMode mode;
    private double samplingInterval;
    private boolean ignoreSleeping;
    private boolean forceJavaSampler;
    private boolean allocLiveOnly;
    private long autoEndTime;
    private boolean background;
    private ThreadDumper threadDumper;
    private Supplier<ThreadGrouper> threadGrouper;
    private int ticksOver;
    private TickHook tickHook;
    
    public SamplerBuilder() {
        this.mode = SamplerMode.EXECUTION;
        this.samplingInterval = -1.0;
        this.ignoreSleeping = false;
        this.forceJavaSampler = false;
        this.allocLiveOnly = false;
        this.autoEndTime = -1L;
        this.background = false;
        this.threadDumper = ThreadDumper.ALL;
        this.threadGrouper = ThreadGrouper.BY_NAME;
        this.ticksOver = -1;
        this.tickHook = null;
    }
    
    public SamplerBuilder mode(final SamplerMode mode) {
        this.mode = mode;
        return this;
    }
    
    public SamplerBuilder samplingInterval(final double samplingInterval) {
        this.samplingInterval = samplingInterval;
        return this;
    }
    
    public SamplerBuilder completeAfter(final long timeout, final TimeUnit unit) {
        if (timeout <= 0L) {
            throw new IllegalArgumentException("timeout > 0");
        }
        this.autoEndTime = System.currentTimeMillis() + unit.toMillis(timeout);
        return this;
    }
    
    public SamplerBuilder background(final boolean background) {
        this.background = background;
        return this;
    }
    
    public SamplerBuilder threadDumper(final ThreadDumper threadDumper) {
        this.threadDumper = threadDumper;
        return this;
    }
    
    public SamplerBuilder threadGrouper(final Supplier<ThreadGrouper> threadGrouper) {
        this.threadGrouper = threadGrouper;
        return this;
    }
    
    public SamplerBuilder ticksOver(final int ticksOver, final TickHook tickHook) {
        this.ticksOver = ticksOver;
        this.tickHook = tickHook;
        return this;
    }
    
    public SamplerBuilder ignoreSleeping(final boolean ignoreSleeping) {
        this.ignoreSleeping = ignoreSleeping;
        return this;
    }
    
    public SamplerBuilder forceJavaSampler(final boolean forceJavaSampler) {
        this.forceJavaSampler = forceJavaSampler;
        return this;
    }
    
    public SamplerBuilder allocLiveOnly(final boolean allocLiveOnly) {
        this.allocLiveOnly = allocLiveOnly;
        return this;
    }
    
    public Sampler start(final SparkPlatform platform) throws UnsupportedOperationException {
        if (this.samplingInterval <= 0.0) {
            throw new IllegalArgumentException("samplingInterval = " + this.samplingInterval);
        }
        final AsyncProfilerAccess asyncProfiler = AsyncProfilerAccess.getInstance(platform);
        final boolean onlyTicksOverMode = this.ticksOver != -1 && this.tickHook != null;
        boolean canUseAsyncProfiler = asyncProfiler.checkSupported(platform) && (!onlyTicksOverMode || platform.getTickReporter() != null);
        if (this.mode == SamplerMode.ALLOCATION) {
            if (!canUseAsyncProfiler || !asyncProfiler.checkAllocationProfilingSupported(platform)) {
                throw new UnsupportedOperationException("Allocation profiling is not supported on your system. Check the console for more info.");
            }
            if (this.ignoreSleeping) {
                platform.getPlugin().log(Level.WARNING, "Ignoring sleeping threads is not supported in allocation profiling mode. Sleeping threads will be included in the results.");
            }
        }
        if (this.forceJavaSampler) {
            canUseAsyncProfiler = false;
        }
        final int interval = (int)((this.mode == SamplerMode.EXECUTION) ? (this.samplingInterval * 1000.0) : this.samplingInterval);
        final SamplerSettings settings = new SamplerSettings(interval, this.threadDumper, this.threadGrouper.get(), this.autoEndTime, this.background, this.ignoreSleeping);
        Sampler sampler;
        if (canUseAsyncProfiler) {
            final SampleCollector<?> collector = (SampleCollector<?>)((this.mode == SamplerMode.ALLOCATION) ? new SampleCollector.Allocation(interval, this.allocLiveOnly) : new SampleCollector.Execution(interval));
            sampler = (onlyTicksOverMode ? new AsyncSampler(platform, settings, collector, this.ticksOver) : new AsyncSampler(platform, settings, collector));
        }
        else {
            sampler = (Sampler)(onlyTicksOverMode ? new JavaSampler(platform, settings, this.tickHook, this.ticksOver) : new JavaSampler(platform, settings));
        }
        sampler.start();
        return sampler;
    }
}
