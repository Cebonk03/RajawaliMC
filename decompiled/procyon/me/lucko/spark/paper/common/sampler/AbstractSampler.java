// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import java.util.Comparator;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import me.lucko.spark.paper.common.util.classfinder.ClassFinder;
import java.util.function.Supplier;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.paper.common.sampler.node.exporter.NodeExporter;
import me.lucko.spark.paper.common.sampler.window.ProtoTimeEncoder;
import java.util.function.Function;
import me.lucko.spark.paper.common.platform.SparkMetadata;
import me.lucko.spark.paper.common.sampler.aggregator.DataAggregator;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.logging.Level;
import java.util.Collection;
import java.util.Iterator;
import me.lucko.spark.paper.proto.SparkProtos;
import java.util.concurrent.CopyOnWriteArrayList;
import me.lucko.spark.paper.common.ws.ViewerSocket;
import java.util.List;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import me.lucko.spark.paper.common.sampler.window.WindowStatisticsCollector;
import me.lucko.spark.paper.common.SparkPlatform;

public abstract class AbstractSampler implements Sampler
{
    protected final SparkPlatform platform;
    protected final int interval;
    protected final ThreadDumper threadDumper;
    protected long startTime;
    protected final long autoEndTime;
    protected boolean background;
    protected final WindowStatisticsCollector windowStatisticsCollector;
    protected final CompletableFuture<Sampler> future;
    protected Map<String, GarbageCollectorStatistics> initialGcStats;
    protected List<ViewerSocket> viewerSockets;
    
    protected AbstractSampler(final SparkPlatform platform, final SamplerSettings settings) {
        this.startTime = -1L;
        this.future = new CompletableFuture<Sampler>();
        this.viewerSockets = new CopyOnWriteArrayList<ViewerSocket>();
        this.platform = platform;
        this.interval = settings.interval();
        this.threadDumper = settings.threadDumper();
        this.autoEndTime = settings.autoEndTime();
        this.background = settings.runningInBackground();
        this.windowStatisticsCollector = new WindowStatisticsCollector(platform);
    }
    
    @Override
    public long getStartTime() {
        if (this.startTime == -1L) {
            throw new IllegalStateException("Not yet started");
        }
        return this.startTime;
    }
    
    @Override
    public long getAutoEndTime() {
        return this.autoEndTime;
    }
    
    @Override
    public boolean isRunningInBackground() {
        return this.background;
    }
    
    @Override
    public CompletableFuture<Sampler> getFuture() {
        return this.future;
    }
    
    protected void recordInitialGcStats() {
        this.initialGcStats = GarbageCollectorStatistics.pollStats();
    }
    
    protected Map<String, GarbageCollectorStatistics> getInitialGcStats() {
        return this.initialGcStats;
    }
    
    @Override
    public Map<Integer, SparkProtos.WindowStatistics> exportWindowStatistics() {
        return this.windowStatisticsCollector.export();
    }
    
    @Override
    public void start() {
        this.startTime = System.currentTimeMillis();
    }
    
    @Override
    public void stop(final boolean cancelled) {
        this.windowStatisticsCollector.stop();
        for (final ViewerSocket viewerSocket : this.viewerSockets) {
            viewerSocket.processSamplerStopped(this);
        }
    }
    
    @Override
    public void attachSocket(final ViewerSocket socket) {
        this.viewerSockets.add(socket);
    }
    
    @Override
    public Collection<ViewerSocket> getAttachedSockets() {
        return this.viewerSockets;
    }
    
    protected void processWindowRotate() {
        this.viewerSockets.removeIf(socket -> {
            if (!socket.isOpen()) {
                return true;
            }
            else {
                socket.processWindowRotate(this);
                return false;
            }
        });
    }
    
    protected void sendStatisticsToSocket() {
        try {
            this.viewerSockets.removeIf(socket -> !socket.isOpen());
            if (this.viewerSockets.isEmpty()) {
                return;
            }
            final SparkProtos.PlatformStatistics platform = this.platform.getStatisticsProvider().getPlatformStatistics(this.getInitialGcStats(), false);
            final SparkProtos.SystemStatistics system = this.platform.getStatisticsProvider().getSystemStatistics();
            for (final ViewerSocket viewerSocket : this.viewerSockets) {
                viewerSocket.sendUpdatedStatistics(platform, system);
            }
        }
        catch (final Exception e) {
            this.platform.getPlugin().log(Level.WARNING, "Exception occurred while sending statistics to viewer", e);
        }
    }
    
    protected void writeMetadataToProto(final SparkSamplerProtos.SamplerData.Builder proto, final SparkPlatform platform, final CommandSender.Data creator, final String comment, final DataAggregator dataAggregator) {
        final SparkSamplerProtos.SamplerMetadata.Builder metadata = SparkSamplerProtos.SamplerMetadata.newBuilder().setSamplerEngine(this.getType().asProto()).setSamplerMode(this.getMode().asProto()).setStartTime(this.startTime).setInterval(this.interval).setThreadDumper(this.threadDumper.getMetadata()).setDataAggregator(dataAggregator.getMetadata());
        SparkMetadata.gather(platform, creator, (Map)this.getInitialGcStats()).writeTo(metadata);
        if (comment != null) {
            metadata.setComment(comment);
        }
        final String libraryVersion = this.getLibraryVersion();
        if (libraryVersion != null) {
            metadata.setSamplerEngineVersion(libraryVersion);
        }
        final int totalTicks = this.windowStatisticsCollector.getTotalTicks();
        if (totalTicks != -1) {
            metadata.setNumberOfTicks(totalTicks);
        }
        proto.setMetadata(metadata);
    }
    
    protected void writeDataToProto(final SparkSamplerProtos.SamplerData.Builder proto, final DataAggregator dataAggregator, final Function<ProtoTimeEncoder, NodeExporter> nodeExporterFunction, final ClassSourceLookup classSourceLookup, final Supplier<ClassFinder> classFinderSupplier) {
        final List<ThreadNode> data = dataAggregator.exportData();
        data.sort(Comparator.comparing((Function<? super ThreadNode, ? extends Comparable>)ThreadNode::getThreadLabel));
        final ClassSourceLookup.Visitor classSourceVisitor = ClassSourceLookup.createVisitor(classSourceLookup, classFinderSupplier);
        final ProtoTimeEncoder timeEncoder = new ProtoTimeEncoder(this.getMode().valueTransformer(), (List)data);
        final int[] keys;
        final int[] timeWindows = keys = timeEncoder.getKeys();
        for (final int timeWindow : keys) {
            proto.addTimeWindows(timeWindow);
        }
        this.windowStatisticsCollector.ensureHasStatisticsForAllWindows(timeWindows);
        proto.putAllTimeWindowStatistics((Map)this.windowStatisticsCollector.export());
        final NodeExporter exporter = nodeExporterFunction.apply(timeEncoder);
        for (final ThreadNode entry : data) {
            proto.addThreads(exporter.export(entry));
            classSourceVisitor.visit(entry);
        }
        if (classSourceVisitor.hasClassSourceMappings()) {
            proto.putAllClassSources(classSourceVisitor.getClassSourceMapping());
        }
        if (classSourceVisitor.hasMethodSourceMappings()) {
            proto.putAllMethodSources(classSourceVisitor.getMethodSourceMapping());
        }
        if (classSourceVisitor.hasLineSourceMappings()) {
            proto.putAllLineSources(classSourceVisitor.getLineSourceMapping());
        }
    }
}
