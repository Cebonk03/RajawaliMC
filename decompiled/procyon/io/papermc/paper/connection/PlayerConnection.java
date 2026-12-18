// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import net.kyori.adventure.text.Component;

public interface PlayerConnection
{
    void disconnect(final Component p0);
    
    boolean isConnected();
    
    boolean isTransferred();
    
    SocketAddress getAddress();
    
    InetSocketAddress getClientAddress();
    
    InetSocketAddress getVirtualHost();
    
    InetSocketAddress getHAProxyAddress();
}
