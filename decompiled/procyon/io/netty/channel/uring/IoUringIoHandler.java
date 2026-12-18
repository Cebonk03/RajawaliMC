// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.util.internal.logging.InternalLoggerFactory;
import io.netty.util.internal.ObjectUtil;
import io.netty.channel.IoHandlerFactory;
import io.netty.util.internal.StringUtil;
import io.netty.channel.IoRegistration;
import io.netty.channel.IoHandle;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;
import io.netty.channel.IoHandlerContext;
import java.util.Iterator;
import java.util.Collection;
import io.netty.channel.unix.Buffer;
import io.netty.util.collection.IntObjectHashMap;
import java.io.IOException;
import java.io.UncheckedIOException;
import io.netty.channel.unix.Errors;
import java.util.Objects;
import io.netty.util.concurrent.ThreadAwareExecutor;
import io.netty.channel.unix.IovArray;
import java.nio.ByteBuffer;
import io.netty.util.internal.CleanableDirectBuffer;
import io.netty.channel.unix.FileDescriptor;
import java.util.concurrent.atomic.AtomicBoolean;
import io.netty.util.collection.IntObjectMap;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.channel.IoHandler;

public final class IoUringIoHandler implements IoHandler
{
    private static final InternalLogger logger;
    private final RingBuffer ringBuffer;
    private final IntObjectMap<IoUringBufferRing> registeredIoUringBufferRing;
    private final IntObjectMap<IoUringIoHandler.DefaultIoUringIoRegistration> registrations;
    private final byte[] inet4AddressArray;
    private final byte[] inet6AddressArray;
    private final AtomicBoolean eventfdAsyncNotify;
    private final FileDescriptor eventfd;
    private final CleanableDirectBuffer eventfdReadBufCleanable;
    private final ByteBuffer eventfdReadBuf;
    private final long eventfdReadBufAddress;
    private final CleanableDirectBuffer timeoutMemoryCleanable;
    private final ByteBuffer timeoutMemory;
    private final long timeoutMemoryAddress;
    private final IovArray iovArray;
    private final MsgHdrMemoryArray msgHdrMemoryArray;
    private long eventfdReadSubmitted;
    private boolean eventFdClosing;
    private volatile boolean shuttingDown;
    private boolean closeCompleted;
    private int nextRegistrationId;
    private static final int EVENTFD_ID = Integer.MAX_VALUE;
    private static final int RINGFD_ID = 2147483646;
    private static final int INVALID_ID = 0;
    private static final int KERNEL_TIMESPEC_SIZE = 16;
    private static final int KERNEL_TIMESPEC_TV_SEC_FIELD = 0;
    private static final int KERNEL_TIMESPEC_TV_NSEC_FIELD = 8;
    private final ThreadAwareExecutor executor;
    
