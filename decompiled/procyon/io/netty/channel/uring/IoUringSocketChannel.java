// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.unix.Errors;
import java.util.ArrayDeque;
import io.netty.channel.unix.IovArray;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.IoOps;
import io.netty.buffer.ByteBuf;
import java.util.Queue;
import io.netty.channel.AbstractChannel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelMetadata;
import java.net.InetSocketAddress;
import io.netty.channel.socket.SocketChannelConfig;
import io.netty.channel.socket.ServerSocketChannel;
import java.net.SocketAddress;
import io.netty.channel.Channel;
import io.netty.channel.socket.SocketChannel;

public final class IoUringSocketChannel extends AbstractIoUringStreamChannel implements SocketChannel
{
    private final IoUringSocketChannelConfig config;
    private static final Object ZC_BATCH_MARKER;
    
    public IoUringSocketChannel() {
        super(null, LinuxSocket.newSocketStream(), false);
        this.config = new IoUringSocketChannelConfig(this);
    }
    
    IoUringSocketChannel(final Channel parent, final LinuxSocket fd) {
        super(parent, fd, true);
        this.config = new IoUringSocketChannelConfig(this);
    }
    
    IoUringSocketChannel(final Channel parent, final LinuxSocket fd, final SocketAddress remote) {
        super(parent, fd, remote);
        this.config = new IoUringSocketChannelConfig(this);
    }
    
    @Override
    public ServerSocketChannel parent() {
        return (ServerSocketChannel)super.parent();
    }
    
    @Override
    public SocketChannelConfig config() {
        return this.config;
    }
    
    @Override
    public InetSocketAddress remoteAddress() {
        return (InetSocketAddress)super.remoteAddress();
    }
    
    @Override
    public InetSocketAddress localAddress() {
        return (InetSocketAddress)super.localAddress();
    }
    
    @Override
    protected AbstractUringUnsafe newUnsafe() {
        return new IoUringSocketUnsafe();
    }
    
    static {
        ZC_BATCH_MARKER = new Object();
    }
    
    private final class IoUringSocketUnsafe extends IoUringStreamUnsafe
    {
        private Queue<Object> zcWriteQueue;
        
        @Override
        protected int scheduleWriteSingle(final Object msg) {
            assert IoUringSocketChannel.this.writeId == 0L;
            if (IoUring.isSendZcSupported() && msg instanceof ByteBuf) {
                final ByteBuf buf = (ByteBuf)msg;
                final int length = buf.readableBytes();
                if (((IoUringSocketChannelConfig)IoUringSocketChannel.this.config()).shouldWriteZeroCopy(length)) {
                    final long address = IoUring.memoryAddress(buf) + buf.readerIndex();
                    final IoUringIoOps ops = IoUringIoOps.newSendZc(IoUringSocketChannel.this.fd().intValue(), address, length, 0, IoUringSocketChannel.this.nextOpsId(), 0);
                    final byte opCode = ops.opcode();
                    IoUringSocketChannel.this.writeId = IoUringSocketChannel.this.registration().submit(ops);
                    IoUringSocketChannel.this.writeOpCode = opCode;
                    if (IoUringSocketChannel.this.writeId == 0L) {
                        return 0;
                    }
                    return 1;
                }
            }
            return super.scheduleWriteSingle(msg);
        }
        
        @Override
        protected int scheduleWriteMultiple(final ChannelOutboundBuffer in) {
            assert IoUringSocketChannel.this.writeId == 0L;
            if (!IoUring.isSendmsgZcSupported() || !((IoUringSocketChannelConfig)IoUringSocketChannel.this.config()).shouldWriteZeroCopy((int)in.totalPendingWriteBytes())) {
                return super.scheduleWriteMultiple(in);
            }
            final IoUringIoHandler handler = IoUringSocketChannel.this.registration().attachment();
            final IovArray iovArray = handler.iovArray();
            final int offset = iovArray.count();
            iovArray.maxCount(Native.MAX_SKB_FRAGS);
            try {
                in.forEachFlushedMessage((ChannelOutboundBuffer.MessageProcessor)iovArray);
            }
            catch (final Exception e) {
                return this.scheduleWriteSingle(in.current());
            }
            final long iovArrayAddress = iovArray.memoryAddress(offset);
            final int iovArrayLength = iovArray.count() - offset;
            final MsgHdrMemoryArray msgHdrArray = handler.msgHdrMemoryArray();
            final MsgHdrMemory hdr = msgHdrArray.nextHdr();
            assert hdr != null;
            hdr.set(iovArrayAddress, iovArrayLength);
            final IoUringIoOps ops = IoUringIoOps.newSendmsgZc(IoUringSocketChannel.this.fd().intValue(), (byte)0, 0, hdr.address(), IoUringSocketChannel.this.nextOpsId());
            final byte opCode = ops.opcode();
            IoUringSocketChannel.this.writeId = IoUringSocketChannel.this.registration().submit(ops);
            IoUringSocketChannel.this.writeOpCode = opCode;
            if (IoUringSocketChannel.this.writeId == 0L) {
                return 0;
            }
            return 1;
        }
        
