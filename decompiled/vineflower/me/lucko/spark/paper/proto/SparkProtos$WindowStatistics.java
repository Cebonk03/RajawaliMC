package me.lucko.spark.paper.proto;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import me.lucko.spark.paper.lib.protobuf.CodedInputStream;
import me.lucko.spark.paper.lib.protobuf.ExtensionRegistryLite;
import me.lucko.spark.paper.lib.protobuf.GeneratedMessageLite;
import me.lucko.spark.paper.lib.protobuf.InvalidProtocolBufferException;
import me.lucko.spark.paper.lib.protobuf.Parser;

public final class SparkProtos$WindowStatistics
   extends GeneratedMessageLite<SparkProtos$WindowStatistics, SparkProtos$WindowStatistics$Builder>
   implements SparkProtos$WindowStatisticsOrBuilder {
   public static final int TICKS_FIELD_NUMBER = 1;
   private int ticks_;
   public static final int CPU_PROCESS_FIELD_NUMBER = 2;
   private double cpuProcess_;
   public static final int CPU_SYSTEM_FIELD_NUMBER = 3;
   private double cpuSystem_;
   public static final int TPS_FIELD_NUMBER = 4;
   private double tps_;
   public static final int MSPT_MEDIAN_FIELD_NUMBER = 5;
   private double msptMedian_;
   public static final int MSPT_MAX_FIELD_NUMBER = 6;
   private double msptMax_;
   public static final int PLAYERS_FIELD_NUMBER = 7;
   private int players_;
   public static final int ENTITIES_FIELD_NUMBER = 8;
   private int entities_;
   public static final int TILE_ENTITIES_FIELD_NUMBER = 9;
   private int tileEntities_;
   public static final int CHUNKS_FIELD_NUMBER = 10;
   private int chunks_;
   public static final int START_TIME_FIELD_NUMBER = 11;
   private long startTime_;
   public static final int END_TIME_FIELD_NUMBER = 12;
   private long endTime_;
   public static final int DURATION_FIELD_NUMBER = 13;
   private int duration_;
   private static final SparkProtos$WindowStatistics DEFAULT_INSTANCE;
   private static volatile Parser<SparkProtos$WindowStatistics> PARSER;

   private SparkProtos$WindowStatistics() {
   }

   @Override
   public int getTicks() {
      return this.ticks_;
   }

   private void setTicks(int value) {
      this.ticks_ = value;
   }

   private void clearTicks() {
      this.ticks_ = 0;
   }

   @Override
   public double getCpuProcess() {
      return this.cpuProcess_;
   }

   private void setCpuProcess(double value) {
      this.cpuProcess_ = value;
   }

   private void clearCpuProcess() {
      this.cpuProcess_ = 0.0;
   }

   @Override
   public double getCpuSystem() {
      return this.cpuSystem_;
   }

   private void setCpuSystem(double value) {
      this.cpuSystem_ = value;
   }

   private void clearCpuSystem() {
      this.cpuSystem_ = 0.0;
   }

   @Override
   public double getTps() {
      return this.tps_;
   }

   private void setTps(double value) {
      this.tps_ = value;
   }

   private void clearTps() {
      this.tps_ = 0.0;
   }

   @Override
   public double getMsptMedian() {
      return this.msptMedian_;
   }

   private void setMsptMedian(double value) {
      this.msptMedian_ = value;
   }

   private void clearMsptMedian() {
      this.msptMedian_ = 0.0;
   }

   @Override
   public double getMsptMax() {
      return this.msptMax_;
   }

   private void setMsptMax(double value) {
      this.msptMax_ = value;
   }

   private void clearMsptMax() {
      this.msptMax_ = 0.0;
   }

   @Override
   public int getPlayers() {
      return this.players_;
   }

   private void setPlayers(int value) {
      this.players_ = value;
   }

   private void clearPlayers() {
      this.players_ = 0;
   }

   @Override
   public int getEntities() {
      return this.entities_;
   }

   private void setEntities(int value) {
      this.entities_ = value;
   }

   private void clearEntities() {
      this.entities_ = 0;
   }

   @Override
   public int getTileEntities() {
      return this.tileEntities_;
   }

   private void setTileEntities(int value) {
      this.tileEntities_ = value;
   }

   private void clearTileEntities() {
      this.tileEntities_ = 0;
   }

   @Override
   public int getChunks() {
      return this.chunks_;
   }

   private void setChunks(int value) {
      this.chunks_ = value;
   }

   private void clearChunks() {
      this.chunks_ = 0;
   }

   @Override
   public long getStartTime() {
      return this.startTime_;
   }

   private void setStartTime(long value) {
      this.startTime_ = value;
   }

   private void clearStartTime() {
      this.startTime_ = 0L;
   }

   @Override
   public long getEndTime() {
      return this.endTime_;
   }

   private void setEndTime(long value) {
      this.endTime_ = value;
   }

   private void clearEndTime() {
      this.endTime_ = 0L;
   }

   @Override
   public int getDuration() {
      return this.duration_;
   }

   private void setDuration(int value) {
      this.duration_ = value;
   }

   private void clearDuration() {
      this.duration_ = 0;
   }

   public static SparkProtos$WindowStatistics parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkProtos$WindowStatistics parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics parseFrom(ByteString data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkProtos$WindowStatistics parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics parseFrom(byte[] data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkProtos$WindowStatistics parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics parseFrom(InputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkProtos$WindowStatistics parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics parseDelimitedFrom(InputStream input) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkProtos$WindowStatistics parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics parseFrom(CodedInputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkProtos$WindowStatistics parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkProtos$WindowStatistics$Builder newBuilder() {
      return DEFAULT_INSTANCE.createBuilder();
   }

   public static SparkProtos$WindowStatistics$Builder newBuilder(SparkProtos$WindowStatistics prototype) {
      return DEFAULT_INSTANCE.createBuilder(prototype);
   }

   @Override
   protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
      switch (method) {
         case NEW_MUTABLE_INSTANCE:
            return new SparkProtos$WindowStatistics();
         case NEW_BUILDER:
            return new SparkProtos$WindowStatistics$Builder(null);
         case BUILD_MESSAGE_INFO:
            Object[] objects = new Object[]{
               "ticks_",
               "cpuProcess_",
               "cpuSystem_",
               "tps_",
               "msptMedian_",
               "msptMax_",
               "players_",
               "entities_",
               "tileEntities_",
               "chunks_",
               "startTime_",
               "endTime_",
               "duration_"
            };
            String info = "\u0000\r\u0000\u0000\u0001\r\r\u0000\u0000\u0000\u0001\u0004\u0002\u0000\u0003\u0000\u0004\u0000\u0005\u0000\u0006\u0000\u0007\u0004\b\u0004\t\u0004\n\u0004\u000b\u0002\f\u0002\r\u0004";
            return newMessageInfo(DEFAULT_INSTANCE, info, objects);
         case GET_DEFAULT_INSTANCE:
            return DEFAULT_INSTANCE;
         case GET_PARSER:
            Parser<SparkProtos$WindowStatistics> parser = PARSER;
            if (parser == null) {
               synchronized (SparkProtos$WindowStatistics.class) {
                  parser = PARSER;
                  if (parser == null) {
                     parser = new GeneratedMessageLite.DefaultInstanceBasedParser<>(DEFAULT_INSTANCE);
                     PARSER = parser;
                  }
               }
            }

            return parser;
         case GET_MEMOIZED_IS_INITIALIZED:
            return (byte)1;
         case SET_MEMOIZED_IS_INITIALIZED:
         default:
            throw null;
      }
   }

   public static SparkProtos$WindowStatistics getDefaultInstance() {
      return DEFAULT_INSTANCE;
   }

   public static Parser<SparkProtos$WindowStatistics> parser() {
      return DEFAULT_INSTANCE.getParserForType();
   }

   static {
      SparkProtos$WindowStatistics defaultInstance = new SparkProtos$WindowStatistics();
      DEFAULT_INSTANCE = defaultInstance;
      GeneratedMessageLite.registerDefaultInstance(SparkProtos$WindowStatistics.class, defaultInstance);
   }
}
