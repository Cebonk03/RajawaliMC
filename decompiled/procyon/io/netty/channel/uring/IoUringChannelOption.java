// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.ChannelOption;
import io.netty.channel.unix.UnixChannelOption;

public final class IoUringChannelOption<T> extends UnixChannelOption<T>
{
    public static final ChannelOption<Boolean> TCP_CORK;
    public static final ChannelOption<Long> TCP_NOTSENT_LOWAT;
    public static final ChannelOption<Integer> TCP_KEEPIDLE;
    public static final ChannelOption<Integer> TCP_KEEPINTVL;
    public static final ChannelOption<Integer> TCP_KEEPCNT;
    public static final ChannelOption<Integer> TCP_USER_TIMEOUT;
    public static final ChannelOption<Boolean> IP_FREEBIND;
    public static final ChannelOption<Boolean> IP_TRANSPARENT;
    @Deprecated
    public static final ChannelOption<Integer> TCP_FASTOPEN;
    public static final ChannelOption<Integer> TCP_DEFER_ACCEPT;
    public static final ChannelOption<Boolean> TCP_QUICKACK;
    public static final ChannelOption<Integer> MAX_DATAGRAM_PAYLOAD_SIZE;
    public static final ChannelOption<Short> IO_URING_BUFFER_GROUP_ID;
    public static final ChannelOption<Integer> IO_URING_WRITE_ZERO_COPY_THRESHOLD;
    
    private IoUringChannelOption() {
    }
    
    static {
        TCP_CORK = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_CORK");
        TCP_NOTSENT_LOWAT = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_NOTSENT_LOWAT");
        TCP_KEEPIDLE = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_KEEPIDLE");
        TCP_KEEPINTVL = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_KEEPINTVL");
        TCP_KEEPCNT = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_KEEPCNT");
        TCP_USER_TIMEOUT = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_USER_TIMEOUT");
        IP_FREEBIND = ChannelOption.valueOf("IP_FREEBIND");
        IP_TRANSPARENT = ChannelOption.valueOf("IP_TRANSPARENT");
        TCP_FASTOPEN = ChannelOption.TCP_FASTOPEN;
        TCP_DEFER_ACCEPT = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_DEFER_ACCEPT");
        TCP_QUICKACK = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_QUICKACK");
        MAX_DATAGRAM_PAYLOAD_SIZE = ChannelOption.valueOf("MAX_DATAGRAM_PAYLOAD_SIZE");
        IO_URING_BUFFER_GROUP_ID = ChannelOption.valueOf(IoUringChannelOption.class, "IO_URING_BUFFER_GROUP_ID");
        IO_URING_WRITE_ZERO_COPY_THRESHOLD = ChannelOption.valueOf(IoUringChannelOption.class, "IO_URING_WRITE_ZERO_COPY_THRESHOLD");
    }
}
