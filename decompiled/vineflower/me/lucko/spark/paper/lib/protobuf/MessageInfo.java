package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface MessageInfo {
   ProtoSyntax getSyntax();

   boolean isMessageSetWireFormat();

   MessageLite getDefaultInstance();
}
