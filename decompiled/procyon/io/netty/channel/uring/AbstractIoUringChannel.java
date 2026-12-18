// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import java.util.concurrent.TimeUnit;
import io.netty.util.internal.StringUtil;
import io.netty.channel.ChannelOption;
import java.nio.channels.AlreadyConnectedException;
import java.nio.channels.ConnectionPendingException;
import io.netty.channel.unix.Errors;
import io.netty.channel.socket.ChannelInputShutdownReadComplete;
import java.nio.channels.NotYetConnectedException;
import java.io.IOException;
import io.netty.channel.socket.ChannelInputShutdownEvent;
import io.netty.channel.RecvByteBufAllocator;
import io.netty.util.concurrent.GenericFutureListener;
import io.netty.util.concurrent.PromiseNotifier;
import io.netty.util.concurrent.Promise;
import java.nio.channels.ClosedChannelException;
import io.netty.channel.IoEvent;
import io.netty.util.internal.logging.InternalLoggerFactory;
import io.netty.util.concurrent.Future;
import io.netty.channel.socket.SocketChannelConfig;
import io.netty.channel.ChannelConfig;
import java.nio.channels.UnresolvedAddressException;
import io.netty.channel.unix.UnixChannelUtil;
import io.netty.channel.unix.DomainSocketAddress;
import io.netty.channel.unix.Buffer;
import java.net.InetSocketAddress;
import io.netty.buffer.ByteBufHolder;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.IoOps;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.IoHandle;
import io.netty.channel.IoEventLoop;
import io.netty.channel.EventLoop;
import io.netty.channel.unix.FileDescriptor;
import io.netty.channel.ServerChannel;
import io.netty.util.internal.ObjectUtil;
import io.netty.channel.Channel;
import io.netty.channel.IoRegistration;
import java.nio.ByteBuffer;
import io.netty.util.internal.CleanableDirectBuffer;
import java.net.SocketAddress;
import java.util.concurrent.ScheduledFuture;
import io.netty.channel.ChannelPromise;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.channel.unix.UnixChannel;
import io.netty.channel.AbstractChannel;

abstract class AbstractIoUringChannel extends AbstractChannel implements UnixChannel
{
    private static final InternalLogger logger;
    final LinuxSocket socket;
    protected volatile boolean active;
    private static final int POLL_IN_SCHEDULED = 1;
    private static final int POLL_OUT_SCHEDULED = 4;
    private static final int POLL_RDHUP_SCHEDULED = 8;
    private static final int WRITE_SCHEDULED = 16;
    private static final int READ_SCHEDULED = 32;
    private static final int CONNECT_SCHEDULED = 64;
    private short opsId;
    private long pollInId;
    private long pollOutId;
    private long pollRdhupId;
    private long connectId;
    private byte ioState;
    private short numOutstandingWrites;
    private short numOutstandingReads;
    private boolean readPending;
    private boolean inReadComplete;
    private boolean socketHasMoreData;
    private AbstractIoUringChannel.DelayedClose delayedClose;
    private boolean inputClosedSeenErrorOnRead;
    private ChannelPromise connectPromise;
    private ScheduledFuture<?> connectTimeoutFuture;
    private SocketAddress requestedRemoteAddress;
    private CleanableDirectBuffer cleanable;
    private ByteBuffer remoteAddressMemory;
    private MsgHdrMemoryArray msgHdrMemoryArray;
    private IoRegistration registration;
    private volatile SocketAddress local;
    private volatile SocketAddress remote;
    
    AbstractIoUringChannel(final Channel parent, final LinuxSocket socket, final boolean active) {
        super(parent);
        this.opsId = -32768;
        this.socket = ObjectUtil.checkNotNull(socket, "fd");
        if (active) {
            this.active = true;
            this.local = socket.localAddress();
            this.remote = socket.remoteAddress();
        }
        AbstractIoUringChannel.logger.trace("Create {} Socket: {}", (this instanceof ServerChannel) ? "Server" : "Channel", socket.intValue());
    }
    
    AbstractIoUringChannel(final Channel parent, final LinuxSocket fd, final SocketAddress remote) {
        super(parent);
        this.opsId = -32768;
        this.socket = ObjectUtil.checkNotNull(fd, "fd");
        this.active = true;
        this.remote = remote;
        this.local = fd.localAddress();
    }
    
    final void autoReadCleared() {
        if (!this.isRegistered()) {
            return;
        }
        final IoRegistration registration = this.registration;
        if (registration == null || !registration.isValid()) {
            return;
        }
        if (this.eventLoop().inEventLoop()) {
            this.clearRead();
        }
        else {
            this.eventLoop().execute(this::clearRead);
        }
    }
    
    private void clearRead() {
        assert this.eventLoop().inEventLoop();
        this.readPending = false;
        final IoRegistration registration = this.registration;
        if (registration == null || !registration.isValid()) {
            return;
        }
        this.cancelOutstandingReads(this.registration(), this.numOutstandingReads);
    }
    
