// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;

public class TickedAsyncDataAggregator extends AsyncDataAggregator
{
    private final Runnable closeCallback;
    private final long tickLengthThreshold;
    private final ExceedingTicksFilter filter;
    
    protected TickedAsyncDataAggregator(final ThreadGrouper threadGrouper, final boolean ignoreSleeping, final TickReporter tickReporter, final int tickLengthThreshold) {
        super(threadGrouper, ignoreSleeping);
        this.tickLengthThreshold = TimeUnit.MILLISECONDS.toMicros(tickLengthThreshold);
        tickReporter.addCallback((TickReporter.Callback)(this.filter = new ExceedingTicksFilter(tickLengthThreshold)));
        this.closeCallback = (() -> tickReporter.removeCallback((TickReporter.Callback)this.filter));
    }
    
    @Override
    public void insertData(final ProfileSegment element, final int window) {
        final long time = element.getTime();
        if (!this.filter.duringExceedingTick(time)) {
            return;
        }
        super.insertData(element, window);
    }
    
    @Override
    public SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata() {
        return (SparkSamplerProtos.SamplerMetadata.DataAggregator)SparkSamplerProtos.SamplerMetadata.DataAggregator.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.DataAggregator.Type.TICKED).setThreadGrouper(this.threadGrouper.asProto()).setTickLengthThreshold(this.tickLengthThreshold).setNumberOfIncludedTicks(this.filter.exceedingTicksCount()).build();
    }
    
    @Override
    public void close() {
        this.closeCallback.run();
    }
}
