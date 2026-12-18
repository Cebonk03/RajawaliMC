/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.MessageLite;

@CheckReturnValue
public interface MessageLiteOrBuilder {
    public MessageLite getDefaultInstanceForType();

    public boolean isInitialized();
}

