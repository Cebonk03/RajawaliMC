// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.ChannelPipeline;
import io.netty.channel.unix.Errors;
import io.netty.channel.unix.IovArray;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.buffer.ByteBuf;
import io.netty.util.internal.logging.InternalLoggerFactory;
import java.io.IOException;
import io.netty.channel.IoOps;
import io.netty.channel.IoRegistration;
import io.netty.channel.DefaultFileRegion;
import io.netty.channel.EventLoop;
import io.netty.channel.AbstractChannel;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelFuture;
import java.net.SocketAddress;
import io.netty.channel.Channel;
import io.netty.channel.ChannelMetadata;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.channel.socket.DuplexChannel;

abstract class AbstractIoUringStreamChannel extends AbstractIoUringChannel implements DuplexChannel
{
    private static final InternalLogger logger;
    private static final ChannelMetadata METADATA;
    byte writeOpCode;
    long writeId;
    byte readOpCode;
    long readId;
    private IoUringBufferRing bufferRing;
    
    AbstractIoUringStreamChannel(final Channel parent, final LinuxSocket socket, final boolean active) {
        super(parent, socket, active);
    }
    
    AbstractIoUringStreamChannel(final Channel parent, final LinuxSocket socket, final SocketAddress remote) {
        super(parent, socket, remote);
    }
    
    @Override
    public ChannelMetadata metadata() {
        return AbstractIoUringStreamChannel.METADATA;
    }
    
    @Override
    protected AbstractUringUnsafe newUnsafe() {
        return new IoUringStreamUnsafe();
    }
    
    @Override
    public final ChannelFuture shutdown() {
        return this.shutdown(this.newPromise());
    }
    
    @Override
    public final ChannelFuture shutdown(final ChannelPromise promise) {
        final ChannelFuture shutdownOutputFuture = this.shutdownOutput();
        if (shutdownOutputFuture.isDone()) {
            this.shutdownOutputDone(shutdownOutputFuture, promise);
        }
        else {
            shutdownOutputFuture.addListener((GenericFutureListener<? extends Future<? super Void>>)new AbstractIoUringStreamChannel.AbstractIoUringStreamChannel$1(this, promise));
        }
        return promise;
    }
    
    @Override
    protected final void doShutdownOutput() throws Exception {
        this.socket.shutdown(false, true);
    }
    
    private void shutdownInput0(final ChannelPromise promise) {
        try {
            this.socket.shutdown(true, false);
            promise.setSuccess();
        }
        catch (final Throwable cause) {
            promise.setFailure(cause);
        }
    }
    
    @Override
    public final boolean isOutputShutdown() {
        return this.socket.isOutputShutdown();
    }
    
    @Override
    public final boolean isInputShutdown() {
        return this.socket.isInputShutdown();
    }
    
    @Override
    public final boolean isShutdown() {
        return this.socket.isShutdown();
    }
    
    @Override
    public final ChannelFuture shutdownOutput() {
        return this.shutdownOutput(this.newPromise());
    }
    
    @Override
    public final ChannelFuture shutdownOutput(final ChannelPromise promise) {
        final EventLoop loop = this.eventLoop();
        if (loop.inEventLoop()) {
            ((AbstractUnsafe)this.unsafe()).shutdownOutput(promise);
        }
        else {
            loop.execute((Runnable)new AbstractIoUringStreamChannel.AbstractIoUringStreamChannel$2(this, promise));
        }
        return promise;
    }
    
    @Override
    public final ChannelFuture shutdownInput() {
        return this.shutdownInput(this.newPromise());
    }
    
    @Override
    public final ChannelFuture shutdownInput(final ChannelPromise promise) {
        final EventLoop loop = this.eventLoop();
        if (loop.inEventLoop()) {
            this.shutdownInput0(promise);
        }
        else {
            loop.execute((Runnable)new AbstractIoUringStreamChannel.AbstractIoUringStreamChannel$3(this, promise));
        }
        return promise;
    }
    
