// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.local;

import io.netty.util.internal.logging.InternalLoggerFactory;
import io.netty.util.ReferenceCountUtil;
import java.nio.channels.NotYetConnectedException;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.util.internal.InternalThreadLocalMap;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.RecvByteBufAllocator;
import io.netty.buffer.ByteBuf;
import java.nio.channels.ClosedChannelException;
import java.net.SocketAddress;
import io.netty.channel.IoHandle;
import io.netty.channel.IoEventLoop;
import io.netty.channel.SingleThreadEventLoop;
import io.netty.channel.EventLoop;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.PreferHeapByteBufAllocator;
import io.netty.util.internal.PlatformDependent;
import io.netty.channel.DefaultChannelConfig;
import io.netty.channel.Channel;
import io.netty.channel.ChannelPromise;
import io.netty.channel.IoRegistration;
import java.util.Queue;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelMetadata;
import io.netty.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.channel.AbstractChannel;

public class LocalChannel extends AbstractChannel
{
    private static final InternalLogger logger;
    private static final AtomicReferenceFieldUpdater<LocalChannel, Future> FINISH_READ_FUTURE_UPDATER;
    private static final ChannelMetadata METADATA;
    private static final int MAX_READER_STACK_DEPTH = 8;
    private final ChannelConfig config;
    final Queue<Object> inboundBuffer;
    private final Runnable readTask;
    private final Runnable shutdownHook;
    private IoRegistration registration;
    private volatile LocalChannel.State state;
    private volatile LocalChannel peer;
    private volatile LocalAddress localAddress;
    private volatile LocalAddress remoteAddress;
    private volatile ChannelPromise connectPromise;
    private volatile boolean readInProgress;
    private volatile boolean writeInProgress;
    private volatile Future<?> finishReadFuture;
    
    public LocalChannel() {
        super(null);
        this.config = new DefaultChannelConfig(this);
        this.inboundBuffer = PlatformDependent.newSpscQueue();
        this.readTask = (Runnable)new LocalChannel.LocalChannel$1(this);
        this.shutdownHook = (Runnable)new LocalChannel.LocalChannel$2(this);
        this.config().setAllocator((ByteBufAllocator)new PreferHeapByteBufAllocator(this.config.getAllocator()));
    }
    
    protected LocalChannel(final LocalServerChannel parent, final LocalChannel peer) {
        super(parent);
        this.config = new DefaultChannelConfig(this);
        this.inboundBuffer = PlatformDependent.newSpscQueue();
        this.readTask = (Runnable)new LocalChannel.LocalChannel$1(this);
        this.shutdownHook = (Runnable)new LocalChannel.LocalChannel$2(this);
        this.config().setAllocator((ByteBufAllocator)new PreferHeapByteBufAllocator(this.config.getAllocator()));
        this.peer = peer;
        this.localAddress = parent.localAddress();
        this.remoteAddress = peer.localAddress();
    }
    
    @Override
    public ChannelMetadata metadata() {
        return LocalChannel.METADATA;
    }
    
    @Override
    public ChannelConfig config() {
        return this.config;
    }
    
    @Override
    public LocalServerChannel parent() {
        return (LocalServerChannel)super.parent();
    }
    
    @Override
    public LocalAddress localAddress() {
        return (LocalAddress)super.localAddress();
    }
    
    @Override
    public LocalAddress remoteAddress() {
        return (LocalAddress)super.remoteAddress();
    }
    
    @Override
    public boolean isOpen() {
        return this.state != LocalChannel.State.CLOSED;
    }
    
    @Override
    public boolean isActive() {
        return this.state == LocalChannel.State.CONNECTED;
    }
    
    @Override
    protected AbstractUnsafe newUnsafe() {
        return (AbstractUnsafe)new LocalChannel.LocalUnsafe(this, (LocalChannel.LocalChannel$1)null);
    }
    
    @Override
    protected boolean isCompatible(final EventLoop loop) {
        return loop instanceof SingleThreadEventLoop || (loop instanceof IoEventLoop && ((IoEventLoop)loop).isCompatible((Class<? extends IoHandle>)LocalChannel.LocalUnsafe.class));
    }
    
    @Override
    protected SocketAddress localAddress0() {
        return this.localAddress;
    }
    
    @Override
    protected SocketAddress remoteAddress0() {
        return this.remoteAddress;
    }
    
