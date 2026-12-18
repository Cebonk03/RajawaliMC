/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async;

import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.sampler.aggregator.AbstractDataAggregator;
import me.lucko.spark.paper.common.sampler.async.AsyncStackTraceElement;
import me.lucko.spark.paper.common.sampler.async.ProfileSegment;
import me.lucko.spark.paper.common.sampler.node.StackTraceNode;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import me.lucko.spark.paper.proto.SparkSamplerProtos;

public class AsyncDataAggregator
extends AbstractDataAggregator
implements AutoCloseable {
    private static final StackTraceNode.Describer<AsyncStackTraceElement> STACK_TRACE_DESCRIBER = (element, parent) -> new StackTraceNode.AsyncDescription(element.getClassName(), element.getMethodName(), element.getMethodDescription());
    private static transient /* synthetic */ String AfLmccjSCi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected AsyncDataAggregator(ThreadGrouper threadGrouper, boolean ignoreSleeping) {
        super(threadGrouper, ignoreSleeping);
    }

    @Override
    public SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata() {
        return (SparkSamplerProtos.SamplerMetadata.DataAggregator)SparkSamplerProtos.SamplerMetadata.DataAggregator.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.DataAggregator.Type.SIMPLE).setThreadGrouper(this.threadGrouper.asProto()).build();
    }

    public void insertData(ProfileSegment element, int window) {
        if (this.ignoreSleeping && AsyncDataAggregator.isSleeping(element)) {
            return;
        }
        try {
            ThreadNode node = this.getNode(this.threadGrouper.getGroup(element.getNativeThreadId(), element.getThreadName()));
            node.log(STACK_TRACE_DESCRIBER, element.getStackTrace(), element.getValue(), window);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean isSleeping(ProfileSegment element) {
        String threadState = element.getThreadState();
        if (threadState.equals("STATE_SLEEPING")) {
            return true;
        }
        AsyncStackTraceElement[] stackTrace = element.getStackTrace();
        for (int i = 0; i < Math.min(3, stackTrace.length); ++i) {
            String method;
            String clazz = stackTrace[i].getClassName();
            if (!AsyncDataAggregator.isSleeping(clazz, method = stackTrace[i].getMethodName())) continue;
            return true;
        }
        return false;
    }

    @Override
    public void close() {
    }
}