    protected final short nextOpsId() {
        final short opsId = this.opsId;
        this.opsId = (short)(opsId + 1);
        short id = opsId;
        if (id == 0) {
            final short opsId2 = this.opsId;
            this.opsId = (short)(opsId2 + 1);
            id = opsId2;
        }
        return id;
    }
    
    @Override
    public final boolean isOpen() {
        return this.socket.isOpen();
    }
    
    @Override
    public boolean isActive() {
        return this.active;
    }
    
    @Override
    public final FileDescriptor fd() {
        return this.socket;
    }
    
    private AbstractUringUnsafe ioUringUnsafe() {
        return (AbstractUringUnsafe)this.unsafe();
    }
    
    @Override
    protected boolean isCompatible(final EventLoop loop) {
        return loop instanceof IoEventLoop && ((IoEventLoop)loop).isCompatible(AbstractUringUnsafe.class);
    }
    
    protected final ByteBuf newDirectBuffer(final ByteBuf buf) {
        return this.newDirectBuffer(buf, buf);
    }
    
    protected boolean allowMultiShotPollIn() {
        return IoUring.isPollAddMultishotEnabled();
    }
    
    protected final ByteBuf newDirectBuffer(final Object holder, final ByteBuf buf) {
        final int readableBytes = buf.readableBytes();
        if (readableBytes == 0) {
            ReferenceCountUtil.release(holder);
            return Unpooled.EMPTY_BUFFER;
        }
        final ByteBufAllocator alloc = this.alloc();
        if (alloc.isDirectBufferPooled()) {
            return newDirectBuffer0(holder, buf, alloc, readableBytes);
        }
        final ByteBuf directBuf = ByteBufUtil.threadLocalDirectBuffer();
        if (directBuf == null) {
            return newDirectBuffer0(holder, buf, alloc, readableBytes);
        }
        directBuf.writeBytes(buf, buf.readerIndex(), readableBytes);
        ReferenceCountUtil.safeRelease(holder);
        return directBuf;
    }
    
    private static ByteBuf newDirectBuffer0(final Object holder, final ByteBuf buf, final ByteBufAllocator alloc, final int capacity) {
        final ByteBuf directBuf = alloc.directBuffer(capacity);
        directBuf.writeBytes(buf, buf.readerIndex(), capacity);
        ReferenceCountUtil.safeRelease(holder);
        return directBuf;
    }
    
    protected abstract void cancelOutstandingReads(final IoRegistration p0, final int p1);
    
    protected abstract void cancelOutstandingWrites(final IoRegistration p0, final int p1);
    
    @Override
    protected void doDisconnect() throws Exception {
    }
    
    private void freeRemoteAddressMemory() {
        if (this.remoteAddressMemory != null) {
            this.cleanable.clean();
            this.cleanable = null;
            this.remoteAddressMemory = null;
        }
    }
    
    private void freeMsgHdrArray() {
        if (this.msgHdrMemoryArray != null) {
            this.msgHdrMemoryArray.release();
            this.msgHdrMemoryArray = null;
        }
    }
    
    @Override
    protected void doClose() throws Exception {
        this.active = false;
        if (this.registration != null) {
            if (this.socket.markClosed()) {
                final int fd = this.fd().intValue();
                final IoUringIoOps ops = IoUringIoOps.newClose(fd, (byte)0, this.nextOpsId());
                this.registration.submit(ops);
            }
        }
        else {
            this.socket.close();
            this.ioUringUnsafe().freeResourcesNowIfNeeded(null);
        }
    }
    
    @Override
    protected final void doBeginRead() {
        if (this.inputClosedSeenErrorOnRead) {
            return;
        }
        if (this.readPending) {
            return;
        }
        this.readPending = true;
        if (this.inReadComplete || !this.isActive()) {
            return;
        }
        this.doBeginReadNow();
    }
    
    private void doBeginReadNow() {
        if (this.inputClosedSeenErrorOnRead) {
            return;
        }
        if (!this.isPollInFirst() || this.socketHasMoreData) {
            this.ioUringUnsafe().scheduleFirstReadIfNeeded();
        }
        else if ((this.ioState & 0x1) == 0x0) {
            this.ioUringUnsafe().schedulePollIn();
        }
    }
    
    @Override
    protected void doWrite(final ChannelOutboundBuffer in) {
        this.scheduleWriteIfNeeded(in, true);
    }
    
    protected void scheduleWriteIfNeeded(final ChannelOutboundBuffer in, final boolean submitAndRunNow) {
        if ((this.ioState & 0x10) != 0x0) {
            return;
        }
        if (this.scheduleWrite(in) > 0) {
            this.ioState |= 0x10;
            if (submitAndRunNow && !this.isWritable()) {
                this.submitAndRunNow();
            }
        }
    }
    
    protected void submitAndRunNow() {
    }
    
