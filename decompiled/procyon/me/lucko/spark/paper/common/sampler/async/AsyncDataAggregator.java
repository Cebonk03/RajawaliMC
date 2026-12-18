// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.sampler.node.StackTraceNode;
import me.lucko.spark.paper.common.sampler.aggregator.AbstractDataAggregator;

public class AsyncDataAggregator extends AbstractDataAggregator implements AutoCloseable
{
    private static final StackTraceNode.Describer<AsyncStackTraceElement> STACK_TRACE_DESCRIBER;
    
    protected AsyncDataAggregator(final ThreadGrouper threadGrouper, final boolean ignoreSleeping) {
        super(threadGrouper, ignoreSleeping);
    }
    
    @Override
    public SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata() {
        return (SparkSamplerProtos.SamplerMetadata.DataAggregator)SparkSamplerProtos.SamplerMetadata.DataAggregator.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.DataAggregator.Type.SIMPLE).setThreadGrouper(this.threadGrouper.asProto()).build();
    }
    
    public void insertData(final ProfileSegment element, final int window) {
        if (this.ignoreSleeping && isSleeping(element)) {
            return;
        }
        try {
            final ThreadNode node = this.getNode(this.threadGrouper.getGroup(element.getNativeThreadId(), element.getThreadName()));
            node.log(AsyncDataAggregator.STACK_TRACE_DESCRIBER, element.getStackTrace(), element.getValue(), window);
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    private static boolean isSleeping(final ProfileSegment element) {
        final String threadState = element.getThreadState();
        if (threadState.equals("STATE_SLEEPING")) {
            return true;
        }
        final AsyncStackTraceElement[] stackTrace = element.getStackTrace();
        for (int i = 0; i < Math.min(3, stackTrace.length); ++i) {
            final String clazz = stackTrace[i].getClassName();
            final String method = stackTrace[i].getMethodName();
            if (AbstractDataAggregator.isSleeping(clazz, method)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void close() {
    }
    
    static {
        STACK_TRACE_DESCRIBER = ((element, parent) -> new StackTraceNode.AsyncDescription(element.getClassName(), element.getMethodName(), element.getMethodDescription()));
    }
}
