// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.unix.Limits;
import io.netty.util.internal.PlatformDependent;
import io.netty.util.internal.SystemPropertyUtil;
import io.netty.util.internal.logging.InternalLoggerFactory;
import java.nio.ByteBuffer;
import io.netty.channel.unix.Buffer;
import io.netty.buffer.ByteBuf;
import io.netty.util.internal.logging.InternalLogger;

public final class IoUring
{
    private static final Throwable UNAVAILABILITY_CAUSE;
    private static final boolean IORING_CQE_F_SOCK_NONEMPTY_SUPPORTED;
    private static final boolean IORING_SPLICE_SUPPORTED;
    private static final boolean IORING_SEND_ZC_SUPPORTED;
    private static final boolean IORING_SENDMSG_ZC_SUPPORTED;
    private static final boolean IORING_ACCEPT_NO_WAIT_SUPPORTED;
    private static final boolean IORING_ACCEPT_MULTISHOT_SUPPORTED;
    private static final boolean IORING_RECV_MULTISHOT_SUPPORTED;
    private static final boolean IORING_RECVSEND_BUNDLE_SUPPORTED;
    private static final boolean IORING_POLL_ADD_MULTISHOT_SUPPORTED;
    private static final boolean IORING_REGISTER_IOWQ_MAX_WORKERS_SUPPORTED;
    private static final boolean IORING_SETUP_SUBMIT_ALL_SUPPORTED;
    private static final boolean IORING_SETUP_CQ_SIZE_SUPPORTED;
    private static final boolean IORING_SETUP_SINGLE_ISSUER_SUPPORTED;
    private static final boolean IORING_SETUP_DEFER_TASKRUN_SUPPORTED;
    private static final boolean IORING_SETUP_NO_SQARRAY_SUPPORTED;
    private static final boolean IORING_REGISTER_BUFFER_RING_SUPPORTED;
    private static final boolean IORING_REGISTER_BUFFER_RING_INC_SUPPORTED;
    private static final boolean IORING_ACCEPT_MULTISHOT_ENABLED;
    private static final boolean IORING_RECV_MULTISHOT_ENABLED;
    private static final boolean IORING_RECVSEND_BUNDLE_ENABLED;
    private static final boolean IORING_POLL_ADD_MULTISHOT_ENABLED;
    static final int NUM_ELEMENTS_IOVEC;
    static final int DEFAULT_RING_SIZE;
    static final int DEFAULT_CQ_SIZE;
    static final int DISABLE_SETUP_CQ_SIZE = -1;
    private static final InternalLogger logger;
    
    public static boolean isAvailable() {
        return IoUring.UNAVAILABILITY_CAUSE == null;
    }
    
    public static boolean isTcpFastOpenClientSideAvailable() {
        return isAvailable() && Native.IS_SUPPORTING_TCP_FASTOPEN_CLIENT;
    }
    
    public static boolean isTcpFastOpenServerSideAvailable() {
        return isAvailable() && Native.IS_SUPPORTING_TCP_FASTOPEN_SERVER;
    }
    
    static boolean isCqeFSockNonEmptySupported() {
        return IoUring.IORING_CQE_F_SOCK_NONEMPTY_SUPPORTED;
    }
    
    public static boolean isSpliceSupported() {
        return IoUring.IORING_SPLICE_SUPPORTED;
    }
    
    static boolean isSendZcSupported() {
        return IoUring.IORING_SEND_ZC_SUPPORTED;
    }
    
    static boolean isSendmsgZcSupported() {
        return IoUring.IORING_SENDMSG_ZC_SUPPORTED;
    }
    
    static boolean isAcceptNoWaitSupported() {
        return IoUring.IORING_ACCEPT_NO_WAIT_SUPPORTED;
    }
    
    static boolean isAcceptMultishotSupported() {
        return IoUring.IORING_ACCEPT_MULTISHOT_SUPPORTED;
    }
    
    static boolean isRecvMultishotSupported() {
        return IoUring.IORING_RECV_MULTISHOT_SUPPORTED;
    }
    
