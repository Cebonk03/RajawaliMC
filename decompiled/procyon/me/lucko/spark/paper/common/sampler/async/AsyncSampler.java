// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

import me.lucko.spark.paper.common.sampler.node.exporter.NodeExporter;
import me.lucko.spark.paper.common.sampler.window.ProtoTimeEncoder;
import java.util.function.Function;
import java.util.Objects;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.paper.common.sampler.aggregator.DataAggregator;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import me.lucko.spark.paper.common.sampler.Sampler;
import me.lucko.spark.paper.common.sampler.SamplerMode;
import me.lucko.spark.paper.common.sampler.SamplerType;
import me.lucko.spark.paper.common.ws.ViewerSocket;
import java.util.function.IntPredicate;
import java.util.logging.Level;
import me.lucko.spark.paper.common.tick.TickHook;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.sampler.window.ProfilingWindowUtils;
import java.util.concurrent.Executors;
import me.lucko.spark.paper.common.util.SparkThreadFactory;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import me.lucko.spark.paper.common.sampler.SamplerSettings;
import me.lucko.spark.paper.common.SparkPlatform;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledExecutorService;
import me.lucko.spark.paper.common.sampler.AbstractSampler;

public class AsyncSampler extends AbstractSampler
{
    private final SampleCollector<?> sampleCollector;
    private final AsyncProfilerAccess profilerAccess;
    private final AsyncDataAggregator dataAggregator;
    private final boolean forceNanoTime;
    private final Object[] currentJobMutex;
    private AsyncProfilerJob currentJob;
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> socketStatisticsTask;
    
    public AsyncSampler(final SparkPlatform platform, final SamplerSettings settings, final SampleCollector<?> collector) {
        this(platform, settings, collector, new AsyncDataAggregator(settings.threadGrouper(), settings.ignoreSleeping()), false);
    }
    
    public AsyncSampler(final SparkPlatform platform, final SamplerSettings settings, final SampleCollector<?> collector, final int tickLengthThreshold) {
        this(platform, settings, collector, new TickedAsyncDataAggregator(settings.threadGrouper(), settings.ignoreSleeping(), platform.getTickReporter(), tickLengthThreshold), true);
    }
    
    private AsyncSampler(final SparkPlatform platform, final SamplerSettings settings, final SampleCollector<?> collector, final AsyncDataAggregator dataAggregator, final boolean forceNanoTime) {
        super(platform, settings);
        this.currentJobMutex = new Object[0];
        this.sampleCollector = collector;
        this.dataAggregator = dataAggregator;
        this.forceNanoTime = forceNanoTime;
        this.profilerAccess = AsyncProfilerAccess.getInstance(platform);
        this.scheduler = Executors.newSingleThreadScheduledExecutor(new ThreadFactoryBuilder().setNameFormat("spark-async-sampler-worker-thread").setUncaughtExceptionHandler(SparkThreadFactory.EXCEPTION_HANDLER).build());
    }
    
    @Override
    public void start() {
        super.start();
        final TickHook tickHook = this.platform.getTickHook();
        if (tickHook != null) {
            this.windowStatisticsCollector.startCountingTicks(tickHook);
        }
        final int window = ProfilingWindowUtils.windowNow();
        final AsyncProfilerJob job = this.profilerAccess.startNewProfilerJob();
        job.init(this.platform, this.sampleCollector, this.threadDumper, window, this.background, this.forceNanoTime);
        job.start();
        this.windowStatisticsCollector.recordWindowStartTime(window);
        this.currentJob = job;
        final boolean shouldNotRotate = this.sampleCollector instanceof SampleCollector.Allocation && ((SampleCollector.Allocation)this.sampleCollector).isLiveOnly();
        if (!shouldNotRotate) {
            this.scheduler.scheduleAtFixedRate(this::rotateProfilerJob, 60L, 60L, TimeUnit.SECONDS);
        }
        this.recordInitialGcStats();
        this.scheduleTimeout();
    }
    
