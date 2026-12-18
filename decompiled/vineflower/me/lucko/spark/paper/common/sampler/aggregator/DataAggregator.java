package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.List;
import java.util.function.IntPredicate;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;

public interface DataAggregator {
   List<ThreadNode> exportData();

   void pruneData(IntPredicate var1);

   me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator getMetadata();
}