    static boolean isRecvsendBundleSupported() {
        return IoUring.IORING_RECVSEND_BUNDLE_SUPPORTED;
    }
    
    static boolean isPollAddMultishotSupported() {
        return IoUring.IORING_POLL_ADD_MULTISHOT_SUPPORTED;
    }
    
    static boolean isRegisterIowqMaxWorkersSupported() {
        return IoUring.IORING_REGISTER_IOWQ_MAX_WORKERS_SUPPORTED;
    }
    
    static boolean isSetupCqeSizeSupported() {
        return IoUring.IORING_SETUP_CQ_SIZE_SUPPORTED;
    }
    
    static boolean isSetupSubmitAllSupported() {
        return IoUring.IORING_SETUP_SUBMIT_ALL_SUPPORTED;
    }
    
    static boolean isSetupSingleIssuerSupported() {
        return IoUring.IORING_SETUP_SINGLE_ISSUER_SUPPORTED;
    }
    
    static boolean isSetupDeferTaskrunSupported() {
        return IoUring.IORING_SETUP_DEFER_TASKRUN_SUPPORTED;
    }
    
    static boolean isIoringSetupNoSqarraySupported() {
        return IoUring.IORING_SETUP_NO_SQARRAY_SUPPORTED;
    }
    
    public static boolean isRegisterBufferRingSupported() {
        return IoUring.IORING_REGISTER_BUFFER_RING_SUPPORTED;
    }
    
    public static boolean isRegisterBufferRingIncSupported() {
        return IoUring.IORING_REGISTER_BUFFER_RING_INC_SUPPORTED;
    }
    
    public static boolean isAcceptMultishotEnabled() {
        return IoUring.IORING_ACCEPT_MULTISHOT_ENABLED;
    }
    
    public static boolean isRecvMultishotEnabled() {
        return IoUring.IORING_RECV_MULTISHOT_ENABLED;
    }
    
    public static boolean isRecvsendBundleEnabled() {
        return IoUring.IORING_RECVSEND_BUNDLE_ENABLED;
    }
    
    public static boolean isPollAddMultishotEnabled() {
        return IoUring.IORING_POLL_ADD_MULTISHOT_ENABLED;
    }
    
    public static void ensureAvailability() {
        if (IoUring.UNAVAILABILITY_CAUSE != null) {
            throw (Error)new UnsatisfiedLinkError("failed to load the required native library").initCause(IoUring.UNAVAILABILITY_CAUSE);
        }
    }
    
    static long memoryAddress(final ByteBuf buffer) {
        if (buffer.hasMemoryAddress()) {
            return buffer.memoryAddress();
        }
        final ByteBuffer byteBuffer = buffer.internalNioBuffer(0, buffer.capacity());
        return Buffer.memoryAddress(byteBuffer) + byteBuffer.position();
    }
    
    public static Throwable unavailabilityCause() {
        return IoUring.UNAVAILABILITY_CAUSE;
    }
    
