/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import java.io.IOException;
import me.lucko.spark.paper.lib.protobuf.ArrayDecoders;
import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.ExtensionRegistryLite;
import me.lucko.spark.paper.lib.protobuf.Reader;
import me.lucko.spark.paper.lib.protobuf.Writer;

@CheckReturnValue
interface Schema<T> {
    public void writeTo(T var1, Writer var2) throws IOException;

    public void mergeFrom(T var1, Reader var2, ExtensionRegistryLite var3) throws IOException;

    public void mergeFrom(T var1, byte[] var2, int var3, int var4, ArrayDecoders.Registers var5) throws IOException;

    public void makeImmutable(T var1);

    public boolean isInitialized(T var1);

    public T newInstance();

    public boolean equals(T var1, T var2);

    public int hashCode(T var1);

    public void mergeFrom(T var1, T var2);

    public int getSerializedSize(T var1);
}

