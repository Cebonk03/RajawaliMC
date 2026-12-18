// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.kqueue;

import io.netty.channel.AbstractChannel;
import java.net.SocketAddress;
import io.netty.channel.ChannelOutboundBuffer;
import java.net.InetSocketAddress;
import io.netty.channel.Channel;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ServerChannel;

public abstract class AbstractKQueueServerChannel extends AbstractKQueueChannel implements ServerChannel
{
    private static final ChannelMetadata METADATA;
    
    AbstractKQueueServerChannel(final BsdSocket fd) {
        this(fd, AbstractKQueueChannel.isSoErrorZero(fd));
    }
    
    AbstractKQueueServerChannel(final BsdSocket fd, final boolean active) {
        super(null, fd, active);
    }
    
    @Override
    public ChannelMetadata metadata() {
        return AbstractKQueueServerChannel.METADATA;
    }
    
    @Override
    protected InetSocketAddress remoteAddress0() {
        return null;
    }
    
    @Override
    protected AbstractKQueueChannel.AbstractKQueueUnsafe newUnsafe() {
        return (AbstractKQueueChannel.AbstractKQueueUnsafe)new AbstractKQueueServerChannel.KQueueServerSocketUnsafe(this);
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer in) throws Exception {
        throw new UnsupportedOperationException();
    }
    
    @Override
    protected Object filterOutboundMessage(final Object msg) throws Exception {
        throw new UnsupportedOperationException();
    }
    
    abstract Channel newChildChannel(final int p0, final byte[] p1, final int p2, final int p3) throws Exception;
    
    @Override
    protected boolean doConnect(final SocketAddress remoteAddress, final SocketAddress localAddress) throws Exception {
        throw new UnsupportedOperationException();
    }
    
    static {
        METADATA = new ChannelMetadata(false, 16);
    }
}
