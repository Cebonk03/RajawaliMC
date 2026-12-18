/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.network;

import java.net.InetSocketAddress;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface NetworkClient {
    public InetSocketAddress getAddress();

    public int getProtocolVersion();

    public @Nullable InetSocketAddress getVirtualHost();
}