        @Override
        boolean writeComplete0(final byte op, final int res, final int flags, final short data, final int outstanding) {
            final ChannelOutboundBuffer channelOutboundBuffer = IoUringSocketChannel.this.unsafe().outboundBuffer();
            if (op == 47 || op == 48) {
                return this.handleWriteCompleteZeroCopy(op, channelOutboundBuffer, res, flags);
            }
            return super.writeComplete0(op, res, flags, data, outstanding);
        }
        
        private boolean handleWriteCompleteZeroCopy(final byte op, final ChannelOutboundBuffer channelOutboundBuffer, int res, final int flags) {
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                return true;
            }
            if ((flags & 0x8) == 0x0) {
                IoUringSocketChannel.this.writeId = 0L;
                IoUringSocketChannel.this.writeOpCode = 0;
                final boolean more = (flags & 0x2) != 0x0;
                if (more && this.zcWriteQueue == null) {
                    this.zcWriteQueue = new ArrayDeque<Object>(8);
                }
                if (res >= 0) {
                    if (more) {
                        do {
                            final ByteBuf currentBuffer = (ByteBuf)channelOutboundBuffer.current();
                            assert currentBuffer != null;
                            this.zcWriteQueue.add(currentBuffer);
                            currentBuffer.retain();
                            final int readable = currentBuffer.readableBytes();
                            final int skip = Math.min(readable, res);
                            currentBuffer.skipBytes(skip);
                            channelOutboundBuffer.progress(readable);
                            if (readable <= res) {
                                final boolean removed = channelOutboundBuffer.remove();
                                assert removed;
                            }
                            res -= readable;
                        } while (res > 0);
                        this.zcWriteQueue.add(IoUringSocketChannel.ZC_BATCH_MARKER);
                    }
                    else {
                        channelOutboundBuffer.removeBytes(res);
                    }
                    return true;
                }
                try {
                    final String msg = (op == 47) ? "io_uring sendzc" : "io_uring sendmsg_zc";
                    final int result = Errors.ioResult(msg, res);
                    if (more) {
                        try {
                            this.addFlushedToZcWriteQueue(channelOutboundBuffer);
                        }
                        catch (final Exception e) {
                            this.handleWriteError(e);
                        }
                    }
                    if (result == 0) {
                        return false;
                    }
                }
                catch (final Throwable cause) {
                    if (more) {
                        try {
                            this.addFlushedToZcWriteQueue(channelOutboundBuffer);
                        }
                        catch (final Exception e2) {
                            cause.addSuppressed(e2);
                        }
                    }
                    this.handleWriteError(cause);
                }
            }
            else if (this.zcWriteQueue != null) {
                while (true) {
                    final Object queued = this.zcWriteQueue.remove();
                    assert queued != null;
                    if (queued == IoUringSocketChannel.ZC_BATCH_MARKER) {
                        break;
                    }
                    ((ByteBuf)queued).release();
                }
            }
            return true;
        }
        
        private void addFlushedToZcWriteQueue(final ChannelOutboundBuffer channelOutboundBuffer) throws Exception {
            try {
                channelOutboundBuffer.forEachFlushedMessage(m -> {
                    if (!(m instanceof ByteBuf)) {
                        return false;
                    }
                    this.zcWriteQueue.add(m);
                    ((ByteBuf)m).retain();
                    return true;
                });
            }
            finally {
                this.zcWriteQueue.add(IoUringSocketChannel.ZC_BATCH_MARKER);
            }
        }
        
        @Override
        protected boolean canCloseNow0() {
            return (this.zcWriteQueue == null || this.zcWriteQueue.isEmpty()) && super.canCloseNow0();
        }
    }
}