    private int scheduleWrite(final ChannelOutboundBuffer in) {
        if (this.delayedClose != null || this.numOutstandingWrites == 32767) {
            return 0;
        }
        if (in == null) {
            return 0;
        }
        final int msgCount = in.size();
        if (msgCount == 0) {
            return 0;
        }
        final Object msg = in.current();
        if (msgCount > 1 && in.current() instanceof ByteBuf) {
            this.numOutstandingWrites = (short)this.ioUringUnsafe().scheduleWriteMultiple(in);
        }
        else if ((msg instanceof ByteBuf && ((ByteBuf)msg).nioBufferCount() > 1) || (msg instanceof ByteBufHolder && ((ByteBufHolder)msg).content().nioBufferCount() > 1)) {
            this.numOutstandingWrites = (short)this.ioUringUnsafe().scheduleWriteMultiple(in);
        }
        else {
            this.numOutstandingWrites = (short)this.ioUringUnsafe().scheduleWriteSingle(msg);
        }
        assert this.numOutstandingWrites > 0;
        return this.numOutstandingWrites;
    }
    
    protected final IoRegistration registration() {
        assert this.registration != null;
        return this.registration;
    }
    
    private void schedulePollOut() {
        this.pollOutId = this.schedulePollAdd(4, Native.POLLOUT, false);
    }
    
    final void schedulePollRdHup() {
        this.pollRdhupId = this.schedulePollAdd(8, Native.POLLRDHUP, false);
    }
    
    private long schedulePollAdd(final int ioMask, final int mask, final boolean multishot) {
        assert (this.ioState & ioMask) == 0x0;
        final int fd = this.fd().intValue();
        final IoRegistration registration = this.registration();
        final IoUringIoOps ops = IoUringIoOps.newPollAdd(fd, (byte)0, mask, multishot ? 1 : 0, this.nextOpsId());
        final long id = registration.submit(ops);
        if (id != 0L) {
            this.ioState |= (byte)ioMask;
        }
        return id;
    }
    
    final void resetCachedAddresses() {
        this.local = this.socket.localAddress();
        this.remote = this.socket.remoteAddress();
    }
    
    private void submitConnect(final InetSocketAddress inetSocketAddress) {
        this.cleanable = Buffer.allocateDirectBufferWithNativeOrder(Native.SIZEOF_SOCKADDR_STORAGE);
        this.remoteAddressMemory = this.cleanable.buffer();
        SockaddrIn.set(this.socket.isIpv6(), this.remoteAddressMemory, inetSocketAddress);
        final int fd = this.fd().intValue();
        final IoRegistration registration = this.registration();
        final IoUringIoOps ops = IoUringIoOps.newConnect(fd, (byte)0, Buffer.memoryAddress(this.remoteAddressMemory), this.nextOpsId());
        this.connectId = registration.submit(ops);
        if (this.connectId == 0L) {
            this.freeRemoteAddressMemory();
        }
    }
    
    private void submitConnect(final DomainSocketAddress unixDomainSocketAddress) {
        this.cleanable = Buffer.allocateDirectBufferWithNativeOrder(Native.SIZEOF_SOCKADDR_UN);
        SockaddrIn.setUds(this.remoteAddressMemory = this.cleanable.buffer(), unixDomainSocketAddress);
        final int fd = this.fd().intValue();
        final IoRegistration registration = this.registration();
        final long addr = Buffer.memoryAddress(this.remoteAddressMemory);
        final IoUringIoOps ops = IoUringIoOps.newConnect(fd, (byte)0, addr, Native.SIZEOF_SOCKADDR_UN, this.nextOpsId());
        this.connectId = registration.submit(ops);
        if (this.connectId == 0L) {
            this.freeRemoteAddressMemory();
        }
    }
    
    @Override
    protected Object filterOutboundMessage(final Object msg) {
        if (msg instanceof ByteBuf) {
            final ByteBuf buf = (ByteBuf)msg;
            return UnixChannelUtil.isBufferCopyNeededForWrite(buf) ? this.newDirectBuffer(buf) : buf;
        }
        throw new UnsupportedOperationException("unsupported message type");
    }
    
