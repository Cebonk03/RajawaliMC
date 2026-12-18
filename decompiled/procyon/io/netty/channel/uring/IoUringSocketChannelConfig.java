// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.socket.DuplexChannelConfig;
import io.netty.channel.ChannelConfig;
import io.netty.util.internal.ObjectUtil;
import io.netty.channel.MessageSizeEstimator;
import io.netty.channel.WriteBufferWaterMark;
import io.netty.channel.RecvByteBufAllocator;
import io.netty.buffer.ByteBufAllocator;
import java.io.IOException;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelOption;
import java.util.Map;
import io.netty.util.internal.PlatformDependent;
import io.netty.channel.socket.SocketChannelConfig;

final class IoUringSocketChannelConfig extends IoUringStreamChannelConfig implements SocketChannelConfig
{
    private volatile boolean allowHalfClosure;
    private volatile boolean tcpFastopen;
    static final int DISABLE_WRITE_ZERO_COPY = -1;
    private volatile int writeZeroCopyThreshold;
    
    IoUringSocketChannelConfig(final AbstractIoUringChannel channel) {
        super(channel);
        this.writeZeroCopyThreshold = -1;
        if (PlatformDependent.canEnableTcpNoDelayByDefault()) {
            this.setTcpNoDelay(true);
        }
    }
    
    @Override
    public Map<ChannelOption<?>, Object> getOptions() {
        return this.getOptions(super.getOptions(), ChannelOption.SO_RCVBUF, ChannelOption.SO_SNDBUF, ChannelOption.TCP_NODELAY, ChannelOption.SO_KEEPALIVE, ChannelOption.SO_REUSEADDR, ChannelOption.SO_LINGER, ChannelOption.IP_TOS, ChannelOption.ALLOW_HALF_CLOSURE, IoUringChannelOption.TCP_CORK, IoUringChannelOption.TCP_NOTSENT_LOWAT, IoUringChannelOption.TCP_KEEPCNT, IoUringChannelOption.TCP_KEEPIDLE, IoUringChannelOption.TCP_KEEPINTVL, IoUringChannelOption.TCP_QUICKACK, IoUringChannelOption.IP_TRANSPARENT, ChannelOption.TCP_FASTOPEN_CONNECT, IoUringChannelOption.IO_URING_WRITE_ZERO_COPY_THRESHOLD);
    }
    
    @Override
    public <T> T getOption(final ChannelOption<T> option) {
        if (option == ChannelOption.SO_RCVBUF) {
            return (T)Integer.valueOf(this.getReceiveBufferSize());
        }
        if (option == ChannelOption.SO_SNDBUF) {
            return (T)Integer.valueOf(this.getSendBufferSize());
        }
        if (option == ChannelOption.TCP_NODELAY) {
            return (T)Boolean.valueOf(this.isTcpNoDelay());
        }
        if (option == ChannelOption.SO_KEEPALIVE) {
            return (T)Boolean.valueOf(this.isKeepAlive());
        }
        if (option == ChannelOption.SO_REUSEADDR) {
            return (T)Boolean.valueOf(this.isReuseAddress());
        }
        if (option == ChannelOption.SO_LINGER) {
            return (T)Integer.valueOf(this.getSoLinger());
        }
        if (option == ChannelOption.IP_TOS) {
            return (T)Integer.valueOf(this.getTrafficClass());
        }
        if (option == ChannelOption.ALLOW_HALF_CLOSURE) {
            return (T)Boolean.valueOf(this.isAllowHalfClosure());
        }
        if (option == IoUringChannelOption.TCP_CORK) {
            return (T)Boolean.valueOf(this.isTcpCork());
        }
        if (option == IoUringChannelOption.TCP_NOTSENT_LOWAT) {
            return (T)Long.valueOf(this.getTcpNotSentLowAt());
        }
        if (option == IoUringChannelOption.TCP_KEEPIDLE) {
            return (T)Integer.valueOf(this.getTcpKeepIdle());
        }
        if (option == IoUringChannelOption.TCP_KEEPINTVL) {
            return (T)Integer.valueOf(this.getTcpKeepIntvl());
        }
        if (option == IoUringChannelOption.TCP_KEEPCNT) {
            return (T)Integer.valueOf(this.getTcpKeepCnt());
        }
        if (option == IoUringChannelOption.TCP_USER_TIMEOUT) {
            return (T)Integer.valueOf(this.getTcpUserTimeout());
        }
        if (option == IoUringChannelOption.TCP_QUICKACK) {
            return (T)Boolean.valueOf(this.isTcpQuickAck());
        }
        if (option == IoUringChannelOption.IP_TRANSPARENT) {
            return (T)Boolean.valueOf(this.isIpTransparent());
        }
        if (option == ChannelOption.TCP_FASTOPEN_CONNECT) {
            return (T)Boolean.valueOf(this.isTcpFastOpenConnect());
        }
        if (option == IoUringChannelOption.IO_URING_WRITE_ZERO_COPY_THRESHOLD) {
            return (T)Integer.valueOf(this.getWriteZeroCopyThreshold());
        }
        return super.getOption(option);
    }
    
