/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.Schema;

@CheckReturnValue
interface SchemaFactory {
    public <T> Schema<T> createSchema(Class<T> var1);
}

