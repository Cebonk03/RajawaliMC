// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.aggregator;

import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.function.IntPredicate;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import java.util.List;

public interface DataAggregator
{
    List<ThreadNode> exportData();
    
    void pruneData(final IntPredicate p0);
    
    SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata();
}
