/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.MessageInfo;

@CheckReturnValue
interface MessageInfoFactory {
    public boolean isSupported(Class<?> var1);

    public MessageInfo messageInfoFor(Class<?> var1);
}

