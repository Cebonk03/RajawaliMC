package me.lucko.spark.paper.lib.protobuf;

import java.io.IOException;
import me.lucko.spark.paper.lib.protobuf.ArrayDecoders.Registers;

@CheckReturnValue
interface Schema<T> {
   void writeTo(T message, Writer writer) throws IOException;

   void mergeFrom(T message, Reader reader, ExtensionRegistryLite extensionRegistry) throws IOException;

   void mergeFrom(T message, byte[] data, int position, int limit, Registers registers) throws IOException;

   void makeImmutable(T message);

   boolean isInitialized(T message);

   T newInstance();

   boolean equals(T message, T other);

   int hashCode(T message);

   void mergeFrom(T message, T other);

   int getSerializedSize(T message);
}
