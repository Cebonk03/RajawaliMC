/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.GeneratedMessageLite;
import me.lucko.spark.paper.lib.protobuf.NewInstanceSchema;

@CheckReturnValue
final class NewInstanceSchemaLite
implements NewInstanceSchema {
    private static transient /* synthetic */ String jWLyKmELaH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    NewInstanceSchemaLite() {
    }

    @Override
    public Object newInstance(Object defaultInstance) {
        return ((GeneratedMessageLite)defaultInstance).newMutableInstance();
    }
}