    @Override
    protected void doRegister(final ChannelPromise promise) {
        final EventLoop loop = this.eventLoop();
        if (loop instanceof IoEventLoop) {
            assert this.registration == null;
            ((IoEventLoop)loop).register((IoHandle)this.unsafe()).addListener(f -> {
                if (f.isSuccess()) {
                    this.registration = f.getNow();
                    promise.setSuccess();
                }
                else {
                    promise.setFailure(f.cause());
                }
            });
        }
        else {
            try {
                ((LocalChannel.LocalUnsafe)this.unsafe()).registered();
            }
            catch (final Throwable cause) {
                promise.setFailure(cause);
            }
            promise.setSuccess();
        }
    }
    
    @Override
    protected void doDeregister() throws Exception {
        final EventLoop loop = this.eventLoop();
        if (loop instanceof IoEventLoop) {
            final IoRegistration registration = this.registration;
            if (registration != null) {
                this.registration = null;
                registration.cancel();
            }
        }
        else {
            ((LocalChannel.LocalUnsafe)this.unsafe()).unregistered();
        }
    }
    
    @Override
    protected void doBind(final SocketAddress localAddress) throws Exception {
        this.localAddress = LocalChannelRegistry.register((Channel)this, this.localAddress, localAddress);
        this.state = LocalChannel.State.BOUND;
    }
    
    @Override
    protected void doDisconnect() throws Exception {
        this.doClose();
    }
    
    @Override
    protected void doClose() throws Exception {
        final LocalChannel peer = this.peer;
        final LocalChannel.State oldState = this.state;
        try {
            if (oldState != LocalChannel.State.CLOSED) {
                if (this.localAddress != null) {
                    if (this.parent() == null) {
                        LocalChannelRegistry.unregister(this.localAddress);
                    }
                    this.localAddress = null;
                }
                this.state = LocalChannel.State.CLOSED;
                if (this.writeInProgress && peer != null) {
                    this.finishPeerRead(peer);
                }
                final ChannelPromise promise = this.connectPromise;
                if (promise != null) {
                    promise.tryFailure(new ClosedChannelException());
                    this.connectPromise = null;
                }
            }
            if (peer != null) {
                this.peer = null;
                final EventLoop peerEventLoop = peer.eventLoop();
                final boolean peerIsActive = peer.isActive();
                try {
                    peerEventLoop.execute((Runnable)new LocalChannel.LocalChannel$3(this, peer, peerIsActive));
                }
                catch (final Throwable cause) {
                    LocalChannel.logger.warn("Releasing Inbound Queues for channels {}-{} because exception occurred!", this, peer, cause);
                    if (peerEventLoop.inEventLoop()) {
                        peer.releaseInboundBuffers();
                    }
                    else {
                        peer.close();
                    }
                    PlatformDependent.throwException(cause);
                }
            }
        }
        finally {
            if (oldState != null && oldState != LocalChannel.State.CLOSED) {
                this.releaseInboundBuffers();
            }
        }
    }
    
    private void tryClose(final boolean isActive) {
        if (isActive) {
            this.unsafe().close(this.unsafe().voidPromise());
        }
        else {
            this.releaseInboundBuffers();
        }
    }
    
    private void readInbound() {
        final RecvByteBufAllocator.Handle handle = this.unsafe().recvBufAllocHandle();
        handle.reset(this.config());
        final ChannelPipeline pipeline = this.pipeline();
        do {
            Object received = this.inboundBuffer.poll();
            if (received == null) {
                break;
            }
            if (received instanceof ByteBuf && this.inboundBuffer.peek() instanceof ByteBuf) {
                ByteBuf msg = (ByteBuf)received;
                final ByteBuf output = handle.allocate(this.alloc());
                if (msg.readableBytes() < output.writableBytes()) {
                    output.writeBytes(msg, msg.readerIndex(), msg.readableBytes());
                    msg.release();
                    while ((received = this.inboundBuffer.peek()) instanceof ByteBuf && ((ByteBuf)received).readableBytes() < output.writableBytes()) {
                        this.inboundBuffer.poll();
                        msg = (ByteBuf)received;
                        output.writeBytes(msg, msg.readerIndex(), msg.readableBytes());
                        msg.release();
                    }
                    handle.lastBytesRead(output.readableBytes());
                    received = output;
                }
                else {
                    handle.lastBytesRead(output.capacity());
                    output.release();
                }
            }
            handle.incMessagesRead(1);
            pipeline.fireChannelRead(received);
        } while (handle.continueReading());
        handle.readComplete();
        pipeline.fireChannelReadComplete();
    }
    