    @Override
    public <T> boolean setOption(final ChannelOption<T> option, final T value) {
        this.validate(option, value);
        if (option == ChannelOption.SO_RCVBUF) {
            this.setReceiveBufferSize((int)value);
        }
        else if (option == ChannelOption.SO_SNDBUF) {
            this.setSendBufferSize((int)value);
        }
        else if (option == ChannelOption.TCP_NODELAY) {
            this.setTcpNoDelay((boolean)value);
        }
        else if (option == ChannelOption.SO_KEEPALIVE) {
            this.setKeepAlive((boolean)value);
        }
        else if (option == ChannelOption.SO_REUSEADDR) {
            this.setReuseAddress((boolean)value);
        }
        else if (option == ChannelOption.SO_LINGER) {
            this.setSoLinger((int)value);
        }
        else if (option == ChannelOption.IP_TOS) {
            this.setTrafficClass((int)value);
        }
        else if (option == ChannelOption.ALLOW_HALF_CLOSURE) {
            this.setAllowHalfClosure((boolean)value);
        }
        else if (option == IoUringChannelOption.TCP_CORK) {
            this.setTcpCork((boolean)value);
        }
        else if (option == IoUringChannelOption.TCP_NOTSENT_LOWAT) {
            this.setTcpNotSentLowAt((long)value);
        }
        else if (option == IoUringChannelOption.TCP_KEEPIDLE) {
            this.setTcpKeepIdle((int)value);
        }
        else if (option == IoUringChannelOption.TCP_KEEPCNT) {
            this.setTcpKeepCnt((int)value);
        }
        else if (option == IoUringChannelOption.TCP_KEEPINTVL) {
            this.setTcpKeepIntvl((int)value);
        }
        else if (option == IoUringChannelOption.TCP_USER_TIMEOUT) {
            this.setTcpUserTimeout((int)value);
        }
        else if (option == IoUringChannelOption.IP_TRANSPARENT) {
            this.setIpTransparent((boolean)value);
        }
        else if (option == IoUringChannelOption.TCP_QUICKACK) {
            this.setTcpQuickAck((boolean)value);
        }
        else if (option == ChannelOption.TCP_FASTOPEN_CONNECT) {
            this.setTcpFastOpenConnect((boolean)value);
        }
        else {
            if (option != IoUringChannelOption.IO_URING_WRITE_ZERO_COPY_THRESHOLD) {
                return super.setOption(option, value);
            }
            this.setWriteZeroCopyThreshold((int)value);
        }
        return true;
    }
    
