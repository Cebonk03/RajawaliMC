package me.lucko.spark.paper.proto;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import me.lucko.spark.paper.lib.protobuf.AbstractMessageLite;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import me.lucko.spark.paper.lib.protobuf.CodedInputStream;
import me.lucko.spark.paper.lib.protobuf.ExtensionRegistryLite;
import me.lucko.spark.paper.lib.protobuf.GeneratedMessageLite;
import me.lucko.spark.paper.lib.protobuf.Internal;
import me.lucko.spark.paper.lib.protobuf.InvalidProtocolBufferException;
import me.lucko.spark.paper.lib.protobuf.MapFieldLite;
import me.lucko.spark.paper.lib.protobuf.Parser;
import me.lucko.spark.paper.proto.SparkSamplerProtos.1;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SamplerMetadata;
import me.lucko.spark.paper.proto.SparkSamplerProtos.SocketChannelInfo;
import me.lucko.spark.paper.proto.SparkSamplerProtos.ThreadNode;
import me.lucko.spark.paper.proto.SparkSamplerProtos.ThreadNodeOrBuilder;

public final class SparkSamplerProtos$SamplerData
   extends GeneratedMessageLite<SparkSamplerProtos$SamplerData, SparkSamplerProtos$SamplerData$Builder>
   implements SparkSamplerProtos$SamplerDataOrBuilder {
   private int bitField0_;
   public static final int METADATA_FIELD_NUMBER = 1;
   private SamplerMetadata metadata_;
   public static final int THREADS_FIELD_NUMBER = 2;
   private Internal.ProtobufList<ThreadNode> threads_;
   public static final int CLASS_SOURCES_FIELD_NUMBER = 3;
   private MapFieldLite<String, String> classSources_ = MapFieldLite.emptyMapField();
   public static final int METHOD_SOURCES_FIELD_NUMBER = 4;
   private MapFieldLite<String, String> methodSources_ = MapFieldLite.emptyMapField();
   public static final int LINE_SOURCES_FIELD_NUMBER = 5;
   private MapFieldLite<String, String> lineSources_ = MapFieldLite.emptyMapField();
   public static final int TIME_WINDOWS_FIELD_NUMBER = 6;
   private Internal.IntList timeWindows_;
   private int timeWindowsMemoizedSerializedSize = -1;
   public static final int TIME_WINDOW_STATISTICS_FIELD_NUMBER = 7;
   private MapFieldLite<Integer, SparkProtos$WindowStatistics> timeWindowStatistics_ = MapFieldLite.emptyMapField();
   public static final int CHANNEL_INFO_FIELD_NUMBER = 8;
   private SocketChannelInfo channelInfo_;
   private static final SparkSamplerProtos$SamplerData DEFAULT_INSTANCE;
   private static volatile Parser<SparkSamplerProtos$SamplerData> PARSER;

   private SparkSamplerProtos$SamplerData() {
      this.threads_ = emptyProtobufList();
      this.timeWindows_ = emptyIntList();
   }

   @Override
   public boolean hasMetadata() {
      return (this.bitField0_ & 1) != 0;
   }

   @Override
   public SamplerMetadata getMetadata() {
      return this.metadata_ == null ? SamplerMetadata.getDefaultInstance() : this.metadata_;
   }

   private void setMetadata(SamplerMetadata value) {
      value.getClass();
      this.metadata_ = value;
      this.bitField0_ |= 1;
   }

   private void mergeMetadata(SamplerMetadata value) {
      value.getClass();
      if (this.metadata_ != null && this.metadata_ != SamplerMetadata.getDefaultInstance()) {
         this.metadata_ = SamplerMetadata.newBuilder(this.metadata_).mergeFrom(value).buildPartial();
      } else {
         this.metadata_ = value;
      }

      this.bitField0_ |= 1;
   }

   private void clearMetadata() {
      this.metadata_ = null;
      this.bitField0_ &= -2;
   }

   @Override
   public List<ThreadNode> getThreadsList() {
      return this.threads_;
   }

   public List<? extends ThreadNodeOrBuilder> getThreadsOrBuilderList() {
      return this.threads_;
   }

   @Override
   public int getThreadsCount() {
      return this.threads_.size();
   }

   @Override
   public ThreadNode getThreads(int index) {
      return this.threads_.get(index);
   }

   public ThreadNodeOrBuilder getThreadsOrBuilder(int index) {
      return this.threads_.get(index);
   }

   private void ensureThreadsIsMutable() {
      Internal.ProtobufList<ThreadNode> tmp = this.threads_;
      if (!tmp.isModifiable()) {
         this.threads_ = GeneratedMessageLite.mutableCopy(tmp);
      }
   }

   private void setThreads(int index, ThreadNode value) {
      value.getClass();
      this.ensureThreadsIsMutable();
      this.threads_.set(index, value);
   }

   private void addThreads(ThreadNode value) {
      value.getClass();
      this.ensureThreadsIsMutable();
      this.threads_.add(value);
   }

   private void addThreads(int index, ThreadNode value) {
      value.getClass();
      this.ensureThreadsIsMutable();
      this.threads_.add(index, value);
   }

   private void addAllThreads(Iterable<? extends ThreadNode> values) {
      this.ensureThreadsIsMutable();
      AbstractMessageLite.addAll(values, this.threads_);
   }

   private void clearThreads() {
      this.threads_ = emptyProtobufList();
   }

   private void removeThreads(int index) {
      this.ensureThreadsIsMutable();
      this.threads_.remove(index);
   }

   private MapFieldLite<String, String> internalGetClassSources() {
      return this.classSources_;
   }

   private MapFieldLite<String, String> internalGetMutableClassSources() {
      if (!this.classSources_.isMutable()) {
         this.classSources_ = this.classSources_.mutableCopy();
      }

      return this.classSources_;
   }

   @Override
   public int getClassSourcesCount() {
      return this.internalGetClassSources().size();
   }

   @Override
   public boolean containsClassSources(String key) {
      Class<?> keyClass = key.getClass();
      return this.internalGetClassSources().containsKey(key);
   }

   @Deprecated
   @Override
   public Map<String, String> getClassSources() {
      return this.getClassSourcesMap();
   }

   @Override
   public Map<String, String> getClassSourcesMap() {
      return Collections.unmodifiableMap(this.internalGetClassSources());
   }

   @Override
   public String getClassSourcesOrDefault(String key, String defaultValue) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetClassSources();
      return map.containsKey(key) ? map.get(key) : defaultValue;
   }

   @Override
   public String getClassSourcesOrThrow(String key) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetClassSources();
      if (!map.containsKey(key)) {
         throw new IllegalArgumentException();
      } else {
         return map.get(key);
      }
   }

   private Map<String, String> getMutableClassSourcesMap() {
      return this.internalGetMutableClassSources();
   }

   private MapFieldLite<String, String> internalGetMethodSources() {
      return this.methodSources_;
   }

   private MapFieldLite<String, String> internalGetMutableMethodSources() {
      if (!this.methodSources_.isMutable()) {
         this.methodSources_ = this.methodSources_.mutableCopy();
      }

      return this.methodSources_;
   }

   @Override
   public int getMethodSourcesCount() {
      return this.internalGetMethodSources().size();
   }

   @Override
   public boolean containsMethodSources(String key) {
      Class<?> keyClass = key.getClass();
      return this.internalGetMethodSources().containsKey(key);
   }

   @Deprecated
   @Override
   public Map<String, String> getMethodSources() {
      return this.getMethodSourcesMap();
   }

   @Override
   public Map<String, String> getMethodSourcesMap() {
      return Collections.unmodifiableMap(this.internalGetMethodSources());
   }

   @Override
   public String getMethodSourcesOrDefault(String key, String defaultValue) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetMethodSources();
      return map.containsKey(key) ? map.get(key) : defaultValue;
   }

   @Override
   public String getMethodSourcesOrThrow(String key) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetMethodSources();
      if (!map.containsKey(key)) {
         throw new IllegalArgumentException();
      } else {
         return map.get(key);
      }
   }

   private Map<String, String> getMutableMethodSourcesMap() {
      return this.internalGetMutableMethodSources();
   }

   private MapFieldLite<String, String> internalGetLineSources() {
      return this.lineSources_;
   }

   private MapFieldLite<String, String> internalGetMutableLineSources() {
      if (!this.lineSources_.isMutable()) {
         this.lineSources_ = this.lineSources_.mutableCopy();
      }

      return this.lineSources_;
   }

   @Override
   public int getLineSourcesCount() {
      return this.internalGetLineSources().size();
   }

   @Override
   public boolean containsLineSources(String key) {
      Class<?> keyClass = key.getClass();
      return this.internalGetLineSources().containsKey(key);
   }

   @Deprecated
   @Override
   public Map<String, String> getLineSources() {
      return this.getLineSourcesMap();
   }

   @Override
   public Map<String, String> getLineSourcesMap() {
      return Collections.unmodifiableMap(this.internalGetLineSources());
   }

   @Override
   public String getLineSourcesOrDefault(String key, String defaultValue) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetLineSources();
      return map.containsKey(key) ? map.get(key) : defaultValue;
   }

   @Override
   public String getLineSourcesOrThrow(String key) {
      Class<?> keyClass = key.getClass();
      Map<String, String> map = this.internalGetLineSources();
      if (!map.containsKey(key)) {
         throw new IllegalArgumentException();
      } else {
         return map.get(key);
      }
   }

   private Map<String, String> getMutableLineSourcesMap() {
      return this.internalGetMutableLineSources();
   }

   @Override
   public List<Integer> getTimeWindowsList() {
      return this.timeWindows_;
   }

   @Override
   public int getTimeWindowsCount() {
      return this.timeWindows_.size();
   }

   @Override
   public int getTimeWindows(int index) {
      return this.timeWindows_.getInt(index);
   }

   private void ensureTimeWindowsIsMutable() {
      Internal.IntList tmp = this.timeWindows_;
      if (!tmp.isModifiable()) {
         this.timeWindows_ = GeneratedMessageLite.mutableCopy(tmp);
      }
   }

   private void setTimeWindows(int index, int value) {
      this.ensureTimeWindowsIsMutable();
      this.timeWindows_.setInt(index, value);
   }

   private void addTimeWindows(int value) {
      this.ensureTimeWindowsIsMutable();
      this.timeWindows_.addInt(value);
   }

   private void addAllTimeWindows(Iterable<? extends Integer> values) {
      this.ensureTimeWindowsIsMutable();
      AbstractMessageLite.addAll(values, this.timeWindows_);
   }

   private void clearTimeWindows() {
      this.timeWindows_ = emptyIntList();
   }

   private MapFieldLite<Integer, SparkProtos$WindowStatistics> internalGetTimeWindowStatistics() {
      return this.timeWindowStatistics_;
   }

   private MapFieldLite<Integer, SparkProtos$WindowStatistics> internalGetMutableTimeWindowStatistics() {
      if (!this.timeWindowStatistics_.isMutable()) {
         this.timeWindowStatistics_ = this.timeWindowStatistics_.mutableCopy();
      }

      return this.timeWindowStatistics_;
   }

   @Override
   public int getTimeWindowStatisticsCount() {
      return this.internalGetTimeWindowStatistics().size();
   }

   @Override
   public boolean containsTimeWindowStatistics(int key) {
      return this.internalGetTimeWindowStatistics().containsKey(key);
   }

   @Deprecated
   @Override
   public Map<Integer, SparkProtos$WindowStatistics> getTimeWindowStatistics() {
      return this.getTimeWindowStatisticsMap();
   }

   @Override
   public Map<Integer, SparkProtos$WindowStatistics> getTimeWindowStatisticsMap() {
      return Collections.unmodifiableMap(this.internalGetTimeWindowStatistics());
   }

   @Override
   public SparkProtos$WindowStatistics getTimeWindowStatisticsOrDefault(int key, SparkProtos$WindowStatistics defaultValue) {
      Map<Integer, SparkProtos$WindowStatistics> map = this.internalGetTimeWindowStatistics();
      return map.containsKey(key) ? map.get(key) : defaultValue;
   }

   @Override
   public SparkProtos$WindowStatistics getTimeWindowStatisticsOrThrow(int key) {
      Map<Integer, SparkProtos$WindowStatistics> map = this.internalGetTimeWindowStatistics();
      if (!map.containsKey(key)) {
         throw new IllegalArgumentException();
      } else {
         return map.get(key);
      }
   }

   private Map<Integer, SparkProtos$WindowStatistics> getMutableTimeWindowStatisticsMap() {
      return this.internalGetMutableTimeWindowStatistics();
   }

   @Override
   public boolean hasChannelInfo() {
      return (this.bitField0_ & 2) != 0;
   }

   @Override
   public SocketChannelInfo getChannelInfo() {
      return this.channelInfo_ == null ? SocketChannelInfo.getDefaultInstance() : this.channelInfo_;
   }

   private void setChannelInfo(SocketChannelInfo value) {
      value.getClass();
      this.channelInfo_ = value;
      this.bitField0_ |= 2;
   }

   private void mergeChannelInfo(SocketChannelInfo value) {
      value.getClass();
      if (this.channelInfo_ != null && this.channelInfo_ != SocketChannelInfo.getDefaultInstance()) {
         this.channelInfo_ = SocketChannelInfo.newBuilder(this.channelInfo_).mergeFrom(value).buildPartial();
      } else {
         this.channelInfo_ = value;
      }

      this.bitField0_ |= 2;
   }

   private void clearChannelInfo() {
      this.channelInfo_ = null;
      this.bitField0_ &= -3;
   }

   public static SparkSamplerProtos$SamplerData parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(ByteString data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(byte[] data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(InputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData parseDelimitedFrom(InputStream input) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkSamplerProtos$SamplerData parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(CodedInputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkSamplerProtos$SamplerData parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkSamplerProtos$SamplerData$Builder newBuilder() {
      return DEFAULT_INSTANCE.createBuilder();
   }

   public static SparkSamplerProtos$SamplerData$Builder newBuilder(SparkSamplerProtos$SamplerData prototype) {
      return DEFAULT_INSTANCE.createBuilder(prototype);
   }

   @Override
   protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
      switch (method) {
         case NEW_MUTABLE_INSTANCE:
            return new SparkSamplerProtos$SamplerData();
         case NEW_BUILDER:
            return new SparkSamplerProtos$SamplerData$Builder(null);
         case BUILD_MESSAGE_INFO:
            Object[] objects = new Object[]{
               "bitField0_",
               "metadata_",
               "threads_",
               ThreadNode.class,
               "classSources_",
               SparkSamplerProtos$SamplerData$ClassSourcesDefaultEntryHolder.defaultEntry,
               "methodSources_",
               SparkSamplerProtos$SamplerData$MethodSourcesDefaultEntryHolder.defaultEntry,
               "lineSources_",
               SparkSamplerProtos$SamplerData$LineSourcesDefaultEntryHolder.defaultEntry,
               "timeWindows_",
               "timeWindowStatistics_",
               SparkSamplerProtos$SamplerData$TimeWindowStatisticsDefaultEntryHolder.defaultEntry,
               "channelInfo_"
            };
            String info = "\u0000\b\u0000\u0001\u0001\b\b\u0004\u0002\u0000\u0001ဉ\u0000\u0002\u001b\u00032\u00042\u00052\u0006'\u00072\bဉ\u0001";
            return newMessageInfo(DEFAULT_INSTANCE, info, objects);
         case GET_DEFAULT_INSTANCE:
            return DEFAULT_INSTANCE;
         case GET_PARSER:
            Parser<SparkSamplerProtos$SamplerData> parser = PARSER;
            if (parser == null) {
               synchronized (SparkSamplerProtos$SamplerData.class) {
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

   public static SparkSamplerProtos$SamplerData getDefaultInstance() {
      return DEFAULT_INSTANCE;
   }

   public static Parser<SparkSamplerProtos$SamplerData> parser() {
      return DEFAULT_INSTANCE.getParserForType();
   }

   static {
      SparkSamplerProtos$SamplerData defaultInstance = new SparkSamplerProtos$SamplerData();
      DEFAULT_INSTANCE = defaultInstance;
      GeneratedMessageLite.registerDefaultInstance(SparkSamplerProtos$SamplerData.class, defaultInstance);
   }
}
