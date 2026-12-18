// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.ChannelPromise;
import java.net.SocketAddress;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.unix.Errors;
import io.netty.channel.unix.Buffer;
import io.netty.util.internal.CleanableDirectBuffer;
import io.netty.channel.AbstractChannel;
import java.nio.ByteBuffer;
import io.netty.channel.IoOps;
import io.netty.channel.IoRegistration;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.Channel;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ServerChannel;

abstract class AbstractIoUringServerChannel extends AbstractIoUringChannel implements ServerChannel
{
    private static final ChannelMetadata METADATA;
    private final AcceptedAddressMemory acceptedAddressMemory;
    private long acceptId;
    
    protected AbstractIoUringServerChannel(final LinuxSocket socket, final boolean active) {
        super(null, socket, active);
        if (IoUring.isAcceptMultishotEnabled()) {
            this.acceptedAddressMemory = null;
        }
        else {
            this.acceptedAddressMemory = new AcceptedAddressMemory();
        }
    }
    
    @Override
    public final ChannelMetadata metadata() {
        return AbstractIoUringServerChannel.METADATA;
    }
    
    @Override
    protected final void doClose() throws Exception {
        super.doClose();
    }
    
    @Override
    protected final AbstractUringUnsafe newUnsafe() {
        return new UringServerChannelUnsafe();
    }
    
    @Override
    protected final void doWrite(final ChannelOutboundBuffer in) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    protected final void cancelOutstandingReads(final IoRegistration registration, final int numOutstandingReads) {
        if (this.acceptId != 0L) {
            assert numOutstandingReads == -1;
            final IoUringIoOps ops = IoUringIoOps.newAsyncCancel((byte)0, this.acceptId, (short)13);
            registration.submit(ops);
            this.acceptId = 0L;
        }
        else {
            assert numOutstandingReads == -1;
        }
    }
    
    @Override
    protected final void cancelOutstandingWrites(final IoRegistration registration, final int numOutstandingWrites) {
        assert numOutstandingWrites == 0;
    }
    
    abstract Channel newChildChannel(final int p0, final ByteBuffer p1) throws Exception;
    
    @Override
    protected boolean socketIsEmpty(final int flags) {
        return IoUring.isAcceptNoWaitSupported() && IoUring.isCqeFSockNonEmptySupported() && (flags & 0x4) == 0x0;
    }
    
    @Override
    boolean isPollInFirst() {
        return false;
    }
    
    static {
        METADATA = new ChannelMetadata(false, 16);
    }
    
    private static final class AcceptedAddressMemory
    {
        private final CleanableDirectBuffer acceptedAddressMemoryCleanable;
        private final ByteBuffer acceptedAddressMemory;
        private final CleanableDirectBuffer acceptedAddressLengthMemoryCleanable;
        private final ByteBuffer acceptedAddressLengthMemory;
        private final long acceptedAddressMemoryAddress;
        private final long acceptedAddressLengthMemoryAddress;
        
        AcceptedAddressMemory() {
            this.acceptedAddressMemoryCleanable = Buffer.allocateDirectBufferWithNativeOrder(Native.SIZEOF_SOCKADDR_STORAGE);
            this.acceptedAddressMemory = this.acceptedAddressMemoryCleanable.buffer();
            this.acceptedAddressMemoryAddress = Buffer.memoryAddress(this.acceptedAddressMemory);
            this.acceptedAddressLengthMemoryCleanable = Buffer.allocateDirectBufferWithNativeOrder(8);
            (this.acceptedAddressLengthMemory = this.acceptedAddressLengthMemoryCleanable.buffer()).putLong(0, Native.SIZEOF_SOCKADDR_STORAGE);
            this.acceptedAddressLengthMemoryAddress = Buffer.memoryAddress(this.acceptedAddressLengthMemory);
        }
        
        void free() {
            this.acceptedAddressMemoryCleanable.clean();
            this.acceptedAddressLengthMemoryCleanable.clean();
        }
    }
    