    IoUringIoHandler(final ThreadAwareExecutor executor, final IoUringIoHandlerConfig config) {
        this.inet4AddressArray = new byte[4];
        this.inet6AddressArray = new byte[16];
        this.eventfdAsyncNotify = new AtomicBoolean();
        this.nextRegistrationId = Integer.MIN_VALUE;
        IoUring.ensureAvailability();
        this.executor = Objects.requireNonNull(executor, "executor");
        Objects.requireNonNull(config, "config");
        int setupFlags = Native.setupFlags(config.singleIssuer());
        int cqSize = 2 * config.getRingSize();
        if (config.needSetupCqeSize()) {
            if (!IoUring.isSetupCqeSizeSupported()) {
                throw new UnsupportedOperationException("IORING_SETUP_CQSIZE is not supported");
            }
            setupFlags |= 0x8;
            cqSize = config.checkCqSize(config.getCqSize());
        }
        this.ringBuffer = Native.createRingBuffer(config.getRingSize(), cqSize, setupFlags);
        if (IoUring.isRegisterIowqMaxWorkersSupported() && config.needRegisterIowqMaxWorker()) {
            final int maxBoundedWorker = Math.max(config.getMaxBoundedWorker(), 0);
            final int maxUnboundedWorker = Math.max(config.getMaxUnboundedWorker(), 0);
            final int result = Native.ioUringRegisterIoWqMaxWorkers(this.ringBuffer.fd(), maxBoundedWorker, maxUnboundedWorker);
            if (result < 0) {
                this.ringBuffer.close();
                throw new UncheckedIOException((IOException)Errors.newIOException("io_uring_register", result));
            }
        }
        this.registeredIoUringBufferRing = new IntObjectHashMap<IoUringBufferRing>();
        final Collection<IoUringBufferRingConfig> bufferRingConfigs = config.getInternBufferRingConfigs();
        if (bufferRingConfigs != null && !bufferRingConfigs.isEmpty()) {
            if (!IoUring.isRegisterBufferRingSupported()) {
                this.ringBuffer.close();
                throw new UnsupportedOperationException("IORING_REGISTER_PBUF_RING is not supported");
            }
            for (final IoUringBufferRingConfig bufferRingConfig : bufferRingConfigs) {
                try {
                    final IoUringBufferRing ring = newBufferRing(this.ringBuffer.fd(), bufferRingConfig);
                    this.registeredIoUringBufferRing.put(bufferRingConfig.bufferGroupId(), ring);
                }
                catch (final Errors.NativeIoException e) {
                    for (final IoUringBufferRing bufferRing : this.registeredIoUringBufferRing.values()) {
                        bufferRing.close();
                    }
                    this.ringBuffer.close();
                    throw new UncheckedIOException((IOException)e);
                }
            }
        }
        this.registrations = new IntObjectHashMap<IoUringIoHandler.DefaultIoUringIoRegistration>();
        this.eventfd = Native.newBlockingEventFd();
        this.eventfdReadBufCleanable = Buffer.allocateDirectBufferWithNativeOrder(8);
        this.eventfdReadBuf = this.eventfdReadBufCleanable.buffer();
        this.eventfdReadBufAddress = Buffer.memoryAddress(this.eventfdReadBuf);
        this.timeoutMemoryCleanable = Buffer.allocateDirectBufferWithNativeOrder(16);
        this.timeoutMemory = this.timeoutMemoryCleanable.buffer();
        this.timeoutMemoryAddress = Buffer.memoryAddress(this.timeoutMemory);
        this.iovArray = new IovArray(IoUring.NUM_ELEMENTS_IOVEC);
        this.msgHdrMemoryArray = new MsgHdrMemoryArray((short)1024);
    }
    
    @Override
    public void initialize() {
        this.ringBuffer.enable();
        for (final IoUringBufferRing bufferRing : this.registeredIoUringBufferRing.values()) {
            bufferRing.initialize();
        }
    }
    
    @Override
    public int run(final IoHandlerContext context) {
        if (this.closeCompleted) {
            if (context.shouldReportActiveIoTime()) {
                context.reportActiveIoTime(0L);
            }
            return 0;
        }
        final SubmissionQueue submissionQueue = this.ringBuffer.ioUringSubmissionQueue();
        final CompletionQueue completionQueue = this.ringBuffer.ioUringCompletionQueue();
        if (!completionQueue.hasCompletions() && context.canBlock()) {
            if (this.eventfdReadSubmitted == 0L) {
                this.submitEventFdRead();
            }
            final long timeoutNanos = (context.deadlineNanos() == -1L) ? -1L : context.delayNanos(System.nanoTime());
            this.submitAndWaitWithTimeout(submissionQueue, false, timeoutNanos);
        }
        else {
            this.submitAndClearNow(submissionQueue);
        }
        int processed;
        if (context.shouldReportActiveIoTime()) {
            final long activeIoStartTimeNanos = System.nanoTime();
            processed = this.processCompletionsAndHandleOverflow(submissionQueue, completionQueue, this::handle);
            final long activeIoEndTimeNanos = System.nanoTime();
            context.reportActiveIoTime(activeIoEndTimeNanos - activeIoStartTimeNanos);
        }
        else {
            processed = this.processCompletionsAndHandleOverflow(submissionQueue, completionQueue, this::handle);
        }
        return processed;
    }
    
