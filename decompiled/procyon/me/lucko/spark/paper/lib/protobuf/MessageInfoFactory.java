// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface MessageInfoFactory
{
    boolean isSupported(final Class<?> clazz);
    
    MessageInfo messageInfoFor(final Class<?> clazz);
}