    @Override
    protected void doRegister(final ChannelPromise promise) {
        final IoEventLoop eventLoop = (IoEventLoop)this.eventLoop();
        eventLoop.register(this.ioUringUnsafe()).addListener(f -> {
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
    protected final void doDeregister() {
        this.ioUringUnsafe().cancelOps(this.connectPromise != null);
    }
    
    @Override
    protected void doBind(final SocketAddress local) throws Exception {
        if (local instanceof InetSocketAddress) {
            checkResolvable((InetSocketAddress)local);
        }
        this.socket.bind(local);
        this.local = this.socket.localAddress();
    }
    
    protected static void checkResolvable(final InetSocketAddress addr) {
        if (addr.isUnresolved()) {
            throw new UnresolvedAddressException();
        }
    }
    
    @Override
    protected final SocketAddress localAddress0() {
        return this.local;
    }
    
    @Override
    protected final SocketAddress remoteAddress0() {
        return this.remote;
    }
    
    private static boolean isAllowHalfClosure(final ChannelConfig config) {
        return config instanceof SocketChannelConfig && ((SocketChannelConfig)config).isAllowHalfClosure();
    }
    
    private void cancelConnectTimeoutFuture() {
        if (this.connectTimeoutFuture != null) {
            this.connectTimeoutFuture.cancel(false);
            this.connectTimeoutFuture = null;
        }
    }
    
    private void computeRemote() {
        if (this.requestedRemoteAddress instanceof InetSocketAddress) {
            this.remote = UnixChannelUtil.computeRemoteAddr((InetSocketAddress)this.requestedRemoteAddress, this.socket.remoteAddress());
        }
    }
    
    private boolean shouldBreakIoUringInReady(final ChannelConfig config) {
        return this.socket.isInputShutdown() && (this.inputClosedSeenErrorOnRead || !isAllowHalfClosure(config));
    }
    
    protected abstract boolean socketIsEmpty(final int p0);
    
    abstract boolean isPollInFirst();
    
    static {
        logger = InternalLoggerFactory.getInstance(AbstractIoUringChannel.class);
    }
    
    protected abstract class AbstractUringUnsafe extends AbstractUnsafe implements IoUringIoHandle
    {
        private IoUringRecvByteAllocatorHandle allocHandle;
        private boolean closed;
        private boolean freed;
        private boolean socketIsEmpty;
        
        protected abstract int scheduleWriteMultiple(final ChannelOutboundBuffer p0);
        
        protected abstract int scheduleWriteSingle(final Object p0);
        
        @Override
        public final void handle(final IoRegistration registration, final IoEvent ioEvent) {
            final IoUringIoEvent event = (IoUringIoEvent)ioEvent;
            final byte op = event.opcode();
            final int res = event.res();
            final int flags = event.flags();
            final short data = event.data();
            switch (op) {
                case 10:
                case 13:
                case 22:
                case 27: {
                    this.readComplete(op, res, flags, data);
                    break;
                }
                case 2:
                case 9:
                case 23:
                case 26:
                case 30:
                case 47:
                case 48: {
                    this.writeComplete(op, res, flags, data);
                    break;
                }
                case 6: {
                    this.pollAddComplete(res, flags, data);
                    break;
                }
                case 14: {
                    this.cancelComplete0(op, res, flags, data);
                    break;
                }
                case 16: {
                    this.connectComplete(op, res, flags, data);
                    AbstractIoUringChannel.this.freeMsgHdrArray();
                    AbstractIoUringChannel.this.freeRemoteAddressMemory();
                    break;
                }
                case 19: {
                    if (res != Native.ERRNO_ECANCELED_NEGATIVE) {
                        if (AbstractIoUringChannel.this.delayedClose != null) {
                            AbstractIoUringChannel.DelayedClose.access$500(AbstractIoUringChannel.this.delayedClose).setSuccess();
                        }
                        this.closed = true;
                        break;
                    }
                    break;
                }
            }
            this.handleDelayedClosed();
            if (AbstractIoUringChannel.this.ioState == 0 && this.closed) {
                this.freeResourcesNowIfNeeded(registration);
            }
        }
        
        private void freeResourcesNowIfNeeded(final IoRegistration reg) {
            if (!this.freed) {
                this.freed = true;
                this.freeResourcesNow(reg);
            }
        }
        
        protected void freeResourcesNow(final IoRegistration reg) {
            AbstractIoUringChannel.this.freeMsgHdrArray();
            AbstractIoUringChannel.this.freeRemoteAddressMemory();
            if (reg != null) {
                reg.cancel();
            }
        }
        
        private void handleDelayedClosed() {
            if (AbstractIoUringChannel.this.delayedClose != null && this.canCloseNow()) {
                this.closeNow();
            }
        }
        
        private void pollAddComplete(final int res, final int flags, final short data) {
            if ((res & Native.POLLOUT) != 0x0) {
                this.pollOut(res);
            }
            if ((res & Native.POLLIN) != 0x0) {
                this.pollIn(res, flags, data);
            }
            if ((res & Native.POLLRDHUP) != 0x0) {
                this.pollRdHup(res);
            }
        }
        
        @Override
        public final void close() throws Exception {
            this.close(this.voidPromise());
        }
        
        @Override
        protected void close(final ChannelPromise promise, final Throwable cause, final ClosedChannelException closeCause) {
            if (AbstractIoUringChannel.this.closeFuture().isDone()) {
                this.safeSetSuccess(promise);
                return;
            }
            if (AbstractIoUringChannel.this.delayedClose == null) {
                AbstractIoUringChannel.this.delayedClose = new AbstractIoUringChannel.DelayedClose(promise.isVoid() ? AbstractIoUringChannel.this.newPromise() : promise, cause, closeCause);
                boolean cancelConnect = false;
                try {
                    final ChannelPromise connectPromise = AbstractIoUringChannel.this.connectPromise;
                    if (connectPromise != null) {
                        connectPromise.tryFailure(new ClosedChannelException());
                        AbstractIoUringChannel.this.connectPromise = null;
                        cancelConnect = true;
                    }
                    AbstractIoUringChannel.this.cancelConnectTimeoutFuture();
                }
                finally {
                    this.cancelOps(cancelConnect);
                }
                if (this.canCloseNow()) {
                    this.closeNow();
                }
                return;
            }
            AbstractIoUringChannel.DelayedClose.access$500(AbstractIoUringChannel.this.delayedClose).addListener((GenericFutureListener<? extends Future<? super Void>>)new PromiseNotifier(false, new Promise[] { promise }));
        }
        
        private void cancelOps(final boolean cancelConnect) {
            if (AbstractIoUringChannel.this.registration == null || !AbstractIoUringChannel.this.registration.isValid()) {
                return;
            }
            final byte flags = 0;
            if ((AbstractIoUringChannel.this.ioState & 0x8) != 0x0 && AbstractIoUringChannel.this.pollRdhupId != 0L) {
                final long id = AbstractIoUringChannel.this.registration.submit(IoUringIoOps.newAsyncCancel(flags, AbstractIoUringChannel.this.pollRdhupId, (short)6));
                assert id != 0L;
                AbstractIoUringChannel.this.pollRdhupId = 0L;
            }
            if ((AbstractIoUringChannel.this.ioState & 0x1) != 0x0 && AbstractIoUringChannel.this.pollInId != 0L) {
                final long id = AbstractIoUringChannel.this.registration.submit(IoUringIoOps.newAsyncCancel(flags, AbstractIoUringChannel.this.pollInId, (short)6));
                assert id != 0L;
                AbstractIoUringChannel.this.pollInId = 0L;
            }
            if ((AbstractIoUringChannel.this.ioState & 0x4) != 0x0 && AbstractIoUringChannel.this.pollOutId != 0L) {
                final long id = AbstractIoUringChannel.this.registration.submit(IoUringIoOps.newAsyncCancel(flags, AbstractIoUringChannel.this.pollOutId, (short)6));
                assert id != 0L;
                AbstractIoUringChannel.this.pollOutId = 0L;
            }
            if (cancelConnect && AbstractIoUringChannel.this.connectId != 0L) {
                final long id = AbstractIoUringChannel.this.registration.submit(IoUringIoOps.newAsyncCancel(flags, AbstractIoUringChannel.this.connectId, (short)16));
                assert id != 0L;
                AbstractIoUringChannel.this.connectId = 0L;
            }
            AbstractIoUringChannel.this.cancelOutstandingReads(AbstractIoUringChannel.this.registration, AbstractIoUringChannel.this.numOutstandingReads);
            AbstractIoUringChannel.this.cancelOutstandingWrites(AbstractIoUringChannel.this.registration, AbstractIoUringChannel.this.numOutstandingWrites);
        }
        
        private boolean canCloseNow() {
            return this.canCloseNow0() && (AbstractIoUringChannel.this.ioState & 0x30) == 0x0;
        }
        
        protected boolean canCloseNow0() {
            return true;
        }
        
        private void closeNow() {
            super.close(AbstractIoUringChannel.this.newPromise(), AbstractIoUringChannel.DelayedClose.access$1600(AbstractIoUringChannel.this.delayedClose), AbstractIoUringChannel.DelayedClose.access$1700(AbstractIoUringChannel.this.delayedClose));
        }
        
        @Override
        protected final void flush0() {
            if ((AbstractIoUringChannel.this.ioState & 0x4) == 0x0) {
                super.flush0();
            }
        }
        
        private void fulfillConnectPromise(final ChannelPromise promise, final Throwable cause) {
            if (promise == null) {
                return;
            }
            promise.tryFailure(cause);
            this.closeIfClosed();
        }
        
        private void fulfillConnectPromise(final ChannelPromise promise, final boolean wasActive) {
            if (promise == null) {
                return;
            }
            AbstractIoUringChannel.this.active = true;
            if (AbstractIoUringChannel.this.local == null) {
                AbstractIoUringChannel.this.local = AbstractIoUringChannel.this.socket.localAddress();
            }
            AbstractIoUringChannel.this.computeRemote();
            AbstractIoUringChannel.this.schedulePollRdHup();
            final boolean active = AbstractIoUringChannel.this.isActive();
            final boolean promiseSet = promise.trySuccess();
            if (!wasActive && active) {
                AbstractIoUringChannel.this.pipeline().fireChannelActive();
            }
            if (!promiseSet) {
                this.close(this.voidPromise());
            }
        }
        
        public final IoUringRecvByteAllocatorHandle recvBufAllocHandle() {
            if (this.allocHandle == null) {
                this.allocHandle = new IoUringRecvByteAllocatorHandle((RecvByteBufAllocator.ExtendedHandle)super.recvBufAllocHandle());
            }
            return this.allocHandle;
        }
        
        final void shutdownInput(final boolean allDataRead) {
            AbstractIoUringChannel.logger.trace("shutdownInput Fd: {}", (Object)AbstractIoUringChannel.this.fd().intValue());
            if (!AbstractIoUringChannel.this.socket.isInputShutdown()) {
                if (!isAllowHalfClosure(AbstractIoUringChannel.this.config())) {
                    AbstractIoUringChannel.this.inputClosedSeenErrorOnRead = true;
                    this.close(this.voidPromise());
                    return;
                }
                try {
                    AbstractIoUringChannel.this.socket.shutdown(true, false);
                }
                catch (final IOException ignored) {
                    this.fireEventAndClose(ChannelInputShutdownEvent.INSTANCE);
                    return;
                }
                catch (final NotYetConnectedException ex) {}
                AbstractIoUringChannel.this.pipeline().fireUserEventTriggered((Object)ChannelInputShutdownEvent.INSTANCE);
            }
            if (allDataRead && !AbstractIoUringChannel.this.inputClosedSeenErrorOnRead) {
                AbstractIoUringChannel.this.inputClosedSeenErrorOnRead = true;
                AbstractIoUringChannel.this.pipeline().fireUserEventTriggered((Object)ChannelInputShutdownReadComplete.INSTANCE);
            }
        }
        
        private void fireEventAndClose(final Object evt) {
            AbstractIoUringChannel.this.pipeline().fireUserEventTriggered(evt);
            this.close(this.voidPromise());
        }
        
        final void schedulePollIn() {
            assert (AbstractIoUringChannel.this.ioState & 0x1) == 0x0;
            if (!AbstractIoUringChannel.this.isActive() || AbstractIoUringChannel.this.shouldBreakIoUringInReady(AbstractIoUringChannel.this.config())) {
                return;
            }
            AbstractIoUringChannel.this.pollInId = AbstractIoUringChannel.this.schedulePollAdd(1, Native.POLLIN, AbstractIoUringChannel.this.allowMultiShotPollIn());
        }
        
        private void readComplete(final byte op, final int res, final int flags, final short data) {
            assert AbstractIoUringChannel.this.numOutstandingReads == -1 : AbstractIoUringChannel.this.numOutstandingReads;
            final boolean multishot = AbstractIoUringChannel.this.numOutstandingReads == -1;
            final boolean rearm = (flags & 0x2) == 0x0;
            if (rearm) {
                AbstractIoUringChannel.this.ioState &= 0xFFFFFFDF;
            }
            final boolean pending = AbstractIoUringChannel.this.readPending;
            if (multishot) {
                AbstractIoUringChannel.this.readPending = false;
            }
            else if (--AbstractIoUringChannel.this.numOutstandingReads == 0) {
                AbstractIoUringChannel.this.readPending = false;
                AbstractIoUringChannel.this.ioState &= 0xFFFFFFDF;
            }
            AbstractIoUringChannel.this.inReadComplete = true;
            try {
                this.socketIsEmpty = AbstractIoUringChannel.this.socketIsEmpty(flags);
                AbstractIoUringChannel.this.socketHasMoreData = (IoUring.isCqeFSockNonEmptySupported() && (flags & 0x4) != 0x0);
                this.readComplete0(op, res, flags, data, AbstractIoUringChannel.this.numOutstandingReads);
            }
            finally {
                try {
                    if (this.recvBufAllocHandle().isReadComplete()) {
                        this.recvBufAllocHandle().reset(AbstractIoUringChannel.this.config());
                        if (!multishot) {
                            if (AbstractIoUringChannel.this.readPending) {
                                AbstractIoUringChannel.this.doBeginReadNow();
                            }
                        }
                        else if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                            if (pending) {
                                AbstractIoUringChannel.this.doBeginReadNow();
                            }
                        }
                        else if (rearm) {
                            AbstractIoUringChannel.this.doBeginReadNow();
                        }
                        else if (!AbstractIoUringChannel.this.readPending) {
                            AbstractIoUringChannel.this.cancelOutstandingReads(AbstractIoUringChannel.this.registration, AbstractIoUringChannel.this.numOutstandingReads);
                        }
                    }
                    else if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                        if (pending) {
                            AbstractIoUringChannel.this.doBeginReadNow();
                        }
                    }
                    else if (multishot && rearm) {
                        AbstractIoUringChannel.this.doBeginReadNow();
                    }
                }
                finally {
                    AbstractIoUringChannel.this.inReadComplete = false;
                    this.socketIsEmpty = false;
                }
            }
        }
        
        protected abstract void readComplete0(final byte p0, final int p1, final int p2, final short p3, final int p4);
        
        private void pollRdHup(final int res) {
            AbstractIoUringChannel.this.ioState &= 0xFFFFFFF7;
            AbstractIoUringChannel.this.pollRdhupId = 0L;
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                return;
            }
            this.recvBufAllocHandle().rdHupReceived();
            if (AbstractIoUringChannel.this.isActive()) {
                this.scheduleFirstReadIfNeeded();
            }
            else {
                this.shutdownInput(false);
            }
        }
        
        private void pollIn(final int res, final int flags, final short data) {
            final boolean rearm = (flags & 0x2) == 0x0;
            if (rearm) {
                AbstractIoUringChannel.this.ioState &= 0xFFFFFFFE;
                AbstractIoUringChannel.this.pollInId = 0L;
            }
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                return;
            }
            if (!AbstractIoUringChannel.this.readPending) {
                AbstractIoUringChannel.this.socketHasMoreData = true;
                return;
            }
            this.scheduleFirstReadIfNeeded();
        }
        
