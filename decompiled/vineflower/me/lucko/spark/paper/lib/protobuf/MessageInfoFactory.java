package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface MessageInfoFactory {
   boolean isSupported(Class<?> clazz);

   MessageInfo messageInfoFor(Class<?> clazz);
}