    @Override
    protected void doBeginRead() throws Exception {
        if (this.readInProgress) {
            return;
        }
        final Queue<Object> inboundBuffer = this.inboundBuffer;
        if (inboundBuffer.isEmpty()) {
            this.readInProgress = true;
            return;
        }
        final InternalThreadLocalMap threadLocals = InternalThreadLocalMap.get();
        final int stackDepth = threadLocals.localChannelReaderStackDepth();
        if (stackDepth < 8) {
            threadLocals.setLocalChannelReaderStackDepth(stackDepth + 1);
            try {
                this.readInbound();
            }
            finally {
                threadLocals.setLocalChannelReaderStackDepth(stackDepth);
            }
        }
        else {
            try {
                this.eventLoop().execute(this.readTask);
            }
            catch (final Throwable cause) {
                LocalChannel.logger.warn("Closing Local channels {}-{} because exception occurred!", this, this.peer, cause);
                this.close();
                this.peer.close();
                PlatformDependent.throwException(cause);
            }
        }
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer in) throws Exception {
        switch (LocalChannel.LocalChannel$5.$SwitchMap$io$netty$channel$local$LocalChannel$State[this.state.ordinal()]) {
            case 1:
            case 2: {
                throw new NotYetConnectedException();
            }
            case 3: {
                throw new ClosedChannelException();
            }
            default: {
                final LocalChannel peer = this.peer;
                this.writeInProgress = true;
                try {
                    ClosedChannelException exception = null;
                    while (true) {
                        final Object msg = in.current();
                        if (msg == null) {
                            break;
                        }
                        try {
                            if (peer.state == LocalChannel.State.CONNECTED) {
                                peer.inboundBuffer.add(ReferenceCountUtil.retain(msg));
                                in.remove();
                            }
                            else {
                                if (exception == null) {
                                    exception = new ClosedChannelException();
                                }
                                in.remove(exception);
                            }
                        }
                        catch (final Throwable cause) {
                            in.remove(cause);
                        }
                    }
                }
                finally {
                    this.writeInProgress = false;
                }
                this.finishPeerRead(peer);
            }
        }
    }
    
    private void finishPeerRead(final LocalChannel peer) {
        if (peer.eventLoop() == this.eventLoop() && !peer.writeInProgress) {
            this.finishPeerRead0(peer);
        }
        else {
            this.runFinishPeerReadTask(peer);
        }
    }
    
    private void runFinishPeerReadTask(final LocalChannel peer) {
        final Runnable finishPeerReadTask = (Runnable)new LocalChannel.LocalChannel$4(this, peer);
        try {
            if (peer.writeInProgress) {
                peer.finishReadFuture = peer.eventLoop().submit(finishPeerReadTask);
            }
            else {
                peer.eventLoop().execute(finishPeerReadTask);
            }
        }
        catch (final Throwable cause) {
            LocalChannel.logger.warn("Closing Local channels {}-{} because exception occurred!", this, peer, cause);
            this.close();
            peer.close();
            PlatformDependent.throwException(cause);
        }
    }
    
    private void releaseInboundBuffers() {
        assert !(!this.eventLoop().inEventLoop());
        this.readInProgress = false;
        final Queue<Object> inboundBuffer = this.inboundBuffer;
        Object msg;
        while ((msg = inboundBuffer.poll()) != null) {
            ReferenceCountUtil.release(msg);
        }
    }
    
    private void finishPeerRead0(final LocalChannel peer) {
        final Future<?> peerFinishReadFuture = peer.finishReadFuture;
        if (peerFinishReadFuture != null) {
            if (!peerFinishReadFuture.isDone()) {
                this.runFinishPeerReadTask(peer);
                return;
            }
            LocalChannel.FINISH_READ_FUTURE_UPDATER.compareAndSet(peer, peerFinishReadFuture, null);
        }
        if (peer.readInProgress && !peer.inboundBuffer.isEmpty()) {
            peer.readInProgress = false;
            peer.readInbound();
        }
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(LocalChannel.class);
        FINISH_READ_FUTURE_UPDATER = AtomicReferenceFieldUpdater.newUpdater(LocalChannel.class, Future.class, "finishReadFuture");
        METADATA = new ChannelMetadata(false);
    }
}
