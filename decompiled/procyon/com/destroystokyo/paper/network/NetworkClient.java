// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import java.net.InetSocketAddress;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface NetworkClient
{
    InetSocketAddress getAddress();
    
    int getProtocolVersion();
    
    InetSocketAddress getVirtualHost();
}
