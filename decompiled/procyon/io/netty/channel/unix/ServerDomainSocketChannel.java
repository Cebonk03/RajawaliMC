// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.unix;

import java.net.SocketAddress;
import io.netty.channel.ServerChannel;

public interface ServerDomainSocketChannel extends ServerChannel, UnixChannel
{
    DomainSocketAddress remoteAddress();
    
    DomainSocketAddress localAddress();
}