    private void shutdownOutputDone(final ChannelFuture shutdownOutputFuture, final ChannelPromise promise) {
        final ChannelFuture shutdownInputFuture = this.shutdownInput();
        if (shutdownInputFuture.isDone()) {
            shutdownDone(shutdownOutputFuture, shutdownInputFuture, promise);
        }
        else {
            shutdownInputFuture.addListener((GenericFutureListener<? extends Future<? super Void>>)new AbstractIoUringStreamChannel.AbstractIoUringStreamChannel$4(this, shutdownOutputFuture, promise));
        }
    }
    
    private static void shutdownDone(final ChannelFuture shutdownOutputFuture, final ChannelFuture shutdownInputFuture, final ChannelPromise promise) {
        final Throwable shutdownOutputCause = shutdownOutputFuture.cause();
        final Throwable shutdownInputCause = shutdownInputFuture.cause();
        if (shutdownOutputCause != null) {
            if (shutdownInputCause != null) {
                AbstractIoUringStreamChannel.logger.info("Exception suppressed because a previous exception occurred.", shutdownInputCause);
            }
            promise.setFailure(shutdownOutputCause);
        }
        else if (shutdownInputCause != null) {
            promise.setFailure(shutdownInputCause);
        }
        else {
            promise.setSuccess();
        }
    }
    
    @Override
    protected final void doRegister(final ChannelPromise promise) {
        final ChannelPromise registerPromise = this.newPromise();
        registerPromise.addListener(f -> {
            if (f.isSuccess()) {
                try {
                    final short bgid = ((IoUringStreamChannelConfig)this.config()).getBufferGroupId();
                    if (bgid >= 0) {
                        final IoUringIoHandler ioUringIoHandler = this.registration().attachment();
                        this.bufferRing = ioUringIoHandler.findBufferRing(bgid);
                    }
                    if (this.active) {
                        this.schedulePollRdHup();
                    }
                }
                finally {
                    promise.setSuccess();
                }
            }
            else {
                promise.setFailure(f.cause());
            }
            return;
        });
        super.doRegister(registerPromise);
    }
    
    @Override
    protected Object filterOutboundMessage(final Object msg) {
        if (IoUring.isSpliceSupported() && msg instanceof DefaultFileRegion) {
            return new IoUringFileRegion((DefaultFileRegion)msg);
        }
        return super.filterOutboundMessage(msg);
    }
    
    @Override
    protected final void cancelOutstandingReads(final IoRegistration registration, final int numOutstandingReads) {
        if (this.readId != 0L) {
            assert numOutstandingReads == -1;
            final IoUringIoOps ops = IoUringIoOps.newAsyncCancel((byte)0, this.readId, this.readOpCode);
            final long id = registration.submit(ops);
            assert id != 0L;
            this.readId = 0L;
        }
    }
    
    @Override
    protected final void cancelOutstandingWrites(final IoRegistration registration, final int numOutstandingWrites) {
        if (this.writeId != 0L) {
            assert numOutstandingWrites == 1;
            assert this.writeOpCode != 0;
            final long id = registration.submit(IoUringIoOps.newAsyncCancel((byte)0, this.writeId, this.writeOpCode));
            assert id != 0L;
            this.writeId = 0L;
        }
    }
    
    @Override
    protected boolean socketIsEmpty(final int flags) {
        return IoUring.isCqeFSockNonEmptySupported() && (flags & 0x4) == 0x0;
    }
    
    @Override
    boolean isPollInFirst() {
        return this.bufferRing == null || !this.bufferRing.isUsable();
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(AbstractIoUringStreamChannel.class);
        METADATA = new ChannelMetadata(false, 16);
    }
    
    protected class IoUringStreamUnsafe extends AbstractUringUnsafe
    {
        private ByteBuf readBuffer;
        
        @Override
        protected int scheduleWriteMultiple(final ChannelOutboundBuffer in) {
            assert AbstractIoUringStreamChannel.this.writeId == 0L;
            final int fd = AbstractIoUringStreamChannel.this.fd().intValue();
            final IoRegistration registration = AbstractIoUringStreamChannel.this.registration();
            final IoUringIoHandler handler = registration.attachment();
            final IovArray iovArray = handler.iovArray();
            final int offset = iovArray.count();
            try {
                in.forEachFlushedMessage((ChannelOutboundBuffer.MessageProcessor)iovArray);
            }
            catch (final Exception e) {
                return this.scheduleWriteSingle(in.current());
            }
            final long iovArrayAddress = iovArray.memoryAddress(offset);
            final int iovArrayLength = iovArray.count() - offset;
            final IoUringIoOps ops = IoUringIoOps.newWritev(fd, (byte)0, 0, iovArrayAddress, iovArrayLength, AbstractIoUringStreamChannel.this.nextOpsId());
            final byte opCode = ops.opcode();
            AbstractIoUringStreamChannel.this.writeId = registration.submit(ops);
            AbstractIoUringStreamChannel.this.writeOpCode = opCode;
            if (AbstractIoUringStreamChannel.this.writeId == 0L) {
                return 0;
            }
            return 1;
        }
        
