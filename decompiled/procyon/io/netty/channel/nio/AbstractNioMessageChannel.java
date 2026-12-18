// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.nio;

import io.netty.channel.AbstractChannel;
import java.util.List;
import io.netty.channel.ServerChannel;
import java.io.IOException;
import java.net.PortUnreachableException;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.RecvByteBufAllocator;
import java.nio.channels.SelectableChannel;
import io.netty.channel.Channel;

public abstract class AbstractNioMessageChannel extends AbstractNioChannel
{
    boolean inputShutdown;
    
    protected AbstractNioMessageChannel(final Channel parent, final SelectableChannel ch, final int readInterestOp) {
        super(parent, ch, readInterestOp);
    }
    
    protected AbstractNioMessageChannel(final Channel parent, final SelectableChannel ch, final NioIoOps readOps) {
        super(parent, ch, readOps);
    }
    
    protected AbstractNioChannel.AbstractNioUnsafe newUnsafe() {
        return (AbstractNioChannel.AbstractNioUnsafe)new AbstractNioMessageChannel.NioMessageUnsafe(this, (AbstractNioMessageChannel.AbstractNioMessageChannel$1)null);
    }
    
    @Override
    protected void doBeginRead() throws Exception {
        if (this.inputShutdown) {
            return;
        }
        super.doBeginRead();
    }
    
    protected boolean continueReading(final RecvByteBufAllocator.Handle allocHandle) {
        return allocHandle.continueReading();
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer in) throws Exception {
        int maxMessagesPerWrite = this.maxMessagesPerWrite();
        while (maxMessagesPerWrite > 0) {
            final Object msg = in.current();
            if (msg == null) {
                break;
            }
            try {
                boolean done = false;
                for (int i = this.config().getWriteSpinCount() - 1; i >= 0; --i) {
                    if (this.doWriteMessage(msg, in)) {
                        done = true;
                        break;
                    }
                }
                if (!done) {
                    break;
                }
                --maxMessagesPerWrite;
                in.remove();
            }
            catch (final Exception e) {
                if (!this.continueOnWriteError()) {
                    throw e;
                }
                --maxMessagesPerWrite;
                in.remove(e);
            }
        }
        if (in.isEmpty()) {
            this.removeAndSubmit(NioIoOps.WRITE);
        }
        else {
            this.addAndSubmit(NioIoOps.WRITE);
        }
    }
    
    protected boolean continueOnWriteError() {
        return false;
    }
    
    protected boolean closeOnReadError(final Throwable cause) {
        return !this.isActive() || (!(cause instanceof PortUnreachableException) && (!(cause instanceof IOException) || !(this instanceof ServerChannel)));
    }
    
    protected abstract int doReadMessages(final List<Object> p0) throws Exception;
    
    protected abstract boolean doWriteMessage(final Object p0, final ChannelOutboundBuffer p1) throws Exception;
}
