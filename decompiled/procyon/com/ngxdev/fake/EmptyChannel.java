// 
// Decompiled by Procyon v0.6.0
// 

package com.ngxdev.fake;

import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.EventLoop;
import io.netty.channel.ChannelOutboundBuffer;
import java.net.SocketAddress;
import io.netty.channel.DefaultChannelConfig;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.AbstractChannel;

public class EmptyChannel extends AbstractChannel
{
    private final ChannelConfig config;
    
    public EmptyChannel(final Channel parent) {
        super(parent);
        this.config = new DefaultChannelConfig(this);
    }
    
    @Override
    public ChannelConfig config() {
        this.config.setAutoRead(true);
        return this.config;
    }
    
    @Override
    protected void doBeginRead() {
    }
    
    @Override
    protected void doBind(final SocketAddress address) {
    }
    
    @Override
    protected void doClose() {
    }
    
    @Override
    protected void doDisconnect() {
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer arg0) {
    }
    
    @Override
    public boolean isActive() {
        return false;
    }
    
    @Override
    protected boolean isCompatible(final EventLoop eventLoop) {
        return true;
    }
    
    @Override
    public boolean isOpen() {
        return false;
    }
    
    @Override
    protected SocketAddress localAddress0() {
        return null;
    }
    
    @Override
    public ChannelMetadata metadata() {
        return new ChannelMetadata(true);
    }
    
    @Override
    protected AbstractUnsafe newUnsafe() {
        return null;
    }
    
    @Override
    protected SocketAddress remoteAddress0() {
        return null;
    }
    
    @Override
    public ChannelFuture write(final Object msg) {
        return null;
    }
    
    @Override
    public ChannelFuture write(final Object msg, final ChannelPromise promise) {
        return null;
    }
    
    @Override
    public ChannelFuture writeAndFlush(final Object msg) {
        return null;
    }
    
    @Override
    public ChannelFuture writeAndFlush(final Object msg, final ChannelPromise promise) {
        return null;
    }
}
