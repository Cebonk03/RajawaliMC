// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.nio;

import io.netty.util.internal.logging.InternalLoggerFactory;
import java.nio.channels.ClosedChannelException;
import io.netty.util.ReferenceCounted;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.IoHandle;
import io.netty.channel.IoEventLoopGroup;
import io.netty.channel.IoEventLoop;
import io.netty.channel.EventLoop;
import java.nio.channels.SelectionKey;
import io.netty.channel.IoOps;
import io.netty.channel.ChannelException;
import java.io.IOException;
import io.netty.util.internal.ObjectUtil;
import io.netty.channel.Channel;
import java.net.SocketAddress;
import io.netty.util.concurrent.Future;
import io.netty.channel.ChannelPromise;
import io.netty.channel.IoRegistration;
import java.nio.channels.SelectableChannel;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.channel.AbstractChannel;

public abstract class AbstractNioChannel extends AbstractChannel
{
    private static final InternalLogger logger;
    private final SelectableChannel ch;
    protected final int readInterestOp;
    protected final NioIoOps readOps;
    volatile IoRegistration registration;
    boolean readPending;
    private final Runnable clearReadPendingRunnable;
    private ChannelPromise connectPromise;
    private Future<?> connectTimeoutFuture;
    private SocketAddress requestedRemoteAddress;
    
    protected AbstractNioChannel(final Channel parent, final SelectableChannel ch, final int readOps) {
        this(parent, ch, NioIoOps.valueOf(readOps));
    }
    
    protected AbstractNioChannel(final Channel parent, final SelectableChannel ch, final NioIoOps readOps) {
        super(parent);
        this.clearReadPendingRunnable = (Runnable)new AbstractNioChannel.AbstractNioChannel$1(this);
        this.ch = ch;
        this.readInterestOp = ObjectUtil.checkNotNull(readOps, "readOps").value;
        this.readOps = readOps;
        try {
            ch.configureBlocking(false);
        }
        catch (final IOException e) {
            try {
                ch.close();
            }
            catch (final IOException e2) {
                AbstractNioChannel.logger.warn("Failed to close a partially initialized socket.", e2);
            }
            throw new ChannelException("Failed to enter non-blocking mode.", e);
        }
    }
    
    protected void addAndSubmit(final NioIoOps addOps) {
        final int interestOps = this.selectionKey().interestOps();
        if (!addOps.isIncludedIn(interestOps)) {
            try {
                this.registration().submit((IoOps)NioIoOps.valueOf(interestOps).with(addOps));
            }
            catch (final Exception e) {
                throw new ChannelException(e);
            }
        }
    }
    
    protected void removeAndSubmit(final NioIoOps removeOps) {
        final int interestOps = this.selectionKey().interestOps();
        if (removeOps.isIncludedIn(interestOps)) {
            try {
                this.registration().submit((IoOps)NioIoOps.valueOf(interestOps).without(removeOps));
            }
            catch (final Exception e) {
                throw new ChannelException(e);
            }
        }
    }
    
    @Override
    public boolean isOpen() {
        return this.ch.isOpen();
    }
    
    public AbstractNioChannel.NioUnsafe unsafe() {
        return (AbstractNioChannel.NioUnsafe)super.unsafe();
    }
    
    protected SelectableChannel javaChannel() {
        return this.ch;
    }
    
    @Deprecated
    protected SelectionKey selectionKey() {
        return this.registration().attachment();
    }
    
    protected IoRegistration registration() {
        assert this.registration != null;
        return this.registration;
    }
    
    @Deprecated
    protected boolean isReadPending() {
        return this.readPending;
    }
    
    @Deprecated
    protected void setReadPending(final boolean readPending) {
        if (this.isRegistered()) {
            final EventLoop eventLoop = this.eventLoop();
            if (eventLoop.inEventLoop()) {
                this.setReadPending0(readPending);
            }
            else {
                eventLoop.execute((Runnable)new AbstractNioChannel.AbstractNioChannel$2(this, readPending));
            }
        }
        else {
            this.readPending = readPending;
        }
    }
    
    protected final void clearReadPending() {
        if (this.isRegistered()) {
            final EventLoop eventLoop = this.eventLoop();
            if (eventLoop.inEventLoop()) {
                this.clearReadPending0();
            }
            else {
                eventLoop.execute(this.clearReadPendingRunnable);
            }
        }
        else {
            this.readPending = false;
        }
    }
    
