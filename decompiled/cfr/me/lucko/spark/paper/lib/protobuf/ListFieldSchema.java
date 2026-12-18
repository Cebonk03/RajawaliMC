/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import java.util.List;
import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;

@CheckReturnValue
interface ListFieldSchema {
    public <L> List<L> mutableListAt(Object var1, long var2);

    public void makeImmutableListAt(Object var1, long var2);

    public <L> void mergeListsAt(Object var1, Object var2, long var3);
}

