/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.List;
import java.util.function.IntPredicate;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import me.lucko.spark.paper.proto.SparkSamplerProtos;

public interface DataAggregator {
    public List<ThreadNode> exportData();

    public void pruneData(IntPredicate var1);

    public SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata();
}