    private int processCompletionsAndHandleOverflow(final SubmissionQueue submissionQueue, final CompletionQueue completionQueue, final CompletionCallback callback) {
        int processed = 0;
        for (int i = 0; i < 128; ++i) {
            final int p = completionQueue.process(callback);
            if ((submissionQueue.flags() & 0x2) != 0x0) {
                IoUringIoHandler.logger.warn("CompletionQueue overflow detected, consider increasing size: {} ", (Object)completionQueue.ringEntries);
                this.submitAndClearNow(submissionQueue);
            }
            else if (p == 0) {
                if (submissionQueue.count() == 0) {
                    break;
                }
                if (this.submitAndClearNow(submissionQueue) == 0 && !completionQueue.hasCompletions()) {
                    break;
                }
            }
            processed += p;
        }
        return processed;
    }
    
    private int submitAndClearNow(final SubmissionQueue submissionQueue) {
        final int submitted = submissionQueue.submitAndGetNow();
        this.iovArray.clear();
        this.msgHdrMemoryArray.clear();
        return submitted;
    }
    
    private static IoUringBufferRing newBufferRing(final int ringFd, final IoUringBufferRingConfig bufferRingConfig) throws Errors.NativeIoException {
        final short bufferRingSize = bufferRingConfig.bufferRingSize();
        final short bufferGroupId = bufferRingConfig.bufferGroupId();
        final int flags = bufferRingConfig.isIncremental() ? 2 : 0;
        final long ioUringBufRingAddr = Native.ioUringRegisterBufRing(ringFd, bufferRingSize, bufferGroupId, flags);
        if (ioUringBufRingAddr < 0L) {
            throw Errors.newIOException("ioUringRegisterBufRing", (int)ioUringBufRingAddr);
        }
        return new IoUringBufferRing(ringFd, Buffer.wrapMemoryAddressWithNativeOrder(ioUringBufRingAddr, Native.ioUringBufRingSize(bufferRingSize)), bufferRingSize, bufferRingConfig.batchSize(), bufferGroupId, bufferRingConfig.isIncremental(), bufferRingConfig.allocator(), bufferRingConfig.isBatchAllocation());
    }
    
    IoUringBufferRing findBufferRing(final short bgId) {
        final IoUringBufferRing cached = this.registeredIoUringBufferRing.get(bgId);
        if (cached != null) {
            return cached;
        }
        throw new IllegalArgumentException(String.format("Cant find bgId:%d, please register it in ioUringIoHandler", bgId));
    }
    
    private static void handleLoopException(final Throwable throwable) {
        IoUringIoHandler.logger.warn("Unexpected exception in the IO event loop.", throwable);
        try {
            Thread.sleep(100L);
        }
        catch (final InterruptedException ex) {}
    }
    
    private boolean handle(final int res, final int flags, final long udata, final ByteBuffer extraCqeData) {
        try {
            final int id = UserData.decodeId(udata);
            final byte op = UserData.decodeOp(udata);
            final short data = UserData.decodeData(udata);
            if (IoUringIoHandler.logger.isTraceEnabled()) {
                IoUringIoHandler.logger.trace("completed(ring {}): {}(id={}, res={})", this.ringBuffer.fd(), Native.opToStr(op), data, res);
            }
            if (id == Integer.MAX_VALUE) {
                this.handleEventFdRead();
                return true;
            }
            if (id == 2147483646) {
                return true;
            }
            final IoUringIoHandler.DefaultIoUringIoRegistration registration = this.registrations.get(id);
            if (registration == null) {
                IoUringIoHandler.logger.debug("ignoring {} completion for unknown registration (id={}, res={})", Native.opToStr(op), id, res);
                return true;
            }
            registration.handle(res, flags, op, data, extraCqeData);
            return true;
        }
        catch (final Error e) {
            throw e;
        }
        catch (final Throwable throwable) {
            handleLoopException(throwable);
            return true;
        }
    }
    
    private void handleEventFdRead() {
        this.eventfdReadSubmitted = 0L;
        if (!this.eventFdClosing) {
            this.eventfdAsyncNotify.set(false);
            this.submitEventFdRead();
        }
    }
    
    private void submitEventFdRead() {
        final SubmissionQueue submissionQueue = this.ringBuffer.ioUringSubmissionQueue();
        final long udata = UserData.encode(Integer.MAX_VALUE, (byte)22, (short)0);
        this.eventfdReadSubmitted = submissionQueue.addEventFdRead(this.eventfd.intValue(), this.eventfdReadBufAddress, 0, 8, udata);
    }
    
