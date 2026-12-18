package me.lucko.spark.paper.common.sampler;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.sampler.java.MergeStrategy;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.paper.common.ws.ViewerSocket;
import me.lucko.spark.paper.proto.SparkProtos$WindowStatistics;
import me.lucko.spark.paper.proto.SparkSamplerProtos$SamplerData;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SocketChannelInfo;

public interface Sampler {
   void start();

   void stop(boolean var1);

   void attachSocket(ViewerSocket var1);

   Collection<ViewerSocket> getAttachedSockets();

   long getStartTime();

   long getAutoEndTime();

   boolean isRunningInBackground();

   SamplerType getType();

   String getLibraryVersion();

   SamplerMode getMode();

   CompletableFuture<Sampler> getFuture();

   Map<Integer, SparkProtos$WindowStatistics> exportWindowStatistics();

   SparkSamplerProtos$SamplerData toProto(SparkPlatform var1, Sampler.ExportProps var2);

   final class ExportProps {
      private CommandSender.Data creator;
      private String comment;
      private MergeStrategy mergeStrategy;
      private Supplier<ClassSourceLookup> classSourceLookup;
      private SocketChannelInfo channelInfo;

      public CommandSender.Data creator() {
         return this.creator;
      }

      public String comment() {
         return this.comment;
      }

      public MergeStrategy mergeStrategy() {
         return this.mergeStrategy;
      }

      public Supplier<ClassSourceLookup> classSourceLookup() {
         return this.classSourceLookup;
      }

      public SocketChannelInfo channelInfo() {
         return this.channelInfo;
      }

      public Sampler.ExportProps creator(CommandSender.Data creator) {
         this.creator = creator;
         return this;
      }

      public Sampler.ExportProps comment(String comment) {
         this.comment = comment;
         return this;
      }

      public Sampler.ExportProps mergeStrategy(MergeStrategy mergeStrategy) {
         this.mergeStrategy = mergeStrategy;
         return this;
      }

      public Sampler.ExportProps classSourceLookup(Supplier<ClassSourceLookup> classSourceLookup) {
         this.classSourceLookup = classSourceLookup;
         return this;
      }

      public Sampler.ExportProps channelInfo(SocketChannelInfo channelInfo) {
         this.channelInfo = channelInfo;
         return this;
      }
   }
}
