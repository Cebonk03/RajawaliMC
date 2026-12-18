/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface PlayerConnection {
    public void disconnect(Component var1);

    public boolean isConnected();

    public boolean isTransferred();

    public SocketAddress getAddress();

    public InetSocketAddress getClientAddress();

    public @Nullable InetSocketAddress getVirtualHost();

    public @Nullable InetSocketAddress getHAProxyAddress();
}