    private void setReadPending0(final boolean readPending) {
        if (!(this.readPending = readPending)) {
            ((AbstractNioChannel.AbstractNioUnsafe)this.unsafe()).removeReadOp();
        }
    }
    
    private void clearReadPending0() {
        this.readPending = false;
        ((AbstractNioChannel.AbstractNioUnsafe)this.unsafe()).removeReadOp();
    }
    
    @Override
    protected boolean isCompatible(final EventLoop loop) {
        return loop instanceof IoEventLoop && ((IoEventLoopGroup)loop).isCompatible((Class<? extends IoHandle>)AbstractNioChannel.AbstractNioUnsafe.class);
    }
    
    @Override
    protected void doRegister(final ChannelPromise promise) {
        assert this.registration == null;
        ((IoEventLoop)this.eventLoop()).register((IoHandle)this.unsafe()).addListener(f -> {
            if (f.isSuccess()) {
                this.registration = f.getNow();
                promise.setSuccess();
            }
            else {
                promise.setFailure(f.cause());
            }
        });
    }
    
    @Override
    protected void doDeregister() throws Exception {
        final IoRegistration registration = this.registration;
        if (registration != null) {
            this.registration = null;
            registration.cancel();
        }
    }
    
    @Override
    protected void doBeginRead() throws Exception {
        final IoRegistration registration = this.registration;
        if (registration == null || !registration.isValid()) {
            return;
        }
        this.readPending = true;
        this.addAndSubmit(this.readOps);
    }
    
    protected abstract boolean doConnect(final SocketAddress p0, final SocketAddress p1) throws Exception;
    
    protected abstract void doFinishConnect() throws Exception;
    
    protected final ByteBuf newDirectBuffer(final ByteBuf buf) {
        final int readableBytes = buf.readableBytes();
        if (readableBytes == 0) {
            ReferenceCountUtil.safeRelease((Object)buf);
            return Unpooled.EMPTY_BUFFER;
        }
        final ByteBufAllocator alloc = this.alloc();
        if (alloc.isDirectBufferPooled()) {
            final ByteBuf directBuf = alloc.directBuffer(readableBytes);
            directBuf.writeBytes(buf, buf.readerIndex(), readableBytes);
            ReferenceCountUtil.safeRelease((Object)buf);
            return directBuf;
        }
        final ByteBuf directBuf = ByteBufUtil.threadLocalDirectBuffer();
        if (directBuf != null) {
            directBuf.writeBytes(buf, buf.readerIndex(), readableBytes);
            ReferenceCountUtil.safeRelease((Object)buf);
            return directBuf;
        }
        return buf;
    }
    
    protected final ByteBuf newDirectBuffer(final ReferenceCounted holder, final ByteBuf buf) {
        final int readableBytes = buf.readableBytes();
        if (readableBytes == 0) {
            ReferenceCountUtil.safeRelease((Object)holder);
            return Unpooled.EMPTY_BUFFER;
        }
        final ByteBufAllocator alloc = this.alloc();
        if (alloc.isDirectBufferPooled()) {
            final ByteBuf directBuf = alloc.directBuffer(readableBytes);
            directBuf.writeBytes(buf, buf.readerIndex(), readableBytes);
            ReferenceCountUtil.safeRelease((Object)holder);
            return directBuf;
        }
        final ByteBuf directBuf = ByteBufUtil.threadLocalDirectBuffer();
        if (directBuf != null) {
            directBuf.writeBytes(buf, buf.readerIndex(), readableBytes);
            ReferenceCountUtil.safeRelease((Object)holder);
            return directBuf;
        }
        if (holder != buf) {
            buf.retain();
            ReferenceCountUtil.safeRelease((Object)holder);
        }
        return buf;
    }
    
    @Override
    protected void doClose() throws Exception {
        final ChannelPromise promise = this.connectPromise;
        if (promise != null) {
            promise.tryFailure(new ClosedChannelException());
            this.connectPromise = null;
        }
        final Future<?> future = this.connectTimeoutFuture;
        if (future != null) {
            future.cancel(false);
            this.connectTimeoutFuture = null;
        }
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(AbstractNioChannel.class);
    }
}
