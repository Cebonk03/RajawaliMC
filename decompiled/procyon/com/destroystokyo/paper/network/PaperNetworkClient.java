// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import javax.annotation.Nullable;
import java.net.InetSocketAddress;
import net.minecraft.network.Connection;

public class PaperNetworkClient implements NetworkClient
{
    private final Connection networkManager;
    
    PaperNetworkClient(final Connection networkManager) {
        this.networkManager = networkManager;
    }
    
    @Override
    public InetSocketAddress getAddress() {
        return (InetSocketAddress)this.networkManager.getRemoteAddress();
    }
    
    @Override
    public int getProtocolVersion() {
        return this.networkManager.protocolVersion;
    }
    
    @Nullable
    @Override
    public InetSocketAddress getVirtualHost() {
        return this.networkManager.virtualHost;
    }
    
    public static InetSocketAddress prepareVirtualHost(final String host, final int port) {
        int len = host.length();
        final int pos = host.indexOf(0);
        if (pos >= 0) {
            len = pos;
        }
        if (len > 0 && host.charAt(len - 1) == '.') {
            --len;
        }
        return InetSocketAddress.createUnresolved(host.substring(0, len), port);
    }
}
