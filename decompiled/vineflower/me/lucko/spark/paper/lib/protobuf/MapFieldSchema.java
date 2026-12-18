package me.lucko.spark.paper.lib.protobuf;

import java.util.Map;
import me.lucko.spark.paper.lib.protobuf.MapEntryLite.Metadata;

@CheckReturnValue
interface MapFieldSchema {
   Map<?, ?> forMutableMapData(Object mapField);

   Map<?, ?> forMapData(Object mapField);

   boolean isImmutable(Object mapField);

   Object toImmutable(Object mapField);

   Object newMapField(Object mapDefaultEntry);

   Metadata<?, ?> forMapMetadata(Object mapDefaultEntry);

   @CanIgnoreReturnValue
   Object mergeFrom(Object destMapField, Object srcMapField);

   int getSerializedSize(int fieldNumber, Object mapField, Object mapDefaultEntry);
}