        private void scheduleFirstReadIfNeeded() {
            if ((AbstractIoUringChannel.this.ioState & 0x20) == 0x0) {
                this.scheduleFirstRead();
            }
        }
        
        private void scheduleFirstRead() {
            final ChannelConfig config = AbstractIoUringChannel.this.config();
            final IoUringRecvByteAllocatorHandle allocHandle = this.recvBufAllocHandle();
            allocHandle.reset(config);
            this.scheduleRead(true);
        }
        
        protected final void scheduleRead(final boolean first) {
            if (AbstractIoUringChannel.this.delayedClose == null && AbstractIoUringChannel.this.fd().isOpen() && (AbstractIoUringChannel.this.ioState & 0x20) == 0x0) {
                AbstractIoUringChannel.this.numOutstandingReads = (short)this.scheduleRead0(first, this.socketIsEmpty);
                if (AbstractIoUringChannel.this.numOutstandingReads > 0 || AbstractIoUringChannel.this.numOutstandingReads == -1) {
                    AbstractIoUringChannel.this.ioState |= 0x20;
                }
            }
        }
        
        protected abstract int scheduleRead0(final boolean p0, final boolean p1);
        
        private void pollOut(final int res) {
            AbstractIoUringChannel.this.ioState &= 0xFFFFFFFB;
            AbstractIoUringChannel.this.pollOutId = 0L;
            if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
                return;
            }
            if (AbstractIoUringChannel.this.connectPromise != null) {
                assert AbstractIoUringChannel.this.eventLoop().inEventLoop();
                boolean connectStillInProgress = false;
                try {
                    final boolean wasActive = AbstractIoUringChannel.this.isActive();
                    if (!AbstractIoUringChannel.this.socket.finishConnect()) {
                        connectStillInProgress = true;
                        return;
                    }
                    this.fulfillConnectPromise(AbstractIoUringChannel.this.connectPromise, wasActive);
                }
                catch (final Throwable t) {
                    this.fulfillConnectPromise(AbstractIoUringChannel.this.connectPromise, this.annotateConnectException(t, AbstractIoUringChannel.this.requestedRemoteAddress));
                }
                finally {
                    if (!connectStillInProgress) {
                        AbstractIoUringChannel.this.cancelConnectTimeoutFuture();
                        AbstractIoUringChannel.this.connectPromise = null;
                    }
                    else {
                        AbstractIoUringChannel.this.schedulePollOut();
                    }
                }
            }
            else if (!AbstractIoUringChannel.this.socket.isOutputShutdown()) {
                super.flush0();
            }
        }
        
        private void writeComplete(final byte op, final int res, final int flags, final short data) {
            if ((AbstractIoUringChannel.this.ioState & 0x40) != 0x0) {
                AbstractIoUringChannel.this.freeMsgHdrArray();
                if (res > 0) {
                    this.outboundBuffer().removeBytes(res);
                    this.connectComplete(op, 0, flags, data);
                }
                else if (res == Errors.ERRNO_EINPROGRESS_NEGATIVE || res == 0) {
                    AbstractIoUringChannel.this.submitConnect((InetSocketAddress)AbstractIoUringChannel.this.requestedRemoteAddress);
                }
                else {
                    this.connectComplete(op, res, flags, data);
                }
                return;
            }
            if ((flags & 0x8) == 0x0) {
                assert AbstractIoUringChannel.this.numOutstandingWrites > 0;
                --AbstractIoUringChannel.this.numOutstandingWrites;
            }
            final boolean writtenAll = this.writeComplete0(op, res, flags, data, AbstractIoUringChannel.this.numOutstandingWrites);
            if (!writtenAll && (AbstractIoUringChannel.this.ioState & 0x4) == 0x0) {
                AbstractIoUringChannel.this.schedulePollOut();
            }
            if (AbstractIoUringChannel.this.numOutstandingWrites == 0) {
                AbstractIoUringChannel.this.ioState &= 0xFFFFFFEF;
                if (writtenAll && (AbstractIoUringChannel.this.ioState & 0x4) == 0x0) {
                    AbstractIoUringChannel.this.scheduleWriteIfNeeded(AbstractIoUringChannel.this.unsafe().outboundBuffer(), false);
                }
            }
        }
        
        abstract boolean writeComplete0(final byte p0, final int p1, final int p2, final short p3, final int p4);
        
        void cancelComplete0(final byte op, final int res, final int flags, final short data) {
        }
        
        void connectComplete(final byte op, final int res, final int flags, final short data) {
            AbstractIoUringChannel.this.ioState &= 0xFFFFFFBF;
            AbstractIoUringChannel.this.freeRemoteAddressMemory();
            if (res == Errors.ERRNO_EINPROGRESS_NEGATIVE || res == Errors.ERROR_EALREADY_NEGATIVE) {
                AbstractIoUringChannel.this.schedulePollOut();
            }
            else {
                try {
                    if (res == 0) {
                        this.fulfillConnectPromise(AbstractIoUringChannel.this.connectPromise, AbstractIoUringChannel.this.active);
                        if (AbstractIoUringChannel.this.readPending) {
                            AbstractIoUringChannel.this.doBeginReadNow();
                        }
                    }
                    else {
                        try {
                            Errors.throwConnectException("io_uring connect", res);
                        }
                        catch (final Throwable cause) {
                            this.fulfillConnectPromise(AbstractIoUringChannel.this.connectPromise, cause);
                        }
                    }
                }
                finally {
                    AbstractIoUringChannel.this.cancelConnectTimeoutFuture();
                    AbstractIoUringChannel.this.connectPromise = null;
                }
            }
        }
        
        @Override
        public void connect(final SocketAddress remoteAddress, final SocketAddress localAddress, final ChannelPromise promise) {
            if (promise.isDone() || !this.ensureOpen(promise)) {
                return;
            }
            if (AbstractIoUringChannel.this.delayedClose != null) {
                promise.tryFailure(this.annotateConnectException(new ClosedChannelException(), remoteAddress));
                return;
            }
            try {
                if (AbstractIoUringChannel.this.connectPromise != null) {
                    throw new ConnectionPendingException();
                }
                if (localAddress instanceof InetSocketAddress) {
                    AbstractIoUringChannel.checkResolvable((InetSocketAddress)localAddress);
                }
                if (remoteAddress instanceof InetSocketAddress) {
                    AbstractIoUringChannel.checkResolvable((InetSocketAddress)remoteAddress);
                }
                if (AbstractIoUringChannel.this.remote != null) {
                    throw new AlreadyConnectedException();
                }
                if (localAddress != null) {
                    AbstractIoUringChannel.this.socket.bind(localAddress);
                }
                if (remoteAddress instanceof InetSocketAddress) {
                    final InetSocketAddress inetSocketAddress = (InetSocketAddress)remoteAddress;
                    ByteBuf initialData = null;
                    if (IoUring.isTcpFastOpenClientSideAvailable() && AbstractIoUringChannel.this.config().getOption(ChannelOption.TCP_FASTOPEN_CONNECT) == Boolean.TRUE) {
                        final ChannelOutboundBuffer outbound = AbstractIoUringChannel.this.unsafe().outboundBuffer();
                        outbound.addFlush();
                        final Object curr;
                        if ((curr = outbound.current()) instanceof ByteBuf) {
                            initialData = (ByteBuf)curr;
                        }
                    }
                    if (initialData != null) {
                        AbstractIoUringChannel.this.msgHdrMemoryArray = new MsgHdrMemoryArray((short)1);
                        final MsgHdrMemory hdr = AbstractIoUringChannel.this.msgHdrMemoryArray.hdr(0);
                        hdr.set(AbstractIoUringChannel.this.socket, inetSocketAddress, IoUring.memoryAddress(initialData), initialData.readableBytes(), (short)0);
                        final int fd = AbstractIoUringChannel.this.fd().intValue();
                        final IoRegistration registration = AbstractIoUringChannel.this.registration();
                        final IoUringIoOps ops = IoUringIoOps.newSendmsg(fd, (byte)0, Native.MSG_FASTOPEN, hdr.address(), hdr.idx());
                        AbstractIoUringChannel.this.connectId = registration.submit(ops);
                        if (AbstractIoUringChannel.this.connectId == 0L) {
                            AbstractIoUringChannel.this.freeMsgHdrArray();
                        }
                    }
                    else {
                        AbstractIoUringChannel.this.submitConnect(inetSocketAddress);
                    }
                }
                else {
                    if (!(remoteAddress instanceof DomainSocketAddress)) {
                        throw new Error("Unexpected SocketAddress implementation " + StringUtil.className(remoteAddress));
                    }
                    final DomainSocketAddress unixDomainSocketAddress = (DomainSocketAddress)remoteAddress;
                    AbstractIoUringChannel.this.submitConnect(unixDomainSocketAddress);
                }
                if (AbstractIoUringChannel.this.connectId != 0L) {
                    AbstractIoUringChannel.this.ioState |= 0x40;
                }
            }
            catch (final Throwable t) {
                this.closeIfClosed();
                promise.tryFailure(this.annotateConnectException(t, remoteAddress));
                return;
            }
            AbstractIoUringChannel.this.connectPromise = promise;
            AbstractIoUringChannel.this.requestedRemoteAddress = remoteAddress;
            final int connectTimeoutMillis = AbstractIoUringChannel.this.config().getConnectTimeoutMillis();
            if (connectTimeoutMillis > 0) {
                AbstractIoUringChannel.this.connectTimeoutFuture = AbstractIoUringChannel.this.eventLoop().schedule((Runnable)new AbstractUringUnsafe.AbstractIoUringChannel$AbstractUringUnsafe$1(this, remoteAddress), (long)connectTimeoutMillis, TimeUnit.MILLISECONDS);
            }
            promise.addListener((GenericFutureListener<? extends Future<? super Void>>)new AbstractUringUnsafe.AbstractIoUringChannel$AbstractUringUnsafe$2(this));
        }
    }
}