    @Override
    public int getSendBufferSize() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getSendBufferSize();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public int getSoLinger() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getSoLinger();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public int getTrafficClass() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTrafficClass();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public boolean isKeepAlive() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isKeepAlive();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public boolean isReuseAddress() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isReuseAddress();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public boolean isTcpNoDelay() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isTcpNoDelay();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public boolean isTcpCork() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isTcpCork();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public int getSoBusyPoll() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getSoBusyPoll();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public long getTcpNotSentLowAt() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTcpNotSentLowAt();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public int getTcpKeepIdle() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTcpKeepIdle();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public int getTcpKeepIntvl() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTcpKeepIntvl();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public int getTcpKeepCnt() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTcpKeepCnt();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public int getTcpUserTimeout() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getTcpUserTimeout();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setKeepAlive(final boolean keepAlive) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setKeepAlive(keepAlive);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setPerformancePreferences(final int connectionTime, final int latency, final int bandwidth) {
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setReceiveBufferSize(final int receiveBufferSize) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setReceiveBufferSize(receiveBufferSize);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setReuseAddress(final boolean reuseAddress) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setReuseAddress(reuseAddress);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setSendBufferSize(final int sendBufferSize) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setSendBufferSize(sendBufferSize);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public int getReceiveBufferSize() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.getReceiveBufferSize();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setSoLinger(final int soLinger) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setSoLinger(soLinger);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setTcpNoDelay(final boolean tcpNoDelay) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpNoDelay(tcpNoDelay);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpCork(final boolean tcpCork) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpCork(tcpCork);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setSoBusyPoll(final int loopMicros) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setSoBusyPoll(loopMicros);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpNotSentLowAt(final long tcpNotSentLowAt) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpNotSentLowAt(tcpNotSentLowAt);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Override
    public IoUringSocketChannelConfig setTrafficClass(final int trafficClass) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTrafficClass(trafficClass);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpKeepIdle(final int seconds) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpKeepIdle(seconds);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpKeepIntvl(final int seconds) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpKeepIntvl(seconds);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    @Deprecated
    public IoUringSocketChannelConfig setTcpKeepCntl(final int probes) {
        return this.setTcpKeepCnt(probes);
    }
    
    public IoUringSocketChannelConfig setTcpKeepCnt(final int probes) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpKeepCnt(probes);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpUserTimeout(final int milliseconds) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpUserTimeout(milliseconds);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public boolean isIpTransparent() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isIpTransparent();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setIpTransparent(final boolean transparent) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setIpTransparent(transparent);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpQuickAck(final boolean quickAck) {
        try {
            ((IoUringSocketChannel)this.channel).socket.setTcpQuickAck(quickAck);
            return this;
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public boolean isTcpQuickAck() {
        try {
            return ((IoUringSocketChannel)this.channel).socket.isTcpQuickAck();
        }
        catch (final IOException e) {
            throw new ChannelException(e);
        }
    }
    
    public IoUringSocketChannelConfig setTcpFastOpenConnect(final boolean fastOpenConnect) {
        this.tcpFastopen = fastOpenConnect;
        return this;
    }
    
    public boolean isTcpFastOpenConnect() {
        return this.tcpFastopen;
    }
    
    @Override
    public boolean isAllowHalfClosure() {
        return this.allowHalfClosure;
    }
    
    @Override
    public IoUringSocketChannelConfig setAllowHalfClosure(final boolean allowHalfClosure) {
        this.allowHalfClosure = allowHalfClosure;
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setConnectTimeoutMillis(final int connectTimeoutMillis) {
        super.setConnectTimeoutMillis(connectTimeoutMillis);
        return this;
    }
    
    @Deprecated
    @Override
    public IoUringSocketChannelConfig setMaxMessagesPerRead(final int maxMessagesPerRead) {
        super.setMaxMessagesPerRead(maxMessagesPerRead);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setWriteSpinCount(final int writeSpinCount) {
        super.setWriteSpinCount(writeSpinCount);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setAllocator(final ByteBufAllocator allocator) {
        super.setAllocator(allocator);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setRecvByteBufAllocator(final RecvByteBufAllocator allocator) {
        super.setRecvByteBufAllocator(allocator);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setAutoRead(final boolean autoRead) {
        super.setAutoRead(autoRead);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setAutoClose(final boolean autoClose) {
        super.setAutoClose(autoClose);
        return this;
    }
    
    @Deprecated
    @Override
    public IoUringSocketChannelConfig setWriteBufferHighWaterMark(final int writeBufferHighWaterMark) {
        super.setWriteBufferHighWaterMark(writeBufferHighWaterMark);
        return this;
    }
    
    @Deprecated
    @Override
    public IoUringSocketChannelConfig setWriteBufferLowWaterMark(final int writeBufferLowWaterMark) {
        super.setWriteBufferLowWaterMark(writeBufferLowWaterMark);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setWriteBufferWaterMark(final WriteBufferWaterMark writeBufferWaterMark) {
        super.setWriteBufferWaterMark(writeBufferWaterMark);
        return this;
    }
    
    @Override
    public IoUringSocketChannelConfig setMessageSizeEstimator(final MessageSizeEstimator estimator) {
        super.setMessageSizeEstimator(estimator);
        return this;
    }
    
    private int getWriteZeroCopyThreshold() {
        return this.writeZeroCopyThreshold;
    }
    
    IoUringSocketChannelConfig setWriteZeroCopyThreshold(final int setWriteZeroCopyThreshold) {
        if (setWriteZeroCopyThreshold == -1) {
            this.writeZeroCopyThreshold = -1;
        }
        else {
            this.writeZeroCopyThreshold = ObjectUtil.checkPositiveOrZero(setWriteZeroCopyThreshold, "setWriteZeroCopyThreshold");
        }
        return this;
    }
    
    boolean shouldWriteZeroCopy(final int amount) {
        final int threshold = this.getWriteZeroCopyThreshold();
        return threshold != -1 && amount >= threshold;
    }
}
