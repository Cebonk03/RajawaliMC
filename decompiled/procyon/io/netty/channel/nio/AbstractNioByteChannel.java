// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.nio;

import io.netty.channel.AbstractChannel;
import io.netty.channel.IoRegistration;
import io.netty.util.internal.StringUtil;
import io.netty.channel.FileRegion;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.socket.SocketChannelConfig;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelFuture;
import java.nio.channels.SelectableChannel;
import io.netty.channel.Channel;
import io.netty.channel.ChannelMetadata;

public abstract class AbstractNioByteChannel extends AbstractNioChannel
{
    private static final ChannelMetadata METADATA;
    private static final String EXPECTED_TYPES;
    private final Runnable flushTask;
    private boolean inputClosedSeenErrorOnRead;
    
    protected AbstractNioByteChannel(final Channel parent, final SelectableChannel ch) {
        super(parent, ch, 1);
        this.flushTask = (Runnable)new AbstractNioByteChannel.AbstractNioByteChannel$1(this);
    }
    
    protected abstract ChannelFuture shutdownInput();
    
    protected boolean isInputShutdown0() {
        return false;
    }
    
    protected AbstractNioChannel.AbstractNioUnsafe newUnsafe() {
        return (AbstractNioChannel.AbstractNioUnsafe)new AbstractNioByteChannel.NioByteUnsafe(this);
    }
    
    @Override
    public ChannelMetadata metadata() {
        return AbstractNioByteChannel.METADATA;
    }
    
    final boolean shouldBreakReadReady(final ChannelConfig config) {
        return this.isInputShutdown0() && (this.inputClosedSeenErrorOnRead || !isAllowHalfClosure(config));
    }
    
    private static boolean isAllowHalfClosure(final ChannelConfig config) {
        return config instanceof SocketChannelConfig && ((SocketChannelConfig)config).isAllowHalfClosure();
    }
    
    protected final int doWrite0(final ChannelOutboundBuffer in) throws Exception {
        final Object msg = in.current();
        if (msg == null) {
            return 0;
        }
        return this.doWriteInternal(in, in.current());
    }
    
    private int doWriteInternal(final ChannelOutboundBuffer in, final Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            final ByteBuf buf = (ByteBuf)msg;
            if (!buf.isReadable()) {
                in.remove();
                return 0;
            }
            final int localFlushedAmount = this.doWriteBytes(buf);
            if (localFlushedAmount > 0) {
                in.progress(localFlushedAmount);
                if (!buf.isReadable()) {
                    in.remove();
                }
                return 1;
            }
        }
        else {
            if (!(msg instanceof FileRegion)) {
                throw new Error("Unexpected message type: " + StringUtil.className(msg));
            }
            final FileRegion region = (FileRegion)msg;
            if (region.transferred() >= region.count()) {
                in.remove();
                return 0;
            }
            final long localFlushedAmount2 = this.doWriteFileRegion(region);
            if (localFlushedAmount2 > 0L) {
                in.progress(localFlushedAmount2);
                if (region.transferred() >= region.count()) {
                    in.remove();
                }
                return 1;
            }
        }
        return Integer.MAX_VALUE;
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer in) throws Exception {
        int writeSpinCount = this.config().getWriteSpinCount();
        do {
            final Object msg = in.current();
            if (msg == null) {
                this.clearOpWrite();
                return;
            }
            writeSpinCount -= this.doWriteInternal(in, msg);
        } while (writeSpinCount > 0);
        this.incompleteWrite(writeSpinCount < 0);
    }
    
    @Override
    protected final Object filterOutboundMessage(final Object msg) {
        if (msg instanceof ByteBuf) {
            final ByteBuf buf = (ByteBuf)msg;
            if (buf.isDirect()) {
                return msg;
            }
            return this.newDirectBuffer(buf);
        }
        else {
            if (msg instanceof FileRegion) {
                return msg;
            }
            throw new UnsupportedOperationException("unsupported message type: " + StringUtil.simpleClassName(msg) + AbstractNioByteChannel.EXPECTED_TYPES);
        }
    }
    
    protected final void incompleteWrite(final boolean setOpWrite) {
        if (setOpWrite) {
            this.setOpWrite();
        }
        else {
            this.clearOpWrite();
            this.eventLoop().execute(this.flushTask);
        }
    }
    
    protected abstract long doWriteFileRegion(final FileRegion p0) throws Exception;
    
    protected abstract int doReadBytes(final ByteBuf p0) throws Exception;
    
    protected abstract int doWriteBytes(final ByteBuf p0) throws Exception;
    
    protected final void setOpWrite() {
        final IoRegistration registration = this.registration();
        if (!registration.isValid()) {
            return;
        }
        this.addAndSubmit(NioIoOps.WRITE);
    }
    
    protected final void clearOpWrite() {
        final IoRegistration registration = this.registration();
        if (!registration.isValid()) {
            return;
        }
        this.removeAndSubmit(NioIoOps.WRITE);
    }
    
    static {
        METADATA = new ChannelMetadata(false, 16);
        EXPECTED_TYPES = " (expected: " + StringUtil.simpleClassName(ByteBuf.class) + ", " + StringUtil.simpleClassName(FileRegion.class) + ')';
    }
}