        @Override
        protected int scheduleWriteSingle(final Object msg) {
            assert AbstractIoUringStreamChannel.this.writeId == 0L;
            final int fd = AbstractIoUringStreamChannel.this.fd().intValue();
            final IoRegistration registration = AbstractIoUringStreamChannel.this.registration();
            IoUringIoOps ops;
            if (msg instanceof IoUringFileRegion) {
                final IoUringFileRegion fileRegion = (IoUringFileRegion)msg;
                try {
                    fileRegion.open();
                }
                catch (final IOException e) {
                    this.handleWriteError(e);
                    return 0;
                }
                ops = fileRegion.splice(fd);
            }
            else {
                final ByteBuf buf = (ByteBuf)msg;
                final long address = IoUring.memoryAddress(buf) + buf.readerIndex();
                final int length = buf.readableBytes();
                final short opsid = AbstractIoUringStreamChannel.this.nextOpsId();
                ops = IoUringIoOps.newWrite(fd, (byte)0, 0, address, length, opsid);
            }
            final byte opCode = ops.opcode();
            AbstractIoUringStreamChannel.this.writeId = registration.submit(ops);
            AbstractIoUringStreamChannel.this.writeOpCode = opCode;
            if (AbstractIoUringStreamChannel.this.writeId == 0L) {
                return 0;
            }
            return 1;
        }
        
        private int calculateRecvFlags(final boolean first) {
            if (first) {
                return 0;
            }
            return Native.MSG_DONTWAIT;
        }
        
        private short calculateRecvIoPrio(final boolean first, final boolean socketIsEmpty) {
            return (short)((first && socketIsEmpty && IoUring.isCqeFSockNonEmptySupported()) ? 1 : 0);
        }
        
        @Override
        protected int scheduleRead0(final boolean first, final boolean socketIsEmpty) {
            assert this.readBuffer == null;
            assert AbstractIoUringStreamChannel.this.readId == 0L : AbstractIoUringStreamChannel.this.readId;
            final IoUringRecvByteAllocatorHandle allocHandle = this.recvBufAllocHandle();
            if (AbstractIoUringStreamChannel.this.bufferRing != null && AbstractIoUringStreamChannel.this.bufferRing.isUsable()) {
                return this.scheduleReadProviderBuffer(AbstractIoUringStreamChannel.this.bufferRing, first, socketIsEmpty);
            }
            ByteBuf byteBuf = allocHandle.allocate(AbstractIoUringStreamChannel.this.alloc());
            try {
                final int fd = AbstractIoUringStreamChannel.this.fd().intValue();
                final IoRegistration registration = AbstractIoUringStreamChannel.this.registration();
                final short ioPrio = this.calculateRecvIoPrio(first, socketIsEmpty);
                final int recvFlags = this.calculateRecvFlags(first);
                final IoUringIoOps ops = IoUringIoOps.newRecv(fd, (byte)0, ioPrio, recvFlags, IoUring.memoryAddress(byteBuf) + byteBuf.writerIndex(), byteBuf.writableBytes(), AbstractIoUringStreamChannel.this.nextOpsId());
                AbstractIoUringStreamChannel.this.readId = registration.submit(ops);
                AbstractIoUringStreamChannel.this.readOpCode = 27;
                if (AbstractIoUringStreamChannel.this.readId == 0L) {
                    return 0;
                }
                this.readBuffer = byteBuf;
                byteBuf = null;
                return 1;
            }
            finally {
                if (byteBuf != null) {
                    byteBuf.release();
                }
            }
        }
        
