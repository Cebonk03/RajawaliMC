package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface SchemaFactory {
   <T> Schema<T> createSchema(Class<T> messageType);
}
