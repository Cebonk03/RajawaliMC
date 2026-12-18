package me.lucko.spark.paper.proto;

import java.util.List;
import java.util.Map;
import me.lucko.spark.paper.lib.protobuf.MessageLiteOrBuilder;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SocketChannelInfo;
import me.lucko.spark.paper.proto.SparkSamplerProtos.ThreadNode;

public interface SparkSamplerProtos$SamplerDataOrBuilder extends MessageLiteOrBuilder {
   boolean hasMetadata();

   SamplerMetadata getMetadata();

   List<ThreadNode> getThreadsList();

   ThreadNode getThreads(int var1);

   int getThreadsCount();

   int getClassSourcesCount();

   boolean containsClassSources(String var1);

   @Deprecated
   Map<String, String> getClassSources();

   Map<String, String> getClassSourcesMap();

   String getClassSourcesOrDefault(String var1, String var2);

   String getClassSourcesOrThrow(String var1);

   int getMethodSourcesCount();

   boolean containsMethodSources(String var1);

   @Deprecated
   Map<String, String> getMethodSources();

   Map<String, String> getMethodSourcesMap();

   String getMethodSourcesOrDefault(String var1, String var2);

   String getMethodSourcesOrThrow(String var1);

   int getLineSourcesCount();

   boolean containsLineSources(String var1);

   @Deprecated
   Map<String, String> getLineSources();

   Map<String, String> getLineSourcesMap();

   String getLineSourcesOrDefault(String var1, String var2);

   String getLineSourcesOrThrow(String var1);

   List<Integer> getTimeWindowsList();

   int getTimeWindowsCount();

   int getTimeWindows(int var1);

   int getTimeWindowStatisticsCount();

   boolean containsTimeWindowStatistics(int var1);

   @Deprecated
   Map<Integer, SparkProtos$WindowStatistics> getTimeWindowStatistics();

   Map<Integer, SparkProtos$WindowStatistics> getTimeWindowStatisticsMap();

   SparkProtos$WindowStatistics getTimeWindowStatisticsOrDefault(int var1, SparkProtos$WindowStatistics var2);

   SparkProtos$WindowStatistics getTimeWindowStatisticsOrThrow(int var1);

   boolean hasChannelInfo();

   SocketChannelInfo getChannelInfo();
}