    private void rotateProfilerJob() {
        try {
            synchronized (this.currentJobMutex) {
                final AsyncProfilerJob previousJob = this.currentJob;
                if (previousJob == null) {
                    return;
                }
                try {
                    previousJob.stop();
                }
                catch (final Exception e) {
                    this.platform.getPlugin().log(Level.WARNING, "Failed to stop previous profiler job", e);
                }
                final int window = previousJob.getWindow() + 1;
                final AsyncProfilerJob newJob = this.profilerAccess.startNewProfilerJob();
                newJob.init(this.platform, this.sampleCollector, this.threadDumper, window, this.background, this.forceNanoTime);
                newJob.start();
                this.windowStatisticsCollector.recordWindowStartTime(window);
                this.currentJob = newJob;
                try {
                    this.windowStatisticsCollector.measureNow(previousJob.getWindow());
                }
                catch (final Exception e2) {
                    this.platform.getPlugin().log(Level.WARNING, "Failed to measure window statistics", e2);
                }
                previousJob.aggregate(this.dataAggregator);
                final IntPredicate predicate = ProfilingWindowUtils.keepHistoryBefore(window);
                this.dataAggregator.pruneData(predicate);
                this.windowStatisticsCollector.pruneStatistics(predicate);
                this.scheduler.execute(() -> rec$.processWindowRotate());
            }
        }
        catch (final Throwable e3) {
            this.platform.getPlugin().log(Level.WARNING, "Exception occurred while rotating profiler job", e3);
        }
    }
    
    private void scheduleTimeout() {
        if (this.autoEndTime == -1L) {
            return;
        }
        final long delay = this.autoEndTime - System.currentTimeMillis();
        if (delay <= 0L) {
            return;
        }
        this.scheduler.schedule(() -> {
            try {
                this.stop(false);
                this.future.complete(this);
            }
            catch (final Exception e) {
                this.future.completeExceptionally(e);
            }
        }, delay, TimeUnit.MILLISECONDS);
    }
    
    @Override
    public void stop(final boolean cancelled) {
        super.stop(cancelled);
        synchronized (this.currentJobMutex) {
            this.currentJob.stop();
            if (!cancelled) {
                this.windowStatisticsCollector.measureNow(this.currentJob.getWindow());
                this.currentJob.aggregate(this.dataAggregator);
            }
            else {
                this.currentJob.deleteOutputFile();
            }
            this.currentJob = null;
        }
        if (this.socketStatisticsTask != null) {
            this.socketStatisticsTask.cancel(false);
        }
        if (this.scheduler != null) {
            this.scheduler.shutdown();
            this.scheduler = null;
        }
        this.dataAggregator.close();
    }
    
    @Override
    public void attachSocket(final ViewerSocket socket) {
        super.attachSocket(socket);
        if (this.socketStatisticsTask == null) {
            this.socketStatisticsTask = this.scheduler.scheduleAtFixedRate(() -> rec$.sendStatisticsToSocket(), 10L, 10L, TimeUnit.SECONDS);
        }
    }
    
    @Override
    public SamplerType getType() {
        return SamplerType.ASYNC;
    }
    
    @Override
    public String getLibraryVersion() {
        return this.profilerAccess.getVersion();
    }
    
    @Override
    public SamplerMode getMode() {
        return this.sampleCollector.getMode();
    }
    
    @Override
    public SparkSamplerProtos.SamplerData toProto(final SparkPlatform platform, final Sampler.ExportProps exportProps) {
        final SparkSamplerProtos.SamplerData.Builder proto = SparkSamplerProtos.SamplerData.newBuilder();
        if (exportProps.channelInfo() != null) {
            proto.setChannelInfo(exportProps.channelInfo());
        }
        this.writeMetadataToProto(proto, platform, exportProps.creator(), exportProps.comment(), this.dataAggregator);
        final SparkSamplerProtos.SamplerData.Builder proto2 = proto;
        final AsyncDataAggregator dataAggregator = this.dataAggregator;
        final Function<ProtoTimeEncoder, AsyncNodeExporter> nodeExporterFunction = AsyncNodeExporter::new;
        final ClassSourceLookup classSourceLookup = exportProps.classSourceLookup().get();
        Objects.requireNonNull(platform);
        this.writeDataToProto(proto2, dataAggregator, (Function<ProtoTimeEncoder, NodeExporter>)nodeExporterFunction, classSourceLookup, platform::createClassFinder);
        return (SparkSamplerProtos.SamplerData)proto.build();
    }
}
