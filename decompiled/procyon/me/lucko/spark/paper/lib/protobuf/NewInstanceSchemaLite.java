// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
final class NewInstanceSchemaLite implements NewInstanceSchema
{
    @Override
    public Object newInstance(final Object defaultInstance) {
        return ((GeneratedMessageLite)defaultInstance).newMutableInstance();
    }
}
