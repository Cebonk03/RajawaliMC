package me.lucko.spark.paper.common.sampler;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface ThreadGrouper {
   Supplier<ThreadGrouper> BY_NAME = ThreadGrouper.ByName::new;
   Supplier<ThreadGrouper> BY_POOL = ThreadGrouper.ByPool::new;
   Supplier<ThreadGrouper> AS_ONE = ThreadGrouper.AsOne::new;

   String getGroup(long var1, String var3);

   String getLabel(String var1);

   me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto();

   static Supplier<ThreadGrouper> parseConfigSetting(String setting) {
      switch (setting) {
         case "as-one":
            return AS_ONE;
         case "by-name":
            return BY_NAME;
         default:
            return BY_POOL;
      }
   }

   class AsOne implements ThreadGrouper {
      private final Set<Long> seen = ConcurrentHashMap.newKeySet();

      @Override
      public String getGroup(long threadId, String threadName) {
         this.seen.add(threadId);
         return "root";
      }

      @Override
      public String getLabel(String group) {
         return "All (x" + this.seen.size() + ")";
      }

      @Override
      public me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
         return me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.AS_ONE;
      }
   }

   class ByName implements ThreadGrouper {
      @Override
      public String getGroup(long threadId, String threadName) {
         return threadName;
      }

      @Override
      public String getLabel(String group) {
         return group;
      }

      @Override
      public me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
         return me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.BY_NAME;
      }
   }

   class ByPool implements ThreadGrouper {
      private static final Pattern PATTERN = Pattern.compile("^(.*?)[-# ]+\\d+$");
      private final Map<Long, String> cache = new ConcurrentHashMap<>();
      private final Map<String, Set<Long>> seen = new ConcurrentHashMap<>();

      @Override
      public String getGroup(long threadId, String threadName) {
         String cached = this.cache.get(threadId);
         if (cached != null) {
            return cached;
         }

         Matcher matcher = PATTERN.matcher(threadName);
         if (!matcher.matches()) {
            return threadName;
         }

         String group = matcher.group(1).trim();
         this.cache.put(threadId, group);
         this.seen.computeIfAbsent(group, g -> ConcurrentHashMap.newKeySet()).add(threadId);
         return group;
      }

      @Override
      public String getLabel(String group) {
         int count = this.seen.getOrDefault(group, Collections.emptySet()).size();
         return count == 0 ? group : group + " (x" + count + ")";
      }

      @Override
      public me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
         return me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.BY_POOL;
      }
   }
}
