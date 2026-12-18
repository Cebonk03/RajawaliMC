package me.lucko.spark.paper.common.sampler.async;

import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.Type;

public class TickedAsyncDataAggregator extends AsyncDataAggregator {
   private final Runnable closeCallback;
   private final long tickLengthThreshold;
   private final ExceedingTicksFilter filter;

   protected TickedAsyncDataAggregator(ThreadGrouper threadGrouper, boolean ignoreSleeping, TickReporter tickReporter, int tickLengthThreshold) {
      super(threadGrouper, ignoreSleeping);
      this.tickLengthThreshold = TimeUnit.MILLISECONDS.toMicros(tickLengthThreshold);
      this.filter = new ExceedingTicksFilter(tickLengthThreshold);
      tickReporter.addCallback(this.filter);
      this.closeCallback = () -> tickReporter.removeCallback(this.filter);
   }

   @Override
   public void insertData(ProfileSegment element, int window) {
      long time = element.getTime();
      if (this.filter.duringExceedingTick(time)) {
         super.insertData(element, window);
      }
   }

   @Override
   public DataAggregator getMetadata() {
      return DataAggregator.newBuilder()
         .setType(Type.TICKED)
         .setThreadGrouper(this.threadGrouper.asProto())
         .setTickLengthThreshold(this.tickLengthThreshold)
         .setNumberOfIncludedTicks(this.filter.exceedingTicksCount())
         .build();
   }

   @Override
   public void close() {
      this.closeCallback.run();
   }
}