        private int scheduleReadProviderBuffer(final IoUringBufferRing bufferRing, final boolean first, final boolean socketIsEmpty) {
            final short bgId = bufferRing.bufferGroupId();
            try {
                final boolean multishot = IoUring.isRecvMultishotEnabled();
                final byte flags = (byte)Native.IOSQE_BUFFER_SELECT;
                short ioPrio;
                int recvFlags;
                if (multishot) {
                    ioPrio = 2;
                    recvFlags = 0;
                }
                else {
                    ioPrio = this.calculateRecvIoPrio(first, socketIsEmpty);
                    recvFlags = this.calculateRecvFlags(first);
                }
                if (IoUring.isRecvsendBundleEnabled()) {
                    ioPrio |= 0x10;
                }
                final IoRegistration registration = AbstractIoUringStreamChannel.this.registration();
                final int fd = AbstractIoUringStreamChannel.this.fd().intValue();
                final IoUringIoOps ops = IoUringIoOps.newRecv(fd, flags, ioPrio, recvFlags, 0L, 0, AbstractIoUringStreamChannel.this.nextOpsId(), bgId);
                AbstractIoUringStreamChannel.this.readId = registration.submit(ops);
                AbstractIoUringStreamChannel.this.readOpCode = 27;
                if (AbstractIoUringStreamChannel.this.readId == 0L) {
                    return 0;
                }
                if (multishot) {
                    return -1;
                }
                return 1;
            }
            catch (final IllegalArgumentException illegalArgumentException) {
                this.handleReadException(AbstractIoUringStreamChannel.this.pipeline(), null, illegalArgumentException, false, this.recvBufAllocHandle());
                return 0;
            }
        }
        
        @Override
        protected void readComplete0(final byte op, final int res, final int flags, final short data, final int outstanding) {
            ByteBuf byteBuf = this.readBuffer;
            this.readBuffer = null;
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                AbstractIoUringStreamChannel.this.readId = 0L;
                if (byteBuf != null) {
                    byteBuf.release();
                }
                return;
            }
            final boolean rearm = (flags & 0x2) == 0x0;
            final boolean useBufferRing = (flags & 0x1) != 0x0;
            short bid = (short)(flags >> 16);
            final boolean more = (flags & 0x10) != 0x0;
            final boolean empty = AbstractIoUringStreamChannel.this.socketIsEmpty(flags);
            if (rearm) {
                AbstractIoUringStreamChannel.this.readId = 0L;
            }
            boolean allDataRead = false;
            final IoUringRecvByteAllocatorHandle allocHandle = this.recvBufAllocHandle();
            final ChannelPipeline pipeline = AbstractIoUringStreamChannel.this.pipeline();
            try {
                if (res < 0) {
                    if (res == Native.ERRNO_NOBUFS_NEGATIVE) {
                        if (!AbstractIoUringStreamChannel.this.bufferRing.expand()) {
                            pipeline.fireUserEventTriggered((Object)AbstractIoUringStreamChannel.this.bufferRing.getExhaustedEvent());
                        }
                        this.scheduleRead(allocHandle.isFirstRead());
                        return;
                    }
                    allocHandle.lastBytesRead(Errors.ioResult("io_uring read", res));
                }
                else if (res > 0) {
                    if (useBufferRing) {
                        int read = res;
                        while (true) {
                            final int attemptedBytesRead = AbstractIoUringStreamChannel.this.bufferRing.attemptedBytesRead(bid);
                            byteBuf = AbstractIoUringStreamChannel.this.bufferRing.useBuffer(bid, read, more);
                            read -= byteBuf.readableBytes();
                            allocHandle.attemptedBytesRead(attemptedBytesRead);
                            allocHandle.lastBytesRead(byteBuf.readableBytes());
                            assert read >= 0;
                            if (read == 0) {
                                break;
                            }
                            allocHandle.incMessagesRead(1);
                            pipeline.fireChannelRead((Object)byteBuf);
                            byteBuf = null;
                            bid = AbstractIoUringStreamChannel.this.bufferRing.nextBid(bid);
                            if (allocHandle.continueReading()) {
                                continue;
                            }
                            allocHandle.readComplete();
                            pipeline.fireChannelReadComplete();
                            allocHandle.reset(AbstractIoUringStreamChannel.this.config());
                        }
                    }
                    else {
                        final int attemptedBytesRead2 = byteBuf.writableBytes();
                        byteBuf.writerIndex(byteBuf.writerIndex() + res);
                        allocHandle.attemptedBytesRead(attemptedBytesRead2);
                        allocHandle.lastBytesRead(res);
                    }
                }
                else {
                    allocHandle.lastBytesRead(-1);
                }
                if (allocHandle.lastBytesRead() <= 0) {
                    if (byteBuf != null) {
                        byteBuf.release();
                        byteBuf = null;
                    }
                    allDataRead = (allocHandle.lastBytesRead() < 0);
                    if (allDataRead) {
                        this.shutdownInput(true);
                    }
                    allocHandle.readComplete();
                    pipeline.fireChannelReadComplete();
                    return;
                }
                allocHandle.incMessagesRead(1);
                pipeline.fireChannelRead((Object)byteBuf);
                byteBuf = null;
                this.scheduleNextRead(pipeline, allocHandle, rearm, empty);
            }
            catch (final Throwable t) {
                this.handleReadException(pipeline, byteBuf, t, allDataRead, allocHandle);
            }
        }
        
