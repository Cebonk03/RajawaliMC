// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.socket;

import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import java.net.SocketAddress;
import java.net.InetSocketAddress;

public interface SocketChannel extends DuplexChannel
{
    ServerSocketChannel parent();
    
    SocketChannelConfig config();
    
    InetSocketAddress localAddress();
    
    InetSocketAddress remoteAddress();
}
