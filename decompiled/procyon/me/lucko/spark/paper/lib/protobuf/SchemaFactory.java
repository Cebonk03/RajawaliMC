// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface SchemaFactory
{
     <T> Schema<T> createSchema(final Class<T> messageType);
}