        private void scheduleNextRead(final ChannelPipeline pipeline, final IoUringRecvByteAllocatorHandle allocHandle, final boolean rearm, final boolean empty) {
            if (allocHandle.continueReading() && !empty) {
                if (rearm) {
                    this.scheduleRead(false);
                }
            }
            else {
                allocHandle.readComplete();
                pipeline.fireChannelReadComplete();
            }
        }
        
        protected final void handleReadException(final ChannelPipeline pipeline, final ByteBuf byteBuf, final Throwable cause, final boolean allDataRead, final IoUringRecvByteAllocatorHandle allocHandle) {
            if (byteBuf != null) {
                if (byteBuf.isReadable()) {
                    pipeline.fireChannelRead((Object)byteBuf);
                }
                else {
                    byteBuf.release();
                }
            }
            allocHandle.readComplete();
            pipeline.fireChannelReadComplete();
            pipeline.fireExceptionCaught(cause);
            if (allDataRead || cause instanceof IOException) {
                this.shutdownInput(true);
            }
        }
        
        private boolean handleWriteCompleteFileRegion(final ChannelOutboundBuffer channelOutboundBuffer, final IoUringFileRegion fileRegion, final int res, final short data) {
            try {
                if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                    return true;
                }
                final int result = (res >= 0) ? res : Errors.ioResult("io_uring splice", res);
                if (result == 0 && fileRegion.count() > 0L) {
                    AbstractChannel.this.validateFileRegion(fileRegion.fileRegion, fileRegion.transfered());
                    return false;
                }
                final int progress = fileRegion.handleResult(result, data);
                if (progress == -1) {
                    channelOutboundBuffer.remove();
                }
                else if (progress > 0) {
                    channelOutboundBuffer.progress(progress);
                }
            }
            catch (final Throwable cause) {
                this.handleWriteError(cause);
            }
            return true;
        }
        
        @Override
        boolean writeComplete0(final byte op, final int res, final int flags, final short data, final int outstanding) {
            if ((flags & 0x8) == 0x0) {
                AbstractIoUringStreamChannel.this.writeId = 0L;
                AbstractIoUringStreamChannel.this.writeOpCode = 0;
            }
            final ChannelOutboundBuffer channelOutboundBuffer = AbstractIoUringStreamChannel.this.unsafe().outboundBuffer();
            final Object current = channelOutboundBuffer.current();
            if (current instanceof IoUringFileRegion) {
                final IoUringFileRegion fileRegion = (IoUringFileRegion)current;
                return this.handleWriteCompleteFileRegion(channelOutboundBuffer, fileRegion, res, data);
            }
            if (res >= 0) {
                channelOutboundBuffer.removeBytes(res);
            }
            else {
                if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                    return true;
                }
                try {
                    if (Errors.ioResult("io_uring write", res) == 0) {
                        return false;
                    }
                }
                catch (final Throwable cause) {
                    this.handleWriteError(cause);
                }
            }
            return true;
        }
        
        @Override
        protected void freeResourcesNow(final IoRegistration reg) {
            super.freeResourcesNow(reg);
            assert this.readBuffer == null;
        }
    }
}