    private int submitAndWaitWithTimeout(final SubmissionQueue submissionQueue, final boolean linkTimeout, final long timeoutNanoSeconds) {
        if (timeoutNanoSeconds != -1L) {
            final long udata = UserData.encode(2147483646, (byte)(linkTimeout ? 15 : 11), (short)0);
            long seconds;
            long nanoSeconds;
            if (timeoutNanoSeconds == 0L) {
                seconds = 0L;
                nanoSeconds = 0L;
            }
            else {
                seconds = (int)Math.min(timeoutNanoSeconds / 1000000000L, 2147483647L);
                nanoSeconds = (int)Math.max(timeoutNanoSeconds - seconds * 1000000000L, 0L);
            }
            this.timeoutMemory.putLong(0, seconds);
            this.timeoutMemory.putLong(8, nanoSeconds);
            if (linkTimeout) {
                submissionQueue.addLinkTimeout(this.timeoutMemoryAddress, udata);
            }
            else {
                submissionQueue.addTimeout(this.timeoutMemoryAddress, udata);
            }
        }
        final int submitted = submissionQueue.submitAndGet();
        this.iovArray.clear();
        this.msgHdrMemoryArray.clear();
        return submitted;
    }
    
    @Override
    public void prepareToDestroy() {
        this.shuttingDown = true;
        final CompletionQueue completionQueue = this.ringBuffer.ioUringCompletionQueue();
        final SubmissionQueue submissionQueue = this.ringBuffer.ioUringSubmissionQueue();
        final List<IoUringIoHandler.DefaultIoUringIoRegistration> copy = new ArrayList<IoUringIoHandler.DefaultIoUringIoRegistration>(this.registrations.values());
        for (final IoUringIoHandler.DefaultIoUringIoRegistration registration : copy) {
            registration.close();
        }
        Native.eventFdWrite(this.eventfd.intValue(), 1L);
        final long udata = UserData.encode(2147483646, (byte)0, (short)0);
        submissionQueue.addNop((byte)Native.IOSQE_IO_DRAIN, udata);
        submissionQueue.submitAndGet();
        while (completionQueue.hasCompletions()) {
            this.processCompletionsAndHandleOverflow(submissionQueue, completionQueue, this::handle);
            if (submissionQueue.count() > 0) {
                submissionQueue.submitAndGetNow();
            }
        }
    }
    
    @Override
    public void destroy() {
        final SubmissionQueue submissionQueue = this.ringBuffer.ioUringSubmissionQueue();
        final CompletionQueue completionQueue = this.ringBuffer.ioUringCompletionQueue();
        this.drainEventFd();
        if (submissionQueue.remaining() < 2) {
            submissionQueue.submit();
        }
        final long udata = UserData.encode(2147483646, (byte)0, (short)0);
        submissionQueue.addNop((byte)(Native.IOSQE_IO_DRAIN | Native.IOSQE_LINK), udata);
        this.submitAndWaitWithTimeout(submissionQueue, true, TimeUnit.MILLISECONDS.toNanos(200L));
        completionQueue.process(this::handle);
        for (final IoUringBufferRing ioUringBufferRing : this.registeredIoUringBufferRing.values()) {
            ioUringBufferRing.close();
        }
        this.completeRingClose();
    }
    
    private void drainEventFd() {
        final CompletionQueue completionQueue = this.ringBuffer.ioUringCompletionQueue();
        final SubmissionQueue submissionQueue = this.ringBuffer.ioUringSubmissionQueue();
        assert !this.eventFdClosing;
        this.eventFdClosing = true;
        final boolean eventPending = this.eventfdAsyncNotify.getAndSet(true);
        if (eventPending) {
            while (this.eventfdReadSubmitted == 0L) {
                this.submitEventFdRead();
                submissionQueue.submit();
            }
            final IoUringIoHandler.DrainFdEventCallback handler = new IoUringIoHandler.DrainFdEventCallback(this);
            completionQueue.process((CompletionCallback)handler);
            while (!handler.eventFdDrained) {
                submissionQueue.submitAndGet();
                this.processCompletionsAndHandleOverflow(submissionQueue, completionQueue, (CompletionCallback)handler);
            }
        }
        if (this.eventfdReadSubmitted != 0L) {
            final long udata = UserData.encode(Integer.MAX_VALUE, (byte)14, (short)0);
            submissionQueue.addCancel(this.eventfdReadSubmitted, udata);
            this.eventfdReadSubmitted = 0L;
            submissionQueue.submit();
        }
    }
    