    private IoUring() {
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(IoUring.class);
        Throwable cause = null;
        boolean socketNonEmptySupported = false;
        boolean spliceSupported = false;
        boolean sendZcSupported = false;
        boolean sendmsgZcSupported = false;
        boolean acceptSupportNoWait = false;
        boolean acceptMultishotSupported = false;
        boolean recvsendBundleSupported = false;
        boolean recvMultishotSupported = false;
        boolean pollAddMultishotSupported = false;
        boolean registerIowqWorkersSupported = false;
        boolean submitAllSupported = false;
        boolean setUpCqSizeSupported = false;
        boolean singleIssuerSupported = false;
        boolean deferTaskrunSupported = false;
        boolean noSqarraySupported = false;
        boolean registerBufferRingSupported = false;
        boolean registerBufferRingIncSupported = false;
        int numElementsIoVec = 10;
        String kernelVersion = "[unknown]";
        try {
            if (SystemPropertyUtil.getBoolean("io.netty.transport.noNative", false)) {
                cause = new UnsupportedOperationException("Native transport was explicit disabled with -Dio.netty.transport.noNative=true");
            }
            else {
                kernelVersion = Native.kernelVersion();
                Native.checkKernelVersion(kernelVersion);
                if (PlatformDependent.javaVersion() >= 9) {
                    RingBuffer ringBuffer = null;
                    try {
                        ringBuffer = Native.createRingBuffer(1, 0);
                        if ((ringBuffer.features() & 0x4) == 0x0) {
                            throw new UnsupportedOperationException("IORING_FEAT_SUBMIT_STABLE not supported!");
                        }
                        numElementsIoVec = SystemPropertyUtil.getInt("io.netty.iouring.numElementsIoVec", 10 * Limits.IOV_MAX);
                        final Native.IoUringProbe ioUringProbe = Native.ioUringProbe(ringBuffer.fd());
                        Native.checkAllIOSupported(ioUringProbe);
                        socketNonEmptySupported = Native.isCqeFSockNonEmptySupported(ioUringProbe);
                        spliceSupported = Native.isSpliceSupported(ioUringProbe);
                        recvsendBundleSupported = ((ringBuffer.features() & 0x4000) != 0x0);
                        sendZcSupported = Native.isSendZcSupported(ioUringProbe);
                        sendmsgZcSupported = Native.isSendmsgZcSupported(ioUringProbe);
                        acceptSupportNoWait = recvsendBundleSupported;
                        acceptMultishotSupported = Native.isAcceptMultishotSupported(ioUringProbe);
                        recvMultishotSupported = Native.isRecvMultishotSupported();
                        pollAddMultishotSupported = Native.isPollAddMultiShotSupported(ioUringProbe);
                        registerIowqWorkersSupported = Native.isRegisterIoWqWorkerSupported(ringBuffer.fd());
                        submitAllSupported = Native.ioUringSetupSupportsFlags(128);
                        setUpCqSizeSupported = Native.ioUringSetupSupportsFlags(8);
                        singleIssuerSupported = Native.ioUringSetupSupportsFlags(4096);
                        deferTaskrunSupported = Native.ioUringSetupSupportsFlags(12288);
                        noSqarraySupported = Native.ioUringSetupSupportsFlags(65536);
                        registerBufferRingSupported = Native.isRegisterBufferRingSupported(ringBuffer.fd(), 0);
                        registerBufferRingIncSupported = Native.isRegisterBufferRingSupported(ringBuffer.fd(), 2);
                    }
                    finally {
                        if (ringBuffer != null) {
                            try {
                                ringBuffer.close();
                            }
                            catch (final Exception ex) {}
                        }
                    }
                }
                else {
                    cause = new UnsupportedOperationException("Java 9+ is required");
                }
            }
        }
        catch (final Throwable t) {
            cause = t;
        }
        if (cause != null) {
            if (IoUring.logger.isTraceEnabled()) {
                IoUring.logger.debug("IoUring support is not available using kernel {}", kernelVersion, cause);
            }
            else if (IoUring.logger.isDebugEnabled()) {
                IoUring.logger.debug("IoUring support is not available using kernel {}: {}", kernelVersion, cause.getMessage());
            }
        }
        else if (IoUring.logger.isDebugEnabled()) {
            IoUring.logger.debug("IoUring support is available using kernel {} (CQE_F_SOCK_NONEMPTY_SUPPORTED={}, SPLICE_SUPPORTED={}, ACCEPT_NO_WAIT_SUPPORTED={}, ACCEPT_MULTISHOT_SUPPORTED={}, POLL_ADD_MULTISHOT_SUPPORTED={} RECV_MULTISHOT_SUPPORTED={}, IORING_RECVSEND_BUNDLE_SUPPORTED={}, REGISTER_IOWQ_MAX_WORKERS_SUPPORTED={}, SETUP_SUBMIT_ALL_SUPPORTED={}, SETUP_SINGLE_ISSUER_SUPPORTED={}, SETUP_DEFER_TASKRUN_SUPPORTED={}, REGISTER_BUFFER_RING_SUPPORTED={}, REGISTER_BUFFER_RING_INC_SUPPORTED={},SEND_ZC_SUPPORTED={},", "SENDMSG_ZC_SUPPORTED={})", kernelVersion, socketNonEmptySupported, spliceSupported, acceptSupportNoWait, acceptMultishotSupported, pollAddMultishotSupported, recvMultishotSupported, recvsendBundleSupported, registerIowqWorkersSupported, submitAllSupported, singleIssuerSupported, deferTaskrunSupported, registerBufferRingSupported, registerBufferRingIncSupported, sendZcSupported, sendmsgZcSupported);
        }
        UNAVAILABILITY_CAUSE = cause;
        IORING_CQE_F_SOCK_NONEMPTY_SUPPORTED = socketNonEmptySupported;
        IORING_SPLICE_SUPPORTED = spliceSupported;
        IORING_SEND_ZC_SUPPORTED = sendZcSupported;
        IORING_SENDMSG_ZC_SUPPORTED = sendmsgZcSupported;
        IORING_ACCEPT_NO_WAIT_SUPPORTED = acceptSupportNoWait;
        IORING_ACCEPT_MULTISHOT_SUPPORTED = acceptMultishotSupported;
        IORING_RECV_MULTISHOT_SUPPORTED = recvMultishotSupported;
        IORING_RECVSEND_BUNDLE_SUPPORTED = recvsendBundleSupported;
        IORING_POLL_ADD_MULTISHOT_SUPPORTED = pollAddMultishotSupported;
        IORING_REGISTER_IOWQ_MAX_WORKERS_SUPPORTED = registerIowqWorkersSupported;
        IORING_SETUP_SUBMIT_ALL_SUPPORTED = submitAllSupported;
        IORING_SETUP_CQ_SIZE_SUPPORTED = setUpCqSizeSupported;
        IORING_SETUP_SINGLE_ISSUER_SUPPORTED = singleIssuerSupported;
        IORING_SETUP_DEFER_TASKRUN_SUPPORTED = deferTaskrunSupported;
        IORING_SETUP_NO_SQARRAY_SUPPORTED = noSqarraySupported;
        IORING_REGISTER_BUFFER_RING_SUPPORTED = registerBufferRingSupported;
        IORING_REGISTER_BUFFER_RING_INC_SUPPORTED = registerBufferRingIncSupported;
        IORING_ACCEPT_MULTISHOT_ENABLED = (IoUring.IORING_ACCEPT_MULTISHOT_SUPPORTED && SystemPropertyUtil.getBoolean("io.netty.iouring.acceptMultiShotEnabled", true));
        IORING_RECV_MULTISHOT_ENABLED = (IoUring.IORING_RECV_MULTISHOT_SUPPORTED && SystemPropertyUtil.getBoolean("io.netty.iouring.recvMultiShotEnabled", true));
        IORING_RECVSEND_BUNDLE_ENABLED = (IoUring.IORING_RECVSEND_BUNDLE_SUPPORTED && SystemPropertyUtil.getBoolean("io.netty.iouring.recvsendBundleEnabled", false));
        IORING_POLL_ADD_MULTISHOT_ENABLED = (IoUring.IORING_POLL_ADD_MULTISHOT_SUPPORTED && SystemPropertyUtil.getBoolean("io.netty.iouring.pollAddMultishotEnabled", true));
        NUM_ELEMENTS_IOVEC = numElementsIoVec;
        DEFAULT_RING_SIZE = Math.max(16, SystemPropertyUtil.getInt("io.netty.iouring.ringSize", 128));
        if (IoUring.IORING_SETUP_CQ_SIZE_SUPPORTED) {
            DEFAULT_CQ_SIZE = Math.max(IoUring.DEFAULT_RING_SIZE, SystemPropertyUtil.getInt("io.netty.iouring.cqSize", 4096));
        }
        else {
            DEFAULT_CQ_SIZE = -1;
        }
    }
}
