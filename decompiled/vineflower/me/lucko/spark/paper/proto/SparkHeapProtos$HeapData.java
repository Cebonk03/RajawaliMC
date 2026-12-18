package me.lucko.spark.paper.proto;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import me.lucko.spark.paper.lib.protobuf.AbstractMessageLite;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import me.lucko.spark.paper.lib.protobuf.CodedInputStream;
import me.lucko.spark.paper.lib.protobuf.ExtensionRegistryLite;
import me.lucko.spark.paper.lib.protobuf.GeneratedMessageLite;
import me.lucko.spark.paper.lib.protobuf.Internal;
import me.lucko.spark.paper.lib.protobuf.InvalidProtocolBufferException;
import me.lucko.spark.paper.lib.protobuf.Parser;
import me.lucko.spark.paper.proto.SparkHeapProtos.1;
import me.lucko.spark.paper.proto.SparkHeapProtos.HeapEntry;
import me.lucko.spark.paper.proto.SparkHeapProtos.HeapEntryOrBuilder;
import me.lucko.spark.paper.proto.SparkHeapProtos.HeapMetadata;

public final class SparkHeapProtos$HeapData
   extends GeneratedMessageLite<SparkHeapProtos$HeapData, SparkHeapProtos$HeapData$Builder>
   implements SparkHeapProtos$HeapDataOrBuilder {
   private int bitField0_;
   public static final int METADATA_FIELD_NUMBER = 1;
   private HeapMetadata metadata_;
   public static final int ENTRIES_FIELD_NUMBER = 2;
   private Internal.ProtobufList<HeapEntry> entries_ = emptyProtobufList();
   private static final SparkHeapProtos$HeapData DEFAULT_INSTANCE;
   private static volatile Parser<SparkHeapProtos$HeapData> PARSER;

   private SparkHeapProtos$HeapData() {
   }

   @Override
   public boolean hasMetadata() {
      return (this.bitField0_ & 1) != 0;
   }

   @Override
   public HeapMetadata getMetadata() {
      return this.metadata_ == null ? HeapMetadata.getDefaultInstance() : this.metadata_;
   }

   private void setMetadata(HeapMetadata value) {
      value.getClass();
      this.metadata_ = value;
      this.bitField0_ |= 1;
   }

   private void mergeMetadata(HeapMetadata value) {
      value.getClass();
      if (this.metadata_ != null && this.metadata_ != HeapMetadata.getDefaultInstance()) {
         this.metadata_ = HeapMetadata.newBuilder(this.metadata_).mergeFrom(value).buildPartial();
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
   public List<HeapEntry> getEntriesList() {
      return this.entries_;
   }

   public List<? extends HeapEntryOrBuilder> getEntriesOrBuilderList() {
      return this.entries_;
   }

   @Override
   public int getEntriesCount() {
      return this.entries_.size();
   }

   @Override
   public HeapEntry getEntries(int index) {
      return this.entries_.get(index);
   }

   public HeapEntryOrBuilder getEntriesOrBuilder(int index) {
      return this.entries_.get(index);
   }

   private void ensureEntriesIsMutable() {
      Internal.ProtobufList<HeapEntry> tmp = this.entries_;
      if (!tmp.isModifiable()) {
         this.entries_ = GeneratedMessageLite.mutableCopy(tmp);
      }
   }

   private void setEntries(int index, HeapEntry value) {
      value.getClass();
      this.ensureEntriesIsMutable();
      this.entries_.set(index, value);
   }

   private void addEntries(HeapEntry value) {
      value.getClass();
      this.ensureEntriesIsMutable();
      this.entries_.add(value);
   }

   private void addEntries(int index, HeapEntry value) {
      value.getClass();
      this.ensureEntriesIsMutable();
      this.entries_.add(index, value);
   }

   private void addAllEntries(Iterable<? extends HeapEntry> values) {
      this.ensureEntriesIsMutable();
      AbstractMessageLite.addAll(values, this.entries_);
   }

   private void clearEntries() {
      this.entries_ = emptyProtobufList();
   }

   private void removeEntries(int index) {
      this.ensureEntriesIsMutable();
      this.entries_.remove(index);
   }

   public static SparkHeapProtos$HeapData parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkHeapProtos$HeapData parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData parseFrom(ByteString data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkHeapProtos$HeapData parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData parseFrom(byte[] data) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
   }

   public static SparkHeapProtos$HeapData parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData parseFrom(InputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkHeapProtos$HeapData parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData parseDelimitedFrom(InputStream input) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkHeapProtos$HeapData parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData parseFrom(CodedInputStream input) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
   }

   public static SparkHeapProtos$HeapData parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
   }

   public static SparkHeapProtos$HeapData$Builder newBuilder() {
      return DEFAULT_INSTANCE.createBuilder();
   }

   public static SparkHeapProtos$HeapData$Builder newBuilder(SparkHeapProtos$HeapData prototype) {
      return DEFAULT_INSTANCE.createBuilder(prototype);
   }

   @Override
   protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
      switch (method) {
         case NEW_MUTABLE_INSTANCE:
            return new SparkHeapProtos$HeapData();
         case NEW_BUILDER:
            return new SparkHeapProtos$HeapData$Builder(null);
         case BUILD_MESSAGE_INFO:
            Object[] objects = new Object[]{"bitField0_", "metadata_", "entries_", HeapEntry.class};
            String info = "\u0000\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001ဉ\u0000\u0002\u001b";
            return newMessageInfo(DEFAULT_INSTANCE, info, objects);
         case GET_DEFAULT_INSTANCE:
            return DEFAULT_INSTANCE;
         case GET_PARSER:
            Parser<SparkHeapProtos$HeapData> parser = PARSER;
            if (parser == null) {
               synchronized (SparkHeapProtos$HeapData.class) {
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

   public static SparkHeapProtos$HeapData getDefaultInstance() {
      return DEFAULT_INSTANCE;
   }

   public static Parser<SparkHeapProtos$HeapData> parser() {
      return DEFAULT_INSTANCE.getParserForType();
   }

   static {
      SparkHeapProtos$HeapData defaultInstance = new SparkHeapProtos$HeapData();
      DEFAULT_INSTANCE = defaultInstance;
      GeneratedMessageLite.registerDefaultInstance(SparkHeapProtos$HeapData.class, defaultInstance);
   }
}