    private void completeRingClose() {
        if (this.closeCompleted) {
            return;
        }
        this.closeCompleted = true;
        this.ringBuffer.close();
        try {
            this.eventfd.close();
        }
        catch (final IOException e) {
            IoUringIoHandler.logger.warn("Failed to close eventfd", e);
        }
        this.eventfdReadBufCleanable.clean();
        this.timeoutMemoryCleanable.clean();
        this.iovArray.release();
        this.msgHdrMemoryArray.release();
    }
    
    @Override
    public IoRegistration register(final IoHandle handle) throws Exception {
        final IoUringIoHandle ioHandle = cast(handle);
        if (this.shuttingDown) {
            throw new IllegalStateException("IoUringIoHandler is shutting down");
        }
        final IoUringIoHandler.DefaultIoUringIoRegistration registration = new IoUringIoHandler.DefaultIoUringIoRegistration(this, this.executor, ioHandle);
        while (true) {
            final int id = this.nextRegistrationId();
            final IoUringIoHandler.DefaultIoUringIoRegistration old = this.registrations.put(id, registration);
            if (old == null) {
                registration.setId(id);
                return (IoRegistration)registration;
            }
            assert old.handle != registration.handle;
            this.registrations.put(id, old);
        }
    }
    
    private int nextRegistrationId() {
        int id;
        do {
            id = this.nextRegistrationId++;
        } while (id == 2147483646 || id == Integer.MAX_VALUE || id == 0);
        return id;
    }
    
    private static IoUringIoHandle cast(final IoHandle handle) {
        if (handle instanceof IoUringIoHandle) {
            return (IoUringIoHandle)handle;
        }
        throw new IllegalArgumentException("IoHandle of type " + StringUtil.simpleClassName(handle) + " not supported");
    }
    
    @Override
    public void wakeup() {
        if (!this.executor.isExecutorThread(Thread.currentThread()) && !this.eventfdAsyncNotify.getAndSet(true)) {
            Native.eventFdWrite(this.eventfd.intValue(), 1L);
        }
    }
    
    @Override
    public boolean isCompatible(final Class<? extends IoHandle> handleType) {
        return IoUringIoHandle.class.isAssignableFrom(handleType);
    }
    
    IovArray iovArray() {
        if (this.iovArray.isFull()) {
            this.submitAndClearNow(this.ringBuffer.ioUringSubmissionQueue());
        }
        assert this.iovArray.count() == 0;
        return this.iovArray;
    }
    
    MsgHdrMemoryArray msgHdrMemoryArray() {
        if (this.msgHdrMemoryArray.isFull()) {
            this.submitAndClearNow(this.ringBuffer.ioUringSubmissionQueue());
        }
        return this.msgHdrMemoryArray;
    }
    
    byte[] inet4AddressArray() {
        return this.inet4AddressArray;
    }
    
    byte[] inet6AddressArray() {
        return this.inet6AddressArray;
    }
    
    public static IoHandlerFactory newFactory() {
        return newFactory(new IoUringIoHandlerConfig());
    }
    
    public static IoHandlerFactory newFactory(final int ringSize) {
        final IoUringIoHandlerConfig configuration = new IoUringIoHandlerConfig();
        configuration.setRingSize(ringSize);
        return eventLoop -> new IoUringIoHandler(eventLoop, configuration);
    }
    
    public static IoHandlerFactory newFactory(final IoUringIoHandlerConfig config) {
        IoUring.ensureAvailability();
        ObjectUtil.checkNotNull(config, "config");
        return (IoHandlerFactory)new IoUringIoHandler.IoUringIoHandler$1(config);
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(IoUringIoHandler.class);
    }
}
