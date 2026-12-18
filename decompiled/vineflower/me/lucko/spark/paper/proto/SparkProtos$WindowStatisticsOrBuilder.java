package me.lucko.spark.paper.proto;

import me.lucko.spark.paper.lib.protobuf.MessageLiteOrBuilder;

public interface SparkProtos$WindowStatisticsOrBuilder extends MessageLiteOrBuilder {
   int getTicks();

   double getCpuProcess();

   double getCpuSystem();

   double getTps();

   double getMsptMedian();

   double getMsptMax();

   int getPlayers();

   int getEntities();

   int getTileEntities();

   int getChunks();

   long getStartTime();

   long getEndTime();

   int getDuration();
}
