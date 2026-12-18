package me.lucko.spark.paper.proto;

import java.util.List;
import me.lucko.spark.paper.lib.protobuf.MessageLiteOrBuilder;
import me.lucko.spark.paper.proto.SparkHeapProtos.HeapEntry;
import me.lucko.spark.paper.proto.SparkHeapProtos.HeapMetadata;

public interface SparkHeapProtos$HeapDataOrBuilder extends MessageLiteOrBuilder {
   boolean hasMetadata();

   HeapMetadata getMetadata();

   List<HeapEntry> getEntriesList();

   HeapEntry getEntries(int var1);

   int getEntriesCount();
}
