/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.MessageLite;
import me.lucko.spark.paper.lib.protobuf.ProtoSyntax;

@CheckReturnValue
interface MessageInfo {
    public ProtoSyntax getSyntax();

    public boolean isMessageSetWireFormat();

    public MessageLite getDefaultInstance();
}