    private final class UringServerChannelUnsafe extends AbstractUringUnsafe
    {
        @Override
        protected int scheduleWriteMultiple(final ChannelOutboundBuffer in) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected int scheduleWriteSingle(final Object msg) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        boolean writeComplete0(final byte op, final int res, final int flags, final short data, final int outstanding) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected int scheduleRead0(final boolean first, final boolean socketIsEmpty) {
            assert AbstractIoUringServerChannel.this.acceptId == 0L;
            final IoUringRecvByteAllocatorHandle allocHandle = this.recvBufAllocHandle();
            allocHandle.attemptedBytesRead(1);
            final int fd = AbstractIoUringServerChannel.this.fd().intValue();
            final IoRegistration registration = AbstractIoUringServerChannel.this.registration();
            short ioPrio;
            long acceptedAddressMemoryAddress;
            long acceptedAddressLengthMemoryAddress;
            if (IoUring.isAcceptMultishotEnabled()) {
                ioPrio = 1;
                acceptedAddressMemoryAddress = 0L;
                acceptedAddressLengthMemoryAddress = 0L;
            }
            else {
                if (IoUring.isAcceptNoWaitSupported()) {
                    if (first) {
                        ioPrio = (short)(socketIsEmpty ? 4 : 0);
                    }
                    else {
                        ioPrio = 2;
                    }
                }
                else {
                    ioPrio = 0;
                }
                assert AbstractIoUringServerChannel.this.acceptedAddressMemory != null;
                acceptedAddressMemoryAddress = AbstractIoUringServerChannel.this.acceptedAddressMemory.acceptedAddressMemoryAddress;
                acceptedAddressLengthMemoryAddress = AbstractIoUringServerChannel.this.acceptedAddressMemory.acceptedAddressLengthMemoryAddress;
            }
            final IoUringIoOps ops = IoUringIoOps.newAccept(fd, (byte)0, 0, ioPrio, acceptedAddressMemoryAddress, acceptedAddressLengthMemoryAddress, AbstractIoUringServerChannel.this.nextOpsId());
            AbstractIoUringServerChannel.this.acceptId = registration.submit(ops);
            if (AbstractIoUringServerChannel.this.acceptId == 0L) {
                return 0;
            }
            if ((ioPrio & 0x1) != 0x0) {
                return -1;
            }
            return 1;
        }
        
        @Override
        protected void readComplete0(final byte op, final int res, final int flags, final short data, final int outstanding) {
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                AbstractIoUringServerChannel.this.acceptId = 0L;
                return;
            }
            final boolean rearm = (flags & 0x2) == 0x0;
            if (rearm) {
                AbstractIoUringServerChannel.this.acceptId = 0L;
            }
            final IoUringRecvByteAllocatorHandle allocHandle = (IoUringRecvByteAllocatorHandle)AbstractIoUringServerChannel.this.unsafe().recvBufAllocHandle();
            final ChannelPipeline pipeline = AbstractIoUringServerChannel.this.pipeline();
            allocHandle.lastBytesRead(res);
            if (res >= 0) {
                allocHandle.incMessagesRead(1);
                ByteBuffer acceptedAddressBuffer;
                if (AbstractIoUringServerChannel.this.acceptedAddressMemory == null) {
                    acceptedAddressBuffer = null;
                }
                else {
                    acceptedAddressBuffer = AbstractIoUringServerChannel.this.acceptedAddressMemory.acceptedAddressMemory;
                }
                try {
                    final Channel channel = AbstractIoUringServerChannel.this.newChildChannel(res, acceptedAddressBuffer);
                    pipeline.fireChannelRead((Object)channel);
                    if (allocHandle.continueReading() && !AbstractIoUringServerChannel.this.socketIsEmpty(flags)) {
                        if (rearm) {
                            this.scheduleRead(false);
                        }
                    }
                    else {
                        allocHandle.readComplete();
                        pipeline.fireChannelReadComplete();
                    }
                }
                catch (final Throwable cause) {
                    allocHandle.readComplete();
                    pipeline.fireChannelReadComplete();
                    pipeline.fireExceptionCaught(cause);
                }
            }
            else {
                allocHandle.readComplete();
                pipeline.fireChannelReadComplete();
                if (res != Errors.ERRNO_EAGAIN_NEGATIVE && res != Errors.ERRNO_EWOULDBLOCK_NEGATIVE) {
                    pipeline.fireExceptionCaught((Throwable)Errors.newIOException("io_uring accept", res));
                }
            }
        }
        
        @Override
        public void connect(final SocketAddress remoteAddress, final SocketAddress localAddress, final ChannelPromise promise) {
            promise.setFailure((Throwable)new UnsupportedOperationException());
        }
        
        @Override
        protected void freeResourcesNow(final IoRegistration reg) {
            super.freeResourcesNow(reg);
            if (AbstractIoUringServerChannel.this.acceptedAddressMemory != null) {
                AbstractIoUringServerChannel.this.acceptedAddressMemory.free();
            }
        }
    }
}
